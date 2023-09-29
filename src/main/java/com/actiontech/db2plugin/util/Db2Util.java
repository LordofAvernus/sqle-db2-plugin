package com.actiontech.db2plugin.util;

import com.actiontech.db2plugin.bean.ExplainRecord;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.context.ColumnInfo;
import com.actiontech.db2plugin.context.IndexInfo;
import com.actiontech.db2plugin.context.TableInfo;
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
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.exception.ExceptionUtils;

import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 获取数据库链接类
 *
 * @author zhsy
 * @Date 2023-03-01
 */
@Slf4j
public class Db2Util {

    /**
     * 执行计划表
     */
    private static final List<String> EXPLAIN_TABLE_LIST = Arrays.asList("ADVISE_INDEX", "ADVISE_INSTANCE", "ADVISE_MQT",
            "ADVISE_PARTITION", "ADVISE_TABLE", "ADVISE_WORKLOAD", "EXPLAIN_ACTUALS",
            "EXPLAIN_ARGUMENT", "EXPLAIN_DIAGNOSTIC", "EXPLAIN_DIAGNOSTIC_DATA", "EXPLAIN_INSTANCE",
            "EXPLAIN_OBJECT", "EXPLAIN_OPERATOR", "EXPLAIN_PREDICATE", "EXPLAIN_STATEMENT",
            "EXPLAIN_STREAM", "OBJECT_METRICS");
    /**
     * 执行计划函数
     */
    private static final String EXPLAIN_FUNCTION = "EXPLAIN_GET_MSGS";

