package com.actiontech.db2plugin.util;

import com.actiontech.db2plugin.bean.ExplainRecord;
import com.actiontech.db2plugin.bean.FiledsType;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.grpc.DSN;
import com.actiontech.db2plugin.grpc.Param;
import com.actiontech.db2plugin.server.DB2PluginGrpcServer;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.oracle.ast.stmt.OracleDeleteStatement;
import com.alibaba.druid.sql.dialect.oracle.ast.stmt.OracleSelectQueryBlock;
import com.alibaba.druid.sql.dialect.oracle.ast.stmt.OracleUpdateStatement;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.exception.ExceptionUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 获取数据库链接类
 *
 * @author zhsy
 * @Date 2023-03-01
 */
@Slf4j
public class DB2Util {
    public static Map<String, List<ExplainRecord>> explainPlans = new ConcurrentHashMap<>();

    public static List<FiledsType> getTableFieldsType(String tableName, Connection conn) throws SQLException {
        String querysql = String.format("select COLUMN_NAME,DATA_TYPE,DATA_LENGTH,DATA_SCALE from user_tab_columns where TABLE_NAME = '%s'", tableName);
        Statement statement = conn.createStatement();
        ResultSet resultSet;
        List<FiledsType> resultList = new ArrayList<>();
        resultSet = statement.executeQuery(querysql);
        while (resultSet.next()) {
            FiledsType ft = new FiledsType();
            ft.columnName = resultSet.getString("COLUMN_NAME");
            ft.dataType = resultSet.getString("DATA_TYPE");
            ft.dataLength = resultSet.getInt("DATA_LENGTH");
            ft.dataScale = resultSet.getInt("DATA_SCALE");
            resultList.add(ft);
        }
        return resultList;
    }

