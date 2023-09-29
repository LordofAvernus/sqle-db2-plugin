package com.actiontech.db2plugin.util;

import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseListener;
import com.actiontech.db2plugin.bean.PluginCache;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.context.*;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.exception.ExceptionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/***
 * sql上下文
 * @author zhsy
 * @date 2023-08-21
 */
public class SqlContext {

    /**
     * 处理sql上下文，包括：库，表，索引
     *
     * @param sessionId 会话id
     * @param sql       sql语句
     */
    public static void handleSqlContext(String sessionId, String sql) {
        DB2Parser parser = null;
        Context context = null;
        try {
            PluginCache ruleCache = Db2PluginGrpcServer.sessionMap.get(sessionId);
            if (ruleCache != null && ruleCache.getContext() != null) {
                context = ruleCache.getContext().get();
            }
            parser = Db2PluginGrpcServer.pool.borrowParser(sql.trim(), 5, TimeUnit.SECONDS);
            ParseTreeWalker walker = new ParseTreeWalker();
            SqlContextListener listener = new SqlContextListener(context);
            walker.walk(listener, parser.sqlStatement());
        } catch (Throwable e) {
            System.err.println("sql上下文校验库表索引异常:" + ExceptionUtils.getFullStackTrace(e));
        } finally {
            if (parser != null) {
                Db2PluginGrpcServer.pool.releaseParser(parser);
            }
        }
    }

    /**
     * sql上下文Listener
     */
    private static class SqlContextListener extends DB2ParserBaseListener {
        private final Context context;

        public SqlContextListener(Context context) {
            this.context = context;
        }

        @Override
        public void enterCreateSchemaStatement(DB2Parser.CreateSchemaStatementContext ctx) {
            String schema = ctx.schemaName().getText().trim().toUpperCase();
            Boolean existSchema = context.isExistSchema(schema);
            if (Boolean.FALSE.equals(existSchema)) {
                SchemaInfo schemaInfo = new SchemaInfo();
                schemaInfo.setSchemaName(schema);
                schemaInfo.setIsLoadFromDb(false);
                context.getSchemas().put(schema, schemaInfo);
            }
        }

        @Override
        public void enterDropSchemaClause(DB2Parser.DropSchemaClauseContext ctx) {
            String schema = ctx.schemaName().getText().trim().toUpperCase();
            Boolean existSchema = context.isExistSchema(schema);
            if (Boolean.TRUE.equals(existSchema)) {
                context.getSchemas().remove(schema);
            }
        }

        @Override
        public void enterCreateTableStatement(DB2Parser.CreateTableStatementContext ctx) {
            boolean isExistTable = false;
            String schemaName;
            String tableName;
            DB2Parser.TableNameContext tableNameContext = ctx.tableName().get(0);
            schemaName = tableNameContext.schemaName() != null ? tableNameContext.schemaName().getText() : "";
            schemaName = schemaName.trim();
            if (StringUtils.isEmpty(schemaName)) {
                schemaName = context.getCurrentSchema().get();
            }
            schemaName = schemaName.toUpperCase();
            tableName = CommonUtil.getNameWithoutSchema(tableNameContext.getText());
            TableInfo tableInfo = null;
            if (Boolean.FALSE.equals(this.context.isExistTable(schemaName, tableName))) {
                tableInfo = new TableInfo();
                tableInfo.setTableName(tableName);
                tableInfo.setOwnerName(schemaName);
                tableInfo.setIsLoadFromDb(false);
            } else {
                isExistTable = true;
                List<TableInfo> tableInfoList = this.context.getSchemas().get(schemaName).getTableInfoList().stream()
                        .filter(q -> q.getTableName().equalsIgnoreCase(tableName)).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(tableInfoList)) {
                    tableInfo = tableInfoList.get(0);
                }
            }

