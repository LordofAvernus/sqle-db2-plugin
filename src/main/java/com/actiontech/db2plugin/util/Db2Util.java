package com.actiontech.db2plugin.util;

import com.actiontech.db2plugin.bean.ExplainRecord;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.explain.*;
import com.actiontech.db2plugin.grpc.*;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import com.alibaba.druid.sql.SQLUtils;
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

    public static List<ExplainRecord> explainPlan(String rawSql, Connection conn) throws Throwable {
        List<ExplainRecord> resultList = new ArrayList<>();
        // 判断explain表和function是否存在，不存在则创建，否则不创建
        Set<String> schemaTables = getSchemaTables(conn, conn.getSchema());
        Set<String> inDbTableNameSet = new HashSet<>();
        for (String tableName : explainTableList) {
            if (CollectionUtils.isNotEmpty(schemaTables) &&
                    schemaTables.stream().anyMatch(q->q.equalsIgnoreCase(tableName))) {
                inDbTableNameSet.add(tableName);
            }
        }
        boolean existExplainFunction = isExistExplainFunction(conn, conn.getSchema());
        if (CollectionUtils.isNotEmpty(inDbTableNameSet)) {
            Statement stmt = null;
            try {
                stmt = conn.createStatement();
                for (String tableName : inDbTableNameSet) {
                    String sql = String.format("DROP TABLE %s.%s", conn.getSchema(), tableName);
                    stmt.addBatch(sql);
                }
                if (existExplainFunction) {
                    stmt.addBatch(String.format("DROP FUNCTION %s.%s", conn.getSchema(), explainFunction));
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
                    stmt.executeUpdate(String.format("DROP FUNCTION %s.%s", conn.getSchema(), explainFunction));
                } catch (SQLException e) {
                    throw e;
                } finally {
                    closeStatement(stmt);
                }
            }
        }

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
        return resultList;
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
            String sql = String.format("SELECT LOCK_TIME FROM %s WHERE SCHEMA_NAME='%s'", RuleConstant.EXPLAIN_CONTROL,
                    conn.getSchema().trim().toUpperCase());
            statement = conn.prepareStatement(sql);
            rs = statement.executeQuery();
            boolean isNeedInsertDb = false;
            if (rs.next()) {
                Timestamp lockTime = rs.getTimestamp("LOCK_TIME");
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
                        RuleConstant.EXPLAIN_CONTROL));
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

    /**
     * 执行计划解锁
     * @param conn db数据库连接
     * @return true：解锁成功；false：解锁失败
     * @throws SQLException 异常
     */
    public static boolean unlockExplain(Connection conn) throws Throwable {
        PreparedStatement statement = null;
        try {
            statement = conn.prepareStatement(String.format("DELETE FROM %s WHERE SCHEMA_NAME = '%s'",
                    RuleConstant.EXPLAIN_CONTROL, conn.getSchema().trim().toUpperCase()));
            statement.executeUpdate();
            return true;
        } catch (Throwable e) {
            throw e;
        } finally {
            closeStatement(statement);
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

    public static Integer estimateUpdateStmtAffectRows(Connection conn, SQLUpdateStatement stmt) throws Throwable {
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

    public static Integer estimateDeleteStmtAffectRows(Connection conn, SQLDeleteStatement stmt) throws Throwable {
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

    public static Integer estimateSelectStmtAffectRows(Connection conn, SQLSelect stmt) throws Throwable {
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
        } catch (Throwable e) {
            throw e;
        } finally {
            closeResultSet(rs);
        }
        return views;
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
                tables.add(rs.getString("TABNAME"));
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
            if (rs.next()) {
                result = rs.getInt("count") > 0;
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
                    // 是否存在表空间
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
            String c = items.get(0).toString();
            if (items.size() == 1 && "count(*)".equals(c) && query.getInto() == null) {
                return true;
            }
        }
        return false;
    }

    private static Integer getCount(Connection conn, String sql) throws Throwable {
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
        } catch (Throwable e) {
            throw e;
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
     * @param conn  数据库连接
     * @param query sql
     * @return true：是；false:否
     */
    public static boolean isFullTableScanByExplain(Connection conn, String query) {
        boolean result = false;
        try {
            List<ExplainRecord> explainRecords = explainPlan(query, conn);
            for (ExplainRecord ex : explainRecords) {
                if (RuleConstant.TBSCAN.contains(ex.operator)) {
                    result = true;
                }
            }
        } catch (Throwable e) {
            log.error(ExceptionUtils.getFullStackTrace(e));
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
                        querySql = String.format("SELECT * FROM syscat.columns WHERE tabschema = '%s' " +
                                "and tabname = '%s' AND colname = '%s';", schName.toUpperCase(),
                                tabName.toUpperCase(), columnName.toUpperCase());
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