    public static Integer getTableFieldsNum(String tableName, Connection conn) throws SQLException {
        String sql = String.format("select count(*) as count_ from user_tab_columns where Table_Name = '%s'", tableName.toUpperCase());
        try (Statement statement = conn.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                return resultSet.getInt(1);
            }
        } catch (SQLException e) {
            throw e;
        }
        return 0;
    }

    public static Integer getSegmentsByteSize(String segmentName, Connection conn) throws SQLException {
        String querySql = String.format("select BYTES from user_segments where segment_name = '%s'", segmentName);
        Integer result;
        try (Statement statement = conn.createStatement();
             ResultSet resultSet = statement.executeQuery(querySql)) {
            result = 0;
            while (resultSet.next()) {
                result = resultSet.getInt("BYTES");
            }
        } catch (SQLException e) {
            throw e;
        }
        return result;
    }

    public static Integer getMultipleSegmentsByteSize(List<String> segmentNames, Connection conn) throws SQLException {
        String querySql = String.format("select sum(BYTES) as sum_ from user_segments where segment_name in ('%s')", String.join("','", segmentNames));
        Integer segmentByteSize = 0;
        try (Statement statement = conn.createStatement();
             ResultSet resultSet = statement.executeQuery(querySql)) {
            while (resultSet.next()) {
                segmentByteSize = resultSet.getInt("sum_");
            }
        } catch (SQLException e) {
            throw e;
        }
        return segmentByteSize;
    }

    public static List<String> getLobSegmentAndIndexName(String tableName, Connection conn) throws SQLException {
        List<String> strList = new ArrayList<>();
        Statement statement = null;
        ResultSet resultSet = null;
        try {
            String querySql = String.format("select SEGMENT_NAME, INDEX_NAME from USER_LOBS where TABLE_NAME = '%s'", tableName);
            statement = conn.createStatement();
            resultSet = statement.executeQuery(querySql);
            while (resultSet.next()) {
                strList.add(resultSet.getString("SEGMENT_NAME"));
                strList.add(resultSet.getString("INDEX_NAME"));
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
        }
        return strList;
    }

    public static List<ExplainRecord> explainPlan(String rawSql, Connection conn) throws SQLException {
        CommonUtil util = new CommonUtil();
        Statement statement = null;
        ResultSet resultSet = null;
        List<ExplainRecord> resultList = new ArrayList<>();
        try {
            String statementId = util.generateRandStr();
            String explainSql = String.format("explain plan set statement_id = '%s' for %s", statementId,
                    Arrays.stream(rawSql.split(RuleConstant.SEMICOLON)).collect(Collectors.toList()).get(0));
            statement = conn.createStatement();
            
            statement.execute(explainSql);
            String querySql = String.format("select OPERATION,OPTIONS,OBJECT_NAME,ACCESS_PREDICATES,FILTER_PREDICATES " +
                    "from PLAN_TABLE where STATEMENT_ID = '%s'", statementId);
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
            explainPlans.put(rawSql, resultList);
        } catch (SQLException e) {
            throw e;
        } finally {
            if (resultSet != null) {
                resultSet.close();
            }
            if (statement != null) {
                statement.close();
            }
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
        if (!DB2PluginGrpcServer.sessionMap.containsKey(sessionId)) {
            throw new RuntimeException(String.format("当前sessionId=%s不存在", sessionId));
        }
        Map explainMap = DB2PluginGrpcServer.sessionMap.get(sessionId).getExplainMap();
        if (explainMap.containsKey(sql)) {
            explainPlanRecords = (List<ExplainRecord>) explainMap.get(sql);
        }
        if (explainPlanRecords == null) {
            Connection conn = DB2PluginGrpcServer.sessionMap.get(sessionId).getConn();
            explainPlanRecords = explainPlan(sql, conn);
        }
        if (CollectionUtils.isNotEmpty(explainPlanRecords)) {
            // 将查询执行计划结果值放入当前会话的缓存中
            DB2PluginGrpcServer.sessionMap.get(sessionId).getExplainMap().put(sql, explainPlanRecords);
        }
        return explainPlanRecords;
    }

    public static Connection newConn(DSN dsn) throws Throwable {
        if (dsn == null) {
            throw new Throwable("dsn is null");
        }

        Connection conn;
        try {
            // 这里的service name是数据库名
            String serviceName = RuleConstant.SERVICE_NAME_DEFAULT_VALUE;
            List<Param> additionalParamsList = dsn.getAdditionalParamsList();
            if (CollectionUtils.isNotEmpty(additionalParamsList)) {
                for (Param param : additionalParamsList) {
                    if (RuleConstant.SERVICE_NAME.equals(param.getKey())) {
                        if (StringUtils.isNotEmpty(param.getValue())) {
                            serviceName = param.getValue();
                        }
                    }
                }
            }
            if (StringUtils.isEmpty(serviceName)) {
                throw new RuntimeException("service name is empty");
            }
            Class.forName("com.ibm.db2.jcc.DB2Driver");
            // example:jdbc:db2://localhost:50000/SAMPLE
            String url = String.format("jdbc:db2://%s:%s/%s", dsn.getHost(), dsn.getPort(), serviceName);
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

        } else if (statement instanceof OracleUpdateStatement) {
            SQLUpdateStatement updateStmt = (SQLUpdateStatement) statement;
            return estimateUpdateStmtAffectRows(conn, updateStmt);

        } else if (statement instanceof OracleDeleteStatement) {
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
        OracleSelectQueryBlock q = new OracleSelectQueryBlock();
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
        OracleSelectQueryBlock q = new OracleSelectQueryBlock();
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
        OracleSelectQueryBlock q = new OracleSelectQueryBlock();
        q.addSelectItem("count(*)", (String) null);
        s.setQuery(q);

        /*
        not support list:
            1. with clause;
            2. union select;
            3. model clause.
        */

        SQLSelectQuery query = stmt.getQuery();

        if (stmt.getWithSubQuery() != null) {
            throw new SqlNotSupportException("not support select stmt with clause");
        }
        if (query instanceof SQLUnionQuery) {
            throw new SqlNotSupportException("not support union select");
        }

        if (query instanceof OracleSelectQueryBlock) {
            OracleSelectQueryBlock oq = (OracleSelectQueryBlock) query;
            if (oq.getModelClause() != null) {
                throw new SqlNotSupportException("not support select model clause");
            }
        }

        SQLSelectQueryBlock qb = stmt.getQueryBlock();
        if (qb != null) {
            // Oracle 不支持 SELECT ... INTO 语法，解析器能解析, 过滤不必要的执行.
            if (qb.getInto() != null) {
                throw new SqlNotSupportException("not support select into");
            }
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
            if (resultSet != null) {
                resultSet.close();
            }
            if (statement != null) {
                statement.close();
            }
        }
        return count;
    }

    public static class SqlNotSupportException extends RuntimeException {
        public SqlNotSupportException(String s) {
            super(s);
        }
    }
}