            List<String> constraintList = new ArrayList<>(20);
            // 将主键约束，唯一约束写到表中
            if (CollectionUtils.isNotEmpty(ctx.uniqueConstraint())) {
                StringBuilder builder = new StringBuilder(200);
                boolean isUniqueIndex = false;
                String constraintName = "";
                for (DB2Parser.UniqueConstraintContext constraintContext : ctx.uniqueConstraint()) {
                    if (constraintContext.constraintName() == null) {
                        continue;
                    }
                    constraintName = constraintContext.constraintName().getText().toUpperCase();
                    builder.append("CONSTRAINT ").append(constraintName);
                    if (constraintContext.PRIMARY() != null) {
                        builder.append(" PRIMARY KEY (");
                    } else if (constraintContext.UNIQUE() != null) {
                        isUniqueIndex = true;
                        builder.append(" UNIQUE (");
                    } else {
                        continue;
                    }
                    List<DB2Parser.ColumnNameContext> columnNameContexts = constraintContext.columnName();
                    for (DB2Parser.ColumnNameContext columnNameContext : columnNameContexts) {
                        builder.append(columnNameContext.getText().toUpperCase());
                        builder.append(RuleConstant.COMMA);
                    }
                    if (builder.charAt(builder.length() - 1) == RuleConstant.SINGLE_COMMA) {
                        builder.deleteCharAt(builder.length() - 1);
                    }
                    builder.append(")");
                    constraintList.add(builder.toString());
                    builder.setLength(0);

                    // 唯一索引写到当前schema的indexInfoList中
                    if (isUniqueIndex) {
                        String finalConstraintName = constraintName;
                        if (this.context.getSchemas().get(schemaName).getIndexInfoList()
                                .stream().noneMatch(q->q.getIndexName().equalsIgnoreCase(finalConstraintName))) {
                            IndexInfo indexInfo = new IndexInfo();
                            indexInfo.setIndexType(RuleConstant.INDEX_TYPE_UNIQUE);
                            indexInfo.setIndexName(constraintName);
                            indexInfo.setOwnerName(schemaName);
                            indexInfo.setTableName(tableName);
                            indexInfo.setColumnList(columnNameContexts.stream()
                                    .map(q->q.getText().toUpperCase()).collect(Collectors.toList()));
                            this.context.getSchemas().get(schemaName).getIndexInfoList().add(indexInfo);
                        }
                    }
                }
            }
            // 将外键约束写到表中
            if (CollectionUtils.isNotEmpty(ctx.referentialConstraint())) {
                StringBuilder builder = new StringBuilder(200);
                for (DB2Parser.ReferentialConstraintContext constraintContext : ctx.referentialConstraint()) {
                    if (constraintContext != null && constraintContext.FOREIGN() != null) {
                        builder.append("FOREIGN KEY (");
                        List<DB2Parser.ColumnNameContext> columnNameContextsList
                                = constraintContext.columnName();
                        for (DB2Parser.ColumnNameContext columnNameContext : columnNameContextsList) {
                            builder.append(columnNameContext.getText()).append(RuleConstant.COMMA);
                        }
                        if (builder.charAt(builder.length() - 1) == RuleConstant.SINGLE_COMMA) {
                            builder.deleteCharAt(builder.length() - 1);
                        }
                        builder.append(") REFERENCES ");
                        DB2Parser.ReferencesClauseContext referencesClauseContext
                                = constraintContext.referencesClause();
                        DB2Parser.TableNameContext tableNameContextRef = referencesClauseContext.tableName();
                        builder.append(tableNameContextRef.getText());
                        builder.append("(");
                        List<DB2Parser.ColumnNameContext> columnNameContexts = referencesClauseContext.columnName();
                        for (DB2Parser.ColumnNameContext columnNameContext : columnNameContexts) {
                            builder.append(columnNameContext.getText()).append(RuleConstant.COMMA);
                        }
                        if (builder.charAt(builder.length() - 1) == RuleConstant.SINGLE_COMMA) {
                            builder.deleteCharAt(builder.length() - 1);
                        }
                        builder.append(")");
                        constraintList.add(builder.toString());
                        builder.setLength(0);
                    }
                }
            }
            // 将check约束写到表中
            List<DB2Parser.CreateTableColumnDefinitionContext> createTableColumnDefinitionContextList
                    = ctx.createTableColumnDefinition();
            if (CollectionUtils.isNotEmpty(createTableColumnDefinitionContextList)) {
                for (DB2Parser.CreateTableColumnDefinitionContext context : createTableColumnDefinitionContextList) {
                    if (context.createTableColumnConstraint() == null) {
                        continue;
                    }
                    if (context.createTableColumnConstraint().CHECK() != null) {
                        String constraintName = context.dataType().distinctTypeName().getText();
                        StringBuilder builder = new StringBuilder(200);
                        builder.append("CONSTRAINT ");
                        builder.append(constraintName.toUpperCase());
                        builder.append(RuleConstant.BLANK_SPACE);
                        builder.append("CHECK (");
                        DB2Parser.CheckConditionContext checkConditionContext
                                = context.createTableColumnConstraint().checkCondition();
                        if (checkConditionContext != null && checkConditionContext.searchCondition() != null) {
                            DB2Parser.SearchConditionContext searchConditionContext
                                    = checkConditionContext.searchCondition();
                            builder.append(getCheckCondition(searchConditionContext));
                        }
                        if (builder.charAt(builder.length() - 1) == ' ') {
                            builder.deleteCharAt(builder.length() - 1);
                        }
                        builder.append(")");
                        constraintList.add(builder.toString());
                        builder.setLength(0);
                    }
                }
            }

