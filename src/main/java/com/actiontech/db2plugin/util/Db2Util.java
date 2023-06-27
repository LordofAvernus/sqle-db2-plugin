package com.actiontech.db2plugin.util;

import com.actiontech.db2plugin.bean.ExplainRecord;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.context.ColumnInfo;
import com.actiontech.db2plugin.context.IndexInfo;
import com.actiontech.db2plugin.exception.SqlNotSupportException;
import com.actiontech.db2plugin.explain.*;
import com.actiontech.db2plugin.grpc.*;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.db2.ast.stmt.DB2SelectQueryBlock;
import com.alibaba.druid.sql.dialect.db2.visitor.DB2ASTVisitorAdapter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.exception.ExceptionUtils;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 获取数据库链接类
 *
 * @author zhsy
 * @Date 2023-03-01
 */
@Slf4j
public class Db2Util {

    private static final List<String> explainTableList = Arrays.asList("ADVISE_INDEX", "ADVISE_INSTANCE", "ADVISE_MQT",
            "ADVISE_PARTITION", "ADVISE_TABLE", "ADVISE_WORKLOAD", "EXPLAIN_ACTUALS",
            "EXPLAIN_ARGUMENT", "EXPLAIN_DIAGNOSTIC", "EXPLAIN_DIAGNOSTIC_DATA", "EXPLAIN_INSTANCE",
            "EXPLAIN_OBJECT", "EXPLAIN_OPERATOR", "EXPLAIN_PREDICATE", "EXPLAIN_STATEMENT",
            "EXPLAIN_STREAM", "OBJECT_METRICS");
    private static final String explainFunction = "EXPLAIN_GET_MSGS";

    public static List<ExplainRecord> explainPlan(String sessionId, String rawSql, Connection conn) throws Throwable {
        List<ExplainRecord> resultList = new ArrayList<>();
        PreparedStatement preparedStatement = null;
        Set<String> schemaTables;
        try {
            // 创建执行计划并发控制表explain_concurrency_control
            schemaTables = Db2Util.getSchemaTables(conn, conn.getSchema().trim().toUpperCase());
            if (CollectionUtils.isEmpty(schemaTables) || schemaTables.stream()
                    .noneMatch(q->q.equalsIgnoreCase(RuleConstant.EXPLAIN_LOCK))) {
                String createSql = String.format("CREATE TABLE %s(SCHEMA_NAME VARCHAR(100), " +
                        "LOCK_TIME TIMESTAMP(6))", RuleConstant.EXPLAIN_LOCK);
                preparedStatement = conn.prepareStatement(createSql);
                preparedStatement.executeUpdate();
                String createIndex = String.format("CREATE INDEX %s_INDEX_SCHEMA ON %s(SCHEMA_NAME)",
                        RuleConstant.EXPLAIN_LOCK, RuleConstant.EXPLAIN_LOCK);
                preparedStatement = conn.prepareStatement(createIndex);
                preparedStatement.executeUpdate();
            }
        } finally {
            closeStatement(preparedStatement);
        }

        boolean isLock = lockExplain(conn);
        if (!isLock) {
            throw new RuntimeException("其他用户正在操作执行计划，请稍后再试！");
        }

        try {
            // 创建执行计划表
            createExplainTables(conn, schemaTables);

            ExplainAnalyser analyser = new ExplainAnalyser(rawSql, conn.getSchema().trim());
            analyser.explain(conn);
            ExplainStatement explainStatement = analyser.getExplainStatement();
            if (explainStatement == null) {
                return resultList;
            }
            ExplainNode rootNode = explainStatement.getRootNode();
            List<ExplainNode> list = new ArrayList<>();
            List<ExplainNode> planNodes = getPlanNodes(rootNode, list);
            planNodes.stream().forEach(x -> {
                ExplainRecord explainRecord = new ExplainRecord();
                if (x instanceof ExplainOperator) {
                    ExplainOperator planOperator = (ExplainOperator) x;
                    explainRecord.operator = planOperator.getOperatorType() != null ?
                            planOperator.getOperatorType().toString() : "";
                    explainRecord.name = "";
                    explainRecord.id = planOperator.getOperatorId() != null ?
                            String.valueOf(planOperator.getOperatorId()) : "";
                    explainRecord.estCardinality = planOperator.getEstimatedCardinality() != null ?
                            planOperator.getEstimatedCardinality() : "";
                    explainRecord.totalCost = planOperator.getTotalCost() != null ?
                            String.valueOf(planOperator.getTotalCost()) : "";
                } else if (x instanceof ExplainObject) {
                    ExplainObject planObject = (ExplainObject) x;
                    explainRecord.operator = "-";
                    explainRecord.name = planObject.getDisplayName() != null ? planObject.getDisplayName() : "";
                    explainRecord.id = "-";
                    explainRecord.estCardinality = planObject.getEstimatedCardinality() != null ?
                            planObject.getEstimatedCardinality() : "";
                    explainRecord.totalCost = "-";
                }
                resultList.add(explainRecord);
            });
        } catch (Throwable e) {
            throw e;
        } finally {
            if (isLock) {
                try {
                    // 删除执行计划表及lock表
                    deleteExplainTables(conn);
                } catch (Throwable e) {
                    throw e;
                }
            } else {
                Map<String, List<ExplainRecord>> explainMap
                        = Db2PluginGrpcServer.sessionMap.get(sessionId).getExplainMap();
                if (explainMap.containsKey(rawSql)) {
                    explainMap.remove(rawSql);
                }
            }
        }
        return resultList;
    }

    /**
     * 创建执行计划表
     * @param conn db2连接
     * @param schemaTables 数据库中所有表
     * @throws Throwable
     */
    private static void createExplainTables(Connection conn, Set<String> schemaTables) throws Throwable {
        // 判断explain表和function是否存在，不存在则创建，否则不创建
        Set<String> inDbTableNameSet = new HashSet<>();
        for (String tableName : explainTableList) {
            if (CollectionUtils.isNotEmpty(schemaTables) &&
                    schemaTables.stream().anyMatch(q->q.equalsIgnoreCase(tableName))) {
                inDbTableNameSet.add(tableName);
            }
        }
        boolean existExplainFunction = isExistExplainFunction(conn, conn.getSchema().trim().toUpperCase());
        if (CollectionUtils.isNotEmpty(inDbTableNameSet)) {
            Statement stmt = null;
            try {
                stmt = conn.createStatement();
                for (String tableName : inDbTableNameSet) {
                    String sql = String.format("DROP TABLE %s.%s", conn.getSchema().trim().toUpperCase(), tableName);
                    stmt.addBatch(sql);
                }
                if (existExplainFunction) {
                    stmt.addBatch(String.format("DROP FUNCTION %s.%s", conn.getSchema().trim().toUpperCase(),
                            explainFunction));
                }
                // 批量提交
                stmt.executeBatch();
            } catch (SQLException e) {
                throw e;
            } finally {
                closeStatement(stmt);
            }
        } else {
            if (existExplainFunction) {
                Statement stmt = null;
                try {
                    stmt = conn.createStatement();
                    stmt.executeUpdate(String.format("DROP FUNCTION %s.%s", conn.getSchema().trim().toUpperCase(),
                            explainFunction));
                } catch (SQLException e) {
                    throw e;
                } finally {
                    closeStatement(stmt);
                }
            }
        }

        // 调用执行计划存储过程创建执行计划表、索引、自定义函数
        callExplainProcedure(conn);
    }

    /**
     * 执行计划存储过程创建执行计划表、索引、自定义函数
     * @param conn db数据库连接
     * @throws SQLException
     */
    private static void callExplainProcedure(Connection conn) throws SQLException {
        // 创建执行计划表
        CallableStatement callableStatement = null;
        try {
            // 执行存储过程创建执行计划表及索引
            String sql = "{CALL SYSPROC.SYSINSTALLOBJECTS('EXPLAIN', 'C', NULL, ?)}";
            callableStatement = conn.prepareCall(sql);
            callableStatement.setString(1, conn.getSchema().trim().toUpperCase());
            callableStatement.execute();
        } catch (SQLException e) {
            throw e;
        } finally {
            if (callableStatement != null) {
                try {
                    callableStatement.close();
                } catch (SQLException ex) {
                    throw ex;
                }
            }
        }
    }

