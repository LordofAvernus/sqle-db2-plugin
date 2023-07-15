package com.actiontech.db2plugin.util;

import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseListener;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.context.ColumnInfo;
import com.actiontech.db2plugin.context.Context;
import com.actiontech.db2plugin.context.IndexInfo;
import com.actiontech.db2plugin.context.TableInfo;
import com.actiontech.db2plugin.exception.SqlNotSupportException;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.expr.SQLPropertyExpr;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.db2.ast.stmt.DB2CreateTableStatement;
import com.alibaba.druid.sql.parser.ParserException;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.logging.log4j.util.Strings;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * 生成回滚sql类
 * @author zhsy
 * @date 2023-06-16
 */
public class GenRollbackSql {
    public static Connection connection;
    public static String sessionId;

    public GenRollbackSql(Connection conn, String sessionId) {
        GenRollbackSql.connection = conn;
        GenRollbackSql.sessionId = sessionId;
    }

    public String getRollbackSql(String sql) throws SqlNotSupportException {
        try {
            List<SQLStatement> sqlStatementList = SQLUtils.parseStatements(sql, RuleConstant.DB_TYPE);
            SQLStatement stmt = sqlStatementList.get(0);
            if (stmt instanceof SQLSelectStatement) {
                return "";
            }
            if (stmt instanceof SQLCreateStatement) {
                if (stmt instanceof DB2CreateTableStatement) {
                    return getCreateTableStmtRollbackSql((DB2CreateTableStatement) stmt);
                } else if (stmt instanceof SQLCreateUserStatement) {
                    return getCreateUserStmtRollbackSql((SQLCreateUserStatement) stmt);
                } else if (stmt instanceof SQLCreateIndexStatement) {
                    return getCreateIndexStmtRollbackSql((SQLCreateIndexStatement) stmt);
                } else {
                    throw new SqlNotSupportException("目前还不支持生成该CREATE类型的回滚语句");
                }
            } else if (stmt instanceof SQLDropStatement) {
                if (stmt instanceof SQLDropIndexStatement) {
                    return getDropIndexRollbackSql((SQLDropIndexStatement) stmt);
                } else if (stmt instanceof SQLDropTableStatement) {
                    return getDropTableStmtRollbackSql((SQLDropTableStatement) stmt);
                } else {
                    return generateSchemaRollbackSql(sql,"目前还不支持生成该DROP类型的回滚语句");
                }
            } else if (stmt instanceof SQLAlterStatement) {
                if (stmt instanceof SQLAlterTableStatement) {
                    SQLAlterTableStatement alterTableStmt = (SQLAlterTableStatement) stmt;
                    String table = alterTableStmt.getTableName();
                    String schema = alterTableStmt.getSchema();
                    if (StringUtils.isEmpty(schema)) {
                        schema = Db2PluginGrpcServer.sessionMap.get(sessionId).getCurrentSchema();
                    }
                    SQLAlterTableItem alterTableItem = alterTableStmt.getItems().get(0);
                    if (alterTableItem instanceof SQLAlterTableAddConstraint) {
                        return getAlterTableAddConstraintStmtRollbackSql(table, schema,
                                (SQLAlterTableAddConstraint) alterTableItem);
                    } else if (alterTableItem instanceof SQLAlterTableDropConstraint) {
                        throw new SqlNotSupportException("目前还不支持生成该drop Constraint类型的回滚语句");
                    } else if (alterTableItem instanceof SQLAlterTableAddColumn) {
                        return getAlterTableAddColumnStmtRollbackSql(table, schema,
                                (SQLAlterTableAddColumn) alterTableItem);
                    } else if (alterTableItem instanceof SQLAlterTableDropColumnItem) {
                        return getAlterTableDropColStmtRollbackSql(table, schema,
                                (SQLAlterTableDropColumnItem) alterTableItem);
                    } else if (alterTableItem instanceof SQLAlterTableRenameColumn) {
                        return getAlterTableRenameColStmtRollbackSql(table, schema,
                                (SQLAlterTableRenameColumn) alterTableItem);
                    } else {
                        throw new SqlNotSupportException("目前还不支持生成该ALTER类型的回滚语句");
                    }
                } else {
                    throw new SqlNotSupportException("目前还不支持生成该ALTER类型的回滚语句");
                }
            } else if (stmt instanceof SQLInsertStatement) {
                return getInsertStmtRollbackSql((SQLInsertStatement) stmt);
            } else if (stmt instanceof SQLUpdateStatement) {
                return getUpdateStmtRollbackSql((SQLUpdateStatement) stmt);
            } else if (stmt instanceof SQLDeleteStatement) {
                return getDeleteStmtRollbackSql((SQLDeleteStatement) stmt);
            } else {
                throw new SqlNotSupportException("目前还不支持生成该类型的回滚语句");
            }
        } catch (ParserException e) {
            // 使用antlr生成创建和删除schema的回滚SQL
            return generateSchemaRollbackSql(sql, "目前还不支持生成该类型的回滚语句");
        } catch (Throwable e) {
            throw new SqlNotSupportException(e.getMessage());
        }
    }

