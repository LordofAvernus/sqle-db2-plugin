package com.actiontech.db2plugin.util;

import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseListener;
import com.actiontech.db2plugin.bean.PluginCache;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.context.*;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import org.antlr.v4.runtime.RuleContext;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.exception.ExceptionUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/***
 * 校验基础对象
 * @author zhsy
 * @date 2023-08-21
 */
public class ValidateBasicObject {

    /**
     * 校验基础对象，包括：库，表，索引
     *
     * @param sessionId 会话id
     * @param sql       sql语句
     */
    public static ContextResponse validateBasicObject(String sessionId, String sql) {
        ContextResponse contextResponse = new ContextResponse(1, "校验基础对象成功");
        DB2Parser parser = null;
        Context context = null;
        try {
            PluginCache ruleCache = Db2PluginGrpcServer.sessionMap.get(sessionId);
            if (ruleCache != null && ruleCache.getContext() != null) {
                context = ruleCache.getContext().get();
            }
            parser = Db2PluginGrpcServer.pool.borrowParser(sql.trim(), 5, TimeUnit.SECONDS);
            ParseTreeWalker walker = new ParseTreeWalker();
            ValidateBasicObjectListener listener = new ValidateBasicObjectListener(context);
            walker.walk(listener, parser.sqlStatement());
            // schema不存在
            if (CollectionUtils.isNotEmpty(listener.notExistSchemaList)) {
                contextResponse.setCode(0);
                String msg = String.format(RuleConstant.SCHEMA_NOT_EXIST,
                        StringUtils.join(listener.notExistSchemaList, RuleConstant.COMMA));
                if (CollectionUtils.isNotEmpty(listener.notExistTableList)) {
                    msg += RuleConstant.SEMICOLON + String.format(RuleConstant.TABLENAME_NOT_EXIST,
                            StringUtils.join(listener.notExistTableList, RuleConstant.COMMA));
                }
                contextResponse.setMessage(msg);
                return contextResponse;
            }
            // table不存在
            if (CollectionUtils.isNotEmpty(listener.notExistTableList)) {
                contextResponse.setCode(0);
                contextResponse.setMessage(String.format(RuleConstant.TABLENAME_NOT_EXIST,
                        StringUtils.join(listener.notExistTableList, RuleConstant.COMMA)));
                return contextResponse;
            }
            return listener.contextResponse;
        } catch (Throwable e) {
            System.err.println("sql上下文校验库表索引异常:" + ExceptionUtils.getFullStackTrace(e));
        } finally {
            if (parser != null) {
                Db2PluginGrpcServer.pool.releaseParser(parser);
            }
        }
        return contextResponse;
    }

    /**
     * 校验基础对象Listener
     */
    private static class ValidateBasicObjectListener extends DB2ParserBaseListener {
        /***
         * 是否是select，true：是；false：否 默认：false
         */
        private boolean isSelect = false;
        private final Context context;
        private final ContextResponse contextResponse = new ContextResponse(1, "");
        private final Set<String> notExistSchemaList = new LinkedHashSet<>(100);
        private final Set<String> notExistTableList = new LinkedHashSet<>(100);
        public ValidateBasicObjectListener(Context context) {
            this.context = context;
        }

        @Override
        public void enterCreateSchemaStatement(DB2Parser.CreateSchemaStatementContext ctx) {
            String schema = ctx.schemaName().getText().trim().toUpperCase();
            Boolean existSchema = context.isExistSchema(schema);
            if (Boolean.TRUE.equals(existSchema)) {
                contextResponse.setCode(0);
                contextResponse.setMessage(String.format("schema:%s已存在", schema));
            }
        }

        @Override
        public void enterDropSchemaClause(DB2Parser.DropSchemaClauseContext ctx) {
            String schema = ctx.schemaName().getText().trim().toUpperCase();
            Boolean existSchema = context.isExistSchema(schema);
            if (Boolean.FALSE.equals(existSchema)) {
                contextResponse.setCode(0);
                contextResponse.setMessage(String.format(RuleConstant.SCHEMA_NOT_EXIST, schema));
            }
        }