    /**
     * 执行计划方法
     *
     * @param sql        sql
     * @param conn       数据库连接
     * @param userSchema 用户schema
     * @return 执行记录列表
     */
    public static List<ExplainRecord> explainPlan(String sql, Connection conn, String userSchema) throws Throwable {
        List<ExplainRecord> resultList = new ArrayList<>();
        // 创建执行计划表
        createExplainTables(conn, userSchema);

        ExplainAnalyser analyser = new ExplainAnalyser(sql, userSchema);
        analyser.explain(conn);
        ExplainStatement explainStatement = analyser.getExplainStatement();
        if (explainStatement == null) {
            return resultList;
        }
        ExplainNode rootNode = explainStatement.getRootNode();
        List<ExplainNode> list = new ArrayList<>();
        List<ExplainNode> planNodes = getPlanNodes(rootNode, list);
        planNodes.forEach(x -> {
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
        return resultList;
    }

    /**
     * 创建执行计划表
     *
     * @param conn db2连接
     */
    private static void createExplainTables(Connection conn, String userSchema) throws Throwable {
        Set<String> schemaTables = Db2Util.getSchemaTables(conn, userSchema);
        // 数据库中不存在的表集合
        Set<String> notExistInDbTableSet = new HashSet<>();
        for (String tableName : EXPLAIN_TABLE_LIST) {
            if (CollectionUtils.isNotEmpty(schemaTables) &&
                    schemaTables.stream().noneMatch(q -> q.equalsIgnoreCase(tableName))) {
                notExistInDbTableSet.add(tableName);
            }
        }
        boolean existExplainFunction = isExistExplainFunction(conn, userSchema);
        // 如果执行计划表和函数不存在，则先执行删除
        if (CollectionUtils.isNotEmpty(notExistInDbTableSet) || !existExplainFunction) {
            List<String> delTableNameList = new ArrayList<>();
            for (String tableName : EXPLAIN_TABLE_LIST) {
                if (CollectionUtils.isNotEmpty(schemaTables) &&
                        schemaTables.stream().anyMatch(q -> q.equalsIgnoreCase(tableName))) {
                    delTableNameList.add(tableName);
                }
            }
            deleteExplainTables(conn, userSchema, delTableNameList);
            // 删除explain函数
            if (existExplainFunction) {
                deleteExplainFunction(conn, userSchema);
            }
            // 调用执行计划存储过程创建执行计划表、索引、自定义函数
            callExplainProcedure(conn, userSchema);
        }
    }

    /**
     * 执行计划存储过程创建执行计划表、索引、自定义函数
     *
     * @param conn       db数据库连接
     * @param userSchema 用户schema
     */
    private static void callExplainProcedure(Connection conn, String userSchema) throws SQLException {
        // 创建执行计划表
        try (CallableStatement callableStatement
                     = conn.prepareCall(String.format("{CALL SYSPROC.SYSINSTALLOBJECTS('EXPLAIN', 'C', NULL, ?)}"))) {
            // 执行存储过程创建执行计划表及索引
            callableStatement.setString(1, userSchema);
            callableStatement.execute();
        }
    }

    /**
     * 删除执行计划表
     *
     * @param conn             db数据库连接
     * @param delTableNameList 待删除表名列表
     * @param userSchema       用户schema
     */
    private static void deleteExplainTables(Connection conn, String userSchema, List<String> delTableNameList)
            throws Throwable {
        try (Statement stmt = conn.createStatement()) {
            for (String tableName : delTableNameList) {
                String sql = String.format("DROP TABLE %s.%s", userSchema, tableName);
                stmt.addBatch(sql);
            }
            // 批量提交
            stmt.executeBatch();
        }
    }

    /**
     * 删除执行计划function
     *
     * @param conn       db数据库连接
     * @param userSchema 用户schema
     */
    private static void deleteExplainFunction(Connection conn, String userSchema) throws Throwable {
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(String.format("DROP FUNCTION %s.%s", userSchema, EXPLAIN_FUNCTION));
        }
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
            String userSchema = Db2PluginGrpcServer.sessionMap.get(sessionId).getUserSchema();
            explainPlanRecords = explainPlan(sql, conn, userSchema);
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
            System.err.println("create db2 connection failed:" + ExceptionUtils.getFullStackTrace(e));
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

    public static Integer estimateUpdateStmtAffectRows(Connection conn, SQLUpdateStatement stmt)
            throws SqlNotSupportException {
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

    public static Integer estimateSelectStmtAffectRows(Connection conn, SQLSelect stmt) throws SqlNotSupportException {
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

                // 唯一索引, key:columnName,value:索引名
                Map<String,String> uniqueMap = new HashMap<>(20);
                // 获取该列的索引名
                String indexName = "";
                try {
                    rs = metaData.getIndexInfo(null, schema, tableName, false, false);
                    while (rs.next()) {
                        String indexColumnName = rs.getString("COLUMN_NAME");
                        boolean isUnique = !rs.getBoolean("NON_UNIQUE");
                        if (columnName.equalsIgnoreCase(indexColumnName)) {
                            indexName = rs.getString("INDEX_NAME").trim().toUpperCase();
                            if (isUnique && !uniqueMap.containsKey(indexColumnName.trim().toUpperCase())) {
                                uniqueMap.put(indexColumnName.trim().toUpperCase(), indexName);
                            }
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
                columnInfo.setColumnLength(columnLength);
                columnInfo.setColumnPrecision(decimalDigits);
                String columnTypeStr = "";
                if ("varchar".equalsIgnoreCase(columnType) || "long varchar".equalsIgnoreCase(columnType)
                        || "clob".equalsIgnoreCase(columnType)) {
                    columnTypeStr = columnType + "(" + columnLength + ")";
                    if (StringUtils.isNotEmpty(defaultValue)) {
                        columnInfo.setDefaultValue("'" + defaultValue + "'");
                    }
                } else if ("decimal".equalsIgnoreCase(columnType)) {
                    columnTypeStr = columnType + "(" + columnLength + "," + decimalDigits + ")";
                    if (StringUtils.isNotEmpty(defaultValue)) {
                        columnInfo.setDefaultValue(defaultValue);
                    }
                } else {
                    columnTypeStr = columnType;
                    if (StringUtils.isNotEmpty(defaultValue)) {
                        columnInfo.setDefaultValue(defaultValue);
                    }
                }
                columnInfo.setColumnType(columnTypeStr);
                columnInfo.setIsNullable(isNullable);
                columnInfo.setIsPrimaryColumn(isPrimayColumn);
                columnInfo.setIsUnique(uniqueMap.containsKey(columnName));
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
     *
     * @param conn   db数据库连接
     * @param schema schema
     * @param index  索引名
     * @return 表名
     */
    public static String getTableNameByIndexName(Connection conn, String schema, String index) {
        String tableName = "";
        try {
            String sql = String.format("SELECT T.TABNAME FROM SYSCAT.TABLES T JOIN SYSCAT.INDEXES I" +
                    " ON T.TABSCHEMA = I.TABSCHEMA AND T.TABNAME = I.TABNAME " +
                    " WHERE T.TABSCHEMA = ? AND I.INDNAME = ?");
            PreparedStatement preparedStatement = conn.prepareStatement(sql);
            preparedStatement.setString(1, schema.trim().toUpperCase());
            preparedStatement.setString(2, index.trim().toUpperCase());
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                tableName = resultSet.getString("TABNAME");
            }
        } catch (SQLException e) {
            System.err.println("getTableNameByIndexName error:" + ExceptionUtils.getFullStackTrace(e));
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
            Map<String, List<String>> indexColumnsMap = new HashMap<>();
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

                if (indexColumnsMap.containsKey(indexName)) {
                    indexColumnsMap.get(indexName).add(columnName);
                } else {
                    List<String> columns = new ArrayList<>();
                    columns.add(columnName);
                    indexColumnsMap.put(indexName, columns);
                }
            }

            if (MapUtils.isEmpty(indexColumnsMap)) {
                return indexList;
            }

            for (Map.Entry<String, List<String>> map : indexColumnsMap.entrySet()) {
                String finalIndexName = map.getKey();
                if (indexList.stream().anyMatch(q -> q.getIndexName().equals(finalIndexName)
                        && q.getOwnerName().equalsIgnoreCase(schema))) {
                    continue;
                }
                indexInfo = new IndexInfo();
                indexInfo.setIndexName(finalIndexName);
                indexInfo.setOwnerName(schema.trim().toUpperCase());
                indexInfo.setTableName(tableName);
                indexInfo.getColumnList().addAll(map.getValue());
                indexList.add(indexInfo);
            }
        } finally {
            closeResultSet(resultSet);
        }
        return indexList;
    }

    /***
     * 从数据库中获取所有schema
     * @return schema集合
     * @throws SQLException sql异常
     */
    public static Set<String> getSchemas(Connection connection) throws Throwable {
        Set<String> schemaSet = new HashSet<>();
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            String sql = "SELECT NAME FROM SYSIBM.SYSSCHEMATA WHERE NAME NOT LIKE ? AND NAME NOT LIKE ? " +
                         "AND NAME NOT IN(?, ?)";
            st = connection.prepareStatement(sql);
            st.setString(1, "SYS%");
            st.setString(2, "SYSC%");
            st.setString(3, "NULLID");
            st.setString(4, "SQLJ");
            rs = st.executeQuery();
            while (rs.next()) {
                schemaSet.add(rs.getString(1).trim());
            }
        } finally {
            closeStatement(st);
            closeResultSet(rs);
        }
        return schemaSet;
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
        PreparedStatement preparedStatement = null;
        ResultSet rs = null;
        try {
            String sql = String.format("SELECT count(*) count FROM SYSCAT.ROUTINES WHERE ROUTINETYPE = 'F' " +
                    "AND ROUTINENAME = ? AND ROUTINESCHEMA = ?");
            preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setString(1, EXPLAIN_FUNCTION);
            preparedStatement.setString(2, schema.trim().toUpperCase());
            rs = preparedStatement.executeQuery();
            if (rs != null && rs.next()) {
                result = rs.getInt(1) > 0;
            }
        } finally {
            closeStatement(preparedStatement);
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
            System.err.println(ExceptionUtils.getFullStackTrace(e));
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
     * @param schema schema名称
     * @param tableName  表名
     * @return 索引个数
     */
    public static Integer getColumnCount(String sessionId, Connection connection, String schema, String tableName) {
        Statement st = null;
        ResultSet rs = null;
        String querySql;
        Integer indexCount = 0;
        try {
            if (StringUtils.isEmpty(schema)) {
                schema = connection.getSchema().trim();
            }
            if (Db2PluginGrpcServer.sessionMap.get(sessionId).getContext() != null &&
                    Db2PluginGrpcServer.sessionMap.get(sessionId).getContext().get().getSchemas() != null &&
                    Db2PluginGrpcServer.sessionMap.get(sessionId).getContext().get().getSchemas().containsKey(schema)) {
                // 从context中获取表对应的列个数
                List<TableInfo> tableInfoList = Db2PluginGrpcServer.sessionMap.get(sessionId).getContext().get()
                        .getSchemas().get(schema).getTableInfoList();
                if (CollectionUtils.isNotEmpty(tableInfoList)
                        && tableInfoList.stream().anyMatch(q->q.getTableName().equalsIgnoreCase(tableName))) {
                    List<TableInfo> tableList = tableInfoList.stream()
                            .filter(q -> q.getTableName().equalsIgnoreCase(tableName)).collect(Collectors.toList());
                    int columnSize = tableList.get(0).getColumnInfoList().size();
                    if (columnSize > 0) {
                        return columnSize;
                    }
                }
            }
            // 统计表存在多少列
            querySql = String.format("SELECT COLNAME FROM SYSCAT.COLUMNS WHERE TABSCHEMA = '%s' AND TABNAME = '%s';",
                    schema.trim().toUpperCase(), tableName.trim().toUpperCase());
            st = connection.createStatement();
            rs = st.executeQuery(querySql);
            while (rs.next()) {
                indexCount++;
            }
        } catch (SQLException e) {
            System.err.println(ExceptionUtils.getFullStackTrace(e));
        } finally {
            closeStatement(st);
            closeResultSet(rs);
        }
        return indexCount;
    }

    /**
     * 获取索引个数
     *
     * @param sessionId 会话id
     * @param connection db连接
     * @param schema schema名称
     * @param tableName  表名
     * @return 索引个数
     */
    public static int getIndexCount(String sessionId, Connection connection, String schema, String tableName) {
        Statement st = null;
        ResultSet rs = null;
        String querySql;
        int indexCount = 0;
        try {
            if (StringUtils.isEmpty(schema)) {
                schema = connection.getSchema().trim();
            }
            if (Db2PluginGrpcServer.sessionMap.get(sessionId).getContext() != null &&
                    Db2PluginGrpcServer.sessionMap.get(sessionId).getContext().get().getSchemas() != null &&
                    Db2PluginGrpcServer.sessionMap.get(sessionId).getContext().get().getSchemas().containsKey(schema)) {
                // 从context中获取索引个数
                List<IndexInfo> indexInfoList = Db2PluginGrpcServer.sessionMap.get(sessionId).getContext().get()
                        .getSchemas().get(schema).getIndexInfoList();
                if (CollectionUtils.isNotEmpty(indexInfoList)
                        && indexInfoList.stream().anyMatch(q->q.getTableName().equalsIgnoreCase(tableName))) {
                    List<IndexInfo> indexList = indexInfoList.stream()
                            .filter(q -> q.getTableName().equalsIgnoreCase(tableName)).collect(Collectors.toList());
                    int indexSize = indexList.size();
                    if (indexSize > 0) {
                        return indexSize;
                    }
                }
            }
            // 是否存在索引
            querySql = String.format("SELECT * from syscat.indexes WHERE TABSCHEMA  = '%s' AND TABNAME = '%s';",
                    schema.toUpperCase(), tableName.toUpperCase());
            st = connection.createStatement();
            rs = st.executeQuery(querySql);
            while (rs.next()) {
                indexCount++;
            }
        } catch (SQLException e) {
            System.err.println(ExceptionUtils.getFullStackTrace(e));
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
     * @return 表空间名
     */
    public static String getTableSize(Connection connection, String schemaName, String tableName) {
        String flag = "";
        PreparedStatement preparedStatement = null;
        ResultSet rs = null;
        String querySql;
        try {
            if (StringUtils.isEmpty(schemaName)) {
                schemaName = connection.getSchema();
            }
            // 获取表大小
            querySql = String.format("SELECT SUM(DATA_OBJECT_P_SIZE) + SUM(INDEX_OBJECT_P_SIZE) + " +
                            "SUM(LONG_OBJECT_P_SIZE) + SUM(LOB_OBJECT_P_SIZE) + SUM(XML_OBJECT_P_SIZE) AS DATA_SIZE" +
                            " FROM SYSIBMADM.ADMINTABINFO WHERE TABSCHEMA = ? AND TABNAME = ?;");
            preparedStatement = connection.prepareStatement(querySql);
            preparedStatement.setString(1, schemaName.trim().toUpperCase());
            preparedStatement.setString(2, tableName.trim().toUpperCase());
            rs = preparedStatement.executeQuery();
            while (rs.next()) {
                flag = rs.getString("DATA_SIZE");
            }
        } catch (SQLException e) {
            System.err.println(ExceptionUtils.getFullStackTrace(e));
        } finally {
            closeStatement(preparedStatement);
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
            if (resultSet != null && resultSet.next()) {
                count = resultSet.getInt(1);
                return count;
            }
        } catch (SQLException e) {
            System.err.println("getCount错误" + ExceptionUtils.getFullStackTrace(e));
            return count;
        } finally {
            closeStatement(statement);
            closeResultSet(resultSet);
        }
        return count;
    }

    public static Set<String> getIndexInfos(String sessionId, Connection connection, String schema, String tableName) {
        Set<String> columns = new HashSet<>();
        Statement statement;
        ResultSet rs = null;
        try {
            if (StringUtils.isEmpty(schema)) {
                schema = connection.getSchema().trim();
            }
            if (Db2PluginGrpcServer.sessionMap.get(sessionId).getContext() != null &&
                    Db2PluginGrpcServer.sessionMap.get(sessionId).getContext().get().getSchemas() != null &&
                    Db2PluginGrpcServer.sessionMap.get(sessionId).getContext().get().getSchemas().containsKey(schema)) {
                // 从context中获取索引个数
                List<IndexInfo> indexInfoList = Db2PluginGrpcServer.sessionMap.get(sessionId).getContext().get()
                        .getSchemas().get(schema).getIndexInfoList();
                if (CollectionUtils.isNotEmpty(indexInfoList)
                        && indexInfoList.stream().anyMatch(q->q.getTableName().equalsIgnoreCase(tableName))) {
                    List<IndexInfo> indexList = indexInfoList.stream()
                            .filter(q -> q.getTableName().equalsIgnoreCase(tableName)).collect(Collectors.toList());
                    StringBuilder builder;
                    List<String> columnList;
                    for (IndexInfo indexInfo : indexList) {
                        columnList = indexInfo.getColumnList();
                        builder = new StringBuilder(200);
                        for (String columnName : columnList) {
                            builder.append("+").append(columnName.toUpperCase());
                        }
                        columns.add(builder.toString());
                    }
                }
                if (CollectionUtils.isNotEmpty(columns)) {
                    return columns;
                }
            }
            String querySql = String.format("SELECT * from syscat.indexes WHERE TABSCHEMA  = '%s' and TABNAME = '%s';",
                    schema.toUpperCase(), tableName.toUpperCase());
            statement = connection.createStatement();
            rs = statement.executeQuery(querySql);
            while (rs.next()) {
                columns.add(rs.getString("COLNAMES"));
            }
        } catch (SQLException e) {
            System.err.println("getIndexInfos异常：" + ExceptionUtils.getFullStackTrace(e));
        } finally {
            closeResultSet(rs);
        }
        return columns;
    }

    /**
     * 是否全表扫描(通过执行计划)
     *
     * @param conn       数据库连接
     * @param userSchema 用户schema
     * @param query      sql
     * @return true：是；false:否
     */
    public static boolean isFullTableScanByExplain(Connection conn, String userSchema, String query) {
        boolean result = false;
        try {
            List<ExplainRecord> explainRecords = explainPlan(query, conn, userSchema);
            for (ExplainRecord ex : explainRecords) {
                if (RuleConstant.TBSCAN.equalsIgnoreCase(ex.operator)) {
                    result = true;
                    break;
                }
            }
        } catch (Throwable e) {
            System.err.println(ExceptionUtils.getFullStackTrace(e));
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

    private static void callableStatement(CallableStatement statement) throws RuntimeException {
        if (statement != null) {
            try {
                statement.close();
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
                            break;
                        }
                    }
                } else {
                    Boolean objects;
                    // 当表字段不存在情况下 不进入规则
                    if (list.size() != RuleConstant.CONST_2) {
                        objects = false;
                    } else {
                        // 本身字段类型的校验 和 隐式类型转换后的校验
                        objects = implicitType(list, flag);
                    }
                    if (objects) {
                        objectList.add(objects);
                    }
                }
            }
            if (CollectionUtils.isNotEmpty(objectList)) {
                flag = true;
            }
        } catch (SQLException e) {
            System.err.println(ExceptionUtils.getFullStackTrace(e));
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
            indexMap = new HashMap<>(20);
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
        String sql = String.format("SELECT T.TABNAME, I.COLNAMES, I.UNIQUERULE " +
                " FROM SYSCAT.TABLES T JOIN SYSCAT.INDEXES I" +
                " ON T.TABSCHEMA = I.TABSCHEMA AND T.TABNAME = I.TABNAME " +
                " WHERE T.TABSCHEMA = ? AND I.INDNAME = ?");
        PreparedStatement preparedStatement = conn.prepareStatement(sql);
        preparedStatement.setString(1, schema.trim().toUpperCase());
        preparedStatement.setString(2, index.trim().toUpperCase());
        ResultSet resultSet = preparedStatement.executeQuery();
        if (resultSet.next()) {
            String tableName = resultSet.getString("TABNAME");
            String columnName = resultSet.getString("COLNAMES");
            String isUniqueIndex = resultSet.getString("UNIQUERULE");
            if (RuleConstant.INDEX_TYPE_UNIQUE.equalsIgnoreCase(isUniqueIndex)) {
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
                                                                       String tableSourceAlias, SQLExpr whereCondition)
            throws SQLException {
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
                HashMap<String, String> row = new LinkedHashMap<>(1000);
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
            String sql = String.format("SELECT COLNAME FROM SYSCAT.COLUMNS WHERE TABSCHEMA = ? AND TABNAME = ?");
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

    public static String getSqlDdl(Connection conn, String tableSchema, String tableName) throws SQLException {
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        CallableStatement callableStatement = null;
        StringBuilder ddl = new StringBuilder(200);
        try {
            String ddlSql = String.format("CALL SYSPROC.DB2LK_GENERATE_DDL('-e -x -td ; -t %s',?)", tableName);
            callableStatement = conn.prepareCall(ddlSql);
            callableStatement.setString(1, "?");
            callableStatement.execute();
            String opToken = callableStatement.getString(1);
            if (StringUtils.isNotEmpty(opToken)) {
                String querySql = String.format("SELECT OP_TOKEN,OBJ_SCHEMA,OBJ_NAME,OBJ_TYPE,SQL_OPERATION," +
                                "sql_stmt FROM SYSTOOLS.DB2LOOK_INFO WHERE OBJ_SCHEMA = ? and OBJ_NAME = ? " +
                                "AND OP_TOKEN= ? order by OP_SEQUENCE ASC;");
                statement = conn.prepareStatement(querySql);
                statement.setString(1, tableSchema.toUpperCase());
                statement.setString(2, tableName.toUpperCase());
                statement.setString(3, opToken);
                resultSet = statement.executeQuery();
                while (resultSet.next()) {
                    ddl.append(resultSet.getString("sql_stmt")).append("\n");
                }
            }
        } finally {
            closeResultSet(resultSet);
            closeStatement(statement);
            callableStatement(callableStatement);
        }
        return ddl.toString();
    }

    public static IndexesInfo getIndexesInfo(Connection conn, String tableSchema, String tableName)
            throws SQLException {
        TabularData.Builder tabularData = TabularData.newBuilder();
        PreparedStatement statement = null;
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
                    "WHERE TABSCHEMA = ? AND TABNAME  = ? with ur;");
            statement = conn.prepareStatement(querySql);
            statement.setString(1, tableSchema.trim().toUpperCase());
            statement.setString(2, tableName.trim().toUpperCase());
            rs = statement.executeQuery();
            while (rs.next()) {
                TabularDataRows.Builder rows = TabularDataRows.newBuilder();
                // column name
                String vColumnName = rs.getString(columnName);
                rows.addItems(vColumnName != null ? vColumnName : "-");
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
                rows.addItems(vIndexType != null ? vIndexType.trim() : "-");
                String vRemarks = rs.getString(remarks);
                rows.addItems(vRemarks != null ? vRemarks : "-");
                tabularData.addRows(rows);
            }
            if (CollectionUtils.isEmpty(tabularData.getRowsList())) {
                tabularData = TabularData.newBuilder();
            }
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
        PreparedStatement statement = null;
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
            String querySql = String.format("SELECT * FROM SYSCAT.COLUMNS T WHERE T.TABSCHEMA = ? AND T.TABNAME = ?;");
            statement = conn.prepareStatement(querySql);
            statement.setString(1, tableSchema.trim().toUpperCase());
            statement.setString(2, tableName.trim().toUpperCase());
            rs = statement.executeQuery();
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
            if (CollectionUtils.isEmpty(tabularData.getRowsList())) {
                tabularData = TabularData.newBuilder();
            }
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

            if (tables.stream().noneMatch(t -> t.equals(table))) {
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

    private static List<ExplainNode> getPlanNodes(ExplainNode rootNode, List<ExplainNode> list) {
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