    /**
     * antlr生成schema的回滚sql
     * @param sql sql语句
     * @param errorMsg 错误信息
     * @return 回滚sql
     * @throws SqlNotSupportException
     */
    private static String generateSchemaRollbackSql(String sql, String errorMsg) throws SqlNotSupportException {
        // 使用antlr生成创建和删除schema的回滚SQL
        DB2Parser parser = null;
        try {
            parser = Db2PluginGrpcServer.pool.borrowParser(sql.trim(), 5, TimeUnit.SECONDS);
            ParseTreeWalker walker = new ParseTreeWalker();
            RollbackSqlListener listener = new RollbackSqlListener();
            walker.walk(listener, parser.sqlStatement());
            if (listener.rollbackSql.length() == 0) {
                throw new RuntimeException(errorMsg);
            } else {
                return listener.rollbackSql.toString();
            }
        } catch (Throwable ex) {
            // 返回空字符串
            return "";
        } finally {
            if (parser != null) {
                Db2PluginGrpcServer.pool.releaseParser(parser);
            }
        }
    }

    private static String getAlterTableRenameColStmtRollbackSql(String table, String schema,
                                                                SQLAlterTableRenameColumn alterTableRenameColumn) {
        String fromColName = alterTableRenameColumn.getColumn().getSimpleName();
        String toColName = alterTableRenameColumn.getTo().getSimpleName();
        return String.format("ALTER TABLE %s.%s RENAME %s TO %s;", schema, table, toColName, fromColName);
    }

    private static String getAlterTableAddColumnStmtRollbackSql(String table, String schema,
                                                                SQLAlterTableAddColumn alterTableAddColumn) {
        List<SQLColumnDefinition> columnList = alterTableAddColumn.getColumns();
        List<String> columnNameList = new LinkedList<>();
        for (SQLColumnDefinition column : columnList) {
            String columnName = column.getName().getSimpleName();
            columnNameList.add(columnName);
        }
        if (columnNameList.size() == 1) {
            return String.format("ALTER TABLE %s.%s DROP COLUMN %s;", schema, table, columnNameList.get(0));
        } else {
            String joined = Strings.join(columnNameList, ',');
            return String.format("ALTER TABLE %s.%s DROP (%s);", schema, table, joined);
        }
    }

    private static String getAlterTableAddConstraintStmtRollbackSql(String table, String schema,
            SQLAlterTableAddConstraint alterTableAddConstraint) {
        String rollbackSql;
        SQLConstraint sqlConstraint = alterTableAddConstraint.getConstraint();
        if (sqlConstraint instanceof SQLPrimaryKeyImpl) {
            rollbackSql = String.format("ALTER TABLE %s.%s DROP PRIMARY KEY;", schema, table);
        } else {
            String constraintName = alterTableAddConstraint.getConstraint().getName().getSimpleName();
            rollbackSql = String.format("ALTER TABLE %s.%s DROP CONSTRAINT %s;", schema, table, constraintName);
        }
        return rollbackSql;
    }

    private static String getAlterTableDropConstraintStmtRollbackSql(String schema, String table,
            SQLAlterTableDropConstraint alterTableDropConstraint) throws Throwable {
        String constraintName = alterTableDropConstraint.getConstraintName().getSimpleName();
        return Db2Util.getIndexDDLByCache(connection, sessionId, schema, constraintName);
    }

    private String getCreateUserStmtRollbackSql(SQLCreateUserStatement createUserStmt) {
        String userName = createUserStmt.getUser().getSimpleName();
        return String.format("DROP USER %s;", userName);
    }