        @Override
        public void enterCreateTableStatement(DB2Parser.CreateTableStatementContext ctx) {
            String tableName = ctx.tableName(0).getText();
            List<String> schemaAndTableName = getSchemaAndTableName(tableName);
            Boolean existTable = context.isExistTable(schemaAndTableName.get(0), schemaAndTableName.get(1));
            if (Boolean.TRUE.equals(existTable)) {
                contextResponse.setCode(0);
                contextResponse.setMessage(String.format("表名:%s已存在", tableName));
            }
        }

        @Override
        public void enterCreateTableColumnDefinition(DB2Parser.CreateTableColumnDefinitionContext ctx) {
            if (contextResponse.getCode() == 0) {
                return;
            }
            String schemaName;
            String tableName = ctx.getParent().getChild(2).getText();
            List<String> schemaAndTableName = getSchemaAndTableName(tableName);
            schemaName = schemaAndTableName.get(0);
            tableName = schemaAndTableName.get(1);
            TableInfo tableInfo;
            String finalTableName = tableName;
            if (!this.context.getSchemas().containsKey(schemaName.trim().toUpperCase())) {
                SchemaInfo schemaInfo = new SchemaInfo();
                this.context.getSchemas().put(schemaName.trim().toUpperCase(), schemaInfo);
            }
            List<TableInfo> tableInfoList = this.context.getSchemas().get(schemaName).getTableInfoList().stream()
                    .filter(q -> q.getTableName().equalsIgnoreCase(finalTableName)).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(tableInfoList)) {
                tableInfo = tableInfoList.get(0);
                if (tableInfo.getColumnInfoList().stream()
                        .anyMatch(q -> q.getColumnName().equalsIgnoreCase(ctx.columnName().getText()))) {
                    contextResponse.setCode(0);
                    contextResponse.setMessage(String.format("列:%s已存在", ctx.columnName().getText()));
                }
            }
        }

        @Override
        public void enterAlterTableStatement(DB2Parser.AlterTableStatementContext ctx) {
            String tableName = ctx.alterTableName().getText();
            List<String> schemaAndTableName = getSchemaAndTableName(tableName);
            Boolean existTable = context.isExistTable(schemaAndTableName.get(0), schemaAndTableName.get(1));
            if (Boolean.FALSE.equals(existTable)) {
                contextResponse.setCode(0);
                contextResponse.setMessage(String.format(RuleConstant.TABLENAME_NOT_EXIST,
                        ctx.alterTableName().getText()));
            }
        }