    /**
     * 删除执行计划表和function
     * @param conn db数据库连接
     * @throws Throwable
     */
    private static void deleteExplainTables(Connection conn) throws Throwable {
        Statement stmt = null;
        try {
            stmt = conn.createStatement();
            // 删除执行计划表及function
            List<String> explainTableList = Arrays.asList("ADVISE_INDEX", "ADVISE_INSTANCE", "ADVISE_MQT",
                    "ADVISE_PARTITION", "ADVISE_TABLE", "ADVISE_WORKLOAD", "EXPLAIN_ACTUALS",
                    "EXPLAIN_ARGUMENT", "EXPLAIN_DIAGNOSTIC", "EXPLAIN_DIAGNOSTIC_DATA", "EXPLAIN_INSTANCE",
                    "EXPLAIN_OBJECT", "EXPLAIN_OPERATOR", "EXPLAIN_PREDICATE", "EXPLAIN_STATEMENT",
                    "EXPLAIN_STREAM", "OBJECT_METRICS");
            String explainFunctionName = "EXPLAIN_GET_MSGS";
            String schema = conn.getSchema().trim().toUpperCase();
            // 先获取当前schema下所有表名
            Set<String> schemaTables = Db2Util.getSchemaTables(conn, schema);
            for (String tableName : explainTableList) {
                if (CollectionUtils.isNotEmpty(schemaTables)
                        && schemaTables.stream().noneMatch(q->q.equalsIgnoreCase(tableName))) {
                    continue;
                }
                String sql = String.format("DROP TABLE %s.%s", schema, tableName);
                stmt.addBatch(sql);
            }
            // 自定义函数功能添加到批处理列表中
            stmt.addBatch(String.format("DROP FUNCTION %s.%s", schema, explainFunctionName));
            // 删除执行计划lock表
            String deleteTableSql = String.format("DROP TABLE %s.%s", schema, RuleConstant.EXPLAIN_LOCK);
            stmt.addBatch(deleteTableSql);
            // 批量提交
            stmt.executeBatch();
        } catch (Throwable e) {
            throw e;
        } finally {
            closeStatement(stmt);
        }
    }

    /**
     * 执行计划加锁
     * @param conn db数据库连接
     * @return true：加锁成功；false：加锁失败
     * @throws SQLException 异常
     */
    public static boolean lockExplain(Connection conn) throws Throwable {
        PreparedStatement statement = null;
        ResultSet rs = null;
        boolean isLock = false;
        try {
            String sql = String.format("SELECT LOCK_TIME FROM %s WHERE SCHEMA_NAME='%s'", RuleConstant.EXPLAIN_LOCK,
                    conn.getSchema().trim().toUpperCase());
            statement = conn.prepareStatement(sql);
            rs = statement.executeQuery();
            boolean isNeedInsertDb = false;
            if (rs.next()) {
                Timestamp lockTime = rs.getTimestamp(1);
                long currentTime = System.currentTimeMillis();
                long timeLong = currentTime - lockTime.getTime();
                // 1分钟
                if (timeLong > 60000) {
                    isNeedInsertDb = true;
                } else {
                    throw new RuntimeException("有会话正在执行计划中，请稍后再试！");
                }
            } else {
                isNeedInsertDb = true;
            }
            if (isNeedInsertDb) {
                // 没有加锁，直接插入一条加锁数据
                statement = conn.prepareStatement(String.format("INSERT INTO %s(SCHEMA_NAME,LOCK_TIME) VALUES(?,?)",
                        RuleConstant.EXPLAIN_LOCK));
                statement.setString(1, conn.getSchema().trim().toUpperCase());
                statement.setTimestamp(2, java.sql.Timestamp.valueOf(LocalDateTime.now()));
                statement.executeUpdate();
                return true;
            }
        } catch (Throwable e) {
            throw e;
        } finally {
            closeStatement(statement);
            closeResultSet(rs);
        }
        return isLock;
    }

    /***
     * 获取当前sessionId中的sql执行计划结果缓存
     * @param sessionId 会话id
     * @param sql 当前sql
     * @return 执行计划列表
     */
    public static List<ExplainRecord> getExplainRecords(String sessionId, String sql) throws Throwable {
        // 先从缓存获取同一sql的执行计划，没有在执行jdbc获取
        List<ExplainRecord> explainPlanRecords = null;
        if (!Db2PluginGrpcServer.sessionMap.containsKey(sessionId)) {
            throw new RuntimeException(String.format("当前sessionId=%s不存在", sessionId));
        }
        Map<String, List<ExplainRecord>> explainMap = Db2PluginGrpcServer.sessionMap.get(sessionId).getExplainMap();
        if (explainMap.containsKey(sql)) {
            explainPlanRecords = explainMap.get(sql);
        }
        if (explainPlanRecords == null) {
            Connection conn = Db2PluginGrpcServer.sessionMap.get(sessionId).getConn();
            explainPlanRecords = explainPlan(sessionId, sql, conn);
        }
        if (CollectionUtils.isNotEmpty(explainPlanRecords)) {
            // 将查询执行计划结果值放入当前会话的缓存中
            Db2PluginGrpcServer.sessionMap.get(sessionId).getExplainMap().put(sql, explainPlanRecords);
        }
        return explainPlanRecords;
    }

    public static Connection newConn(DSN dsn) throws Throwable {
        if (dsn == null) {
            throw new Throwable("dsn is null");
        }

        Connection conn;
        try {
            // 这里的database name是数据库名
            String databaseName = "";
            List<Param> additionalParamsList = dsn.getAdditionalParamsList();
            if (CollectionUtils.isNotEmpty(additionalParamsList)) {
                for (Param param : additionalParamsList) {
                    if (RuleConstant.DATABASE_NAME.equals(param.getKey())) {
                        if (StringUtils.isNotEmpty(param.getValue())) {
                            databaseName = param.getValue();
                        }
                    }
                }
            }
            if (StringUtils.isEmpty(databaseName)) {
                throw new RuntimeException("database name is empty");
            }
            Class.forName("com.ibm.db2.jcc.DB2Driver");
            // example:jdbc:db2://localhost:50000/
            String url = String.format("jdbc:db2://%s:%s/%s", dsn.getHost(), dsn.getPort(), databaseName);
            conn = DriverManager.getConnection(url, dsn.getUser(), dsn.getPassword());
        } catch (Throwable e) {
            log.error("create db2 connection failed:" + ExceptionUtils.getFullStackTrace(e));
            throw e;
        }
        return conn;
    }