    private static String getDeleteStmtRollbackSql(SQLDeleteStatement deleteStmt) throws Throwable {
        int maxRollbackRowNum = Db2PluginGrpcServer.sessionMap.get(sessionId).getMaxRollbackRowNum();
        Integer affectRowNum = Db2Util.estimateSqlAffectRows(connection, deleteStmt.toString());
        if (maxRollbackRowNum != -1 && affectRowNum > maxRollbackRowNum) {
            throw new SqlNotSupportException(String.format("当受影响的行数超过了预设的最大值%d时,系统将不生成回滚语句",
                    maxRollbackRowNum));
        }
        // 记录数为0，不生成回滚语句
        if (affectRowNum == 0) {
            throw new SqlNotSupportException("表不存在或没有数据，不生成回滚语句");
        }
        String table = deleteStmt.getTableName().getSimpleName().trim().toUpperCase();
        String schema = deleteStmt.getExprTableSource().getSchema();
        if (StringUtils.isEmpty(schema)) {
            schema = Db2PluginGrpcServer.sessionMap.get(sessionId).getCurrentSchema();
        }
        schema = schema.trim().toUpperCase();
        String tableAlias = deleteStmt.getTableSource().getAlias();
        LinkedList<HashMap<String, String>> rowList = Db2Util.getRowRecordList(connection, schema, table,
                tableAlias, deleteStmt.getWhere());
        LinkedList<String> insertValueList = new LinkedList<>();
        boolean onceFlag = false;
        LinkedList<String> colNameList = new LinkedList<>();
        for (HashMap<String, String> row : rowList) {
            if (!onceFlag) {
                colNameList.addAll(row.keySet());
                onceFlag = true;
            }
            LinkedList<String> newValueList = new LinkedList<>();
            row.forEach((k, v) -> {
                boolean isNULL = null == v;
                if (isNULL) {
                    newValueList.add("NULL");
                } else {
                    String formatValue = String.format("'%s'", v);
                    newValueList.add(formatValue);
                }
            });
            String rowValue = String.join(",", newValueList);
            insertValueList.add(rowValue);
        }
        if (insertValueList.size() > 0) {
            LinkedList<String> rollbackSqlList = new LinkedList<>();
            String insertColumnName = String.join(",", colNameList);
            for (String insertValue : insertValueList) {
                String rollbackSql = String.format("INSERT INTO %s.%s (%s) VALUES (%s);", schema, table,
                        insertColumnName, insertValue);
                rollbackSqlList.add(rollbackSql);
            }
            return String.join("\n", rollbackSqlList);
        }
        throw new SqlNotSupportException("目前还不支持生成该DELETE类型的回滚语句");
    }

    private static String getInsertStmtRollbackSql(SQLInsertStatement stmt) throws Throwable {
        boolean hasSelect = null != stmt.getQuery();
        if (hasSelect) {
            throw new SqlNotSupportException("目前还不支持为包含SELECT查询的INSERT语句类型生成回滚操作");
        }
        String table = stmt.getTableName().getSimpleName().trim().toUpperCase();
        String schema = stmt.getTableSource().getSchema();
        if (StringUtils.isEmpty(schema)) {
            schema = Db2PluginGrpcServer.sessionMap.get(sessionId).getCurrentSchema();
        }
        schema = schema.trim().toUpperCase();
        List<String> pkList = Db2Util.getPkListByCache(table, schema, connection, sessionId);
        if (pkList.isEmpty()) {
            throw new SqlNotSupportException("在没有主键的表中，不支持生成回滚语句来撤销INSERT语句所做的更改");
        }
        List<SQLExpr> columnList = stmt.getColumns();
        List<SQLInsertStatement.ValuesClause> valueList = stmt.getValuesList();
        if (valueList.size() != 1) {
            throw new SQLException("insert syntax error");
        }
        SQLInsertStatement.ValuesClause value = valueList.get(0);
        LinkedList<String> whereList = new LinkedList<>();
        for (int i = 0; i < columnList.size(); i++) {
            SQLExpr column = columnList.get(i);
            if (column instanceof SQLIdentifierExpr) {
                SQLIdentifierExpr identifierExpr = (SQLIdentifierExpr) column;
                String columnName = identifierExpr.getName().toUpperCase();
                for (String pk : pkList) {
                    if (columnName.equalsIgnoreCase(pk)) {
                        String sqlExpr = value.getValues().get(i).toString();
                        String removeQuote = sqlExpr.replaceAll("'", "");
                        String condition = String.format("%s = '%s'", column, removeQuote);
                        whereList.add(condition);
                        break;
                    }
                }
            }
        }
        if (pkList.size() != whereList.size()) {
            throw new SqlNotSupportException("在没有主键的表中，不支持生成回滚语句来撤销INSERT语句所做的更改");
        }
        String whereCondition = String.join(" AND ", whereList);
        return String.format("DELETE FROM %s.%s WHERE %s;", schema, table, whereCondition);
    }

