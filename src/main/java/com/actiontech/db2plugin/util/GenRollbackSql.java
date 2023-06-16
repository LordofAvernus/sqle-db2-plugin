package com.actiontech.db2plugin.util;

import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseVisitor;
import com.actiontech.db2plugin.bean.PluginCache;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.context.Context;
import com.actiontech.db2plugin.exception.SqlNotSupportException;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.tree.ParseTree;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.exception.ExceptionUtils;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 生成回滚sql类
 * @author zhsy2
 * @Date 2023-06-09
 */
@Data
public class GenRollbackSql {
    private String sessionId;

    public GenRollbackSql(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getRollbackSql(String sql) throws Throwable {
        DB2Parser parser = null;
        try {
            PluginCache ruleCache = Db2PluginGrpcServer.sessionMap.get(this.sessionId);
            if (ruleCache == null) {
                throw new RuntimeException("会话对应的缓存不存在");
            }
            Connection conn = ruleCache.getConn();
            Optional<Connection> optionalConnection = Optional.ofNullable(conn);
            if (!optionalConnection.isPresent()) {
                throw new RuntimeException("connection is null");
            }
            AtomicReference<Context> context = ruleCache.getContext();
            Optional<AtomicReference<Context>> optionalContext = Optional.ofNullable(context);
            if (!optionalContext.isPresent()) {
                throw new RuntimeException("context is null");
            }

            parser = Db2PluginGrpcServer.pool.borrowParser(sql, 5, TimeUnit.SECONDS);
            ParseTree tree = parser.sqlStatement();
            RollbackSqlVisitor visitor = new RollbackSqlVisitor(context.get());
            visitor.visit(tree);
            if (visitor.rollbackSql.length() == 0) {
                throw new SqlNotSupportException("目前还不支持生成该类型的回滚语句");
            }
            return visitor.rollbackSql.toString();
        } catch (Throwable e) {
            throw e;
        } finally {
            if (parser != null) {
                Db2PluginGrpcServer.pool.releaseParser(parser);
            }
        }
    }

    /**
     * antlr生成回滚语句Visitor
     */
    @Data
    @Slf4j
    private static class RollbackSqlVisitor extends DB2ParserBaseVisitor<String> {
        private StringBuilder rollbackSql = new StringBuilder(200);
        private Context context;
        public RollbackSqlVisitor(Context context) {
            this.context = context;
        }

        @Override
        public String visitCreateSchemaStatement(DB2Parser.CreateSchemaStatementContext ctx) {
            String schemaName = ctx.schemaName().getText();
            rollbackSql.append(String.format("DROP SCHEMA %s;", schemaName));
            return rollbackSql.toString();
        }

        @Override
        public String visitCreateTableStatement(DB2Parser.CreateTableStatementContext ctx) {
            String schema = "";
            String tableName = "";
            List<DB2Parser.TableNameContext> tableNameContextList = ctx.tableName();
            if (tableNameContextList.size() > 1) {
                return "";
            }
            DB2Parser.TableNameContext tableNameContext = tableNameContextList.get(0);
            DB2Parser.SchemaNameContext schemaNameContext = tableNameContext.schemaName();
            if (schemaNameContext == null) {
                schema = this.context.getCurrentSchema().get();
            } else {
                schema = schemaNameContext.getText();
            }
            tableName = tableNameContext.getText();
            String[] tableNameSplit = tableName.split("\\.");
            if (tableNameSplit.length > 1) {
                schema = tableNameSplit[0];
                tableName = tableNameSplit[1];
            }
            rollbackSql.append(String.format("DROP TABLE %s.%s;", schema, tableName));
            return rollbackSql.toString();
        }

        @Override
        public String visitCreateIndexStatement(DB2Parser.CreateIndexStatementContext ctx) {
            String schema = "";
            String indexName = "";
            DB2Parser.IndexNameContext indexNameContext = ctx.indexName();
            indexName = indexNameContext.getText();
            String[] indexNameSplit = indexName.split("\\.");
            if (indexNameSplit.length > 1) {
                schema = indexNameSplit[0];
                indexName = indexNameSplit[1];
            }
            if (StringUtils.isEmpty(schema)) {
                schema = this.context.getCurrentSchema().get();
            }
            rollbackSql.append(String.format("DROP INDEX %s.%s;", schema, indexName));
            return rollbackSql.toString();
        }

        @Override
        public String visitDropStatement(DB2Parser.DropStatementContext ctx) {
            String schema = "";
            String tableName = "";
            if (ctx.dropSchemaClause() != null) {
                schema = ctx.dropSchemaClause().schemaName().getText();
                rollbackSql.append("CREATE SCHEMA " + schema).append(RuleConstant.SEMICOLON);
            } else if (ctx.dropTableClause() != null) {
                dropTableRollbackSql(ctx);
            } else if (ctx.dropIndexClause() != null) {
                dropIndexRollbackSql(ctx, schema);
            }
            return rollbackSql.toString();
        }

        @Override
        public String visitAlterTableOptionList(DB2Parser.AlterTableOptionListContext ctx) {
            String tableName = ctx.getParent().getChild(2).getText();
            if (ctx.ADD() != null) {
                String columnName = ctx.alterTableColumnDefinition().columnName().getText();
                rollbackSql.append("ALTER TABLE " + tableName + " DROP COLUMN " + columnName);
                rollbackSql.append(RuleConstant.SEMICOLON);
                return rollbackSql.toString();
            }
            if (ctx.RENAME() != null) {
                DB2Parser.SourceColumnNameContext sourceColumnNameContext = ctx.sourceColumnName();
                DB2Parser.TargetColumnNameContext targetColumnNameContext = ctx.targetColumnName();
                rollbackSql.append("ALTER TABLE " + tableName + " RENAME COLUMN "
                        + targetColumnNameContext.getText() + " TO " + sourceColumnNameContext.getText());
                rollbackSql.append(RuleConstant.SEMICOLON);
            }
            return rollbackSql.toString();
        }

        @Override
        public String visitRenameStatement(DB2Parser.RenameStatementContext ctx) {
            List<DB2Parser.TableNameContext> tableNameContextList = ctx.tableName();
            if (CollectionUtils.isNotEmpty(tableNameContextList)) {
                String oldTableName = tableNameContextList.get(0).getText();
                String newTableName = tableNameContextList.get(1).getText();
                rollbackSql.append("ALTER TABLE " + newTableName + " RENAME TO " + oldTableName);
                rollbackSql.append(RuleConstant.SEMICOLON);
                return rollbackSql.toString();
            }
            return rollbackSql.toString();
        }

        @Override
        public String visitInsertStatement(DB2Parser.InsertStatementContext ctx) {
            String tableName = ctx.tableName().getText();
            String sql = "DELETE FROM " + tableName + " WHERE ";
            // 获取插入语句中的列名和值
            List<DB2Parser.ColumnNameContext> columnNames = ctx.columnName();
            if (CollectionUtils.isEmpty(columnNames)) {
                return rollbackSql.toString();
            }
            List<DB2Parser.ValuesList1Context> values = ctx.valuesList1();
            // 构建WHERE子句
            for (int i = 0; i < columnNames.size(); i++) {
                String columnName = columnNames.get(i).getText();
                String value = values.get(i).getText();
                sql += columnName + " = " + value;
                // 如果不是最后一列，则添加 AND 连接符
                if (i < columnNames.size() - 1) {
                    sql += " AND ";
                }
            }
            rollbackSql.append(sql).append(RuleConstant.SEMICOLON);
            return rollbackSql.toString();
        }

        @Override
        public String visitUpdateStatement(DB2Parser.UpdateStatementContext ctx) {
            // 获取更新语句的源表和列信息
            String tableName = ctx.searchedUpdate().tableName().getText();
            List<String> updateCols = new ArrayList<>();
            for (DB2Parser.ColumnNameContext colNameCtx : ctx.searchedUpdate().assignmentClause().columnName()) {
                updateCols.add(colNameCtx.getText());
            }

            // 生成回滚SQL的SET子句
            rollbackSql.append("UPDATE ").append(tableName).append(" SET ");
            String sep = "";
            for (String colName : updateCols) {
                rollbackSql.append(sep).append(colName).append(" = OLD.").append(colName);
                sep = ",";
            }

            // 生成回滚SQL的WHERE子句
            DB2Parser.SearchConditionContext scCtx = ctx.searchedUpdate().searchCondition();
            if (scCtx != null) {
                rollbackSql.append(" WHERE ");
                if (scCtx.getChildCount() == 1 && scCtx.getChild(0) instanceof DB2Parser.PredicateContext) {
                    // 如果where条件只有一个表达式，直接添加
                    rollbackSql.append(scCtx.getChild(0).getText());
                } else {
                    // 处理where条件中包含in表达式或等号表达式的情况
                    for (int i = 0; i < scCtx.getChildCount(); i++) {
                        ParseTree node = scCtx.getChild(i);
                        if (node instanceof DB2Parser.PredicateContext) {
                            if (node.getChildCount() == 3 && node.getChild(1).getText().equals("IN")) {
                                // 处理in表达式
                                rollbackSql.append(node.getChild(0).getText()).append(" IN (")
                                        .append(node.getChild(2).getText()).append(")");
                            } else if (node.getChildCount() == 3 && node.getChild(1).getText().equals("=")) {
                                // 处理等号表达式
                                rollbackSql.append(node.getChild(0).getText()).append(" = ")
                                        .append(node.getChild(2).getText());
                            } else {
                                rollbackSql.append(node.getText());
                            }
                        } else {
                            rollbackSql.append(node.getText());
                        }
                    }
                }
            }
            rollbackSql.append(RuleConstant.SEMICOLON);
            return rollbackSql.toString();
        }

        @Override
        public String visitDeleteStatement(DB2Parser.DeleteStatementContext ctx) {
            String tableName = ctx.searchedDelete().tableName().getText();
            List<String> columnNames = new ArrayList<>();
            // Parse predicate context for column names
            List<DB2Parser.PredicateContext> predicateList = ctx.searchedDelete().searchCondition().predicate();
            for (DB2Parser.PredicateContext predicateContext : predicateList) {
                List<DB2Parser.ExpressionContext> expressionList = predicateContext.basicPredicate().expression();
                DB2Parser.ColumnNameContext columnNameContext = expressionList.get(0).columnName();
                columnNames.add(columnNameContext.getText());
            }
            StringBuilder deleteConditions = new StringBuilder(100);
            for (int i = 0; i < ctx.searchedDelete().searchCondition().getChildCount(); i++) {
                if (ctx.searchedDelete().searchCondition().getChild(i).getText().contains("=")) {
                    deleteConditions.append(ctx.searchedDelete().searchCondition().getChild(i).getText().split("=")[1]);
                    deleteConditions.append(RuleConstant.COMMA);
                }
            }
            if (deleteConditions.charAt(deleteConditions.length() - 1) == RuleConstant.SINGLE_COMMA) {
                deleteConditions.deleteCharAt(deleteConditions.length() - 1);
            }
            // Generate rollback SQL
            rollbackSql.append("INSERT INTO ");
            rollbackSql.append(tableName);
            rollbackSql.append("(");
            rollbackSql.append(String.join(",", columnNames));
            rollbackSql.append(") VALUES (");
            rollbackSql.append(deleteConditions);
            rollbackSql.append("));");
            return rollbackSql.toString();
        }

        private void dropIndexRollbackSql(DB2Parser.DropStatementContext ctx, String schema) {
            String indexName = "";
            String index = ctx.dropIndexClause().indexName().getText();
            String[] indexNameSplit = index.split("\\.");
            if (indexNameSplit.length > 1) {
                schema = indexNameSplit[0];
                indexName = indexNameSplit[1];
            } else {
                indexName = index;
            }
            if (StringUtils.isEmpty(schema)) {
                schema = this.context.getCurrentSchema().get();
            }
            // 查询系统表获取索引定义
            String sql = String.format("SELECT NAME,TBNAME,COLNAMES,UNIQUERULE FROM SYSIBM.SYSINDEXES " +
                            "WHERE TBCREATOR = '%s' AND NAME = '%s'",
                    schema.trim().toUpperCase(), indexName.trim().toUpperCase());
            try (Statement stmt = this.context.getConnection().get().createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                if (rs.next()) {
                    String tbname = rs.getString("TBNAME");
                    String colnames = rs.getString("COLNAMES");
                    String uniquerule = rs.getString("UNIQUERULE");
                    colnames = StringUtils.removeStart(colnames, "+");
                    String[] colnamesSplit = colnames.split("\\+");
                    StringBuilder stringBuilder = new StringBuilder(100);
                    stringBuilder.append("(");
                    if (colnamesSplit.length > 1) {
                        for (String colname : colnamesSplit) {
                            stringBuilder.append(colname).append(RuleConstant.COMMA);
                        }
                    } else if (colnamesSplit.length == 1) {
                        stringBuilder.append(colnamesSplit[0]).append(RuleConstant.COMMA);
                    }
                    if (stringBuilder.charAt(stringBuilder.length()-1) == RuleConstant.SINGLE_COMMA) {
                        stringBuilder.deleteCharAt(stringBuilder.length()-1);
                    }
                    stringBuilder.append(")");
                    // 将索引定义追加到建表语句中
                    String createIndex = " INDEX";
                    if ("U".equals(uniquerule)) {
                        createIndex = "UNIQUE INDEX";
                    }
                    rollbackSql.append(String.format("CREATE %s %s.%s ON %s%s;", createIndex,
                            schema.trim().toUpperCase(), indexName.trim().toUpperCase(), tbname, stringBuilder));
                    rollbackSql.append(RuleConstant.SEMICOLON);
                } else {
                    throw new RuntimeException("index " + index + " not exist");
                }
            } catch (Throwable e) {
                log.error(ExceptionUtils.getFullStackTrace(e));
            }
        }

        private void dropTableRollbackSql(DB2Parser.DropStatementContext ctx) {
            String schema;
            String tableName;
            String table = ctx.dropTableClause().tableName().getText();
            String[] tableNameSplit = table.split("\\.");
            if (tableNameSplit.length > 1) {
                schema = tableNameSplit[0];
                tableName = tableNameSplit[1];
            } else {
                schema = this.context.getCurrentSchema().get();
                tableName = table;
            }
            // 查询系统表获取表结构
            String sql = String.format("SELECT NAME,COLTYPE,LENGTH,NULLS,DEFAULT FROM SYSIBM.SYSCOLUMNS " +
                    "WHERE AND TBCREATOR = '%s' AND TBNAME = '%s'", schema, tableName);
            try (Statement stmt = this.context.getConnection().get().createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                StringBuilder sb = new StringBuilder();
                sb.append("CREATE TABLE " + table + " (");
                while (rs.next()) {
                    String columnName = rs.getString("NAME");
                    String columnType = rs.getString("COLTYPE");
                    String length = rs.getString("LENGTH");
                    String nulls = rs.getString("NULLS");
                    sb.append(columnName + " ");
                    if ("VARCHAR".equals(columnType)) {
                        sb.append(columnType + "(" + length + ") ");
                    } else {
                        sb.append(columnType + " ");
                    }
                    if ("N".equals(nulls)) {
                        sb.append(" NOT NULL ");
                    } else {
                        sb.append(" NULL ");
                    }
                    // 将列定义追加到建表语句中
                    sb.append(RuleConstant.COMMA);
                }
                // 删除最后一个逗号
                sb.deleteCharAt(sb.length() - 1);
                sb.append(");");
                rollbackSql.append(sb);
            } catch (Throwable e) {
                log.error(ExceptionUtils.getFullStackTrace(e));
            }
        }
    }
}