        @Override
        public void enterAlterTableOptionList(DB2Parser.AlterTableOptionListContext ctx) {
            String schemaName;
            String tableName = ctx.getParent().getChild(2).getText();
            List<String> schemaAndTableName = getSchemaAndTableName(tableName);
            schemaName = schemaAndTableName.get(0);
            tableName = schemaAndTableName.get(1);
            TableInfo tableInfo;
            if (Boolean.FALSE.equals(this.context.isExistTable(schemaName, tableName))) {
                contextResponse.setCode(0);
                contextResponse.setMessage(String.format(RuleConstant.TABLENAME_NOT_EXIST, tableName));
                return;
            }

            String finalTableName = tableName;
            String columnName = "";
            tableInfo = this.context.getSchemas().get(schemaName).getTableInfoList().stream()
                    .filter(q -> q.getTableName().equals(finalTableName)).collect(Collectors.toList()).get(0);
            switch (ctx.getChild(0).getText().toUpperCase()) {
                case "ADD":
                    if (ctx.columnAlteration() != null && ctx.columnAlteration().columnName() != null) {
                        columnName = ctx.columnAlteration().columnName().getText().trim().toUpperCase();
                    }

                    // 列已存在，不能新增
                    String finalColumnName = columnName;
                    if (tableInfo.getColumnInfoList()
                            .stream().anyMatch(q -> q.getColumnName().equalsIgnoreCase(finalColumnName))) {
                        contextResponse.setCode(0);
                        contextResponse.setMessage(String.format("列名:%s已存在",
                                ctx.columnAlteration().columnName().getText()));
                        return;
                    }
                    break;
                case "RENAME":
                    String sourceColumnName = ctx.sourceColumnName().getText().trim().toUpperCase();
                    String targetColumnName = ctx.targetColumnName().getText().trim().toUpperCase();
                    // 源列不存在
                    if (tableInfo.getColumnInfoList()
                            .stream().noneMatch(q -> q.getColumnName().equalsIgnoreCase(sourceColumnName))) {
                        contextResponse.setCode(0);
                        contextResponse.setMessage(String.format("列名:%s不存在", ctx.sourceColumnName().getText()));
                        return;
                    }
                    // 目标列存在
                    if (tableInfo.getColumnInfoList()
                            .stream().anyMatch(q -> q.getColumnName().equalsIgnoreCase(targetColumnName))) {
                        contextResponse.setCode(0);
                        contextResponse.setMessage(String.format("列名:%s已存在", ctx.targetColumnName().getText()));
                    }
                    break;
                case "DROP":
                    columnName = ctx.columnName().getText();
                    // 列不存在，不能删除
                    String realColumnName = columnName;
                    if (tableInfo.getColumnInfoList()
                            .stream().noneMatch(q -> q.getColumnName().equalsIgnoreCase(realColumnName))) {
                        contextResponse.setCode(0);
                        contextResponse.setMessage(String.format("列名:%s不存在", columnName));
                    }
                    break;
                default:
                    break;
            }
        }

        @Override
        public void enterDropTableClause(DB2Parser.DropTableClauseContext ctx) {
            String schemaName;
            DB2Parser.TableNameContext tableNameContext = ctx.tableName();
            if (tableNameContext != null) {
                if (tableNameContext.schemaName() == null) {
                    schemaName = this.context.getCurrentSchema().get();
                } else {
                    schemaName = tableNameContext.schemaName().getText().trim().toUpperCase();
                    if (StringUtils.isNotEmpty(schemaName)) {
                        // 校验schema是否存在
                        Boolean existSchema = context.isExistSchema(schemaName.trim().toUpperCase());
                        if (Boolean.FALSE.equals(existSchema)) {
                            contextResponse.setCode(0);
                            contextResponse.setMessage(String.format(RuleConstant.SCHEMA_NOT_EXIST, schemaName));
                            return;
                        }
                    }
                }
                String tableName = CommonUtil.getNameWithoutSchema(tableNameContext.getText());
                Boolean existTable = this.context.isExistTable(schemaName, tableName);
                if (Boolean.FALSE.equals(existTable)) {
                    contextResponse.setCode(0);
                    contextResponse.setMessage(String.format(RuleConstant.TABLENAME_NOT_EXIST,
                            tableNameContext.getText()));
                }
            }
        }

