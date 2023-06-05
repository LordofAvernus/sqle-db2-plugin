package com.actiontech.db2plugin.util;

import com.actiontech.db2plugin.bean.ExplainRecord;
import com.actiontech.db2plugin.bean.context.*;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.grpc.DSN;
import com.actiontech.db2plugin.grpc.Param;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.db2.ast.stmt.DB2SelectQueryBlock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.exception.ExceptionUtils;

import java.sql.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 获取数据库链接类
 *
 * @author zhsy
 * @Date 2023-03-01
 */
@Slf4j
public class Db2Util {

    private static final String PT_EXPLAIN = "EXPLAIN PLAN SET QUERYNO = %d FOR %s";

    private static final String SEL_STMT = "SELECT OPERATOR_TYPE FROM %s.EXPLAIN_OPERATOR eo,%s.EXPLAIN_STATEMENT es \n" + "WHERE eo.EXPLAIN_REQUESTER =es.EXPLAIN_REQUESTER \n" + "AND eo.EXPLAIN_TIME = es.EXPLAIN_TIME \n" + "AND eo.SOURCE_NAME = es.SOURCE_NAME \n" + "AND eo.SOURCE_SCHEMA = es.SOURCE_SCHEMA \n" + "AND eo.SOURCE_VERSION  = es.SOURCE_VERSION \n" + "AND eo.EXPLAIN_LEVEL  = es.EXPLAIN_LEVEL \n" + "AND eo.STMTNO = es.STMTNO \n" + "AND eo.SECTNO = es.SECTNO \n" + "and es.QUERYNO = ? AND es.EXPLAIN_LEVEL = 'P'\n" + "ORDER BY eo.OPERATOR_ID WITH ur;";

    private static final String PT_DELETE = "DELETE FROM %s.EXPLAIN_INSTANCE I WHERE EXISTS \n" + "(SELECT 1 FROM %s.EXPLAIN_STATEMENT S WHERE S.EXPLAIN_TIME = I.EXPLAIN_TIME \n" + "AND S.SOURCE_NAME = I.SOURCE_NAME\n" + "AND S.SOURCE_SCHEMA = I.SOURCE_SCHEMA\n" + "AND S.SOURCE_VERSION = I.SOURCE_VERSION\n" + "AND QUERYNO = ?)";

    public static List<ExplainRecord> explainPlan(String rawSql, Connection conn) throws SQLException {
        CommonUtil util = new CommonUtil();
        Statement statement = null;
        ResultSet resultSet = null;
        List<ExplainRecord> resultList = new ArrayList<>();
        try {
            String statementId = util.generateRandStr();
            String explainSql = String.format("explain plan set statement_id = '%s' for %s", statementId, rawSql);
            statement = conn.createStatement();
            statement.execute(explainSql);
            String querySql = String.format("select OPERATION,OPTIONS,OBJECT_NAME,ACCESS_PREDICATES,FILTER_PREDICATES " + "from PLAN_TABLE where STATEMENT_ID = '%s'", statementId);
            resultSet = statement.executeQuery(querySql);
            while (resultSet.next()) {
                ExplainRecord er = new ExplainRecord();
                er.operation = resultSet.getString("OPERATION");
                er.option = resultSet.getString("OPTIONS");
                er.objectName = resultSet.getString("OBJECT_NAME");
                er.accessPredicates = resultSet.getString("ACCESS_PREDICATES");
                er.filterPredicates = resultSet.getString("FILTER_PREDICATES");
                resultList.add(er);
            }
        } catch (SQLException e) {
            throw e;
        } finally {
            closeStatement(statement);
            closeResultSet(resultSet);
        }
        return resultList;
    }

