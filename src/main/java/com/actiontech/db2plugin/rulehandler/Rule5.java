package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseListener;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.ParserTypeEnum;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;

import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 审核规则5
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule5 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL, SqlTypeEnum.DML);

    String name = "Db2_005";
    String desc = "禁止使用视图";
    String annotation = "视图的查询性能较差，同时基表结构变更，都需要对视图进行维护，如果视图可读性差且包含复杂的逻辑，都会增加维护的成本";
    String category = RuleConstant.RULE_TYPE_USAGE_SUGGESTION;
    String level = RuleConstant.ERROR;

    @Override
    public void maintenanceParams() {
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        DB2Parser parser = null;
        try {
            parser = Db2PluginGrpcServer.pool.borrowParser(sql, 5, TimeUnit.SECONDS);
            ParseTree tree = parser.sqlStatement();
            ParseTreeWalker walker = new ParseTreeWalker();
            ProhibitViewListener listener = new ProhibitViewListener();
            walker.walk(listener, tree);
            if (listener.hasViewOperate) {
                return new Response(level, desc);
            }

            // 视图DML操作
            if (StringUtils.isNotEmpty(listener.viewName)) {
                Set<String> views = getDatabaseViews();
                if (CollectionUtils.isNotEmpty(views)) {
                    if (views.stream().anyMatch(q -> q.equalsIgnoreCase(listener.viewName))) {
                        return new Response(level, desc);
                    }
                }
            }
        } catch (Throwable e) {
            throw e;
        } finally {
            if (parser != null) {
                Db2PluginGrpcServer.pool.releaseParser(parser);
            }
        }
        return response;
    }

    /***
     * 从数据库中获取所有视图名
     * @return 视图集合
     * @throws SQLException
     */
    private Set<String> getDatabaseViews() throws SQLException {
        Set<String> views = new HashSet<>();
        ResultSet rs = null;
        try {
            // Get metadata of the database
            DatabaseMetaData dbmd = connection.getMetaData();
            // Get all the view names
            rs = dbmd.getTables(null, null, null, new String[]{"VIEW"});
            while (rs.next()) {
                views.add(rs.getString("TABLE_NAME"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            if (rs != null) {
                rs.close();
            }
        }
        return views;
    }

    @Data
    static class ProhibitViewListener extends DB2ParserBaseListener {
        private boolean hasViewOperate = false;
        private String viewName;

        @Override
        public void enterCreateViewStatement(DB2Parser.CreateViewStatementContext ctx) {
            viewName = ctx.viewName().getText().toUpperCase();
            hasViewOperate = true;
        }

        @Override
        public void enterCreateViewCheckOptionClause(DB2Parser.CreateViewCheckOptionClauseContext ctx) {
            viewName = ctx.getText().toUpperCase();
            hasViewOperate = true;
        }

        @Override
        public void enterAlterViewStatement(DB2Parser.AlterViewStatementContext ctx) {
            viewName = ctx.viewName().getText().toUpperCase();
            hasViewOperate = true;
        }

        @Override
        public void enterDropViewClause(DB2Parser.DropViewClauseContext ctx) {
            viewName = ctx.viewName().getText().toUpperCase();
            hasViewOperate = true;
        }

        @Override
        public void enterTableName(DB2Parser.TableNameContext ctx) {
            viewName = ctx.getText().toUpperCase().trim();
        }

        @Override
        public void enterViewName(DB2Parser.ViewNameContext ctx) {
            viewName = ctx.getText().toUpperCase();
        }
    }
}