        @Override
        public void enterCreateIndexStatement(DB2Parser.CreateIndexStatementContext ctx) {
            // 表的schema
            String schemaName;
            // 表名
            String tableName;
            // 索引的schema
            String indexSchemaName;
            if (ctx.indexName().getText().contains(".")) {
                indexSchemaName = ctx.indexName().getText().substring(0, ctx.indexName().getText().indexOf("."));
            } else {
                indexSchemaName = this.context.getCurrentSchema().get();
            }
            String indexName = CommonUtil.getNameWithoutSchema(ctx.indexName().getText());
            DB2Parser.TableNameContext tableNameContext = ctx.tableName();
            if (tableNameContext.schemaName() == null) {
                schemaName = this.context.getCurrentSchema().get();
            } else {
                schemaName = tableNameContext.schemaName().getText();
                if (StringUtils.isNotEmpty(schemaName.trim())) {
                    // 校验schema是否存在
                    Boolean existSchema = context.isExistSchema(schemaName.trim().toUpperCase());
                    if (Boolean.FALSE.equals(existSchema)) {
                        contextResponse.setCode(0);
                        contextResponse.setMessage(String.format(RuleConstant.SCHEMA_NOT_EXIST, schemaName));
                        return;
                    }
                }
            }

            // 校验schema是否一致
            if (!indexSchemaName.equalsIgnoreCase(schemaName)) {
                contextResponse.setCode(0);
                contextResponse.setMessage(String.format("索引的schema=%s和表的schema=%s不一致",
                        indexSchemaName, schemaName));
                return;
            }

            // 校验表是否存在
            tableName = CommonUtil.getNameWithoutSchema(tableNameContext.getText());
            if (Boolean.FALSE.equals(this.context.isExistTable(schemaName, tableName))) {
                contextResponse.setCode(0);
                contextResponse.setMessage(String.format(RuleConstant.TABLENAME_NOT_EXIST,
                        tableNameContext.getText()));
                return;
            }

            // 校验索引是否存在
            Boolean existIndex = this.context.isExistIndex(schemaName, tableName, indexName);
            if (Boolean.TRUE.equals(existIndex)) {
                contextResponse.setCode(0);
                contextResponse.setMessage(String.format("索引:%s已存在", indexName));
                return;
            }

            // 校验列是否存在
            Set<String> columnNameSet = new HashSet<>();
            List<DB2Parser.ColumnNameContext> columnNameContexts = ctx.columnName();
            for (DB2Parser.ColumnNameContext columnNameContext : columnNameContexts) {
                String columnName = columnNameContext.getText().trim().toUpperCase();
                columnNameSet.add(columnName);
                if (Boolean.FALSE.equals(this.context.isExistColumn(schemaName, tableName, columnName))) {
                    contextResponse.setCode(0);
                    contextResponse.setMessage(String.format("列:%s不存在", columnNameContext.getText()));
                    return;
                }
            }

            // 校验索引的schema对应的索引列表中，是否表+列名的索引
            if (this.context.getSchemas().get(schemaName).getIndexInfoList().stream()
                    .anyMatch(q->q.getTableName().equalsIgnoreCase(tableName)
                            && columnNameSet.containsAll(q.getColumnList()))) {
                Optional<IndexInfo> indexOptional = this.context.getSchemas().get(schemaName).getIndexInfoList()
                        .stream().filter(q -> q.getTableName().equalsIgnoreCase(tableName)
                                && columnNameSet.containsAll(q.getColumnList())).findFirst();
                String existIndexName = "";
                if (indexOptional.isPresent()) {
                    existIndexName = indexOptional.get().getIndexName();
                }
                contextResponse.setCode(0);
                contextResponse.setMessage(String.format("索引%s作用的列[%s]，在表%s上已存在索引%s",
                        indexName, StringUtils.join(columnNameSet, RuleConstant.COMMA), tableName, existIndexName));
            }
        }

