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
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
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
        {"select * from table1;", "{\"classicResult\":{\"data\"" +
                        ":{\"columns\":" +
                        "[{\"name\":\"operator\",\"desc\":\"Operator\"}," +
                        "{\"name\":\"name\",\"desc\":\"Name\"}," +
                        "{\"name\":\"id\",\"desc\":\"Id\"}," +
                        "{\"name\":\"est_cardinality\",\"desc\":\"Est. Cardinality\"}," +
                        "{\"name\":\"total_cost\",\"desc\":\"Total Cost\"}]," +
                        "\"rows\":" +
                        "[{\"items\":[\"Return\",\"\",\"1\",\"11.000\",\"6.773\"]}," +
                        "{\"items\":[\"\",\"\",\"2\",\"11.000\",\"6.773\"]}," +
                        "{\"items\":[\"-\",\"TA: T1.TABLE1\",\"-\",\"11.000\",\"-\"]}," +
                        "{\"items\":[\"Index scan\",\"\",\"3\",\"11.000\",\"0.006\"]}," +
                        "{\"items\":[\"-\",\"IX: T1.IDX_NAME\",\"-\",\"11.000\",\"-\"]}]}}}"}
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
            pluginCache.setUserSchema(mockConn.getSchema());
            pluginCache.setCurrentSchema(mockConn.getSchema());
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
        Statement stmt;
        PreparedStatement pstmt;
        ResultSet rs;
        when(conn.getSchema()).thenReturn("T1");
        when(conn.getSchema().trim()).thenReturn("T1");
        when(conn.getSchema().trim().toUpperCase()).thenReturn("T1");

        // mock "EXPLAIN PLAN SET QUERYNO = %d FOR %s"
        String sql = "DELETE FROM T1.EXPLAIN_INSTANCE I WHERE EXISTS(SELECT 1 FROM T1.EXPLAIN_STATEMENT S WHERE S.EXPLAIN_TIME = I.EXPLAIN_TIME AND S.SOURCE_NAME = I.SOURCE_NAME AND S.SOURCE_SCHEMA = I.SOURCE_SCHEMA AND S.SOURCE_VERSION = I.SOURCE_VERSION AND QUERYNO = ?)";
        pstmt = mock(PreparedStatement.class);
        rs = mock(ResultSet.class);
        when(conn.prepareStatement(contains(sql))).thenReturn(pstmt);
        doNothing().when(pstmt).setInt(1, 123456);
        when(pstmt.execute()).thenReturn(true);
        doNothing().when(pstmt).close();
        doNothing().when(rs).close();

        // mock delete EXPLAIN_INSTANCE
        sql = "EXPLAIN PLAN SET QUERYNO =";
        pstmt = mock(PreparedStatement.class);
        rs = mock(ResultSet.class);
        when(conn.prepareStatement(contains(sql))).thenReturn(pstmt);
        when(pstmt.execute()).thenReturn(true);
        doNothing().when(pstmt).close();
        doNothing().when(rs).close();

        // mock query EXPLAIN_STATEMENT
        sql = "SELECT * FROM T1.EXPLAIN_STATEMENT WHERE QUERYNO = ";
        pstmt = mock(PreparedStatement.class);
        rs = mock(ResultSet.class);
        when(conn.prepareStatement(contains(sql))).thenReturn(pstmt);
        doNothing().when(pstmt).setInt(1, 123456);
        when(pstmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true, false);
        when(rs.getString("STATEMENT_TYPE")).thenReturn("S");
        when(rs.getString("EXPLAIN_REQUESTER")).thenReturn("T1");
        when(rs.getString("EXPLAIN_TIME"))
                .thenReturn(new Timestamp(System.currentTimeMillis()).toString());
        when(rs.getString("SOURCE_NAME")).thenReturn("SYSSH200");
        when(rs.getString("SOURCE_SCHEMA")).thenReturn("NULLID");
        when(rs.getString("SOURCE_VERSION")).thenReturn("");
        when(rs.getString("EXPLAIN_LEVEL")).thenReturn("P");
        when(rs.getInt("STMTNO")).thenReturn(1);
        when(rs.getInt("SECTNO")).thenReturn(2);
        when(rs.getDouble("TOTAL_COST")).thenReturn(0.0037747863680124283d);
        when(rs.getInt("QUERY_DEGREE")).thenReturn(1);
        when(rs.getString("STATEMENT_TEXT")).thenReturn("SELECT Q1.ID AS \"ID\", " +
                "Q1.NAME AS \"NAME\" FROM T1.TABLE1 AS Q1");
        doNothing().when(pstmt).close();
        doNothing().when(rs).close();

        // mock SELECT *  FROM T1.EXPLAIN_OBJECT WHERE EXPLAIN_REQUESTER = ...
        pstmt = mock(PreparedStatement.class);
        rs = mock(ResultSet.class);
        when(conn.prepareStatement(contains("SELECT *  FROM T1.EXPLAIN_OBJECT WHERE EXPLAIN_REQUESTER =")))
                .thenReturn(pstmt);
        doNothing().when(pstmt).setString(1, "T1");
        doNothing().when(pstmt).setTimestamp(2, null);
        doNothing().when(pstmt).setString(3, "SYSSH200");
        doNothing().when(pstmt).setString(4, "NULLID");
        doNothing().when(pstmt).setString(5, "");
        doNothing().when(pstmt).setString(6, "P");
        doNothing().when(pstmt).setInt(7, 123456);
        doNothing().when(pstmt).setInt(8, 123456);
        when(pstmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true, true, false);
        when(rs.getString("OBJECT_SCHEMA")).thenReturn("T1", "T1");
        when(rs.getString("OBJECT_NAME")).thenReturn("TABLE1", "IDX_NAME");
        when(rs.getString("OBJECT_TYPE")).thenReturn("TA", "IX");
        when(rs.getTimestamp("CREATE_TIME")).thenReturn(null, null);
        when(rs.getInt("COLUMN_COUNT")).thenReturn(2, 1);
        when(rs.getInt("ROW_COUNT")).thenReturn(11, 11);
        when(rs.getInt("WIDTH")).thenReturn(21, -1);
        when(rs.getLong("PAGES")).thenReturn(108L, 108L);
        when(rs.getString("DISTINCT")).thenReturn("N", "N");
        when(rs.getString("TABLESPACE_NAME")).thenReturn("TABLE41_TABLESPACE", "TABLE41_TABLESPACE");
        when(rs.getDouble("OVERHEAD")).thenReturn(6.724999904632568, 6.724999904632568);
        when(rs.getDouble("TRANSFER_RATE")).thenReturn(0.03999999910593033, 0.03999999910593033);
        when(rs.getInt("PREFETCHSIZE")).thenReturn(32, 32);
        when(rs.getInt("EXTENTSIZE")).thenReturn(32, 32);
        when(rs.getDouble("CLUSTER")).thenReturn(-1.0, 100.0);
        when(rs.getLong("NLEAF")).thenReturn(-1L, 1L);
        when(rs.getInt("NLEVELS")).thenReturn(-1, 1);
        when(rs.getLong("OVERFLOW")).thenReturn(0L, -1L);
        when(rs.getLong("FIRSTKEYCARD")).thenReturn(-1L, 3L);
        when(rs.getLong("FIRST2KEYCARD")).thenReturn(-1L, -1L);
        when(rs.getLong("FIRST3KEYCARD")).thenReturn(-1L, -1L);
        when(rs.getLong("FIRST4KEYCARD")).thenReturn(-1L, -1L);
        when(rs.getLong("SEQUENTIAL_PAGES")).thenReturn(-1L, 0L);
        when(rs.getInt("DENSITY")).thenReturn(-1, 0);
        when(rs.getString("STATS_SRC")).thenReturn("1","1");
        when(rs.getDouble("AVERAGE_SEQUENCE_GAP")).thenReturn(-1.0, 0.0);
        when(rs.getDouble("AVERAGE_SEQUENCE_FETCH_GAP")).thenReturn(-1.0, -1.0);
        when(rs.getDouble("AVERAGE_SEQUENCE_PAGES")).thenReturn(-1.0, 0.0);
        when(rs.getDouble("AVERAGE_SEQUENCE_FETCH_PAGES")).thenReturn(-1.0, -1.0);
        when(rs.getDouble("AVERAGE_RANDOM_FETCH_PAGES")).thenReturn(-1.0, -1.0);
        when(rs.getLong("NUMRIDS")).thenReturn(-1L, 11L);
        when(rs.getLong("NUMRIDS_DELETED")).thenReturn(-1L, 0L);
        when(rs.getLong("NUM_EMPTY_LEAFS")).thenReturn(-1L, 0L);
        when(rs.getLong("ACTIVE_BLOCKS")).thenReturn(-1l, -1L);
        when(rs.getLong("NUM_DATA_PARTS")).thenReturn(1l, -1L);
        when(rs.getString("NULLKEYS")).thenReturn(null, "Y");
        doNothing().when(pstmt).close();
        doNothing().when(rs).close();

        // mock SELECT *  FROM T1.EXPLAIN_OPERATOR WHERE EXPLAIN_REQUESTER =
        pstmt = mock(PreparedStatement.class);
        rs = mock(ResultSet.class);
        when(conn.prepareStatement(contains("SELECT *  FROM T1.EXPLAIN_OPERATOR WHERE EXPLAIN_REQUESTER =")))
                .thenReturn(pstmt);
        doNothing().when(pstmt).setString(1, "T1");
        doNothing().when(pstmt).setTimestamp(2, null);
        doNothing().when(pstmt).setString(3, "SYSSH200");
        doNothing().when(pstmt).setString(4, "NULLID");
        doNothing().when(pstmt).setString(5, "");
        doNothing().when(pstmt).setString(6, "P");
        doNothing().when(pstmt).setInt(7, 123456);
        doNothing().when(pstmt).setInt(8, 123456);
        when(pstmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true, true, true, false);
        when(rs.getString("OPERATOR_TYPE")).thenReturn("RETURN","", "IXSCAN");
        when(rs.getInt("OPERATOR_ID")).thenReturn(1,2, 3);
        when(rs.getDouble("TOTAL_COST"))
                .thenReturn(6.772822856903076, 6.772822856903076, 0.005563176237046719);
        doNothing().when(pstmt).close();
        doNothing().when(rs).close();

        // mock SELECT * FROM T1.EXPLAIN_ARGUMENT WHERE EXPLAIN_REQUESTER =
        pstmt = mock(PreparedStatement.class);
        rs = mock(ResultSet.class);
        when(conn.prepareStatement(contains("SELECT * FROM T1.EXPLAIN_ARGUMENT WHERE EXPLAIN_REQUESTER =")))
                .thenReturn(pstmt);
        doNothing().when(pstmt).setString(1, "T1");
        doNothing().when(pstmt).setTimestamp(2, null);
        doNothing().when(pstmt).setString(3, "SYSSH200");
        doNothing().when(pstmt).setString(4, "NULLID");
        doNothing().when(pstmt).setString(5, "");
        doNothing().when(pstmt).setString(6, "P");
        doNothing().when(pstmt).setInt(7, 123456);
        doNothing().when(pstmt).setInt(8, 123456);
        doNothing().when(pstmt).setInt(9, 1);
        when(pstmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true, false);
        //when(rs.getString("OPERATOR_TYPE")).thenReturn("Return");
        doNothing().when(pstmt).close();
        doNothing().when(rs).close();

        // mock SELECT *  FROM T1.EXPLAIN_STREAM WHERE EXPLAIN_REQUESTER =
        pstmt = mock(PreparedStatement.class);
        rs = mock(ResultSet.class);
        when(conn.prepareStatement(contains("SELECT *  FROM T1.EXPLAIN_STREAM WHERE EXPLAIN_REQUESTER =")))
                .thenReturn(pstmt);
        doNothing().when(pstmt).setString(1, "T1");
        doNothing().when(pstmt).setTimestamp(2, null);
        doNothing().when(pstmt).setString(3, "SYSSH200");
        doNothing().when(pstmt).setString(4, "NULLID");
        doNothing().when(pstmt).setString(5, "");
        doNothing().when(pstmt).setString(6, "P");
        doNothing().when(pstmt).setInt(7, 123456);
        doNothing().when(pstmt).setInt(8, 123456);
        doNothing().when(pstmt).setInt(9, 1);
        when(pstmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true, true, true, true, false);
        when(rs.getInt("STREAM_ID")).thenReturn(1, 2, 3, 4);
        when(rs.getString("SOURCE_TYPE")).thenReturn("D", "O", "D", "O");
        when(rs.getInt("SOURCE_ID")).thenReturn(-1, 3, -1, 2);
        when(rs.getString("TARGET_TYPE")).thenReturn("O","O", "O", "O");
        when(rs.getInt("TARGET_ID")).thenReturn(3, 2, 2, 1);
        when(rs.getString("OBJECT_SCHEMA")).thenReturn("T1", "T1", "T1", "T1");
        when(rs.getString("OBJECT_NAME")).thenReturn("IDX_NAME", "", "TABLE1", "");
        when(rs.getDouble("STREAM_COUNT")).thenReturn(11.0, 11.0, 11.0, 11.0);
        when(rs.getInt("STREAM_NAME")).thenReturn(1, 2, 3, 4);
        doNothing().when(pstmt).close();
        doNothing().when(rs).close();

        // mock SELECT * FROM T1.EXPLAIN_PREDICATE WHERE EXPLAIN_REQUESTER =
        pstmt = mock(PreparedStatement.class);
        rs = mock(ResultSet.class);
        when(conn.prepareStatement(contains("SELECT * FROM T1.EXPLAIN_PREDICATE WHERE EXPLAIN_REQUESTER =")))
                .thenReturn(pstmt);
        doNothing().when(pstmt).setString(1, "T1");
        doNothing().when(pstmt).setTimestamp(2, null);
        doNothing().when(pstmt).setString(3, "SYSSH200");
        doNothing().when(pstmt).setString(4, "NULLID");
        doNothing().when(pstmt).setString(5, "");
        doNothing().when(pstmt).setString(6, "P");
        doNothing().when(pstmt).setInt(7, 123456);
        doNothing().when(pstmt).setInt(8, 123456);
        when(pstmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true, false);
        //when(rs.getString("OPERATOR_TYPE")).thenReturn("Return");
        doNothing().when(pstmt).close();
        doNothing().when(rs).close();

        // mock "SELECT count(*) count FROM SYSCAT.ROUTINES WHERE ROUTINETYPE = 'F'
        // AND ROUTINENAME = ? AND ROUTINESCHEMA = ?";
        pstmt = mock(PreparedStatement.class);
        rs = mock(ResultSet.class);
        when(conn.prepareStatement(String.format("SELECT count(*) count FROM SYSCAT.ROUTINES WHERE ROUTINETYPE = 'F'" +
                " AND ROUTINENAME = ? AND ROUTINESCHEMA = ?"))).thenReturn(pstmt);
        doNothing().when(pstmt).setString(1, "EXPLAIN_GET_MSGS");
        doNothing().when(pstmt).setString(2, "T1");
        when(pstmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true, false);
        when(rs.getInt("count")).thenReturn(0);
        doNothing().when(pstmt).close();
        doNothing().when(rs).close();

        // 模拟连接和执行存储过程
        CallableStatement callableStatement = mock(CallableStatement.class);
        when(conn.prepareCall(String.format("{CALL SYSPROC.SYSINSTALLOBJECTS('EXPLAIN', 'C', NULL, ?)}")))
                .thenReturn(callableStatement);
        doNothing().doThrow(new RuntimeException()).when(callableStatement).setString(1, "T1");
        when(callableStatement.execute()).thenReturn(true);
        doNothing().doThrow(new RuntimeException()).when(callableStatement).close();

        // 模拟查询
        String querySql = String.format("SELECT TABNAME FROM SYSCAT.TABLES WHERE TABSCHEMA =");
        // Mock 查询语句和结果集
        stmt = mock(Statement.class);
        rs = mock(ResultSet.class);
        // 设置当 Connection.createStatement() 方法被调用时返回 Mock Statement 对象
        when(conn.createStatement()).thenReturn(stmt);
        // 设置当 Statement.executeQuery(sql) 方法被调用时返回 Mock ResultSet 对象
        when(stmt.executeQuery(contains(querySql))).thenReturn(rs);
        // 设置当 ResultSet.next() 方法被调用时返回 true 和 false，模拟结果集中的多行行数据
        when(rs.next()).thenReturn(true, false);
        // 设置当 ResultSet.getString(columnIndex) 方法被调用时返回指定的列数据，模拟结果集中的多列数据
        when(rs.getString(1)).thenReturn("TABLE1");
        doNothing().when(stmt).close();
        doNothing().when(rs).close();

        return conn;
    }
}