    private static String getUpdateStmtRollbackSql(SQLUpdateStatement stmt) throws Throwable {
        String table = stmt.getTableName().getSimpleName().trim().toUpperCase();
        SQLExprTableSource tableSource = (SQLExprTableSource) stmt.getTableSource();
        String schema = tableSource.getSchema();
        if (StringUtils.isEmpty(schema)) {
            schema = Db2PluginGrpcServer.sessionMap.get(sessionId).getCurrentSchema();
        }
        schema = schema.trim().toUpperCase();
        List<String> pkList = Db2Util.getPkListByCache(table, schema, connection, sessionId);
        if (pkList.isEmpty()) {
            throw new SqlNotSupportException("在没有主键的表中，不支持生成回滚语句来撤销UPDATE语句所做的更改");
        }
        HashMap<String, Boolean> pkListMap = new HashMap<>(20);
        for (String pk : pkList) {
            pkListMap.put(pk, true);
        }
        int affectRowNum = Db2Util.estimateSqlAffectRows(connection, stmt.toString().toUpperCase());
        int maxRollbackRowNum = Db2PluginGrpcServer.sessionMap.get(sessionId).getMaxRollbackRowNum();
        if (maxRollbackRowNum != -1 && affectRowNum > maxRollbackRowNum) {
            throw new SqlNotSupportException(String.format("当受影响的行数超过了预设的最大值%d时,系统将不生成回滚语句",
                    maxRollbackRowNum));
        }
        String tableAlias = tableSource.getAlias();
        LinkedList<HashMap<String, String>> rowList = Db2Util.getRowRecordList(connection, schema, table, tableAlias,
                stmt.getWhere());
        if (CollectionUtils.isEmpty(rowList)) {
            return "";
        }
        List<String> colNameList = Db2Util.getTableColumnListByCache(connection, sessionId, schema, table);
        List<SQLUpdateSetItem> setItemList = stmt.getItems();
        HashMap<String, String> oldSetList = new HashMap<>();
        LinkedList<String> rollbackSqlList = new LinkedList<>();
        for (SQLUpdateSetItem setItem : setItemList) {
            String column = setItem.getColumn().toString();
            if (setItem.getColumn() instanceof SQLPropertyExpr) {
                SQLPropertyExpr itemColumn = (SQLPropertyExpr) setItem.getColumn();
                column = itemColumn.getName();
            }
            String value = setItem.getValue().toString();
            String removeQuoteVal = value.replaceAll("'", "");
            oldSetList.put(column.toUpperCase(), removeQuoteVal);
        }
        for (HashMap<String, String> hashMap : rowList) {
            LinkedList<String> newSetList = new LinkedList<>();
            LinkedList<String> newWhereList = new LinkedList<>();
            String whereCondition;
            String setCondition;
            for (String colName : colNameList) {
                boolean isPk = pkListMap.containsKey(colName);
                boolean isPkChange = false;
                boolean isColChange = false;
                for (String k : oldSetList.keySet()) {
                    if (k.equals(colName)) {
                        isColChange = true;
                        if (pkListMap.containsKey(k)) {
                            isPkChange = true;
                        }
                    }
                }
                if (isColChange) {
                    newSetList.add(String.format("%s = '%s'", colName, hashMap.get(colName)));
                }
                if (isPk) {
                    if (isPkChange) {
                        newWhereList.add(String.format("%s = '%s'", colName, oldSetList.get(colName)));
                    } else {
                        newWhereList.add(String.format("%s = '%s'", colName, hashMap.get(colName)));
                    }
                }
            }
            if (pkList.size() != newWhereList.size()) {
                continue;
            }
            whereCondition = String.join(" AND ", newWhereList);
            setCondition = String.join(",", newSetList);
            String rollbackSql = String.format("UPDATE %s.%s SET %s WHERE %s;", schema, table, setCondition,
                    whereCondition);
            rollbackSqlList.add(rollbackSql);
        }
        return String.join("\n", rollbackSqlList);
    }