            if (CollectionUtils.isNotEmpty(constraintList)) {
                if (isExistTable) {
                    assert tableInfo != null;
                    tableInfo.getConstraintNameList().clear();
                }
                tableInfo.getConstraintNameList().addAll(constraintList);
            }

            if (!this.context.getSchemas().containsKey(schemaName)) {
                SchemaInfo schemaInfo = new SchemaInfo();
                schemaInfo.setSchemaName(schemaName);
                schemaInfo.setIsLoadFromDb(false);
                this.context.getSchemas().put(schemaName, schemaInfo);
            }

            // 添加表到context中
            List<TableInfo> tableInfoList = this.context.getSchemas().get(schemaName).getTableInfoList();
            String finalTableName = tableName;
            if (isExistTable) {
                String finalSchemaName = schemaName;
                tableInfoList.stream().filter(q -> q.getTableName().equalsIgnoreCase(finalTableName)).findFirst()
                        .ifPresent(q-> this.context.getSchemas().get(finalSchemaName).getTableInfoList().remove(q));
            }
            this.context.getSchemas().get(schemaName).getTableInfoList().add(tableInfo);
        }

        @Override
        public void enterCreateTableColumnDefinition(DB2Parser.CreateTableColumnDefinitionContext ctx) {
            boolean isExistTable = false;
            String schemaName;
            String tableName = ctx.getParent().getChild(2).getText();
            List<String> schemaAndTableName = getSchemaAndTableName(tableName);
            if (CollectionUtils.isEmpty(schemaAndTableName)) {
                return;
            }
            schemaName = schemaAndTableName.get(0).trim().toUpperCase();
            tableName = schemaAndTableName.get(1).trim().toUpperCase();
            TableInfo tableInfo;
            if (Boolean.FALSE.equals(this.context.isExistTable(schemaName, tableName))) {
                tableInfo = new TableInfo();
                tableInfo.setTableName(tableName);
                tableInfo.setOwnerName(schemaName);
                tableInfo.setIsLoadFromDb(false);
            } else {
                isExistTable = true;
                String finalTableName = tableName;
                List<TableInfo> tableInfoList = this.context.getSchemas().get(schemaName).getTableInfoList().stream()
                        .filter(q -> q.getTableName().equalsIgnoreCase(finalTableName)).collect(Collectors.toList());
                tableInfo = tableInfoList.get(0);
                if (tableInfo.getColumnInfoList().stream()
                        .anyMatch(q -> q.getColumnName().equalsIgnoreCase(ctx.columnName().getText()))) {
                    return;
                }
            }

            String columnName = ctx.columnName().getText().trim().toUpperCase();
            // 过滤掉约束CONSTRAINT作为列名
            if ("CONSTRAINT".equalsIgnoreCase(columnName)) {
                return;
            }
            // 将列添加到context中
            ColumnInfo columnInfo = new ColumnInfo();
            columnInfo.setColumnName(columnName);
            columnInfo.setColumnType(ctx.dataType().getText());
            columnInfo.setTableName(tableName);
            columnInfo.setOwnerName(schemaName);
            columnInfo.setIsNullable(ctx.NOT() == null);
            columnInfo.setIsLoadFromDb(false);
            columnInfo.setIsPrimaryColumn(ctx.PRIMARY() != null);
            if (ctx.createTableColumnConstraint() != null && ctx.createTableColumnConstraint().UNIQUE() != null) {
                columnInfo.setIsUnique(true);
            }
            columnInfo.setConstraintName(ctx.createTableColumnConstraint() != null
                    && ctx.createTableColumnConstraint().constraintName() != null ?
                    ctx.createTableColumnConstraint().constraintName().getText() : "");
            columnInfo.setDefaultValue(ctx.defaultClause() != null
                    ? ctx.defaultClause().getChild(1).getText() : "");
            tableInfo.getColumnInfoList().add(columnInfo);

            if (!this.context.getSchemas().containsKey(schemaName)) {
                SchemaInfo schemaInfo = new SchemaInfo();
                this.context.getSchemas().put(schemaName, schemaInfo);
            }

            // 添加表到context中
            List<TableInfo> tableInfoList = this.context.getSchemas().get(schemaName).getTableInfoList();
            String finalTableName = tableName;
            if (isExistTable) {
                tableInfoList.stream().filter(q -> q.getTableName().equalsIgnoreCase(finalTableName)).findFirst()
                        .ifPresent(q-> this.context.getSchemas().get(schemaName).getTableInfoList().remove(q));
            }
            this.context.getSchemas().get(schemaName).getTableInfoList().add(tableInfo);
        }

