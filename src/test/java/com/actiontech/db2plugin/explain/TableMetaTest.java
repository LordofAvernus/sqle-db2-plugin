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
 * Table Meta测试类
 * @author zhsy
 * @date 2023-06-18
 */
@Slf4j
@RunWith(Parameterized.class)
public class TableMetaTest {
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

    public TableMetaTest(String inputSql, String expectedResult) {
        this.inputSql = inputSql;
        this.expectedResult = expectedResult;
    }

    @Parameterized.Parameters
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][]{
            // 查询table1
            {"select * from table1;", "{\"tableMeta\":{\"columnsInfo\":{\"data\":{\"columns\":[{\"name\":\"COLNAME\",\"desc\":\"列名\"},{\"name\":\"TYPENAME\",\"desc\":\"列类型\"},{\"name\":\"LENGTH\",\"desc\":\"列长度\"},{\"name\":\"NULLS\",\"desc\":\"是否可以为空\"},{\"name\":\"KEYSEQ\",\"desc\":\"列索引\"},{\"name\":\"DEFAULT\",\"desc\":\"默认值\"},{\"name\":\"REMARKS\",\"desc\":\"列说明\"}],\"rows\":[{\"items\":[\"ID\",\"INTEGER\",\"4\",\"Y\",\"-\",\"\",\"\"]},{\"items\":[\"NAME\",\"VARCHAR\",\"100\",\"Y\",\"-\",\"\",\"\"]}]}},\"indexesInfo\":{\"data\":{\"columns\":[{\"name\":\"COLUMN_NAME\",\"desc\":\"列名\"},{\"name\":\"INDNAME\",\"desc\":\"索引名\"},{\"name\":\"UNIQUERULE\",\"desc\":\"唯一性\"},{\"name\":\"IID\",\"desc\":\"列序列\"},{\"name\":\"INDCARD\",\"desc\":\"基数\"},{\"name\":\"NULLKEYS\",\"desc\":\"是否可以为空\"},{\"name\":\"INDEXTYPE\",\"desc\":\"索引类型\"},{\"name\":\"REMARKS\",\"desc\":\"备注\"}],\"rows\":[{\"items\":[\"ID+NAME\",\"INDEX_NAME_1\",\"YES\",\"1\",\"0\",\"YES\",\"REG \",\"-\"]},{\"items\":[\"ID\",\"SQL230612052738040\",\"NO\",\"1\",\"0\",\"YES\",\"REG \",\"-\"]},{\"items\":[\"ID\",\"SQL230620075518780\",\"NO\",\"1\",\"0\",\"YES\",\"REG \",\"-\"]},{\"items\":[\"ID\",\"SQL230616034826040\",\"NO\",\"1\",\"0\",\"YES\",\"REG \",\"-\"]}]}},\"createTableSQL\":\"\\nCREATE TABLE \\\"DB2INST1\\\".\\\"TABLE1\\\"  (\\n\\t\\t  \\\"ID\\\" INTEGER , \\n\\t\\t  \\\"NAME\\\" VARCHAR(100 OCTETS) )   \\n\\t\\t IN \\\"TABLE41_TABLESPACE\\\"  \\n\\t\\t ORGANIZE BY ROW; \\n\",\"message\":\"\"}}"}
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
    public void testTableMeta() {
        DriverGrpc.DriverBlockingStub driverBlockingStub;
        StringBuilder realResultBuilder = new StringBuilder(500);
        try {
            Connection mockConn = mockData(inputSql);
            grpcServerRule.getServiceRegistry().addService(new Db2PluginGrpcServer.DriverImpl());
            driverBlockingStub = DriverGrpc.newBlockingStub(grpcServerRule.getChannel());
            Context context = Context.init(mockConn);
            context.getCurrentSchema().set("T1");
            PluginCache pluginCache = new PluginCache();
            pluginCache.setCurrentSchema("T1");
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
            GetTableMetaResponse getTableMetaResponse = driverBlockingStub.getTableMeta(GetTableMetaRequest.newBuilder()
                    .setSession(session).setTable(Table.newBuilder().setName("TABLE1").setSchema("DB2INST1").build())
                    .build());
            if (getTableMetaResponse != null) {
                TableMeta tableMetaObj = getTableMetaResponse.getTableMeta();
                JSONObject tableMeta = new JSONObject(true);
                ColumnsInfo columnsInfo = tableMetaObj.getColumnsInfo();
                List<TabularDataHead> columnsList = columnsInfo.getData().getColumnsList();
                JSONArray columns = new JSONArray();
                for (TabularDataHead tabularDataHead : columnsList) {
                    JSONObject eachObj = new JSONObject(true);
                    eachObj.put("name", tabularDataHead.getName());
                    eachObj.put("desc", tabularDataHead.getDesc());
                    columns.add(eachObj);
                }
                List<TabularDataRows> rowsList = columnsInfo.getData().getRowsList();
                JSONArray rowsArray = new JSONArray();
                JSONObject items;
                for (TabularDataRows tbularDataRows : rowsList) {
                    items = new JSONObject(true);
                    JSONArray itemArray = new JSONArray();
                    ProtocolStringList itemsList = tbularDataRows.getItemsList();
                    itemArray.addAll(itemsList);
                    items.put("items",itemArray);
                    rowsArray.add(items);
                }
                JSONObject data = new JSONObject(true);
                data.put("columns", columns);
                data.put("rows", rowsArray);
                JSONObject  columnsInfoJson = new JSONObject(true);
                columnsInfoJson.put("data", data);
                tableMeta.put("columnsInfo", columnsInfoJson);

                data = new JSONObject(true);
                IndexesInfo indexesInfo = tableMetaObj.getIndexesInfo();
                columnsList = indexesInfo.getData().getColumnsList();
                columns = new JSONArray();
                for (TabularDataHead tabularDataHead : columnsList) {
                    JSONObject eachObj = new JSONObject(true);
                    eachObj.put("name", tabularDataHead.getName());
                    eachObj.put("desc", tabularDataHead.getDesc());
                    columns.add(eachObj);
                }
                rowsList = indexesInfo.getData().getRowsList();
                rowsArray = new JSONArray();
                for (TabularDataRows tbularDataRows : rowsList) {
                    items = new JSONObject(true);
                    JSONArray itemArray = new JSONArray();
                    ProtocolStringList itemsList = tbularDataRows.getItemsList();
                    itemArray.addAll(itemsList);
                    items.put("items",itemArray);
                    rowsArray.add(items);
                }
                data = new JSONObject(true);
                data.put("columns", columns);
                data.put("rows", rowsArray);
                JSONObject indexInfoJson = new JSONObject(true);
                indexInfoJson.put("data", data);
                tableMeta.put("indexesInfo", indexInfoJson);

                tableMeta.put("createTableSQL", tableMetaObj.getCreateTableSQL());
                tableMeta.put("message", tableMetaObj.getMessage());
                JSONObject json = new JSONObject(true);
                json.put("tableMeta", tableMeta);
                realResultBuilder.append(json.toJSONString());
            }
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
        Statement mockStatement = mock(Statement.class);
        when(conn.getSchema()).thenReturn("T1");

        int stmtNo = 123456;
        String explainSql = String.format("EXPLAIN PLAN SET QUERYNO = %d FOR %s", stmtNo, inputSql);
        when(conn.createStatement()).thenReturn(mockStatement);
        when(mockStatement.execute(explainSql)).thenReturn(true);
        ResultSet mockResultSet = mock(ResultSet.class);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getString("STATEMENT_TYPE")).thenReturn("S ");
        when(mockResultSet.getString("EXPLAIN_REQUESTER")).thenReturn("DB2INST1");
        when(mockResultSet.getTimestamp("EXPLAIN_TIME"))
                .thenReturn(new Timestamp(System.currentTimeMillis()));
        when(mockResultSet.getString("SOURCE_NAME")).thenReturn("SYSSH200");
        when(mockResultSet.getString("SOURCE_SCHEMA")).thenReturn("NULLID");
        when(mockResultSet.getString("SOURCE_VERSION")).thenReturn("");
        when(mockResultSet.getString("EXPLAIN_LEVEL")).thenReturn("P");
        when(mockResultSet.getInt("STMTNO")).thenReturn(1);
        when(mockResultSet.getInt("SECTNO")).thenReturn(2);
        when(mockResultSet.getDouble("TOTAL_COST")).thenReturn(0.0037747863680124283d);
        when(mockResultSet.getInt("QUERY_DEGREE")).thenReturn(1);
        when(mockResultSet.getString("STATEMENT_TEXT")).thenReturn("SELECT Q1.ID AS \"ID\", Q1.NAME AS \"NAME\" FROM DB2INST1.TABLE1 AS Q1");
        // 设置Mock Statement以返回 Mock ResultSet
        when(mockStatement.executeQuery(anyString())).thenReturn(mockResultSet);

        // Mock 查询语句和结果集
        String sql = "SELECT LOCK_TIME FROM EXPLAIN_LOCK WHERE SCHEMA_NAME='T1'";
        PreparedStatement pstmt = mock(PreparedStatement.class);
        ResultSet rs = mock(ResultSet.class);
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

        // 模拟查询
        String querySql = String.format("SELECT TABNAME FROM SYSCAT.TABLES WHERE TABSCHEMA = '%s';", "T1");
        // Mock 查询语句和结果集
        Statement stmt = mock(Statement.class);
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

        String queryColumnsSql =
                String.format("SELECT * FROM SYSCAT.COLUMNS T WHERE T.TABSCHEMA = '%s' AND T.TABNAME = '%s';",
                        "T1", "TABLE1");
        // Mock 查询语句和结果集
        stmt = mock(Statement.class);
        rs = mock(ResultSet.class);
        // 设置当 Connection.createStatement() 方法被调用时返回 Mock Statement 对象
        when(conn.createStatement()).thenReturn(stmt);
        // 设置当 Statement.executeQuery(sql) 方法被调用时返回 Mock ResultSet 对象
        when(stmt.executeQuery(queryColumnsSql)).thenReturn(rs);
        // 设置当 ResultSet.next() 方法被调用时返回 true 和 false，模拟结果集中的多行行数据
        when(rs.next()).thenReturn(true, false);
        when(rs.getString("COLNAME")).thenReturn("ID");
        doNothing().when(stmt).close();
        doNothing().when(rs).close();

        return conn;
    }
}