    private static String getAlterTableDropColStmtRollbackSql(String table, String schema,
                                                              SQLAlterTableDropColumnItem alterTableDropColumnItem)
            throws Throwable {
        String tableDDL = Db2Util.getTableDDLByCache(connection, sessionId, schema, table.trim().toUpperCase());
        if (StringUtils.isEmpty(tableDDL)) {
            return "";
        }
        SQLCreateTableStatement createTableStmt
                = (SQLCreateTableStatement) SQLUtils.parseSingleStatement(tableDDL, RuleConstant.DB_TYPE);
        HashMap<String, SQLColumnDefinition> oldColDefine = new HashMap<>();
        for (SQLTableElement sqlTableElement : createTableStmt.getTableElementList()) {
            if (sqlTableElement instanceof SQLColumnDefinition) {
                SQLColumnDefinition columnDefinition = (SQLColumnDefinition) sqlTableElement;
                String columnName = columnDefinition.getName().getSimpleName();
                String removeQuoteColName = columnName.replaceAll("\"", "");
                oldColDefine.put(removeQuoteColName, columnDefinition);
            }
        }
        List<SQLName> columnList = alterTableDropColumnItem.getColumns();
        LinkedList<String> rollbackSqlList = new LinkedList<>();
        for (SQLName column : columnList) {
            String columnName = column.getSimpleName().toUpperCase();
            if (!oldColDefine.containsKey(columnName)) {
                continue;
            }
            SQLColumnDefinition colDefine = oldColDefine.get(columnName);
            List<SQLColumnConstraint> constraintList = colDefine.getConstraints();
            LinkedList<String> ConstraintList = new LinkedList<>();
            for (SQLColumnConstraint constraint : constraintList) {
                ConstraintList.add(constraint.toString());
            }
            String joined = String.join(" ", ConstraintList);
            String constraintCondition = String.format("%s %s", colDefine.getDataType(), joined);
            rollbackSqlList.add(String.format("ALTER TABLE %s.%s ADD %s %s;", schema, table, columnName,
                    constraintCondition));
        }
        return String.join("\n", rollbackSqlList);
    }

    private static String getDropTableStmtRollbackSql(SQLDropTableStatement tableStmt) throws Throwable {
        StringBuilder rollbackSql = new StringBuilder(200);
        List<SQLExprTableSource> tableSources = tableStmt.getTableSources();
        if (tableSources.size() != 1) {
            throw new Exception("drop table statement should have only one table");
        }
        SQLExprTableSource tableSource = tableSources.get(0);
        String schema = tableSource.getSchema();
        String table = tableSource.getTableName();
        if (StringUtils.isEmpty(schema)) {
            schema = Db2PluginGrpcServer.sessionMap.get(sessionId).getCurrentSchema();
        }
        schema = schema.trim().toUpperCase();
        table = table.trim().toUpperCase();
        // 先从上下中获取表的信息，如果获取不到再从数据库中获取
        Context context = Db2PluginGrpcServer.sessionMap.get(sessionId).getContext().get();
        if (context.isExistTable(schema, table)) {
            String finalTable = table;
            Optional<TableInfo> tableInfoOptional = context.getSchemas().get(schema).getTableInfoList().stream()
                    .filter(q -> q.getTableName().equalsIgnoreCase(finalTable)).findFirst();
            if (tableInfoOptional.isPresent()) {
                rollbackSql.append(String.format("CREATE TABLE %s.%s(", schema, table));
                TableInfo tableInfo = tableInfoOptional.get();
                List<ColumnInfo> columnInfoList = tableInfo.getColumnInfoList();
                for (ColumnInfo columnInfo : columnInfoList) {
                    rollbackSql.append(columnInfo.getColumnName()).append(" ");
                    rollbackSql.append(columnInfo.getColumnType().toUpperCase());
                    rollbackSql.append(!columnInfo.getIsNullable() ? " NOT NULL" : "");
                    rollbackSql.append(columnInfo.getIsPrimayColumn() ? " PRIMARY KEY" :
                            columnInfo.getIsUnique() ? " UNIQUE" : "");
                    if (StringUtils.isNotEmpty(columnInfo.getDefaultValue())) {
                        rollbackSql.append(" DEFAULT " + columnInfo.getDefaultValue());
                    }
                    rollbackSql.append(RuleConstant.COMMA);
                }
                // 约束信息
                List<String> constraintNameList = tableInfo.getConstraintNameList();
                if (CollectionUtils.isNotEmpty(constraintNameList)) {
                    for (String constraintName : constraintNameList) {
                        rollbackSql.append(constraintName).append(RuleConstant.COMMA);
                    }
                }
                if (rollbackSql.charAt(rollbackSql.length()-1) == RuleConstant.SINGLE_COMMA) {
                    rollbackSql.deleteCharAt(rollbackSql.length()-1);
                }
                rollbackSql.append(");");
            }
        } else {
            rollbackSql.append(Db2Util.getTableDDLByCache(connection, sessionId, schema, table.trim().toUpperCase()));
        }
        return rollbackSql.toString();
    }