        @Override
        public void enterAlterTableOptionList(DB2Parser.AlterTableOptionListContext ctx) {
            if (ctx.ADD() == null && ctx.RENAME() == null && ctx.DROP() == null) {
                return;
            }
            String schemaName;
            String tableName = ctx.getParent().getChild(2).getText().trim().toUpperCase();
            List<String> schemaAndTableName = getSchemaAndTableName(tableName);
            schemaName = schemaAndTableName.get(0);
            tableName = schemaAndTableName.get(1);
            if (CollectionUtils.isEmpty(schemaAndTableName)) {
                return;
            }

            TableInfo tableInfo;
            if (Boolean.FALSE.equals(this.context.isExistTable(schemaName, tableName))) {
                return;
            }

            String finalTableName = tableName;
            tableInfo = this.context.getSchemas().get(schemaName).getTableInfoList().stream()
                    .filter(q -> q.getTableName().equals(finalTableName)).collect(Collectors.toList()).get(0);

            // 将列添加到context中
            ColumnInfo columnInfo;
            switch (ctx.getChild(0).getText().toUpperCase()) {
                case "ADD":
                    if (ctx.alterTableColumnDefinition() == null) {
                        return;
                    }
                    String columnName = ctx.alterTableColumnDefinition().columnName().getText().trim().toUpperCase();
                    if (StringUtils.isEmpty(columnName)) {
                        return;
                    }

                    // 列不存在，才插入该列
                    if (tableInfo.getColumnInfoList()
                            .stream().noneMatch(q -> q.getColumnName().equalsIgnoreCase(columnName))) {
                        columnInfo = new ColumnInfo();
                        columnInfo.setColumnName(columnName);
                        columnInfo.setColumnType(ctx.alterTableColumnDefinition().builtInType().getText());
                        columnInfo.setTableName(tableName);
                        columnInfo.setOwnerName(schemaName);
                        columnInfo.setIsLoadFromDb(false);
                        tableInfo.getColumnInfoList().add(columnInfo);
                    }
                    break;
                case "DROP":
                    String columnNameDrop = ctx.columnName().getText().trim().toUpperCase();
                    if (StringUtils.isEmpty(columnNameDrop)) {
                        return;
                    }

                    // 列不存在，才插入该列
                    if (tableInfo.getColumnInfoList()
                            .stream().anyMatch(q -> q.getColumnName().equalsIgnoreCase(columnNameDrop))) {
                        List<ColumnInfo> columnInfoList = tableInfo.getColumnInfoList().stream()
                                .filter(q -> !q.getColumnName().equalsIgnoreCase(columnNameDrop))
                                .collect(Collectors.toList());
                        tableInfo.setColumnInfoList(columnInfoList);
                    }
                    break;
                case "RENAME":
                    String sourceColumnName = ctx.sourceColumnName().getText().trim().toUpperCase();
                    String targetColumnName = ctx.targetColumnName().getText().trim().toUpperCase();
                    // 列存在，才修改该列
                    if (tableInfo.getColumnInfoList()
                            .stream().anyMatch(q -> q.getColumnName().equalsIgnoreCase(sourceColumnName))
                            && tableInfo.getColumnInfoList()
                            .stream().noneMatch(q -> q.getColumnName().equalsIgnoreCase(targetColumnName))) {
                        List<ColumnInfo> columnInfoList = tableInfo.getColumnInfoList()
                                .stream().filter(q -> q.getColumnName().equalsIgnoreCase(sourceColumnName))
                                .collect(Collectors.toList());
                        columnInfo = columnInfoList.get(0);
                        tableInfo.getColumnInfoList().remove(columnInfoList.get(0));
                        columnInfo.setColumnName(targetColumnName);
                        columnInfo.setIsLoadFromDb(false);
                        tableInfo.getColumnInfoList().add(columnInfo);
                    }
                    break;
                default:
                    break;
            }

            // 添加表到context中
            List<TableInfo> tableInfoList = this.context.getSchemas().get(schemaName).getTableInfoList();
            // 先删除该表，后面重新加入修改后的表
            tableInfoList = tableInfoList.stream()
                    .filter(q -> !q.getTableName().equals(finalTableName)).collect(Collectors.toList());
            tableInfoList.add(tableInfo);
            this.context.getSchemas().get(schemaName).setTableInfoList(tableInfoList);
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
                }
                String tableName = CommonUtil.getNameWithoutSchema(tableNameContext.getText());
                Boolean existTable = this.context.isExistTable(schemaName, tableName);
                if (Boolean.TRUE.equals(existTable)) {
                    this.context.deleteTable(schemaName, tableName);
                }
            }
        }

        @Override
        public void enterCreateIndexStatement(DB2Parser.CreateIndexStatementContext ctx) {
            String schemaName;
            String tableName;
            String indexName = ctx.indexName().getText();
            List<String> columnList = new CopyOnWriteArrayList<>();
            DB2Parser.TableNameContext tableNameContext = ctx.tableName();
            if (tableNameContext.schemaName() == null) {
                schemaName = this.context.getCurrentSchema().get();
            } else {
                schemaName = tableNameContext.schemaName().getText();
            }

            // 校验表是否存在
            tableName = CommonUtil.getNameWithoutSchema(tableNameContext.getText());
            schemaName = schemaName.trim().toUpperCase();
            if (Boolean.FALSE.equals(this.context.isExistTable(schemaName, tableName))) {
                return;
            }

            indexName = CommonUtil.getNameWithoutSchema(indexName);
            // 校验索引是否存在
            Boolean existIndex = this.context.isExistIndex(schemaName, tableName, indexName);
            if (Boolean.TRUE.equals(existIndex)) {
                return;
            }

            // 校验列是否存在
            List<DB2Parser.ColumnNameContext> columnNameContexts = ctx.columnName();
            boolean isColumnExist = true;
            for (DB2Parser.ColumnNameContext columnNameContext : columnNameContexts) {
                String columnName = columnNameContext.getText().trim().toUpperCase();
                if (Boolean.FALSE.equals(this.context.isExistColumn(schemaName, tableName, columnName))) {
                    isColumnExist = false;
                    break;
                }
                columnList.add(columnNameContext.getText().trim().toUpperCase());
            }
            if (!isColumnExist) {
                return;
            }

            // 添加索引到context
            IndexInfo indexInfo = new IndexInfo();
            indexInfo.setIndexName(indexName);
            indexInfo.setOwnerName(schemaName);
            indexInfo.setTableName(tableName);
            indexInfo.setIndexType(ctx.UNIQUE() != null ? RuleConstant.INDEX_TYPE_UNIQUE : "");
            indexInfo.getColumnList().addAll(columnList);
            indexInfo.setIsLoadFromDb(false);
            this.context.getSchemas().get(schemaName).getIndexInfoList().add(indexInfo);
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
                }
                tableNameOld = CommonUtil.getNameWithoutSchema(tableNameContextOld.getText());
                if (Boolean.FALSE.equals(this.context.isExistTable(schemaName, tableNameOld.trim().toUpperCase()))) {
                    return;
                }
                if (tableNameContextNew.schemaName() == null) {
                    schemaName = this.context.getCurrentSchema().get();
                } else {
                    schemaName = tableNameContextNew.schemaName().getText().trim().toUpperCase();
                }
                tableNameNew = CommonUtil.getNameWithoutSchema(tableNameContextNew.getText());
                if (Boolean.TRUE.equals(this.context.isExistTable(schemaName, tableNameNew.trim().toUpperCase()))) {
                    return;
                }

                String finalTableNameOld = tableNameOld;
                String finalTableNameNew = tableNameNew;
                this.context.getSchemas().get(schemaName).getTableInfoList().forEach(tableInfo -> {
                    if (finalTableNameOld.equalsIgnoreCase(tableInfo.getTableName())) {
                        tableInfo.setTableName(finalTableNameNew.trim().toUpperCase());
                    }
                });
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
                }
                indexNameOld = CommonUtil.getNameWithoutSchema(indexNameContextOld.getText());
                String finalIndexNameOld = indexNameOld;
                List<IndexInfo> indexInfoList = this.context.getSchemas().get(schemaName).getIndexInfoList()
                        .stream().filter(q -> q.getIndexName().equalsIgnoreCase(finalIndexNameOld))
                        .collect(Collectors.toList());
                if (CollectionUtils.isEmpty(indexInfoList)) {
                    return;
                }

                if (indexNameContextNew.schemaName() == null) {
                    schemaName = this.context.getCurrentSchema().get();
                } else {
                    schemaName = indexNameContextNew.schemaName().getText().trim().toUpperCase();
                }
                indexNameNew = CommonUtil.getNameWithoutSchema(indexNameContextNew.getText());
                String finalIndexNameNew = indexNameNew;
                indexInfoList = this.context.getSchemas().get(schemaName).getIndexInfoList()
                        .stream().filter(q -> q.getIndexName().equalsIgnoreCase(finalIndexNameNew))
                        .collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(indexInfoList)) {
                    return;
                }

                this.context.getSchemas().get(schemaName).getIndexInfoList().forEach(indexInfo -> {
                    if (finalIndexNameOld.equalsIgnoreCase(indexInfo.getIndexName())) {
                        indexInfo.setIndexName(finalIndexNameNew);
                    }
                });
            }
        }

        @Override
        public void enterDropIndexClause(DB2Parser.DropIndexClauseContext ctx) {
            String schemaName;
            String indexName;
            DB2Parser.IndexNameContext indexNameContext = ctx.indexName();
            if (indexNameContext.schemaName() == null) {
                schemaName = this.context.getCurrentSchema().get();
            } else {
                schemaName = indexNameContext.schemaName().getText().trim().toUpperCase();
            }
            indexName = indexNameContext.getText().trim().toUpperCase();
            indexName = CommonUtil.getNameWithoutSchema(indexName);
            if (this.context.getSchemas().get(schemaName) == null) {
                return;
            }

            if (Boolean.FALSE.equals(this.context.isExistIndex(schemaName, "", indexName))) {
                return;
            }

            String finalIndexName = indexName;
            List<IndexInfo> indexInfoList = this.context.getSchemas().get(schemaName).getIndexInfoList()
                    .stream().filter(q -> q.getIndexName().equalsIgnoreCase(finalIndexName))
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(indexInfoList)) {
                for (IndexInfo indexInfo : indexInfoList) {
                    this.context.deleteIndex(schemaName, indexInfo.getTableName(), indexName);
                }
            }
        }

        /***
         * 递归方法用于获取实际的CHECK条件
         * @param searchConditionContext 搜索条件上下文
         * @return 条件字符串
         */
        private String getCheckCondition(DB2Parser.SearchConditionContext searchConditionContext) {
            StringBuilder builder = new StringBuilder();
            int childCount = searchConditionContext.getChildCount();
            for (int i = 0; i < childCount; i++) {
                ParseTree child = searchConditionContext.getChild(i);
                if (child instanceof DB2Parser.PredicateContext) {
                    builder.append(getPredicate((DB2Parser.PredicateContext) child));
                } else if (child instanceof DB2Parser.SearchConditionContext) {
                    builder.append(getCheckCondition((DB2Parser.SearchConditionContext) child));
                } else {
                    int size = child.getChildCount();
                    if (size == 0) {
                        builder.append(child.getText()).append(RuleConstant.BLANK_SPACE);
                        continue;
                    }
                    for (int j = 0;j < size;j++) {
                        builder.append(child.getChild(j).getText().toUpperCase()).append(RuleConstant.BLANK_SPACE);
                    }
                }
            }
            return builder.toString();
        }

        /***
         * 递归方法用于获取实际的谓词条件
         * @param predicateContext 上下文
         * @return 字符串
         */
        private String getPredicate(DB2Parser.PredicateContext predicateContext) {
            StringBuilder builder = new StringBuilder(100);
            int childCount = predicateContext.getChildCount();
            for (int i = 0; i < childCount; i++) {
                ParseTree child = predicateContext.getChild(i);
                if (child instanceof DB2Parser.PredicateContext || child instanceof DB2Parser.SearchConditionContext) {
                    assert child instanceof DB2Parser.SearchConditionContext;
                    builder.append("(").append(getCheckCondition((DB2Parser.SearchConditionContext) child)).append(")");
                } else {
                    int size = child.getChildCount();
                    if (size == 0) {
                        continue;
                    }
                    for (int j = 0;j < size;j++) {
                        builder.append(child.getChild(j).getText().toUpperCase()).append(RuleConstant.BLANK_SPACE);
                    }
                }
            }
            return builder.toString();
        }

        /**
         * 获取schema和tableName
         *
         * @param tableName 表名
         * @return schema和tableName的列表
         */
        private List<String> getSchemaAndTableName(String tableName) {
            List<String> result = new ArrayList<>(2);
            String[] tableNameSplit = StringUtils.split(tableName, ".");
            if (tableNameSplit.length == 1) {
                result.add(this.context.getCurrentSchema().get());
                result.add(tableNameSplit[0].trim().toUpperCase());
            }
            if (tableNameSplit.length == 2) {
                result.add(tableNameSplit[0].trim().toUpperCase());
                result.add(tableNameSplit[1].trim().toUpperCase());
            }
            return result;
        }
    }
}
