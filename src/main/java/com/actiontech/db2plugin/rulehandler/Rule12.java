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
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.apache.commons.collections4.CollectionUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 审核规则12
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule12 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);

    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);

    String name = "Db2_012";
    String desc = "列缺少注释";
    String annotation = "列添加注释能够使列的意义更明确，方便日后的维护";
    String category = RuleConstant.RULE_TYPE_DDL_CONVENTION;
    String level = RuleConstant.NOTICE;

    @Override
    public void maintenanceParams() {
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        Map<String, String> sourceMap = null;
        List<Map<String, String>> targetMapList = new ArrayList<>();
        DB2Parser parser = null;
        try {
            parser = Db2PluginGrpcServer.pool.borrowParser(sql, 5, TimeUnit.SECONDS);
            ParseTreeWalker walker = new ParseTreeWalker();
            TableNameListener listener = new TableNameListener();
            walker.walk(listener, parser.sqlStatement());
            sourceMap = listener.columnMap;
        } catch (Throwable e) {
            throw e;
        } finally {
            if (parser != null) {
                Db2PluginGrpcServer.pool.releaseParser(parser);
            }
        }

        if (sourceMap == null || sourceMap.isEmpty()) {
            return response;
        }

        // 获取所有注释语句中的"表名_列名"列表
        for (String eachSql : sqlList) {
            try {
                parser = Db2PluginGrpcServer.pool.borrowParser(eachSql, 5, TimeUnit.SECONDS);
                ParseTreeWalker walker = new ParseTreeWalker();
                GetCreateTablesFromCommentListener listener = new GetCreateTablesFromCommentListener();
                walker.walk(listener, parser.sqlStatement());
                targetMapList.addAll(listener.columnMapList);
            } catch (Throwable e) {
                throw e;
            } finally {
                if (parser != null) {
                    Db2PluginGrpcServer.pool.releaseParser(parser);
                }
            }
        }

        if (CollectionUtils.isEmpty(targetMapList)) {
            return new Response(level, desc);
        }

        // 校验创建表的列注释是否存在
        for (Map.Entry<String, String> map : sourceMap.entrySet()) {
            String tableColumn = map.getKey();
            if (targetMapList != null && !targetMapList.isEmpty()
                    && targetMapList.stream().noneMatch(q -> q.containsKey(tableColumn))) {
                return new Response(level, desc);
            }
        }

        return response;
    }

    /***
     * 获取创建表表名
     */
    @Data
    private static class TableNameListener extends DB2ParserBaseListener {
        /**
         * key：表名_列名；value:列名  key和value都大写
         */
        private Map<String, String> columnMap = new HashMap<>();

        @Override
        public void enterCreateTableStatement(DB2Parser.CreateTableStatementContext ctx) {
            String tableName = ctx.tableName().get(0).getText();
            List<DB2Parser.CreateTableColumnDefinitionContext> columnDefs = ctx.createTableColumnDefinition();
            for (DB2Parser.CreateTableColumnDefinitionContext columnDef : columnDefs) {
                String columnName = columnDef.columnName().getText();
                String key = String.format("%s_%s", tableName, columnName).toUpperCase();
                if (!columnMap.containsKey(key)) {
                    columnMap.put(key, columnName);
                }
            }
        }

        @Override
        public void enterAlterTableStatement(DB2Parser.AlterTableStatementContext ctx) {
            String tableName = ctx.alterTableName().getText();
            List<DB2Parser.AlterTableOptionListContext> alterTableOptionListContexts = ctx.alterTableOptionList();
            for (DB2Parser.AlterTableOptionListContext context : alterTableOptionListContexts) {
                String columnName = "";
                if (context.ADD() != null) {
                    columnName = context.alterTableColumnDefinition().columnName().getText();
                } else if (context.RENAME() != null) {
                    columnName = context.targetColumnName().getText();
                }
                String key = String.format("%s_%s", tableName, columnName).toUpperCase();
                if (!columnMap.containsKey(key)) {
                    columnMap.put(key, columnName);
                }
            }
        }
    }

    /***
     * 获取创建表表名注释集合
     */
    @Data
    private static class GetCreateTablesFromCommentListener extends DB2ParserBaseListener {
        /**
         * key：表名_列名；value:列名  key和value都大写
         */
        private List<Map<String, String>> columnMapList = new ArrayList<>();

        @Override
        public void enterCommentStatement(DB2Parser.CommentStatementContext ctx) {
            if (ctx.COLUMN() != null) {
                String tableName = ctx.tableName().getText();
                String columnName = ctx.columnName().getText();
                String key = String.format("%s_%s", tableName, columnName).toUpperCase();
                Map<String, String> columnMap = new HashMap<>(1);
                columnMap.put(key, columnName);
                columnMapList.add(columnMap);
            }
        }
    }
}
