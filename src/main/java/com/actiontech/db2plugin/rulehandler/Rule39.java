package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseListener;
import com.actiontech.db2plugin.bean.Param;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.ParserTypeEnum;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import com.actiontech.db2plugin.util.CommonUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 审核规则35
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule39 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);
    String name = "Db2_039";
    String desc = "表字段过多";
    String annotation = "过度的宽表，会造成数据的大量冗余，后期对性能影响很大，默认值：100";
    String category = RuleConstant.RULE_TYPE_DDL_CONVENTION;
    String level = RuleConstant.WARN;

    @Override
    public void maintenanceParams() {
        params = new ArrayList<>();
        Param param = new Param();
        param.setKey(RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME);
        param.setValue("100");
        param.setDesc("可配置最大表字段数");
        param.setType(RuleConstant.PARAM_TYPE_INT);
        params.add(param);
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        int maxCount = CommonUtil.getRuleValue(params, RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME, 100);
        DB2Parser parser = null;
        try {
            parser = Db2PluginGrpcServer.pool.borrowParser(sql, 5, TimeUnit.SECONDS);
            ParseTreeWalker walker = new ParseTreeWalker();
            Rule39Listener listener = new Rule39Listener();
            listener.connection=connection;
            walker.walk(listener, parser.sqlStatement());
            if (listener.fieldCount > maxCount){
                response.setLevel(level);
                response.setMessage(desc);
                return response;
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

    @Data
    static class Rule39Listener extends DB2ParserBaseListener {
        Integer fieldCount =0;
        Connection connection;
        @Override
        public void enterCreateTableStatement(DB2Parser.CreateTableStatementContext ctx) {
            List<DB2Parser.CreateTableColumnDefinitionContext> tableColumnDefinition = ctx.createTableColumnDefinition();
            if (CollectionUtils.isNotEmpty(tableColumnDefinition)) {
                fieldCount = tableColumnDefinition.size();
            }
        }

        @Override
        public void enterAlterTableStatement(DB2Parser.AlterTableStatementContext ctx) {
            String schemaName = "";
            String tableName = "";
            DB2Parser.AlterTableNameContext alterTableNameContext = ctx.alterTableName();
            tableName = alterTableNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            if (alterTableNameContext.schemaName() != null) {
                schemaName = alterTableNameContext.schemaName().getText();
            }
            // 统计当前表在数据库存在存在多少列
            Integer count = Rule39Util.getFieldCount(connection, schemaName, tableName);
            List<DB2Parser.AlterTableOptionListContext> contexts = ctx.alterTableOptionList();
            if (CollectionUtils.isNotEmpty(contexts)) {
                contexts.forEach(s ->{
                    DB2Parser.AlterTableColumnDefinitionContext alterTableColumnDefinitionContext = s.alterTableColumnDefinition();
                    if (alterTableColumnDefinitionContext != null) {
                        if (alterTableColumnDefinitionContext.columnName() != null) {
                            fieldCount ++;
                        }
                    }
                });
            }
            fieldCount = count + fieldCount;
        }
    }


    static class Rule39Util {
        public static Integer getFieldCount(Connection connection, String schemaName, String tableName) {
            Statement st = null;
            ResultSet rs = null;
            String querySql = "";
            Integer indexCount = 0;
            try {
                if (StringUtils.isEmpty(schemaName)) {
                    schemaName = connection.getSchema();
                }
                //统计表存在多少列
                querySql = String.format(" SELECT COLNAME  FROM SYSCAT.COLUMNS WHERE  TABSCHEMA  = '%s' AND TABNAME = '%s';", schemaName.toUpperCase(),tableName.toUpperCase());
                st = connection.createStatement();
                rs = st.executeQuery(querySql);
                while (rs.next()) {
                    indexCount ++;
                }
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                if (rs != null) {
                    try {
                        rs.close();
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
                if (st != null) {
                    try {
                        st.close();
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
            }
            return indexCount;
        }
    }
}
