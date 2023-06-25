package com.actiontech.db2plugin.explain;

import com.actiontech.db2plugin.bean.PluginCache;
import com.actiontech.db2plugin.context.Context;
import com.actiontech.db2plugin.grpc.*;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.protobuf.ProtocolStringList;
import io.grpc.testing.GrpcServerRule;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * 执行计划测试类
 * @author zhsy
 * @date 2023-06-18
 */
@Slf4j
@RunWith(Parameterized.class)
public class ExplainTest {
    /**
     * io.grpc.testing包中的Rule
     */
    @org.junit.Rule
    public final GrpcServerRule grpcServerRule = new GrpcServerRule().directExecutor();
    @org.junit.Rule
    public ExpectedException expectedEx = ExpectedException.none();

    /**
     * DB2插件服务类
     */
    private Db2PluginGrpcServer db2PluginGrpcServer;

    private final String inputSql;
    private final String expectedResult;

    public ExplainTest(String inputSql, String expectedResult) {
        this.inputSql = inputSql;
        this.expectedResult = expectedResult;
    }

    @Parameters
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][]{
        // 查询table1
        {"select * from table1;", "{\"classicResult\":{\"data\":{\"columns\":[{\"name\":\"operator\",\"desc\":\"Operator\"},{\"name\":\"name\",\"desc\":\"Name\"},{\"name\":\"id\",\"desc\":\"Id\"},{\"name\":\"est_cardinality\",\"desc\":\"Est. Cardinality\"},{\"name\":\"total_cost\",\"desc\":\"Total Cost\"}],\"rows\":[{\"items\":[\"Return\",\"\",\"1\",\"0.000\",\"0.004\"]},{\"items\":[\"Index scan\",\"\",\"2\",\"0.000\",\"0.004\"]},{\"items\":[\"-\",\"IX: DB2INST1.INDEX_NAME_1\",\"-\",\"0.000\",\"-\"]}]}}}"}
        });
    }

    @Before
    public void start() {
        try {
            db2PluginGrpcServer = new Db2PluginGrpcServer();
            db2PluginGrpcServer.start();
        } catch (Throwable e) {
            fail(ExceptionUtils.getFullStackTrace(e));
        }
    }

    @After
    public void stop() {
        try {
            if (db2PluginGrpcServer != null) {
                db2PluginGrpcServer.stop();
            }
        } catch (Throwable e) {
            fail(ExceptionUtils.getFullStackTrace(e));
        }
    }

    @Test
    public void testExplain() {
        DriverGrpc.DriverBlockingStub driverBlockingStub;
        StringBuilder realResultBuilder = new StringBuilder(500);
        try {
            Connection mockConn = mockData(inputSql);
            grpcServerRule.getServiceRegistry().addService(new Db2PluginGrpcServer.DriverImpl());
            driverBlockingStub = DriverGrpc.newBlockingStub(grpcServerRule.getChannel());
            Context context = Context.init(mockConn);
            PluginCache pluginCache = new PluginCache();
            pluginCache.setCurrentSchema(mockConn.getSchema().trim().toUpperCase());
            pluginCache.setMaxRollbackRowNum(1000);
            pluginCache.setSchemaTableColumnMap(new ConcurrentHashMap<>());
            pluginCache.setSchemaTablePkIdxMap(new ConcurrentHashMap<>());
            pluginCache.setSchemaTableDDLMap(new ConcurrentHashMap<>());
            pluginCache.setSchemaIndexDDLMap(new ConcurrentHashMap<>());
            pluginCache.setExplainMap(new ConcurrentHashMap<>());

            pluginCache.setConn(mockConn);
            pluginCache.getContext().set(context);
            String sessionId = "123e4567-e89b-12d3-a456-426614174000";
            Db2PluginGrpcServer.sessionMap.put(sessionId, pluginCache);
            Session session = Session.newBuilder().setId(sessionId).build();
            ExplainResponse explainResponse = driverBlockingStub.explain(ExplainRequest.newBuilder()
                            .setSession(session).setSql(ExplainSQL.newBuilder().setQuery(inputSql).build()).build());
            JSONObject root = new JSONObject();
            if (explainResponse.getClassicResult() != null) {
                JSONObject classicResult = new JSONObject();
                JSONObject data = new JSONObject();

                // columns
                JSONArray columnsArray = new JSONArray();
                List<TabularDataHead> columnsList = explainResponse.getClassicResult().getData().getColumnsList();
                for (TabularDataHead tabularDataHead : columnsList) {
                    JSONObject nameAndDesc = new JSONObject();
                    nameAndDesc.put("name", tabularDataHead.getName());
                    nameAndDesc.put("desc", tabularDataHead.getDesc());
                    columnsArray.add(nameAndDesc);
                }
                data.put("columns", columnsArray);

                // rows
                JSONArray rowsArray = new JSONArray();
                List<TabularDataRows> rowsList = explainResponse.getClassicResult().getData().getRowsList();
                JSONObject items;
                for (TabularDataRows tabularDataRows : rowsList) {
                    items = new JSONObject();
                    JSONArray itemArray = new JSONArray();
                    ProtocolStringList itemsList = tabularDataRows.getItemsList();
                    itemArray.addAll(itemsList);
                    items.put("items",itemArray);
                    rowsArray.add(items);
                }
                data.put("rows", rowsArray);
                classicResult.put("data", data);
                root.put("classicResult", classicResult);
            }
            realResultBuilder.append(root.toJSONString());
            assertEquals(expectedResult, realResultBuilder.toString());
        } catch (Throwable e) {
            fail(String.format("%s测试sql:%s\n目标:%s\n实际:%s",
                    ExceptionUtils.getFullStackTrace(e), inputSql, expectedResult, realResultBuilder));
        }
    }

    /**
     * mock data数据
     * @param inputSql 输入sql
     * @throws SQLException sql异常
     */
    private static Connection mockData(String inputSql) throws SQLException {
        // 创建 mock 的 Connection 对象和 Statement 对象
        Connection conn = mock(Connection.class);
        Statement stmt = mock(Statement.class);
        PreparedStatement pstmt = mock(PreparedStatement.class);
        ResultSet rs;
        when(conn.getSchema()).thenReturn("T1");

        int stmtNo = 123456;
        String explainSql = String.format("EXPLAIN PLAN SET QUERYNO = %d FOR %s", stmtNo, inputSql);
        when(conn.createStatement()).thenReturn(stmt);
        when(stmt.execute(explainSql)).thenReturn(true);
        ResultSet mockResultSet = mock(ResultSet.class);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getString("STATEMENT_TYPE")).thenReturn("S ");
        when(mockResultSet.getString("EXPLAIN_REQUESTER")).thenReturn("DB2INST1");
        when(mockResultSet.getString("EXPLAIN_TIME"))
                .thenReturn(new Timestamp(System.currentTimeMillis()).toString());
        when(mockResultSet.getString("SOURCE_NAME")).thenReturn("SYSSH200");
        when(mockResultSet.getString("SOURCE_SCHEMA")).thenReturn("NULLID");
        when(mockResultSet.getString("SOURCE_VERSION")).thenReturn("");
        when(mockResultSet.getString("EXPLAIN_LEVEL")).thenReturn("P");
        when(mockResultSet.getInt("STMTNO")).thenReturn(1);
        when(mockResultSet.getInt("SECTNO")).thenReturn(2);
        when(mockResultSet.getDouble("TOTAL_COST")).thenReturn(0.0037747863680124283d);
        when(mockResultSet.getInt("QUERY_DEGREE")).thenReturn(1);
        when(mockResultSet.getString("STATEMENT_TEXT")).thenReturn("SELECT Q1.ID AS \"ID\", " +
                "Q1.NAME AS \"NAME\" FROM DB2INST1.TABLE1 AS Q1");
        // 设置Mock Statement以返回 Mock ResultSet
        when(stmt.executeQuery(anyString())).thenReturn(mockResultSet);

        // 模拟查询explain function
        String explainFunctionSql = String.format("SELECT count(*) count FROM SYSCAT.ROUTINES WHERE ROUTINETYPE = 'F' " +
                        "AND ROUTINENAME = 'EXPLAIN_GET_MSGS' AND ROUTINESCHEMA = '%s';", "T1");
        // Mock 查询语句和结果集
        stmt = mock(Statement.class);
        rs = mock(ResultSet.class);
        // 设置当 Connection.createStatement() 方法被调用时返回 Mock Statement 对象
        when(conn.createStatement()).thenReturn(stmt);
        // 设置当 Statement.executeQuery(sql) 方法被调用时返回 Mock ResultSet 对象
        when(stmt.executeQuery(explainFunctionSql)).thenReturn(rs);
        // 设置当 ResultSet.next() 方法被调用时返回 true 和 false，模拟结果集中的多行行数据
        when(rs.next()).thenReturn(true, false);
        when(rs.getInt(1)).thenReturn(1);
        doNothing().when(stmt).close();
        doNothing().when(rs).close();

        // 模拟执行:CREATE TABLE EXPLAIN_LOCK(SCHEMA_NAME VARCHAR(100), LOCK_TIME TIMESTAMP(6))
        String createExplainLockTableSql = "CREATE TABLE EXPLAIN_LOCK(SCHEMA_NAME VARCHAR(100), LOCK_TIME TIMESTAMP(6))";
        when(conn.prepareStatement(createExplainLockTableSql)).thenReturn(pstmt);
        when(pstmt.executeUpdate()).thenReturn(1);
        doNothing().when(pstmt).close();

        // 模拟执行:CREATE INDEX EXPLAIN_LOCK_INDEX_SCHEMA ON EXPLAIN_LOCK(SCHEMA_NAME)
        String createIndexSql = "CREATE INDEX EXPLAIN_LOCK_INDEX_SCHEMA ON EXPLAIN_LOCK(SCHEMA_NAME)";
        when(conn.prepareStatement(createIndexSql)).thenReturn(pstmt);
        when(pstmt.executeUpdate()).thenReturn(1);
        doNothing().when(pstmt).close();

        // Mock 查询语句和结果集
        String sql = "SELECT LOCK_TIME FROM EXPLAIN_LOCK WHERE SCHEMA_NAME='T1'";
        pstmt = mock(PreparedStatement.class);
        rs = mock(ResultSet.class);
        // 设置当 Connection.createStatement() 方法被调用时返回 Mock Statement 对象
        when(conn.prepareStatement(sql)).thenReturn(pstmt);
        // 设置当 Statement.executeQuery() 方法被调用时返回 Mock ResultSet 对象
        when(pstmt.executeQuery()).thenReturn(rs);
        // 设置当 ResultSet.next() 方法被调用时返回 true 和 false，模拟结果集中的多行行数据
        when(rs.next()).thenReturn(true, false);
        // 设置当 ResultSet.getString(columnIndex) 方法被调用时返回指定的列数据，模拟结果集中的多列数据
        when(rs.getTimestamp(1)).thenReturn(new Timestamp(System.currentTimeMillis()-60001));
        doNothing().when(pstmt).close();
        doNothing().when(rs).close();

        // 插入一条数据
        String insertSql = "INSERT INTO EXPLAIN_LOCK(SCHEMA_NAME,LOCK_TIME) VALUES(?,?)";
        pstmt = mock(PreparedStatement.class);
        when(conn.prepareStatement(insertSql)).thenReturn(pstmt);
        // 执行 PreparedStatement.executeUpdate 方法，返回影响的行数 1
        when(pstmt.executeUpdate()).thenReturn(1);
        // 设置参数的值
        doNothing().when(pstmt).setString(1, "T1");
        doNothing().when(pstmt).setTimestamp(2, java.sql.Timestamp.valueOf(LocalDateTime.now()));
        // 执行 PreparedStatement.close 方法
        doNothing().when(pstmt).close();

        // 模拟连接和执行存储过程
        CallableStatement callableStatement = mock(CallableStatement.class);
        when(conn.prepareCall("{CALL SYSPROC.SYSINSTALLOBJECTS('EXPLAIN', 'C', NULL, ?)}")).thenReturn(callableStatement);
        doNothing()
                .doThrow(new RuntimeException()) // 多次调用 doNothing() 方法
                .when(callableStatement).setString(1, "T1");
        doNothing().doThrow(new RuntimeException()).when(callableStatement).execute();
        doNothing().doThrow(new RuntimeException()).when(callableStatement).close();

        // 模拟查询
        String querySql = String.format("SELECT TABNAME FROM SYSCAT.TABLES WHERE TABSCHEMA = '%s';", "T1");
        // Mock 查询语句和结果集
        stmt = mock(Statement.class);
        rs = mock(ResultSet.class);
        // 设置当 Connection.createStatement() 方法被调用时返回 Mock Statement 对象
        when(conn.createStatement()).thenReturn(stmt);
        // 设置当 Statement.executeQuery(sql) 方法被调用时返回 Mock ResultSet 对象
        when(stmt.executeQuery(querySql)).thenReturn(rs);
        // 设置当 ResultSet.next() 方法被调用时返回 true 和 false，模拟结果集中的多行行数据
        when(rs.next()).thenReturn(true, false);
        // 设置当 ResultSet.getString(columnIndex) 方法被调用时返回指定的列数据，模拟结果集中的多列数据
        when(rs.getString(1)).thenReturn("table1");
        doNothing().when(stmt).close();
        doNothing().when(rs).close();

        return conn;
    }
}