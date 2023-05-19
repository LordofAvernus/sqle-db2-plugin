package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseListener;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.ParserTypeEnum;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import com.alibaba.druid.sql.parser.Token;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 审核规则11
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule11 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);

    String name = "Db2_011";
    String desc = "表缺少注释";
    String annotation = "表添加注释能够使表的意义更明确，方便日后的维护";
    String category = RuleConstant.RULE_TYPE_DDL_CONVENTION;
    String level = RuleConstant.NOTICE;

    @Override
    public void maintenanceParams() {
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        String tableName = null;
        Set<String> tableNameSet = null;
        DB2Parser parser = null;
        try {
            parser = Db2PluginGrpcServer.pool.borrowParser(sql, 5, TimeUnit.SECONDS);
            ParseTreeWalker walker = new ParseTreeWalker();
            TableNameListener listener = new TableNameListener();
            walker.walk(listener, parser.sqlStatement());
            tableName = listener.tableName;
            // 表名为空返回
            if (StringUtils.isEmpty(tableName)) {
                return response;
            }
        } catch (Throwable e) {
            throw e;
        } finally {
            if (parser != null) {
                Db2PluginGrpcServer.pool.releaseParser(parser);
            }
        }

        String finalTableName = tableName;
        // 获取所有注释语句中的表名
        for (String eachSql : sqlList) {
            try {
                parser = Db2PluginGrpcServer.pool.borrowParser(eachSql, 5, TimeUnit.SECONDS);
                ParseTreeWalker walker = new ParseTreeWalker();
                GetTablesFromCommentListener listener = new GetTablesFromCommentListener();
                walker.walk(listener, parser.sqlStatement());
                tableNameSet = listener.tableNameSet;
                // 找到表名注释就返回
                if (CollectionUtils.isNotEmpty(tableNameSet)
                        && tableNameSet.stream().anyMatch(q -> q.equalsIgnoreCase(finalTableName))) {
                    return response;
                }
            } catch (Throwable e) {
                throw e;
            } finally {
                if (parser != null) {
                    Db2PluginGrpcServer.pool.releaseParser(parser);
                }
            }
        }

        // 校验表名注释是否存在
        if (CollectionUtils.isEmpty(tableNameSet)
                || tableNameSet.stream().noneMatch(q -> q.equalsIgnoreCase(finalTableName))) {
            return new Response(level, desc);
        }
        return response;
    }

    /***
     * 获取表名
     */
    @Data
    private static class TableNameListener extends DB2ParserBaseListener {
        private String tableName;

        @Override
        public void enterCreateTableStatement(DB2Parser.CreateTableStatementContext ctx) {
            tableName = ctx.tableName().get(0).getText();
        }
    }

    /***
     * 获取表名注释集合
     */
    @Data
    private static class GetTablesFromCommentListener extends DB2ParserBaseListener {
        private Set<String> tableNameSet = new HashSet<>();

        @Override
        public void enterCommentStatement(DB2Parser.CommentStatementContext ctx) {
            if (ctx.TABLE() != null) {
                String tableName = ctx.tableName().getText();
                tableNameSet.add(tableName);
            }
        }
    }
}