        @Override
        public void enterRenameStatement(DB2Parser.RenameStatementContext ctx) {
            String schemaName;
            String tableNameOld;
            String tableNameNew;
            String indexNameOld;
            String indexNameNew;
            List<DB2Parser.TableNameContext> tableNameContexts = ctx.tableName();
            if (CollectionUtils.isNotEmpty(tableNameContexts)) {
                DB2Parser.TableNameContext tableNameContextOld = tableNameContexts.get(0);
                DB2Parser.TableNameContext tableNameContextNew = tableNameContexts.get(1);
                if (tableNameContextOld.schemaName() == null) {
                    schemaName = this.context.getCurrentSchema().get();
                } else {
                    schemaName = tableNameContextOld.schemaName().getText().trim().toUpperCase();
                    if (StringUtils.isNotEmpty(schemaName)) {
                        // 校验schema是否存在
                        Boolean existSchema = context.isExistSchema(schemaName.trim().toUpperCase());
                        if (Boolean.FALSE.equals(existSchema)) {
                            contextResponse.setCode(0);
                            contextResponse.setMessage(String.format(RuleConstant.SCHEMA_NOT_EXIST, schemaName));
                            return;
                        }
                    }
                }
                tableNameOld = CommonUtil.getNameWithoutSchema(tableNameContextOld.getText());
                if (Boolean.FALSE.equals(this.context.isExistTable(schemaName, tableNameOld))) {
                    contextResponse.setCode(0);
                    contextResponse.setMessage(String.format("表:%s不存在", tableNameOld));
                    return;
                }
                if (tableNameContextNew.schemaName() == null) {
                    schemaName = this.context.getCurrentSchema().get();
                } else {
                    schemaName = tableNameContextNew.schemaName().getText().trim().toUpperCase();
                    if (StringUtils.isNotEmpty(schemaName)) {
                        // 校验schema是否存在
                        Boolean existSchema = context.isExistSchema(schemaName.trim().toUpperCase());
                        if (Boolean.FALSE.equals(existSchema)) {
                            contextResponse.setCode(0);
                            contextResponse.setMessage(String.format(RuleConstant.SCHEMA_NOT_EXIST, schemaName));
                            return;
                        }
                    }
                }
                tableNameNew = CommonUtil.getNameWithoutSchema(tableNameContextNew.getText());
                if (Boolean.TRUE.equals(this.context.isExistTable(schemaName, tableNameNew))) {
                    contextResponse.setCode(0);
                    contextResponse.setMessage(String.format("表:%s已存在", tableNameNew));
                    return;
                }
            }

            // 索引名修改的处理
            List<DB2Parser.IndexNameContext> indexNameContexts = ctx.indexName();
            if (CollectionUtils.isNotEmpty(indexNameContexts)) {
                DB2Parser.IndexNameContext indexNameContextOld = indexNameContexts.get(0);
                DB2Parser.IndexNameContext indexNameContextNew = indexNameContexts.get(1);
                if (indexNameContextOld.schemaName() == null) {
                    schemaName = this.context.getCurrentSchema().get();
                } else {
                    schemaName = indexNameContextOld.schemaName().getText().trim().toUpperCase();
                    if (StringUtils.isNotEmpty(schemaName)) {
                        // 校验schema是否存在
                        Boolean existSchema = context.isExistSchema(schemaName.trim().toUpperCase());
                        if (Boolean.FALSE.equals(existSchema)) {
                            contextResponse.setCode(0);
                            contextResponse.setMessage(String.format(RuleConstant.SCHEMA_NOT_EXIST, schemaName));
                            return;
                        }
                    }
                }
                indexNameOld = CommonUtil.getNameWithoutSchema(indexNameContextOld.getText());
                String finalIndexNameOld = indexNameOld;
                List<IndexInfo> indexInfoList = this.context.getSchemas().get(schemaName).getIndexInfoList()
                        .stream().filter(q -> q.getIndexName().equalsIgnoreCase(finalIndexNameOld))
                        .collect(Collectors.toList());
                if (CollectionUtils.isEmpty(indexInfoList)) {
                    contextResponse.setCode(0);
                    contextResponse.setMessage(String.format("索引:%s不存在", indexNameOld));
                    return;
                }

                if (indexNameContextNew.schemaName() == null) {
                    schemaName = this.context.getCurrentSchema().get();
                } else {
                    schemaName = indexNameContextNew.schemaName().getText().trim().toUpperCase();
                    if (StringUtils.isNotEmpty(schemaName)) {
                        // 校验schema是否存在
                        Boolean existSchema = context.isExistSchema(schemaName.trim().toUpperCase());
                        if (Boolean.FALSE.equals(existSchema)) {
                            contextResponse.setCode(0);
                            contextResponse.setMessage(String.format(RuleConstant.SCHEMA_NOT_EXIST, schemaName));
                            return;
                        }
                    }
                }
                indexNameNew = CommonUtil.getNameWithoutSchema(indexNameContextNew.getText());
                String finalIndexNameNew = indexNameNew;
                indexInfoList = this.context.getSchemas().get(schemaName).getIndexInfoList()
                        .stream().filter(q -> q.getIndexName().equalsIgnoreCase(finalIndexNameNew))
                        .collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(indexInfoList)) {
                    contextResponse.setCode(0);
                    contextResponse.setMessage(String.format("索引:%s已存在", indexNameNew));
                }
            }
        }

        @Override
        public void enterDropIndexClause(DB2Parser.DropIndexClauseContext ctx) {
            String schemaName;
            String indexName;
            DB2Parser.IndexNameContext indexNameContext = ctx.indexName();
            if (indexNameContext.schemaName() == null) {
                schemaName = this.context.getCurrentSchema().get().trim().toUpperCase();
            } else {
                schemaName = indexNameContext.schemaName().getText().trim().toUpperCase();
                if (StringUtils.isNotEmpty(schemaName)) {
                    // 校验schema是否存在
                    Boolean existSchema = context.isExistSchema(schemaName.trim().toUpperCase());
                    if (Boolean.FALSE.equals(existSchema)) {
                        contextResponse.setCode(0);
                        contextResponse.setMessage(String.format(RuleConstant.SCHEMA_NOT_EXIST, schemaName));
                        return;
                    }
                }
            }
            indexName = CommonUtil.getNameWithoutSchema(indexNameContext.getText());
            if (this.context.getSchemas().get(schemaName) == null) {
                contextResponse.setCode(0);
                contextResponse.setMessage(String.format(RuleConstant.SCHEMA_NOT_EXIST, schemaName));
                return;
            }

            if (Boolean.FALSE.equals(this.context.isExistIndex(schemaName, "", indexName))) {
                contextResponse.setCode(0);
                contextResponse.setMessage(String.format("Drop索引:%s.%s不存在", schemaName, indexNameContext.getText()));
            }
        }

        /**
         * 1.基础对象校验增加对schema和table的insert、update、delete，select校验
         * 2.对于列的修改要求如下：
         * update：只检查set后的列是否存在，列后面条件中的列不校验，where条件中的列只校验列是否存在，列关联子查询中列不校验
         * delete：校验where后面的列，列关联子查询中列不校验
         * insert：校验insert into test(column1,...),中的column1...，where条件后的列不校验
         * select：列不校验
         */
        @Override
        public void enterInsertStatement(DB2Parser.InsertStatementContext ctx) {
            String schemaName;
            String tableName;
            DB2Parser.TableNameContext tableNameContext = ctx.tableName();
            List<String> schemaAndTableName = getSchemaAndTableName(tableNameContext.getText());
            schemaName = schemaAndTableName.get(0);
            tableName = schemaAndTableName.get(1);
            // 校验schema和table是否存在
            if (validateSchemaAndTableExist(schemaName, tableName)) {
                return;
            }
            // 校验insert into 表名(列列表)中的列是否存在，不存在报错
            List<String> columnNameList = ctx.columnName().stream()
                    .map(RuleContext::getText).collect(Collectors.toList());
            validateColumnExist(columnNameList, schemaName, tableName);
        }

        @Override
        public void enterUpdateStatement(DB2Parser.UpdateStatementContext ctx) {
            String schemaName;
            String tableName;
            DB2Parser.TableNameContext tableNameContext = ctx.searchedUpdate().tableName();
            List<String> schemaAndTableName = getSchemaAndTableName(tableNameContext.getText());
            schemaName = schemaAndTableName.get(0);
            tableName = schemaAndTableName.get(1);
            // 校验schema和table是否存在
            if (validateSchemaAndTableExist(schemaName, tableName)) {
                return;
            }
            // 校验update：只检查set后的列是否存在，列后面条件中的列不校验，where条件中的列不校验
            List<String> columnNameList = ctx.searchedUpdate().assignmentClause().columnName().stream()
                    .map(RuleContext::getText).collect(Collectors.toList());
            validateColumnExist(columnNameList, schemaName, tableName);
            // 校验update：校验where后面的列，列关联子查询中列不校验
            List<DB2Parser.PredicateContext> predicateContextList = ctx.searchedUpdate().searchCondition().predicate();
            if (CollectionUtils.isNotEmpty(predicateContextList)) {
                List<String> columnList = predicateContextList.stream()
                        .map(q->q.getChild(0).getChild(0).getText()).collect(Collectors.toList());
                validateColumnExist(columnList, schemaName, tableName);
            }
        }

        @Override
        public void enterDeleteStatement(DB2Parser.DeleteStatementContext ctx) {
            String schemaName;
            String tableName;
            DB2Parser.TableNameContext tableNameContext = ctx.searchedDelete().tableName();
            List<String> schemaAndTableName = getSchemaAndTableName(tableNameContext.getText());
            schemaName = schemaAndTableName.get(0);
            tableName = schemaAndTableName.get(1);
            // 校验schema和table是否存在
            if (validateSchemaAndTableExist(schemaName, tableName)) {
                return;
            }
            // 校验delete：校验where后面的列，列关联子查询中列不校验
            List<DB2Parser.PredicateContext> predicateContextList = ctx.searchedDelete().searchCondition().predicate();
            if (CollectionUtils.isNotEmpty(predicateContextList)) {
                List<String> columnNameList = predicateContextList.stream()
                        .map(q->q.getChild(0).getChild(0).getText()).collect(Collectors.toList());
                validateColumnExist(columnNameList, schemaName, tableName);
            }
        }

        // select：列不校验,只校验from后schema和table是否存在、子查询from后面schema和table是否存在、join后面schema和table是否存在
        @Override
        public void enterSqlStatement(DB2Parser.SqlStatementContext ctx) {
            if (ctx.query() != null) {
                isSelect = true;
            }
        }

        @Override
        public void enterFromClause(DB2Parser.FromClauseContext ctx) {
            validateSelectSchemaNameAndTableName(ctx.tableReference());
        }

        @Override
        public void enterSubSelect(DB2Parser.SubSelectContext ctx) {
            validateSelectSchemaNameAndTableName(ctx.fromClause().tableReference());
        }

        @Override
        public void enterJoinCondition(DB2Parser.JoinConditionContext ctx) {
            validateSelectSchemaNameAndTableName(((DB2Parser.TableReferenceContext)(ctx.getParent())).tableReference());
        }

        /**
         * 获取schema和tableName
         *
         * @param tableName 表名
         * @return schema和tableName的列表
         */
        private List<String> getSchemaAndTableName(String tableName) {
            String schemaName = "";
            String realTableName = "";
            List<String> result = new ArrayList<>();
            String[] tableNameSplit = StringUtils.split(tableName, ".");
            if (tableNameSplit.length == 1) {
                schemaName = this.context.getCurrentSchema().get();
                realTableName = tableNameSplit[0].replaceAll("\"", "").trim().toUpperCase();
            } else if (tableNameSplit.length == 2) {
                schemaName = tableNameSplit[0].replaceAll("\"", "").trim().toUpperCase();
                realTableName = tableNameSplit[1].replaceAll("\"", "").trim().toUpperCase();
                if (StringUtils.isNotEmpty(schemaName)) {
                    // 校验schema是否存在
                    Boolean existSchema = context.isExistSchema(schemaName);
                    if (Boolean.FALSE.equals(existSchema)) {
                        contextResponse.setCode(0);
                        contextResponse.setMessage(String.format(RuleConstant.SCHEMA_NOT_EXIST, schemaName));
                    }
                }
            }
            result.add(schemaName);
            result.add(realTableName);
            return result;
        }

        /**
         * 校验schema和table是否存在
         * @param schemaName schema名
         * @param tableName 表名
         */
        private boolean validateSchemaAndTableExist(String schemaName, String tableName) {
            if (Boolean.FALSE.equals(context.isExistSchema(schemaName))) {
                contextResponse.setCode(0);
                contextResponse.setMessage(String.format(RuleConstant.SCHEMA_NOT_EXIST, schemaName));
                return true;
            }
            List<TableInfo> tableInfoList = context.getSchemas().get(schemaName).getTableInfoList();
            if (CollectionUtils.isEmpty(tableInfoList) ||
                    tableInfoList.stream().noneMatch(q->q.getTableName().equalsIgnoreCase(tableName))) {
                contextResponse.setCode(0);
                contextResponse.setMessage(String.format(RuleConstant.TABLENAME_NOT_EXIST, tableName));
                return true;
            }
            return false;
        }

        /**
         * 校验列是否存在
         * @param columnNameList 列列表
         * @param schemaName schema名
         * @param tableName 表名
         */
        private void validateColumnExist(List<String> columnNameList, String schemaName, String tableName) {
            List<String> notExistColumnList = new ArrayList<>(20);
            if (MapUtils.isEmpty(context.getSchemas()) || !context.getSchemas().containsKey(schemaName)) {
                return;
            }
            List<TableInfo> tableInfoList = context.getSchemas().get(schemaName).getTableInfoList();
            final String finalTableName = tableName;
            if (CollectionUtils.isNotEmpty(tableInfoList)
                    && tableInfoList.stream().anyMatch(q->q.getTableName().equalsIgnoreCase(finalTableName))) {
                Optional<TableInfo> tableInfoOptional = tableInfoList.stream()
                        .filter(q -> q.getTableName().equalsIgnoreCase(finalTableName)).findFirst();
                if (tableInfoOptional.isPresent()) {
                    List<ColumnInfo> columnInfoList = tableInfoOptional.get().getColumnInfoList();
                    if (CollectionUtils.isEmpty(columnInfoList)) {
                        if (context.getConnection() != null && context.getConnection().get() != null) {
                            try {
                                columnInfoList = Db2Util
                                        .getColumnsByTableName(context.getConnection().get(), schemaName, tableName);
                                List<ColumnInfo> finalColumnsByTableName = columnInfoList;
                                context.getSchemas().get(schemaName).getTableInfoList().forEach(q->{
                                    if (q.getTableName().equalsIgnoreCase(tableName)) {
                                        q.getColumnInfoList().addAll(finalColumnsByTableName);
                                    }
                                });
                            } catch (Throwable e) {
                                System.err.println(ExceptionUtils.getFullStackTrace(e));
                            }
                        }
                    }
                    for (String columnName : columnNameList) {
                        if (columnInfoList.stream().noneMatch(q->q.getColumnName().equalsIgnoreCase(columnName))) {
                            notExistColumnList.add(columnName);
                        }
                    }
                }
            }
            // 不存在的列返回到前端显示，多个列用逗号分割
            if (CollectionUtils.isNotEmpty(notExistColumnList)) {
                contextResponse.setCode(0);
                contextResponse.setMessage(String.format(RuleConstant.COLUMN_NOT_EXIST,
                        StringUtils.join(notExistColumnList, RuleConstant.COMMA)));
            }
        }

        /**
         * 校验select中的schemaName和tableName是否存在
         * @param tableReferenceContexts 表上下文列表
         */
        private void validateSelectSchemaNameAndTableName(List<DB2Parser.TableReferenceContext> tableReferenceContexts) {
            if (Boolean.FALSE.equals(isSelect)) {
                return;
            }
            if (CollectionUtils.isEmpty(tableReferenceContexts)) {
                return;
            }
            for (DB2Parser.TableReferenceContext tableReferenceContext : tableReferenceContexts) {
                String table = tableReferenceContext.singleTableReference().tableName().getText();
                List<String> schemaAndTableName = getSchemaAndTableName(table);
                String schemaName = schemaAndTableName.get(0);
                String tableName = schemaAndTableName.get(1);
                if ("dual".equalsIgnoreCase(tableName)) {
                    return;
                }
                // 校验schema是否存在
                if (Boolean.FALSE.equals(context.isExistSchema(schemaName))) {
                    notExistSchemaList.add(schemaName);
                    continue;
                }
                // 校验table是否存在
                List<TableInfo> tableInfoList = context.getSchemas().get(schemaName).getTableInfoList();
                if (CollectionUtils.isEmpty(tableInfoList) ||
                        tableInfoList.stream().noneMatch(q->q.getTableName().equalsIgnoreCase(tableName))) {
                    notExistTableList.add(schemaName + "." + tableName);
                }
            }            
        }
    }
}