    private static String getDropIndexRollbackSql(SQLDropIndexStatement stmt) throws Throwable {
        StringBuilder rollbackSql = new StringBuilder(200);
        String indexName = stmt.getIndexName().getSimpleName();
        String schema = "";
        String[] indexSplit = StringUtils.split(indexName, ".");
        if (indexSplit.length == 1) {
            schema = Db2PluginGrpcServer.sessionMap.get(sessionId).getCurrentSchema();
            indexName = indexSplit[0].trim().toUpperCase();
        }
        if (indexSplit.length == 2) {
            schema = indexSplit[0].trim().toUpperCase();
            indexName = indexSplit[1].trim().toUpperCase();
        }
        // 先从上下中获取索引信息，如果获取不到再从数据库中获取
        Context context = Db2PluginGrpcServer.sessionMap.get(sessionId).getContext().get();
        if (context.isExistIndex(schema, "", indexName)) {
            String finalIndexName = indexName;
            Optional<IndexInfo> indexInfoOptional = context.getSchemas().get(schema).getIndexInfoList().stream()
                    .filter(q -> q.getIndexName().equalsIgnoreCase(finalIndexName)).findFirst();
            if (indexInfoOptional.isPresent()) {
                IndexInfo indexInfo = indexInfoOptional.get();
                if (RuleConstant.INDEX_TYPE_UNIQUE.equals(indexInfo.getIndexType())) {
                    rollbackSql.append("CREATE UNIQUE INDEX ");
                } else {
                    rollbackSql.append("CREATE INDEX ");
                }
                String tableName = indexInfo.getTableName();
                rollbackSql.append(String.format("%s.%s ON %s.%s(", schema, indexName, schema, tableName));
                List<String> columnList = indexInfo.getColumnList();
                for (String columnName : columnList) {
                    rollbackSql.append(columnName);
                    rollbackSql.append(RuleConstant.COMMA);
                }
                if (rollbackSql.charAt(rollbackSql.length()-1) == RuleConstant.SINGLE_COMMA) {
                    rollbackSql.deleteCharAt(rollbackSql.length()-1);
                }
                rollbackSql.append(");");
            }
        } else {
            rollbackSql.append(Db2Util.getIndexDDLByCache(connection, sessionId, schema, indexName));
        }
        return rollbackSql.toString();
    }

    private static String getCreateIndexStmtRollbackSql(SQLCreateIndexStatement stmt) {
        String schema = stmt.getSchema();
        if (StringUtils.isEmpty(schema)) {
            schema = Db2PluginGrpcServer.sessionMap.get(sessionId).getCurrentSchema();
        }
        String indexName = stmt.getName().getSimpleName();
        return String.format("DROP INDEX %s.%s;", schema, indexName);
    }

    private String getCreateTableStmtRollbackSql(DB2CreateTableStatement stmt) {
        String schema = stmt.getSchema();
        if (StringUtils.isEmpty(schema)) {
            schema = Db2PluginGrpcServer.sessionMap.get(sessionId).getCurrentSchema();
        }
        String table = stmt.getTableName();
        return String.format("DROP TABLE %s.%s;", schema, table);
    }

    private static class RollbackSqlListener extends DB2ParserBaseListener {
        private StringBuilder rollbackSql = new StringBuilder(100);

        @Override
        public void enterCreateSchemaStatement(DB2Parser.CreateSchemaStatementContext ctx) {
            String schema = ctx.schemaName().getText().trim().toUpperCase();
            rollbackSql.append("DROP SCHEMA ").append(schema);
        }

        @Override
        public void enterDropSchemaClause(DB2Parser.DropSchemaClauseContext ctx) {
            String schema = ctx.schemaName().getText().trim().toUpperCase();
            rollbackSql.append("CREATE SCHEMA ").append(schema);
        }
    }
}

