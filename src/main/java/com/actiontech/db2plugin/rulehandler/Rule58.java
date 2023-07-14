package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseListener;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.ParserTypeEnum;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import com.actiontech.db2plugin.util.Db2Util;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;

import java.sql.Connection;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 审核规则58
 *
 * @author zhsy
 * @Date 2023-05-29
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule58 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);
    String name = "Db2_058";
    String desc = "避免创建冗余索引";
    String annotation = "创建冗余索引可能会导致索引过大，并且降低表的性能。";
    String category = RuleConstant.RULE_TYPE_DDL_CONVENTION;
    String level = RuleConstant.WARN;

    @Override
    public void maintenanceParams() {
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        DB2Parser parser = null;
        try {
            parser = Db2PluginGrpcServer.pool.borrowParser(sql, 5, TimeUnit.SECONDS);
            ParseTreeWalker walker = new ParseTreeWalker();
            RuleListener listener = new RuleListener(connection, sessionId);
            walker.walk(listener, parser.sqlStatement());
            boolean flag = listener.flag;
            if (flag) {
                return new Response(level, desc);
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
    static class RuleListener extends DB2ParserBaseListener {

        boolean flag = false;
        Connection connection;
        String sessionId;

        public RuleListener(Connection connection, String sessionId) {
            this.connection = connection;
            this.sessionId = sessionId;
        }

        @Override
        public void enterCreateIndexStatement(DB2Parser.CreateIndexStatementContext ctx) {
            List<DB2Parser.ColumnNameContext> list = ctx.columnName();
            String tableSchema = "";
            String tableName = "";
            List<String> columnList = new ArrayList<>();
            for (DB2Parser.ColumnNameContext columnNameContext : list) {
                columnList.add(columnNameContext.getText().toUpperCase());
            }
            if (CollectionUtils.isNotEmpty(columnList)) {
                Collections.sort(columnList);
            }
            if (ctx.tableName().schemaName() != null) {
                tableSchema = ctx.tableName().schemaName().getText();
            }
            tableName = ctx.tableName().identifier().getText();
            validateIndexRedundancy(tableSchema, tableName, columnList);
        }

        @Override
        public void enterAlterTableStatement(DB2Parser.AlterTableStatementContext ctx) {
            List<DB2Parser.AlterTableOptionListContext> alterTableOptionListContexts = ctx.alterTableOptionList();
            DB2Parser.AlterTableNameContext alterTableNameContext = ctx.alterTableName();
            for (DB2Parser.AlterTableOptionListContext context : alterTableOptionListContexts) {
                if (context.ADD() != null) {
                    String tableSchema = "";
                    String tableName;
                    List<String> columnList = new ArrayList<>();
                    DB2Parser.UniqueConstraintContext constraintContext = context.uniqueConstraint();
                    if (constraintContext == null) {
                        continue;
                    }
                    List<DB2Parser.ColumnNameContext> list = constraintContext.columnName();
                    for (DB2Parser.ColumnNameContext columnNameContext : list) {
                        columnList.add(columnNameContext.getText().toUpperCase());
                    }
                    if (alterTableNameContext.schemaName() != null) {
                        tableSchema = alterTableNameContext.schemaName().getText();
                    }
                    tableName = alterTableNameContext.identifier().getText();
                    validateIndexRedundancy(tableSchema, tableName, columnList);
                }
            }
        }

        @Override
        public void enterCreateTableStatement(DB2Parser.CreateTableStatementContext ctx) {
            List<DB2Parser.CreateTableColumnDefinitionContext> tableColumnDefinition = ctx.createTableColumnDefinition();
            List<DB2Parser.UniqueConstraintContext> list = ctx.uniqueConstraint();
            List<String> stringList = new ArrayList<>();
            for (DB2Parser.UniqueConstraintContext un : list) {
                List<DB2Parser.ColumnNameContext> columnNameContexts = un.columnName();
                StringBuilder builder = new StringBuilder(200);
                for (DB2Parser.ColumnNameContext col : columnNameContexts) {
                    builder.append("+").append(col.getText().toUpperCase());
                }
                stringList.add(builder.toString());
            }
            List<String> colList = new ArrayList<>();
            for (DB2Parser.CreateTableColumnDefinitionContext tabColumn : tableColumnDefinition) {
                if (tabColumn.createTableColumnConstraint() != null) {
                    StringBuilder builder = new StringBuilder(200);
                    builder.append("+");
                    builder.append(tabColumn.columnName().identifier1().sqlKeyword().getText().toUpperCase());
                    colList.add(builder.toString());
                }
            }
            if (CollectionUtils.isNotEmpty(stringList)) {
                for (String x : stringList) {
                    for (String y : stringList) {
                        if (!x.equals(y)) {
                            if (x.startsWith(y) || y.startsWith(x)) {
                                flag = true;
                                break;
                            }
                        }
                    }
                }
            }
            if (CollectionUtils.isNotEmpty(colList)) {
                for (String x : colList) {
                    for (String y : stringList) {
                        if (x.startsWith(y) || y.startsWith(x)) {
                            flag = true;
                            break;
                        }
                    }
                }
            }
        }

        /**
         * 校验索引冗余
         * @param tableSchema schema
         * @param tableName 表名
         * @param columnList 校验列列表
         */
        private void validateIndexRedundancy(String tableSchema, String tableName, List<String> columnList) {
            Set<String> columnSet = Db2Util.getIndexInfos(this.sessionId, connection, tableSchema, tableName);
            if (CollectionUtils.isNotEmpty(columnSet)) {
                for (String columnName : columnSet) {
                    columnName = StringUtils.removeStart(columnName, "+");
                    String[] columnSplit = columnName.split("\\+");
                    List<String> columnSplitList = Arrays.asList(columnSplit);
                    Collections.sort(columnSplitList);
                    String joinTarget = StringUtils.join(columnSplitList, ",");
                    String joinSource = StringUtils.join(columnList, ",");
                    if (joinSource.equals(joinTarget)) {
                        continue;
                    }
                    for (String colName : columnList) {
                        if (columnSplitList.contains(colName)) {
                            flag = true;
                            break;
                        }
                    }
                }
            }
        }
    }
}