    /***
     * 获取当前sessionId中的sql执行计划结果缓存
     * @param sessionId 会话id
     * @param sql 当前sql
     * @return 执行计划列表
     * @throws SQLException
     */
    public static List<ExplainRecord> getExplainRecords(String sessionId, String sql) throws SQLException {
        // 先从缓存获取同一sql的执行计划，没有在执行jdbc获取
        List<ExplainRecord> explainPlanRecords = null;
        if (!Db2PluginGrpcServer.sessionMap.containsKey(sessionId)) {
            throw new RuntimeException(String.format("当前sessionId=%s不存在", sessionId));
        }
        Map explainMap = Db2PluginGrpcServer.sessionMap.get(sessionId).getExplainMap();
        if (explainMap.containsKey(sql)) {
            explainPlanRecords = (List<ExplainRecord>) explainMap.get(sql);
        }
        if (explainPlanRecords == null) {
            Connection conn = Db2PluginGrpcServer.sessionMap.get(sessionId).getConn();
            explainPlanRecords = explainPlan(sql, conn);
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
        if (StringUtils.isEmpty(dsn.getHost()) || StringUtils.isEmpty(dsn.getPort()) || StringUtils.isEmpty(dsn.getUser()) || StringUtils.isEmpty(dsn.getPassword())) {
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    public static Integer estimateSqlAffectRows(Connection conn, String sql) throws SQLException {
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

    public static Integer estimateUpdateStmtAffectRows(Connection conn, SQLUpdateStatement stmt) throws SQLException {
        SQLSelect s = new SQLSelect();
        DB2SelectQueryBlock q = new DB2SelectQueryBlock();
        q.addSelectItem("count(*)", (String) null);
        s.setQuery(q);

        q.addWhere(stmt.getWhere());
        q.setFrom(stmt.getTableSource());

        if (checkSqlIsSelectCountStmt(s.toString())) {
            return getCount(conn, s.toString());
        }
        throw new SqlNotSupportException("unknown update stmt");
    }

    public static Integer estimateDeleteStmtAffectRows(Connection conn, SQLDeleteStatement stmt) throws SQLException {
        SQLSelect s = new SQLSelect();
        DB2SelectQueryBlock q = new DB2SelectQueryBlock();
        q.addSelectItem("count(*)", (String) null);
        s.setQuery(q);

        q.addWhere(stmt.getWhere());
        q.setFrom(stmt.getTableSource());

        if (checkSqlIsSelectCountStmt(s.toString())) {
            return getCount(conn, s.toString());
        }
        throw new SqlNotSupportException("unknown delete stmt");
    }

    public static Integer estimateSelectStmtAffectRows(Connection conn, SQLSelect stmt) throws SQLException {
        SQLSelect s = new SQLSelect();
        DB2SelectQueryBlock q = new DB2SelectQueryBlock();
        q.addSelectItem("count(*)", (String) null);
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
        ResultSet resultSet = null;
        List<String> tableNameList = Collections.synchronizedList(new ArrayList<>(100));
        try {
            // 获取DatabaseMetaData元数据对象
            DatabaseMetaData metaData = connection.getMetaData();
            // 查询指定schema下的所有表信息
            resultSet = metaData.getTables(null, schema, null, new String[]{"TABLE"});
            while (resultSet.next()) {
                String tableName = resultSet.getString("TABLE_NAME").trim().toUpperCase();
                if (!tableNameList.contains(tableName)) {
                    tableNameList.add(tableName);
                }
            }
        } catch (Throwable e) {
            log.error("get table name exception:{}", ExceptionUtils.getFullStackTrace(e));
            throw e;
        } finally {
            closeResultSet(resultSet);
        }
        return tableNameList;
    }

    public static float getTableSize(Connection connection, String schema, String tableName) throws SQLException {
        float tableSize = 0;
        PreparedStatement stmt = null;
        ResultSet resultSet = null;
        try {
            stmt = connection.prepareStatement("SELECT SUM(DATA_OBJECT_P_SIZE + INDEX_OBJECT_P_SIZE)" +
                    " AS TABLE_SIZE FROM SYSCAT.TABLES WHERE TABSCHEMA = ? AND TABNAME = ?");
            stmt.setString(1, schema);
            stmt.setString(2, tableName);
            resultSet = stmt.executeQuery();
            while (resultSet.next()) {
                tableSize = resultSet.getLong("TABLE_SIZE");
            }
        } catch (Throwable e) {
            log.error("get table size exception:{}", ExceptionUtils.getFullStackTrace(e));
            throw e;
        } finally {
            closeStatement(stmt);
            closeResultSet(resultSet);
        }
        return tableSize;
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
                Boolean isPrimayColumn = Boolean.FALSE;
                ResultSet rs = metaData.getPrimaryKeys(null, schema, tableName);
                while (rs.next()) {
                    String pkColumnName = rs.getString("COLUMN_NAME");
                    if (pkColumnName.equalsIgnoreCase(columnName)) {
                        isPrimayColumn = true;
                        break;
                    }
                }
                rs.close();

                // 获取该列的索引名
                String indexName = "";
                rs = metaData.getIndexInfo(null, schema, tableName, false, false);
                while (rs.next()) {
                    String indexColumnName = rs.getString("COLUMN_NAME");
                    if (indexColumnName.equalsIgnoreCase(columnName)) {
                        indexName = rs.getString("INDEX_NAME").trim().toUpperCase();
                        break;
                    }
                }
                rs.close();

                // 约束名
                String constraintName = "";
                rs = metaData.getImportedKeys(null, schema, tableName);
                while (rs.next()) {
                    String fkColumnName = rs.getString("FKCOLUMN_NAME");
                    if (fkColumnName.equalsIgnoreCase(columnName)) {
                        constraintName = rs.getString("FK_NAME").trim().toUpperCase();
                        break;
                    }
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
        } catch (Throwable e) {
            log.error("get tables exception:{}", ExceptionUtils.getFullStackTrace(e));
            throw e;
        } finally {
            closeResultSet(resultSet);
        }
        return columnInfoList;
    }

    /**
     * 获取所有索引
     *
     * @param connection 数据库连接
     * @param schema     schema名也即数据库名
     * @return 所有索引列表
     * @throws Throwable 异常
     */
    public static List<IndexInfo> getIndexes(Connection connection, String schema) throws Throwable {
        ResultSet resultSet = null;
        List<IndexInfo> indexList = Collections.synchronizedList(new ArrayList<>(100));
        try {
            // 获取DatabaseMetaData元数据对象
            DatabaseMetaData metaData = connection.getMetaData();
            resultSet = metaData.getIndexInfo(null, schema, null, false, false);
            IndexInfo indexInfo;
            while (resultSet.next()) {
                String tableName = resultSet.getString("TABLE_NAME").trim().toUpperCase();
                String columnName = resultSet.getString("COLUMN_NAME").trim().toUpperCase();
                String indexName = resultSet.getString("INDEX_NAME").trim().toUpperCase();
                int type = resultSet.getShort("TYPE");
                String typeName = "";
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
                if (indexList.stream().anyMatch(q -> q.getIndexName().equals(indexName)
                        && q.getOwnerName().equalsIgnoreCase(schema))) {
                    continue;
                }
                indexInfo = new IndexInfo();
                indexInfo.setIndexName(indexName);
                indexInfo.setOwnerName(schema.trim().toUpperCase());
                indexInfo.setTableName(tableName);
                indexInfo.setColumnName(columnName);
                indexInfo.setIndexType(typeName);
                indexList.add(indexInfo);
            }
        } catch (Throwable e) {
            log.error("get indexes exception:{}", ExceptionUtils.getFullStackTrace(e));
            throw e;
        } finally {
            closeResultSet(resultSet);
        }
        return indexList;
    }

    /***
     * 从数据库中获取所有视图名
     * @param connection 数据库连接
     * @param schema     schema名也即数据库名
     * @return 视图集合
     * @throws SQLException sql异常
     */
    public static List<ViewInfo> getViews(Connection connection, String schema) throws Throwable {
        ResultSet rs = null;
        List<ViewInfo> viewList = Collections.synchronizedList(new ArrayList<>(100));
        try {
            // Get metadata of the database
            DatabaseMetaData dbmd = connection.getMetaData();
            // Get all the view names
            rs = dbmd.getTables(null, schema, null, new String[]{RuleConstant.VIEW});
            ViewInfo viewInfo;
            while (rs.next()) {
                String viewName = rs.getString(RuleConstant.TABLE_NAME).trim().toUpperCase();
                if (viewList.stream().anyMatch(q -> q.getViewName().equals(viewName)
                        && q.getOwnerName().equalsIgnoreCase(schema))) {
                    continue;
                }
                viewInfo = new ViewInfo();
                viewInfo.setViewName(viewName);
                viewInfo.setOwnerName(schema.trim().toUpperCase());
                viewList.add(viewInfo);
            }
        } catch (Throwable e) {
            throw e;
        } finally {
            closeResultSet(rs);
        }
        return viewList;
    }

    /***
     * 从数据库中获取所有触发器
     * @param connection 数据库连接
     * @param schema     schema名也即数据库名
     * @return 触发器集合
     * @throws SQLException sql异常
     */
    public static List<TriggerInfo> getTriggers(Connection connection, String schema) throws Throwable {
        ResultSet rs = null;
        List<TriggerInfo> triggerList = Collections.synchronizedList(new ArrayList<>(100));
        try {
            // Get metadata of the database
            DatabaseMetaData metaData = connection.getMetaData();
            rs = metaData.getTables(null, schema, null, new String[]{"TRIGGER"});
            TriggerInfo triggerInfo;
            while (rs.next()) {
                String triggerName = rs.getString("TRIGGER_NAME").trim().toUpperCase();
                if (triggerList.stream().anyMatch(q -> q.getTriggerName().equals(triggerName)
                        && q.getOwnerName().equalsIgnoreCase(schema))) {
                    continue;
                }
                triggerInfo = new TriggerInfo();
                triggerInfo.setTriggerName(triggerName);
                triggerInfo.setOwnerName(schema.trim().toUpperCase());
                triggerList.add(triggerInfo);
            }
        } catch (Throwable e) {
            throw e;
        } finally {
            closeResultSet(rs);
        }
        return triggerList;
    }

    /***
     * 从数据库中获取所有存储过程
     * @param connection 数据库连接
     * @param schema     schema名也即数据库名
     * @return 存储过程集合
     * @throws SQLException sql异常
     */
    public static List<ProcedureInfo> getProcedures(Connection connection, String schema) throws Throwable {
        ResultSet rs = null;
        List<ProcedureInfo> procedureList = Collections.synchronizedList(new ArrayList<>(100));
        try {
            // Get metadata of the database
            DatabaseMetaData metaData = connection.getMetaData();
            rs = metaData.getProcedures(null, schema, null);
            ProcedureInfo procedureInfo;
            while (rs.next()) {
                String procedureName = rs.getString("PROCEDURE_NAME").trim().toUpperCase();
                if (procedureList.stream().anyMatch(q -> q.getProcedureName().equals(procedureName)
                        && q.getOwnerName().equalsIgnoreCase(schema))) {
                    continue;
                }
                procedureInfo = new ProcedureInfo();
                procedureInfo.setProcedureName(procedureName);
                procedureInfo.setOwnerName(schema.trim().toUpperCase());
                procedureList.add(procedureInfo);
            }
        } catch (Throwable e) {
            throw e;
        } finally {
            closeResultSet(rs);
        }
        return procedureList;
    }

    /***
     * 从数据库中获取所有自定义函数名
     * @param connection 数据库连接
     * @param schema     schema名也即数据库名
     * @return 自定义函数集合
     * @throws SQLException sql异常
     */
    public static List<FunctionInfo> getFunctions(Connection connection, String schema) throws Throwable {
        ResultSet rs = null;
        List<FunctionInfo> functionList = Collections.synchronizedList(new ArrayList<>(100));
        try {
            // Get metadata of the database
            DatabaseMetaData metaData = connection.getMetaData();
            rs = metaData.getFunctions(null, schema, null);
            FunctionInfo functionInfo;
            while (rs.next()) {
                String functionName = rs.getString("FUNCTION_NAME").trim().toUpperCase();
                if (functionList.stream().anyMatch(q -> q.getFunctionName().equals(functionName)
                        && q.getOwnerName().equalsIgnoreCase(schema))) {
                    continue;
                }
                functionInfo = new FunctionInfo();
                functionInfo.setFunctionName(functionName);
                functionInfo.setOwnerName(schema.trim().toUpperCase());
                functionList.add(functionInfo);
            }
        } catch (Throwable e) {
            throw e;
        } finally {
            closeResultSet(rs);
        }
        return functionList;
    }

    /***
     * 从数据库中获取所有表空间
     * @param connection 数据库连接
     * @param schema     schema名也即数据库名
     * @return 表空间集合
     * @throws SQLException sql异常
     */
    public static List<TablespaceInfo> getTablespaces(Connection connection, String schema) throws Throwable {
        ResultSet rs = null;
        List<TablespaceInfo> tablespaceList = Collections.synchronizedList(new ArrayList<>(100));
        try {
            // Get metadata of the database
            DatabaseMetaData metaData = connection.getMetaData();
            rs = metaData.getTables(null, schema, null, new String[]{"TABLE"});
            TablespaceInfo tablespaceInfo;
            while (rs.next()) {
                String tablespaceName = rs.getString("TABLESPACE_NAME").trim().toUpperCase();
                if (tablespaceList.stream().anyMatch(q -> q.getTablespaceName().equals(tablespaceName)
                        && q.getOwnerName().equalsIgnoreCase(schema))) {
                    continue;
                }
                tablespaceInfo = new TablespaceInfo();
                tablespaceInfo.setTablespaceName(tablespaceName);
                tablespaceInfo.setOwnerName(schema.trim().toUpperCase());
                tablespaceList.add(tablespaceInfo);
            }
        } catch (Throwable e) {
            throw e;
        } finally {
            closeResultSet(rs);
        }
        return tablespaceList;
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
                    rs = metaData.getTables(null, schemaName.toUpperCase(), tableName.toUpperCase(), new String[]{"TABLE"});
                    while (rs.next()) {
                        flag = true;
                    }
                    break;
                case 2:
                    //是否存在视图
                    rs = metaData.getTables(null, schemaName.toUpperCase(), tableName.toUpperCase(), new String[]{"VIEW"});
                    while (rs.next()) {
                        flag = true;
                    }
                    break;
                case 3:
                    //是否存在索引
                    querySql = String.format("SELECT * from syscat.indexes WHERE TABSCHEMA  = '%s' AND INDNAME = '%s';", schemaName.toUpperCase(), tableName.toUpperCase());
                    st = connection.createStatement();
                    rs = st.executeQuery(querySql);
                    while (rs.next()) {
                        flag = true;
                    }
                    break;
                case 4:
                    //是否存在序列
                    querySql = String.format("SELECT * FROM SYSCAT.SEQUENCES WHERE SEQSCHEMA ='%s' AND SEQNAME ='%s';", schemaName.toUpperCase(), tableName.toUpperCase());
                    st = connection.createStatement();
                    rs = st.executeQuery(querySql);
                    while (rs.next()) {
                        flag = true;
                    }
                    break;
                case 5:
                    //是否存在触发器
                    querySql = String.format("SELECT * FROM SYSCAT.TRIGGERS WHERE TRIGSCHEMA = '%s' AND TRIGNAME = '%s';", schemaName.toUpperCase(), tableName.toUpperCase());
                    st = connection.createStatement();
                    rs = st.executeQuery(querySql);
                    while (rs.next()) {
                        flag = true;
                    }
                    break;
                case 6:
                    //是否存在函数
                    querySql = String.format("SELECT * FROM SYSCAT.FUNCTIONS WHERE FUNCSCHEMA = '%s' AND FUNCNAME = '%s';", schemaName.toUpperCase(), tableName.toUpperCase());
                    st = connection.createStatement();
                    rs = st.executeQuery(querySql);
                    while (rs.next()) {
                        flag = true;
                    }
                    break;
                case 7:
                    //是否存在数据库
                    querySql = String.format("SELECT DISTINCT DB_NAME FROM TABLE(MON_GET_MEMORY_SET('DATABASE', NULL, -2)) WHERE DB_NAME = '%s';", tableName.toUpperCase());
                    st = connection.createStatement();
                    rs = st.executeQuery(querySql);
                    while (rs.next()) {
                        flag = true;
                    }
                    break;
                case 8:
                    //是否存在存储过程
                    querySql = String.format("SELECT * from syscat.procedures WHERE procschema = '%s' and procname = '%s';", schemaName.toUpperCase(), tableName.toUpperCase());
                    st = connection.createStatement();
                    rs = st.executeQuery(querySql);
                    while (rs.next()) {
                        flag = true;
                    }
                    break;
                case 9:
                    //是否存在表空间
                    querySql = String.format("SELECT * FROM  SYSIBMADM.TBSP_UTILIZATION WHERE tbsp_name = '%s';", tableName.toUpperCase());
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
            querySql = String.format("SELECT COLNAME FROM SYSCAT.COLUMNS WHERE TABSCHEMA = '%s' AND TABNAME = '%s';", schemaName.toUpperCase(), tableName.toUpperCase());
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
            querySql = String.format("SELECT * from syscat.indexes WHERE TABSCHEMA  = '%s' AND TABNAME = '%s';", schemaName.toUpperCase(), tableName.toUpperCase());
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
                    querySql = String.format("SELECT TBSPACE FROM SYSCAT.TABLES WHERE  tabschema = '%s' AND tabname = '%s';", schemaName.toUpperCase(), tableName.toUpperCase());
                    st = connection.createStatement();
                    rs = st.executeQuery(querySql);
                    while (rs.next()) {
                        flag = rs.getString("TBSPACE");
                    }
                    break;
                case 2:
                    // 获取表的表空间大小
                    querySql = String.format("SELECT tbsp_total_size_kb from SYSIBMADM.TBSP_UTILIZATION WHERE tbsp_name = '%s';", tableName.toUpperCase());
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
            String c = items.get(0).toString();
            if (items.size() == 1 && "count(*)".equals(c) && query.getInto() == null) {
                return true;
            }
        }
        return false;
    }

    private static Integer getCount(Connection conn, String sql) throws SQLException {
        Statement statement = null;
        ResultSet resultSet = null;
        Integer count = 0;
        try {
            statement = conn.createStatement();
            resultSet = statement.executeQuery(sql);
            while (resultSet.next()) {
                count = resultSet.getInt(1);
                return count;
            }
        } finally {
            closeStatement(statement);
            closeResultSet(resultSet);
        }
        return count;
    }

    public static class SqlNotSupportException extends RuntimeException {
        public SqlNotSupportException(String s) {
            super(s);
        }
    }

    public static Set<String> getIndexInfos(Connection connection, String tableSchema, String tableName) {
        Set<String> columns = new HashSet<>();
        Statement statement = null;
        ResultSet rs = null;
        try {
            if (StringUtils.isEmpty(tableSchema)) {
                tableSchema = connection.getSchema();
            }
            String querySql = String.format("SELECT * from syscat.indexes WHERE TABSCHEMA  = '%s' and TABNAME = '%s';", tableSchema.toUpperCase(), tableName.toUpperCase());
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

    private static void cleanExplainTables(Connection conn, Integer stmtNo, String tableSchema) throws SQLException {
        PreparedStatement dbStat = null;
        try {
            dbStat = conn.prepareStatement(String.format(PT_DELETE, tableSchema, tableSchema));
            dbStat.setInt(1, stmtNo);
            dbStat.execute();
        } catch (SQLException e) {
            throw e;
        } finally {
            closeStatement(dbStat);
        }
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

    public static boolean getColumnType(Connection connection, Map<String, Map<String, String>> map, List<Map<String, String>> mapList) {
        boolean flag = false;
        Statement st = null;
        ResultSet rs = null;
        String querySql = "";
        try {
            st = connection.createStatement();
            for (Map<String, String> stringMap : mapList) {
                List<String> stringList = new ArrayList<>();
                for (String key : stringMap.keySet()) {
                    String columnName = stringMap.get(key);
                    Map<String, String> newMap = map.get(key);
                    for (String mapKey : newMap.keySet()) {
                        String tabName = mapKey;
                        String schName = newMap.get(mapKey);
                        if (StringUtils.isEmpty(schName)) {
                            schName = connection.getSchema();
                        }
                        querySql = String.format("SELECT * FROM syscat.columns WHERE tabschema = '%s' and tabname = '%s' AND colname = '%s';", schName.toUpperCase(), tabName.toUpperCase(), columnName.toUpperCase());
                        rs = st.executeQuery(querySql);
                        while (rs.next()) {
                            stringList.add(rs.getString("TYPENAME"));
                        }
                    }
                }
                List<String> stringList1 = stringList.stream().distinct().collect(Collectors.toList());
                if (stringList.size() == stringList1.size()) {
                    flag = true;
                }
            }
        } catch (SQLException e) {
            log.error(ExceptionUtils.getFullStackTrace(e));
        } finally {
            closeResultSet(rs);
            closeStatement(st);
        }
        return flag;
    }
}