    /***
     * 判断dsn是否为空
     * @param dsn dsn对象
     * @return true：空；false：不为空
     */
    public static Boolean isEmpty(DSN dsn) {
        if (dsn == null) {
            return Boolean.TRUE;
        }
        if (StringUtils.isEmpty(dsn.getHost()) || StringUtils.isEmpty(dsn.getPort())
                || StringUtils.isEmpty(dsn.getUser()) || StringUtils.isEmpty(dsn.getPassword())) {
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    public static Integer estimateSqlAffectRows(Connection conn, String sql) throws Throwable {
        SQLStatement statement = SQLUtils.parseSingleStatement(sql, RuleConstant.DB_TYPE);
        // insert 语句不需要连库，基于插入的数据量判断影响行数.
        if (statement instanceof SQLInsertStatement) {
            SQLInsertStatement insertStmt = (SQLInsertStatement) statement;
            // 判读若是 insert ... select ... 语法, 则计算 select 子句的影响行数.
            SQLSelect insertSelectStmt = insertStmt.getQuery();
            if (insertSelectStmt != null) {
                return estimateSelectStmtAffectRows(conn, insertSelectStmt);
            } else {
                return estimateInsertStmtAffectRows(insertStmt);
            }
        } else if (statement instanceof SQLUpdateStatement) {
            SQLUpdateStatement updateStmt = (SQLUpdateStatement) statement;
            return estimateUpdateStmtAffectRows(conn, updateStmt);
        } else if (statement instanceof SQLDeleteStatement) {
            SQLDeleteStatement deleteStmt = (SQLDeleteStatement) statement;
            return estimateDeleteStmtAffectRows(conn, deleteStmt);
        } else if (statement instanceof SQLSelectStatement) {
            SQLSelect selectStmt = ((SQLSelectStatement) statement).getSelect();
            return estimateSelectStmtAffectRows(conn, selectStmt);
        } else {
            throw new SqlNotSupportException("not support stmt");
        }
    }

    public static Integer estimateInsertStmtAffectRows(SQLInsertStatement stmt) {
        List<SQLInsertStatement.ValuesClause> values = stmt.getValuesList();
        return values.size();
    }

    public static Integer estimateUpdateStmtAffectRows(Connection conn, SQLUpdateStatement stmt) throws SQLException, SqlNotSupportException {
        SQLSelect s = new SQLSelect();
        DB2SelectQueryBlock q = new DB2SelectQueryBlock();
        q.addSelectItem("count(*)", null);
        s.setQuery(q);

        q.addWhere(stmt.getWhere());
        q.setFrom(stmt.getTableSource());

        if (checkSqlIsSelectCountStmt(s.toString())) {
            return getCount(conn, s.toString());
        }
        throw new SqlNotSupportException("unknown update stmt");
    }

    public static Integer estimateDeleteStmtAffectRows(Connection conn, SQLDeleteStatement stmt) throws Throwable {
        SQLSelect s = new SQLSelect();
        DB2SelectQueryBlock q = new DB2SelectQueryBlock();
        q.addSelectItem("count(*)", null);
        s.setQuery(q);

        q.addWhere(stmt.getWhere());
        q.setFrom(stmt.getTableSource());

        if (checkSqlIsSelectCountStmt(s.toString())) {
            return getCount(conn, s.toString());
        }
        throw new SqlNotSupportException("unknown delete stmt");
    }

    public static Integer estimateSelectStmtAffectRows(Connection conn, SQLSelect stmt) throws SQLException, SqlNotSupportException {
        SQLSelect s = new SQLSelect();
        DB2SelectQueryBlock q = new DB2SelectQueryBlock();
        q.addSelectItem("count(*)", null);
        s.setQuery(q);

        /*
        not support list:
            1. with clause;
            2. union select;
        */

        SQLSelectQuery query = stmt.getQuery();

        if (stmt.getWithSubQuery() != null) {
            throw new SqlNotSupportException("not support select stmt with clause");
        }
        if (query instanceof SQLUnionQuery) {
            throw new SqlNotSupportException("not support union select");
        }

        SQLSelectQueryBlock qb = stmt.getQueryBlock();
        if (qb != null) {
            if (qb.isDistinct() || qb.getGroupBy() != null) {
                q.setFrom(qb, "");
            } else {
                q.addWhere(qb.getWhere());
                q.setFrom(qb.getFrom());
                q.setLimit(qb.getLimit());
                q.setOrderBy(qb.getOrderBy());
            }
        }
        if (checkSqlIsSelectCountStmt(s.toString())) {
            return getCount(conn, s.toString());
        }
        throw new SqlNotSupportException("unknown select stmt");
    }

    /***
     * 从数据库中获取所有视图名
     * @return 视图集合
     * @throws SQLException sql异常
     */
    public static Set<String> getDatabaseViews(Connection connection) throws Throwable {
        Set<String> views = new HashSet<>();
        ResultSet rs = null;
        try {
            // Get metadata of the database
            DatabaseMetaData dbmd = connection.getMetaData();
            // Get all the view names
            rs = dbmd.getTables(null, null, null, new String[]{RuleConstant.VIEW});
            while (rs.next()) {
                views.add(rs.getString(RuleConstant.TABLE_NAME));
            }
        } finally {
            closeResultSet(rs);
        }
        return views;
    }

    /**
     * 获取所有schema
     *
     * @param connection 数据库连接
     * @return 所有schema
     * @throws Throwable 异常
     */
    public static List<String> getSchemas(Connection connection) throws Throwable {
        Statement statement = null;
        ResultSet resultSet = null;
        List<String> schemaList = Collections.synchronizedList(new ArrayList<>(100));
        try {
            statement = connection.createStatement();
            resultSet = statement.executeQuery("SELECT NAME FROM SYSIBM.SYSSCHEMATA " +
                    "WHERE NAME NOT LIKE 'SYS%' AND NAME NOT LIKE 'SYSC%' " +
                    "AND NAME NOT IN('NULLID','SQLJ')");
            String schemaName;
            while (resultSet.next()) {
                schemaName = resultSet.getString("NAME").trim().toUpperCase();
                if (!schemaList.contains(schemaName)) {
                    schemaList.add(schemaName);
                }
            }
        } catch (Throwable e) {
            log.error("get Schemas exception:{}", ExceptionUtils.getFullStackTrace(e));
            throw e;
        } finally {
            closeResultSet(resultSet);
            closeStatement(statement);
        }
        return schemaList;
    }

    /**
     * 获取所有表名称列表
     *
     * @param connection 数据库连接
     * @param schema     schema名也即数据库名
     * @return 所有表列表
     * @throws Throwable 异常
     */
    public static List<String> getTableNames(Connection connection, String schema) throws Throwable {
        if (connection == null) {
            return Collections.emptyList();
        }
        ResultSet resultSet = null;
        List<String> tableNameList = Collections.synchronizedList(new ArrayList<>(100));
        try {
            // 获取DatabaseMetaData元数据对象
            DatabaseMetaData metaData = connection.getMetaData();
            if (metaData == null) {
                return Collections.emptyList();
            }
            // 查询指定schema下的所有表信息
            resultSet = metaData.getTables(null, schema, null, new String[]{"TABLE"});
            while (resultSet.next()) {
                String tableName = resultSet.getString("TABLE_NAME").trim().toUpperCase();
                if (!tableNameList.contains(tableName)) {
                    tableNameList.add(tableName);
                }
            }
        } finally {
            closeResultSet(resultSet);
        }
        return tableNameList;
    }

    /**
     * 获取表对应的所有列
     *
     * @param connection 数据库连接
     * @param schema     schema名也即数据库名
     * @param tableName  表名
     * @return 表对应的所有列
     * @throws Throwable 异常
     */
    public static List<ColumnInfo> getColumnsByTableName(Connection connection, String schema, String tableName)
            throws Throwable {
        ResultSet resultSet = null;
        List<ColumnInfo> columnInfoList = Collections.synchronizedList(new ArrayList<>(100));
        try {
            // 获取DatabaseMetaData元数据对象
            DatabaseMetaData metaData = connection.getMetaData();
            // 查询指定表的所有列信息
            resultSet = metaData.getColumns(null, schema, tableName, null);
            ColumnInfo columnInfo;
            while (resultSet.next()) {
                String columnName = resultSet.getString("COLUMN_NAME").trim().toUpperCase();
                String columnType = resultSet.getString("TYPE_NAME");
                int columnLength = resultSet.getInt("COLUMN_SIZE");
                int decimalDigits = resultSet.getInt("DECIMAL_DIGITS");
                boolean isNullable = resultSet.getInt("NULLABLE") == DatabaseMetaData.columnNullable;
                String defaultValue = resultSet.getString("COLUMN_DEF");

                if (columnInfoList.stream().anyMatch(q -> q.getColumnName().equals(columnName)
                        && q.getOwnerName().equalsIgnoreCase(schema) && q.getTableName().equalsIgnoreCase(tableName))) {
                    continue;
                }

                columnInfo = new ColumnInfo();
                // 该列是否为主键列
                boolean isPrimayColumn = Boolean.FALSE;
                ResultSet rs = null;
                try {
                    rs = metaData.getPrimaryKeys(null, schema, tableName);
                    while (rs.next()) {
                        String pkColumnName = rs.getString("COLUMN_NAME");
                        if (pkColumnName.equalsIgnoreCase(columnName)) {
                            isPrimayColumn = true;
                            break;
                        }
                    }
                } finally {
                    closeResultSet(rs);
                }

                // 获取该列的索引名
                String indexName = "";
                try {
                    rs = metaData.getIndexInfo(null, schema, tableName, false, false);
                    while (rs.next()) {
                        String indexColumnName = rs.getString("COLUMN_NAME");
                        if (columnName.equalsIgnoreCase(indexColumnName)) {
                            indexName = rs.getString("INDEX_NAME").trim().toUpperCase();
                            break;
                        }
                    }
                } finally {
                    closeResultSet(rs);
                }

                // 约束名
                String constraintName = "";
                try {
                    rs = metaData.getImportedKeys(null, schema, tableName);
                    while (rs.next()) {
                        String fkColumnName = rs.getString("FKCOLUMN_NAME");
                        if (fkColumnName.equalsIgnoreCase(columnName)) {
                            constraintName = rs.getString("FK_NAME").trim().toUpperCase();
                            break;
                        }
                    }
                } finally {
                    closeResultSet(rs);
                }

                columnInfo.setOwnerName(schema.trim().toUpperCase());
                columnInfo.setTableName(tableName.trim().toUpperCase());
                columnInfo.setColumnName(columnName);
                columnInfo.setColumnType(columnType);
                columnInfo.setColumnLength(columnLength);
                columnInfo.setColumnPrecision(decimalDigits);
                columnInfo.setIsNullable(isNullable);
                columnInfo.setDefaultValue(defaultValue);
                columnInfo.setIsPrimayColumn(isPrimayColumn);
                columnInfo.setIndexName(indexName);
                columnInfo.setConstraintName(constraintName);
                columnInfoList.add(columnInfo);
            }
        } finally {
            closeResultSet(resultSet);
        }
        return columnInfoList;
    }

    /**
     * 根据索引名获取表名
     * @param conn db数据库连接
     * @param schema schema
     * @param index 索引名
     * @return 表名
     * @throws Throwable
     */
    public static String getTableNameByIndexName(Connection conn, String schema, String index) {
        String tableName = "";
        try {
            String sql = "SELECT T.TABNAME FROM SYSCAT.TABLES T JOIN SYSCAT.INDEXES I" +
                    " ON T.TABSCHEMA = I.TABSCHEMA AND T.TABNAME = I.TABNAME " +
                    " WHERE T.TABSCHEMA = ? AND I.INDNAME = ?";
            PreparedStatement preparedStatement = conn.prepareStatement(sql);
            preparedStatement.setString(1, schema.trim().toUpperCase());
            preparedStatement.setString(2, index.trim().toUpperCase());
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                tableName = resultSet.getString("TABNAME");
            }
        } catch (SQLException e) {
            log.error("getTableNameByIndexName error:{}", ExceptionUtils.getFullStackTrace(e));
        }
        return tableName;
    }

    /**
     * 获取所有索引
     *
     * @param connection 数据库连接
     * @param schema     schema名也即数据库名
     * @param tableName  表名
     * @return 所有索引列表
     * @throws Throwable 异常
     */
    public static List<IndexInfo> getIndexes(Connection connection, String schema, String tableName) throws Throwable {
        ResultSet resultSet = null;
        List<IndexInfo> indexList = Collections.synchronizedList(new ArrayList<>(100));
        try {
            // 获取DatabaseMetaData元数据对象
            DatabaseMetaData metaData = connection.getMetaData();
            resultSet = metaData.getIndexInfo(null, schema, tableName, false, false);
            IndexInfo indexInfo;
            while (resultSet.next()) {
                String indexName = resultSet.getString("INDEX_NAME");
                if (StringUtils.isEmpty(indexName)) {
                    continue;
                }
                indexName = indexName.trim().toUpperCase();
                String columnName = resultSet.getString("COLUMN_NAME");
                if (StringUtils.isNotEmpty(columnName)) {
                    columnName = columnName.trim().toUpperCase();
                }

                int type = resultSet.getShort("TYPE");
                String typeName;
                switch (type) {
                    case DatabaseMetaData.tableIndexStatistic:
                        typeName = "统计表的索引 ";
                        break;
                    case DatabaseMetaData.tableIndexClustered:
                        typeName = "聚集索引 ";
                        break;
                    case DatabaseMetaData.tableIndexHashed:
                        typeName = "散列索引 ";
                        break;
                    case DatabaseMetaData.tableIndexOther:
                    default:
                        typeName = "其他类型的索引";
                        break;
                }
                String finalIndexName = indexName;
                if (indexList.stream().anyMatch(q -> q.getIndexName().equals(finalIndexName)
                        && q.getOwnerName().equalsIgnoreCase(schema))) {
                    continue;
                }
                indexInfo = new IndexInfo();
                indexInfo.setIndexName(indexName);
                indexInfo.setOwnerName(schema.trim().toUpperCase());
                indexInfo.setTableName(tableName);
                indexInfo.getColumnList().add(columnName);
                indexInfo.setIndexType(typeName);
                indexList.add(indexInfo);
            }
        } finally {
            closeResultSet(resultSet);
        }
        return indexList;
    }

    /***
     * 从数据库中获取schema下的所有表
     * @return 表集合
     * @throws SQLException sql异常
     */
    public static Set<String> getSchemaTables(Connection connection, String schema) throws Throwable {
        Set<String> tables = new HashSet<>();
        Statement st = null;
        ResultSet rs = null;
        try {
            String sql = String.format("SELECT TABNAME FROM SYSCAT.TABLES WHERE TABSCHEMA = '%s';",
                    schema.trim().toUpperCase());
            st = connection.createStatement();
            rs = st.executeQuery(sql);
            while (rs.next()) {
                tables.add(rs.getString(1));
            }
        } catch (Throwable e) {
            throw e;
        } finally {
            closeStatement(st);
            closeResultSet(rs);
        }
        return tables;
    }

    /***
     * 判断explain function是否存在
     * @return true：存在；false：不存在
     * @throws SQLException sql异常
     */
    public static boolean isExistExplainFunction(Connection connection, String schema) throws Throwable {
        boolean result = false;
        Statement st = null;
        ResultSet rs = null;
        try {
            String sql = String.format("SELECT count(*) count FROM SYSCAT.ROUTINES WHERE ROUTINETYPE = 'F' " +
                            "AND ROUTINENAME = 'EXPLAIN_GET_MSGS' AND ROUTINESCHEMA = '%s';",
                    schema.trim().toUpperCase());
            st = connection.createStatement();
            rs = st.executeQuery(sql);
            if (rs != null && rs.next()) {
                result = rs.getInt(1) > 0;
            }
        } catch (Throwable e) {
            throw e;
        } finally {
            closeStatement(st);
            closeResultSet(rs);
        }
        return result;
    }

    public static boolean getFlag(Connection connection, String schemaName, String tableName, int type) {
        boolean flag = false;
        Statement st = null;
        ResultSet rs = null;
        String querySql;
        try {
            DatabaseMetaData metaData = connection.getMetaData();
            if (StringUtils.isEmpty(schemaName)) {
                schemaName = connection.getSchema();
            }
            switch (type) {
                case 1:
                    //是否存在表
                    rs = metaData.getTables(null, schemaName.toUpperCase(), tableName.toUpperCase(),
                            new String[]{"TABLE"});
                    while (rs.next()) {
                        flag = true;
                    }
                    break;
                case 2:
                    //是否存在视图
                    rs = metaData.getTables(null, schemaName.toUpperCase(), tableName.toUpperCase(),
                            new String[]{"VIEW"});
                    while (rs.next()) {
                        flag = true;
                    }
                    break;
                case 3:
                    //是否存在索引
                    querySql = String.format("SELECT * from syscat.indexes WHERE TABSCHEMA  = '%s' " +
                            "AND INDNAME = '%s';", schemaName.toUpperCase(), tableName.toUpperCase());
                    st = connection.createStatement();
                    rs = st.executeQuery(querySql);
                    while (rs.next()) {
                        flag = true;
                    }
                    break;
                case 4:
                    //是否存在序列
                    querySql = String.format("SELECT * FROM SYSCAT.SEQUENCES WHERE SEQSCHEMA ='%s' " +
                            "AND SEQNAME ='%s';", schemaName.toUpperCase(), tableName.toUpperCase());
                    st = connection.createStatement();
                    rs = st.executeQuery(querySql);
                    while (rs.next()) {
                        flag = true;
                    }
                    break;
                case 5:
                    //是否存在触发器
                    querySql = String.format("SELECT * FROM SYSCAT.TRIGGERS WHERE TRIGSCHEMA = '%s' " +
                            "AND TRIGNAME = '%s';", schemaName.toUpperCase(), tableName.toUpperCase());
                    st = connection.createStatement();
                    rs = st.executeQuery(querySql);
                    while (rs.next()) {
                        flag = true;
                    }
                    break;
                case 6:
                    //是否存在函数
                    querySql = String.format("SELECT * FROM SYSCAT.FUNCTIONS WHERE FUNCSCHEMA = '%s' " +
                            "AND FUNCNAME = '%s';", schemaName.toUpperCase(), tableName.toUpperCase());
                    st = connection.createStatement();
                    rs = st.executeQuery(querySql);
                    while (rs.next()) {
                        flag = true;
                    }
                    break;
                case 7:
                    //是否存在数据库
                    querySql = String.format("SELECT DISTINCT DB_NAME FROM " +
                            "TABLE(MON_GET_MEMORY_SET('DATABASE', NULL, -2)) WHERE DB_NAME = '%s';",
                            tableName.toUpperCase());
                    st = connection.createStatement();
                    rs = st.executeQuery(querySql);
                    while (rs.next()) {
                        flag = true;
                    }
                    break;
                case 8:
                    //是否存在存储过程
                    querySql = String.format("SELECT * from syscat.procedures WHERE procschema = '%s' " +
                            "and procname = '%s';", schemaName.toUpperCase(), tableName.toUpperCase());
                    st = connection.createStatement();
                    rs = st.executeQuery(querySql);
                    while (rs.next()) {
                        flag = true;
                    }
                    break;
                case 9:
                    //是否存在表空间
                    querySql = String.format("SELECT * FROM  SYSIBMADM.TBSP_UTILIZATION WHERE tbsp_name = '%s';",
                            tableName.toUpperCase());
                    st = connection.createStatement();
                    rs = st.executeQuery(querySql);
                    while (rs.next()) {
                        flag = true;
                    }
                    break;
                default:
                    break;
            }
        } catch (SQLException e) {
            log.error(ExceptionUtils.getFullStackTrace(e));
        } finally {
            closeStatement(st);
            closeResultSet(rs);
        }
        return flag;
    }

    /**
     * 获取列个数
     *
     * @param connection db连接
     * @param schemaName schema名称
     * @param tableName  表名
     * @return 索引个数
     */
    public static Integer getFieldCount(Connection connection, String schemaName, String tableName) {
        Statement st = null;
        ResultSet rs = null;
        String querySql;
        Integer indexCount = 0;
        try {
            if (StringUtils.isEmpty(schemaName)) {
                schemaName = connection.getSchema();
            }
            // 统计表存在多少列
            querySql = String.format("SELECT COLNAME FROM SYSCAT.COLUMNS WHERE TABSCHEMA = '%s' AND TABNAME = '%s';",
                    schemaName.toUpperCase(), tableName.toUpperCase());
            st = connection.createStatement();
            rs = st.executeQuery(querySql);
            while (rs.next()) {
                indexCount++;
            }
        } catch (SQLException e) {
            log.error(ExceptionUtils.getFullStackTrace(e));
        } finally {
            closeStatement(st);
            closeResultSet(rs);
        }
        return indexCount;
    }

    /**
     * 获取索引个数
     *
     * @param connection db连接
     * @param schemaName schema名称
     * @param tableName  表名
     * @return 索引个数
     */
    public static Integer getIndexCount(Connection connection, String schemaName, String tableName) {
        Statement st = null;
        ResultSet rs = null;
        String querySql;
        Integer indexCount = 0;
        try {
            if (StringUtils.isEmpty(schemaName)) {
                schemaName = connection.getSchema();
            }
            // 是否存在索引
            querySql = String.format("SELECT * from syscat.indexes WHERE TABSCHEMA  = '%s' AND TABNAME = '%s';",
                    schemaName.toUpperCase(), tableName.toUpperCase());
            st = connection.createStatement();
            rs = st.executeQuery(querySql);
            while (rs.next()) {
                indexCount++;
            }
        } catch (SQLException e) {
            log.error(ExceptionUtils.getFullStackTrace(e));
        } finally {
            closeStatement(st);
            closeResultSet(rs);
        }
        return indexCount;
    }

    /**
     * 获取表空间信息
     *
     * @param connection db连接
     * @param schemaName schema
     * @param tableName  表名
     * @param type       查询jdbc类型
     * @return 表空间名
     */
    public static String getTableSpace(Connection connection, String schemaName, String tableName, Integer type) {
        String flag = "";
        Statement st = null;
        ResultSet rs = null;
        String querySql;
        try {
            if (StringUtils.isEmpty(schemaName)) {
                schemaName = connection.getSchema();
            }
            switch (type) {
                case 1:
                    // 获取表的空间名称
                    querySql = String.format("SELECT TBSPACE FROM SYSCAT.TABLES WHERE  tabschema = '%s' " +
                            "AND tabname = '%s';", schemaName.toUpperCase(), tableName.toUpperCase());
                    st = connection.createStatement();
                    rs = st.executeQuery(querySql);
                    while (rs.next()) {
                        flag = rs.getString("TBSPACE");
                    }
                    break;
                case 2:
                    // 获取表的表空间大小
                    querySql = String.format("SELECT tbsp_total_size_kb from SYSIBMADM.TBSP_UTILIZATION " +
                            "WHERE tbsp_name = '%s';", tableName.toUpperCase());
                    st = connection.createStatement();
                    rs = st.executeQuery(querySql);
                    while (rs.next()) {
                        flag = rs.getString("tbsp_total_size_kb");
                    }
                    break;
                default:
                    break;
            }
        } catch (SQLException e) {
            log.error(ExceptionUtils.getFullStackTrace(e));
        } finally {
            closeStatement(st);
            closeResultSet(rs);
        }
        return flag;
    }

    private static Boolean checkSqlIsSelectCountStmt(String sql) {
        // check sql is SELECT COUNT and not SELECT ... INTO ...
        SQLStatement stmt = SQLUtils.parseSingleStatement(sql, RuleConstant.DB_TYPE);
        if (stmt instanceof SQLSelectStatement) {
            SQLSelect selectStmt = ((SQLSelectStatement) stmt).getSelect();
            SQLSelectQueryBlock query = selectStmt.getQueryBlock();
            List<SQLSelectItem> items = query.getSelectList();
            return items.size() == 1 && "count(*)".equals(items.get(0).toString()) && query.getInto() == null;
        }
        return false;
    }

    private static Integer getCount(Connection conn, String sql) {
        Statement statement = null;
        ResultSet resultSet = null;
        int count = 0;
        try {
            statement = conn.createStatement();
            resultSet = statement.executeQuery(sql);
            if (resultSet.next()) {
                count = resultSet.getInt(1);
                return count;
            }
        } catch (SQLException e) {
            log.error("getCount错误：{}", ExceptionUtils.getFullStackTrace(e));
            return count;
        } finally {
            closeStatement(statement);
            closeResultSet(resultSet);
        }
        return count;
    }

    public static Set<String> getIndexInfos(Connection connection, String tableSchema, String tableName) {
        Set<String> columns = new HashSet<>();
        Statement statement;
        ResultSet rs = null;
        try {
            if (StringUtils.isEmpty(tableSchema)) {
                tableSchema = connection.getSchema();
            }
            String querySql = String.format("SELECT * from syscat.indexes WHERE TABSCHEMA  = '%s' and TABNAME = '%s';",
                    tableSchema.toUpperCase(), tableName.toUpperCase());
            statement = connection.createStatement();
            rs = statement.executeQuery(querySql);
            while (rs.next()) {
                columns.add(rs.getString("COLNAMES"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResultSet(rs);
        }
        return columns;
    }

    /**
     * 是否全表扫描(通过执行计划)
     *
     * @param conn        数据库连接
     * @param tableSchema schema
     * @param query       sql
     * @return true：是；false:否
     */
    public static boolean isFullTableScanByExplain(Connection conn, String tableSchema, String query) {
        boolean result = false;
        AtomicInteger stmtNoGen = new AtomicInteger(Long.valueOf(System.currentTimeMillis() / 10000000L).intValue());
        ResultSet rs = null;
        try {
            if (StringUtils.isEmpty(tableSchema)) {
                tableSchema = conn.getSchema();
            }
            Integer stmtNo = stmtNoGen.incrementAndGet();
            String explainStmt = String.format(PT_EXPLAIN, stmtNo, query);
            PreparedStatement preparedStatement = null;
            try {
                cleanExplainTables(conn, stmtNo, tableSchema);
                preparedStatement = conn.prepareStatement(explainStmt);
                preparedStatement.execute();
                preparedStatement = conn.prepareStatement(String.format(SEL_STMT, tableSchema, tableSchema));
                preparedStatement.setInt(1, stmtNo);
                rs = preparedStatement.executeQuery();
                while (rs.next()) {
                    if (RuleConstant.TBSCAN.contains(rs.getString("OPERATOR_TYPE"))) {
                        result = true;
                    }
                }
                cleanExplainTables(conn, stmtNo, tableSchema);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            } finally {
                closeStatement(preparedStatement);
                closeResultSet(rs);
            }
        } catch (SQLException e) {
            log.error(ExceptionUtils.getFullStackTrace(e));
        } finally {
            closeResultSet(rs);
        }
        return result;
    }

    private static void closeResultSet(ResultSet rs) throws RuntimeException {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private static void closeStatement(Statement statement) throws RuntimeException {
        if (statement != null) {
            try {
                statement.close();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public static boolean getColumnType(Connection connection, Map<String, Map<String, String>> map,
                                        List<Map<String, String>> mapList) {
        boolean flag = false;
        Statement st = null;
        ResultSet rs = null;
        String querySql;
        ArrayList<Boolean> objectList = new ArrayList<>();
        try {
            st = connection.createStatement();
            for (Map<String, String> stringMap : mapList) {
                List<String> list = new ArrayList<>();
                String typeName = "";
                for (String key : stringMap.keySet()) {
                    String columnName = stringMap.get(key);
                    Map<String, String> newMap = map.get(key);
                    String schName;
                    if (newMap != null) {
                        for (String mapKey : newMap.keySet()) {
                            schName = newMap.get(mapKey);
                            if (StringUtils.isEmpty(schName)) {
                                schName = connection.getSchema();
                            }
                            querySql = String.format("SELECT * FROM syscat.columns WHERE tabschema = '%s' " +
                                            "and tabname = '%s' AND colname = '%s';", schName.toUpperCase(),
                                    mapKey.toUpperCase(), columnName.toUpperCase());
                            rs = st.executeQuery(querySql);
                            while (rs.next()) {
                                list.add(rs.getString("TYPENAME"));
                            }
                        }
                    } else {
                        typeName = columnName.toUpperCase();
                    }
                }
                if (StringUtils.isNotEmpty(typeName)) {
                    for (String name : list) {
                        if (!typeName.contains(name.toUpperCase())) {
                            flag = true;
                        }
                    }
                } else {
                    // 本身字段类型的校验 和 隐式类型转换后的校验
                    Boolean objects = implicitType(list, flag);
                    if (objects) {
                        objectList.add(objects);
                    }
                }
            }
            if (CollectionUtils.isNotEmpty(objectList)) {
                flag = true;
            }
        } catch (SQLException e) {
            log.error(ExceptionUtils.getFullStackTrace(e));
        } finally {
            closeResultSet(rs);
            closeStatement(st);
        }
        return flag;
    }

    private static Boolean implicitType(List<String> list, boolean flag) {
        List<String> stringList = new ArrayList<>();
        List<String> timeList = new ArrayList<>();
        List<String> floatList = new ArrayList<>();
        List<String> integerList = new ArrayList<>();
        for (String columnType : list) {
            // 字符串数据类型
            boolean stringType = columnType.matches(RuleConstant.HIDE_STRING);
            if (stringType) {
                stringList.add(columnType);
            }
            //日期数据类型
            boolean timeType = columnType.matches(RuleConstant.HIDE_TIME);
            if (timeType) {
                timeList.add(columnType);
            }
            //浮点数类型
            boolean floatType = columnType.matches(RuleConstant.HIDE_FLOAT);
            if (floatType) {
                floatList.add(columnType);
            }
            //整数数据类型
            boolean integerType = columnType.matches(RuleConstant.HIDE_INTEGER);
            if (integerType) {
                integerList.add(columnType);
            }
        }
        if (stringList.size() != RuleConstant.CONST_2 && timeList.size() != RuleConstant.CONST_2 &&
                floatList.size() != RuleConstant.CONST_2 && integerList.size() != RuleConstant.CONST_2) {
            flag = true;
        }
        return flag;
    }

    public static List<String> getPkListByCache(String table, String schema, Connection connection, String sessionId)
            throws Throwable {
        Map<String, Map<String, List<String>>> pkIdxMap =
                Db2PluginGrpcServer.sessionMap.get(sessionId).getSchemaTablePkIdxMap();
        Map<String, List<String>> pkMap = pkIdxMap.get(schema);
        List<String> pkList;
        if (pkMap == null) {
            pkList = getPkList(connection, schema, table);
            pkMap = new HashMap<>(10);
            pkMap.put(table, pkList);
            pkIdxMap.put(schema, pkMap);
        } else if (pkMap.get(table) == null) {
            pkList = getPkList(connection, schema, table);
            pkMap.put(table, pkList);
        }
        return pkMap.get(table);
    }

    public static String getIndexDDLByCache(Connection conn, String sessionID, String schema, String index)
            throws Throwable {
        Map<String, Map<String, String>> schemaIndexDDLMap =
                Db2PluginGrpcServer.sessionMap.get(sessionID).getSchemaIndexDDLMap();
        Map<String, String> indexMap = schemaIndexDDLMap.get(schema);
        if (indexMap == null) {
            String indexDDL = getIndexDDL(conn, sessionID, schema, index);
            indexMap = new HashMap<>();
            indexMap.put(index, indexDDL);
            schemaIndexDDLMap.put(schema, indexMap);
        } else if (indexMap.get(index) == null) {
            String indexDDL = getIndexDDL(conn, sessionID, schema, index);
            indexMap.put(index, indexDDL);
        }
        return indexMap.get(index);
    }

    public static String getTableDDLByCache(Connection conn, String sessionID, String schema, String table)
            throws Throwable {
        Map<String, Map<String, String>> tableDDLMap =
                Db2PluginGrpcServer.sessionMap.get(sessionID).getSchemaTableDDLMap();
        Map<String, String> tableMap = tableDDLMap.get(schema);
        if (tableMap == null) {
            String indexDDL = getTableDDL(conn, sessionID, schema, table);
            if (StringUtils.isNotEmpty(indexDDL)) {
                tableMap = new HashMap<>(100);
                tableMap.put(table, indexDDL);
                tableDDLMap.put(schema, tableMap);
            }
        } else if (tableMap.get(table) == null) {
            String indexDDL = getTableDDL(conn, sessionID, schema, table);
            if (StringUtils.isNotEmpty(indexDDL)) {
                tableMap.put(table, indexDDL);
            }
        }
        return tableMap == null ? "" : tableMap.get(table);
    }

    public static String getTableDDL(Connection conn, String sessionId, String schema, String table)
            throws Throwable {
        ResultSet rs = null;
        // 构造创建表语句
        StringBuilder tableDdl = new StringBuilder();
        try {
            if (StringUtils.isEmpty(schema)) {
                schema = Db2PluginGrpcServer.sessionMap.get(sessionId).getCurrentSchema();
            }
            // 获取指定表的元数据
            DatabaseMetaData metaData = conn.getMetaData();
            rs = metaData.getTables(null, schema, table, new String[]{"TABLE"});
            if (rs.next()) {
                tableDdl.append(String.format("CREATE TABLE %s.%s (", schema, table));
                // 获取该表的字段信息
                try (ResultSet columns = metaData.getColumns(null, schema, table, null)) {
                    while (columns.next()) {
                        String columnName = columns.getString("COLUMN_NAME");
                        String datatype = columns.getString("TYPE_NAME");
                        int size = columns.getInt("COLUMN_SIZE");
                        int digits = columns.getInt("DECIMAL_DIGITS");
                        boolean nullable = (columns.getInt("NULLABLE") == DatabaseMetaData.columnNullable);
                        int position = columns.getInt("ORDINAL_POSITION");
                        // 拼接字段信息
                        String column = columnName + " " + datatype;
                        if ("DECIMAL".equalsIgnoreCase(datatype) || "NUMERIC".equalsIgnoreCase(datatype)
                                || "int".equalsIgnoreCase(datatype) || "integer".equalsIgnoreCase(datatype)) {
                            // 如果是数值类型，不设置大小
                            if (!nullable) {
                                column += " NOT NULL";
                            }
                        } else {
                            // 如果不是数值类型，设置大小
                            column += "(" + size;
                            if ("DECIMAL".equalsIgnoreCase(datatype) || "NUMERIC".equalsIgnoreCase(datatype)) {
                                column += ", " + digits;
                            }
                            column += ")";
                            if (!nullable) {
                                column += " NOT NULL";
                            }
                        }
                        if (position > 1) {
                            column = ", " + column;
                        }
                        tableDdl.append(column);
                    }
                }
                // 获取该表的主键信息
                try (ResultSet pk = metaData.getPrimaryKeys(null, schema, table)) {
                    Set<String> pkNameSet = new HashSet<>();
                    StringBuilder pkColumnBuilder = new StringBuilder(200);
                    while (pk.next()) {
                        pkNameSet.add(pk.getString("PK_NAME"));
                        pkColumnBuilder.append(pk.getString("COLUMN_NAME")).append(", ");
                    }
                    String pkName = "";
                    Optional<String> first = pkNameSet.stream().findFirst();
                    if (first.isPresent()) {
                        pkName = first.get();
                    }
                    String pkColumn = StringUtils.removeEnd(pkColumnBuilder.toString(), ", ");
                    if (StringUtils.isNotEmpty(pkColumn)) {
                        String pkConstraint = String.format(", " + "CONSTRAINT %s PRIMARY KEY (%s)", pkName, pkColumn);
                        tableDdl.append(pkConstraint);
                    }
                }
                // 拼接结束语句
                tableDdl.append(");");
            }
        } catch (Throwable e) {
            throw e;
        } finally {
            closeResultSet(rs);
        }
        return tableDdl.toString();
    }

    private static String getIndexDDL(Connection conn, String sessionId, String schema, String index) throws Throwable {
        // 构造创建索引语句
        StringBuilder indexDdl = new StringBuilder();
        if (StringUtils.isEmpty(schema)) {
            schema = Db2PluginGrpcServer.sessionMap.get(sessionId).getCurrentSchema();
        }
        String sql = "SELECT T.TABNAME, I.COLNAMES, I.UNIQUERULE " +
                " FROM SYSCAT.TABLES T JOIN SYSCAT.INDEXES I" +
                " ON T.TABSCHEMA = I.TABSCHEMA AND T.TABNAME = I.TABNAME " +
                " WHERE T.TABSCHEMA = ? AND I.INDNAME = ?";
        PreparedStatement preparedStatement = conn.prepareStatement(sql);
        preparedStatement.setString(1, schema.trim().toUpperCase());
        preparedStatement.setString(2, index.trim().toUpperCase());
        ResultSet resultSet = preparedStatement.executeQuery();
        if (resultSet.next()) {
            String tableName = resultSet.getString("TABNAME");
            String columnName = resultSet.getString("COLNAMES");
            String isUniqueIndex = resultSet.getString("UNIQUERULE");
            if ("U".equalsIgnoreCase(isUniqueIndex)) {
                indexDdl.append(String.format("CREATE UNIQUE INDEX %s.%s ON %s.%s(", schema, index, schema, tableName));
            } else {
                indexDdl.append(String.format("CREATE INDEX %s.%s ON %s.%s(", schema, index, schema, tableName));
            }
            indexDdl.append(StringUtils.removeStart(columnName, "+").replaceAll("\\+", ", "));
            // 拼接结束语句
            indexDdl.append(");");
        }
        return indexDdl.toString();
    }

    private static List<String> getPkList(Connection conn, String schema, String table) throws Throwable {
        List<String> pkColumns = new ArrayList<>();
        ResultSet rs = null;
        try {
            DatabaseMetaData dbmd = conn.getMetaData();
            rs = dbmd.getPrimaryKeys(null, schema, table);
            while (rs.next()) {
                pkColumns.add(rs.getString("COLUMN_NAME").trim().toUpperCase());
            }
        } finally {
            closeResultSet(rs);
        }
        return pkColumns;
    }

    public static LinkedList<HashMap<String, String>> getRowRecordList(Connection conn, String schema, String table,
                                                                       String tableSourceAlias, SQLExpr whereCondition) throws SQLException {
        String selectSql = String.format("SELECT * FROM %s.%s", schema, table);
        if (null != tableSourceAlias) {
            selectSql += " " + tableSourceAlias;
        }
        if (null != whereCondition) {
            selectSql += " WHERE " + whereCondition;
        }
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        LinkedList<HashMap<String, String>> rowList = new LinkedList<>();
        try {
            statement = conn.prepareStatement(selectSql);
            resultSet = statement.executeQuery();
            while (resultSet.next()) {
                HashMap<String, String> row = new HashMap<>();
                int columnCount = resultSet.getMetaData().getColumnCount();
                for (int i = 1; i <= columnCount; i++) {
                    String columnName = resultSet.getMetaData().getColumnName(i);
                    String columnValue = resultSet.getString(columnName);
                    row.put(columnName, columnValue);
                }
                rowList.add(row);
            }
        } finally {
            closeStatement(statement);
            closeResultSet(resultSet);
        }
        return rowList;
    }

    public static List<String> getTableColumnListByCache(Connection conn, String sessionID, String schema, String table)
            throws SQLException {
        Map<String, Map<String, List<String>>> tableColMap =
                Db2PluginGrpcServer.sessionMap.get(sessionID).getSchemaTableColumnMap();
        Map<String, List<String>> tableMap = tableColMap.get(schema);
        List<String> colList;
        if (tableMap == null) {
            colList = getTableColumnList(conn, schema, table);
            tableMap = new HashMap<>(1000);
            tableMap.put(table, colList);
            tableColMap.put(schema, tableMap);
        } else if (tableMap.get(table) == null) {
            colList = getTableColumnList(conn, schema, table);
            tableMap.put(table, colList);
        }
        return tableMap.get(table);
    }

    private static List<String> getTableColumnList(Connection conn, String schema, String tableName)
            throws SQLException {
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            LinkedList<String> columnList = new LinkedList<>();
            String sql = "SELECT COLNAME FROM SYSCAT.COLUMNS WHERE TABSCHEMA = ? AND TABNAME = ?";
            statement = conn.prepareStatement(sql);
            statement.setString(1, schema);
            statement.setString(2, tableName);
            resultSet = statement.executeQuery();
            while (resultSet.next()) {
                columnList.add(resultSet.getString("COLNAME"));
            }
            return columnList;
        } finally {
            closeResultSet(resultSet);
            closeStatement(statement);
        }
    }

    public static boolean getFunction(Connection connection, String schemaName, String functionName) {
        boolean flag = false;
        Statement st = null;
        ResultSet rs = null;
        String querySql;
        try {
            if (StringUtils.isEmpty(schemaName)) {
                schemaName = connection.getSchema();
            }
            //是否存在序列
            querySql = String.format("SELECT * FROM SYSIBM.ROUTINES WHERE ROUTINE_TYPE = 'FUNCTION' " +
                            " AND ROUTINE_SCHEMA = '%s' AND ROUTINE_NAME = '%s';", schemaName.trim().toUpperCase(),
                    functionName.trim().toUpperCase());
            st = connection.createStatement();
            rs = st.executeQuery(querySql);
            while (rs.next()) {
                flag = true;
            }
        } catch (SQLException e) {
            log.error(ExceptionUtils.getFullStackTrace(e));
        } finally {
            closeStatement(st);
            closeResultSet(rs);
        }
        return flag;
    }

    public static String getSqlddl(Connection conn, String tableSchema, String tableName) throws SQLException {
        Statement statement = null;
        ResultSet resultSet = null;
        CallableStatement callableStatement = null;
        String ddl = "";
        try {
            String ddlSql = String.format("CALL SYSPROC.DB2LK_GENERATE_DDL('-e -x -td ; -t %s',?)", tableName);
            callableStatement = conn.prepareCall(ddlSql);
            callableStatement.setString(1, "?");
            callableStatement.execute();
            String opToken = callableStatement.getString(1);
            if (StringUtils.isNotEmpty(opToken)) {
                String querySql = String.format("SELECT OP_TOKEN,OBJ_SCHEMA,OBJ_NAME,OBJ_TYPE,SQL_OPERATION," +
                        "sql_stmt FROM SYSTOOLS.DB2LOOK_INFO WHERE OBJ_SCHEMA = '%s' and OBJ_NAME='%s' " +
                        "AND OP_TOKEN= %s order by OP_SEQUENCE ASC;",
                        tableSchema.toUpperCase(), tableName.toUpperCase(), opToken);
                statement = conn.createStatement();
                resultSet = statement.executeQuery(querySql);
                while (resultSet.next()) {
                    ddl += resultSet.getString("sql_stmt") + "\n";
                }
            }
        } catch (SQLException e) {
            throw e;
        } finally {
            if (resultSet != null) {
                resultSet.close();
            }
            if (statement != null) {
                statement.close();
            }
            if (callableStatement != null) {
                callableStatement.close();
            }
        }
        return ddl;
    }

    public static IndexesInfo getIndexesInfo(Connection conn, String tableSchema, String tableName)
            throws SQLException {
        TabularData.Builder tabularData = TabularData.newBuilder();
        Statement statement = null;
        ResultSet rs = null;
        try {
            String columnName = "COLUMN_NAME";
            String indexName = "INDNAME";
            String uniqueness = "UNIQUERULE";
            String iid = "IID";
            String indcard = "INDCARD";
            String nullkeys = "NULLKEYS";
            String indexType = "INDEXTYPE";
            String remarks = "REMARKS";
            // build head
            tabularData.addColumns(TabularDataHead.newBuilder().setName(columnName).setDesc("列名"));
            tabularData.addColumns(TabularDataHead.newBuilder().setName(indexName).setDesc("索引名"));
            tabularData.addColumns(TabularDataHead.newBuilder().setName(uniqueness).setDesc("唯一性"));
            tabularData.addColumns(TabularDataHead.newBuilder().setName(iid).setDesc("列序列"));
            tabularData.addColumns(TabularDataHead.newBuilder().setName(indcard).setDesc("基数"));
            tabularData.addColumns(TabularDataHead.newBuilder().setName(nullkeys).setDesc("是否可以为空"));
            tabularData.addColumns(TabularDataHead.newBuilder().setName(indexType).setDesc("索引类型"));
            tabularData.addColumns(TabularDataHead.newBuilder().setName(remarks).setDesc("备注"));

            String querySql = String.format("SELECT SUBSTR(COLNAMES ,2) AS COLUMN_NAME,* FROM syscat.INDEXES " +
                    "WHERE TABNAME  = '%s' with ur;", tableName.toUpperCase());
            statement = conn.createStatement();
            rs = statement.executeQuery(querySql);
            while (rs.next()) {
                TabularDataRows.Builder rows = TabularDataRows.newBuilder();
                // column name
                String vcolumnName = rs.getString(columnName);
                rows.addItems(vcolumnName != null ? vcolumnName : "-");
                String vIndexName = rs.getString(indexName);
                rows.addItems(vIndexName != null ? vIndexName : "-");
                String vUniqueness = rs.getString(uniqueness);
                rows.addItems("U".equals(vUniqueness) ? "YES" : "NO");
                String vIID = rs.getString(iid);
                rows.addItems(vIID != null ? vIID : "-");
                String vIndcard = rs.getString(indcard);
                rows.addItems(vIndcard != null ? vIndcard : "-");
                String vNullkeys = rs.getString(nullkeys);
                rows.addItems("Y".equals(vNullkeys) ? "YES" : "NO");
                String vIndexType = rs.getString(indexType);
                rows.addItems(vIndexType != null ? vIndexType : "-");
                String vRemarks = rs.getString(remarks);
                rows.addItems(vRemarks != null ? vRemarks : "-");
                tabularData.addRows(rows);
            }
        } catch (SQLException e) {
            throw e;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (statement != null) {
                statement.close();
            }
        }
        return IndexesInfo.newBuilder().setData(tabularData).build();
    }

    public static ColumnsInfo getColumnInfo(Connection conn, String tableSchema, String tableName) throws SQLException {
        Statement statement = null;
        ResultSet rs = null;

        TabularData.Builder tabularData = TabularData.newBuilder();
        String columnName = "COLNAME";
        String typeName = "TYPENAME";
        String columnSize = "LENGTH";
        String isNullable = "NULLS";
        String columnIndex = "KEYSEQ";
        String columnDef = "DEFAULT";
        String remarks = "REMARKS";

        // build head
        tabularData.addColumns(TabularDataHead.newBuilder().setName(columnName).setDesc("列名"));
        tabularData.addColumns(TabularDataHead.newBuilder().setName(typeName).setDesc("列类型"));
        tabularData.addColumns(TabularDataHead.newBuilder().setName(columnSize).setDesc("列长度"));
        tabularData.addColumns(TabularDataHead.newBuilder().setName(isNullable).setDesc("是否可以为空"));
        tabularData.addColumns(TabularDataHead.newBuilder().setName(columnIndex).setDesc("列索引"));
        tabularData.addColumns(TabularDataHead.newBuilder().setName(columnDef).setDesc("默认值"));
        tabularData.addColumns(TabularDataHead.newBuilder().setName(remarks).setDesc("列说明"));

        try {
            String querySql =
                    String.format("SELECT * FROM SYSCAT.COLUMNS T WHERE T.TABSCHEMA = '%s' AND T.TABNAME = '%s';",
                    tableSchema.toUpperCase(), tableName.toUpperCase());
            statement = conn.createStatement();
            rs = statement.executeQuery(querySql);
            while (rs.next()) {
                TabularDataRows.Builder rows = TabularDataRows.newBuilder();
                // column name
                String vColumnName = rs.getString(columnName);
                rows.addItems(vColumnName != null ? vColumnName : "-");
                // column type
                String vColumnType = rs.getString(typeName);
                rows.addItems(vColumnType != null ? vColumnType : "?");
                //columnSize
                String vColumnSize = rs.getString(columnSize);
                rows.addItems(vColumnSize != null ? vColumnSize : "");
                // isNullable
                String nullable = rs.getString(isNullable);
                rows.addItems(nullable != null ? nullable : "-");
                // columnIndex
                String vColumnIndex = rs.getString(columnIndex);
                rows.addItems(vColumnIndex != null ? "PRI" : "-");
                // columnDef
                String vColumnDef = rs.getString(columnDef);
                rows.addItems(vColumnDef != null ? vColumnDef : "");
                // remarks
                String vRemarks = rs.getString(remarks);
                rows.addItems(vRemarks != null ? vRemarks : "");
                tabularData.addRows(rows);
            }
        } catch (SQLException e) {
            throw e;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (statement != null) {
                statement.close();
            }
        }
        return ColumnsInfo.newBuilder().setData(tabularData).build();
    }

    public static List<Table> extractTableFromSQL(String sql, String currentSchema) {
        List<Table> tables = new ArrayList<>();

        SQLStatement stmt = SQLUtils.parseSingleStatement(sql, RuleConstant.DB_TYPE);
        TableVisitor visitor = new TableVisitor();
        stmt.accept(visitor);
        List<SQLExprTableSource> tablesSources = visitor.getTables();

        for (SQLExprTableSource tableSource : tablesSources) {
            if (tableSource == null) {
                continue;
            }
            //  获取表名
            String tableName = normalizeName(tableSource.getTableName());
            //  获取库名
            String schemaName = normalizeName((tableSource.getSchema()));

            Table table = Table.newBuilder().setName(tableName).setSchema(
                    StringUtils.isNotEmpty(schemaName) ? schemaName : currentSchema).build();

            if (!tables.stream().anyMatch(t -> t.equals(table))) {
                tables.add(table);
            }
        }
        return tables;
    }

    public static String normalizeName(String name) {
        if (name == null) {
            return null;
        } else {
            if (name.length() > 2) {
                char c0 = name.charAt(0);
                char x0 = name.charAt(name.length() - 1);
                if (c0 == '"' && x0 == '"') {
                    return name.substring(1, name.length() - 1);
                }
            }
            return name.toUpperCase();
        }
    }

    private static class TableVisitor extends DB2ASTVisitorAdapter {

        private final List<SQLExprTableSource> tables = new ArrayList<>();

        @Override
        public boolean visit(DB2SelectQueryBlock x) {
            tables.add(x.getInto());
            return super.visit(x);
        }

        @Override
        public boolean visit(SQLExprTableSource x) {
            tables.add(x);
            return super.visit(x);
        }

        public List<SQLExprTableSource> getTables() {
            return tables;
        }
    }

    private static List getPlanNodes(ExplainNode rootNode, List<ExplainNode> list) {
        if (rootNode instanceof ExplainOperator) {
            list.add(rootNode);
            Collection<ExplainNode> nested = rootNode.getNested();
            if (nested.size() != 0) {
                for (ExplainNode node : nested) {
                    if (node instanceof ExplainObject) {
                        list.add(node);
                    } else {
                        getPlanNodes(node, list);
                    }
                }
            }
        }
        return list;
    }

    public static String safeGetStringTrimmed(ResultSet dbResult, String columnName) {
        try {
            final String value = dbResult.getString(columnName);
            if (value != null && !value.isEmpty()) {
                return value.trim();
            } else {
                return value;
            }
        } catch (SQLException e) {
            return null;
        }
    }

    public static Timestamp safeGetTimestamp(ResultSet dbResult, String columnName) {
        try {
            return dbResult.getTimestamp(columnName);
        } catch (SQLException e) {
            return null;
        }
    }

    public static Integer safeGetInteger(ResultSet dbResult, String columnName) {
        try {
            final int result = dbResult.getInt(columnName);
            if (dbResult.wasNull()) {
                return null;
            } else {
                return result;
            }
        } catch (SQLException e) {
            return null;
        }
    }

    public static double safeGetDouble(ResultSet dbResult, String columnName) {
        try {
            return dbResult.getDouble(columnName);
        } catch (SQLException e) {
            return 0.0;
        }
    }

    public static String safeGetString(ResultSet dbResult, String columnName) {
        try {
            return dbResult.getString(columnName);
        } catch (SQLException e) {
            return null;
        }
    }

    public static long safeGetLong(ResultSet dbResult, String columnName) {
        try {
            return dbResult.getLong(columnName);
        } catch (SQLException e) {
            return 0;
        }
    }
}
