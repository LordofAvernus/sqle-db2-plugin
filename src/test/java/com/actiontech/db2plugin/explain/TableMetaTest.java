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
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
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
            {"select * from table1;", "{\"tableMeta\":{" +
                    "\"columnsInfo\":{\"data\":{\"columns\":[{" +
                    "\"name\":\"COLNAME\",\"desc\":\"列名\"}," +
                    "{\"name\":\"TYPENAME\",\"desc\":\"列类型\"}," +
                    "{\"name\":\"LENGTH\",\"desc\":\"列长度\"}," +
                    "{\"name\":\"NULLS\",\"desc\":\"是否可以为空\"}," +
                    "{\"name\":\"KEYSEQ\",\"desc\":\"列索引\"}," +
                    "{\"name\":\"DEFAULT\",\"desc\":\"默认值\"}," +
                    "{\"name\":\"REMARKS\",\"desc\":\"列说明\"}]," +
                    "\"rows\":[" +
                    "{\"items\":[\"ID\",\"INTEGER\",\"4\",\"Y\",\"-\",\"\",\"\"]}," +
                    "{\"items\":[\"NAME\",\"VARCHAR\",\"100\",\"Y\",\"-\",\"\",\"\"]}]}}," +
                    "\"indexesInfo\":{\"data\":{\"columns\":[{\"name\":\"COLUMN_NAME\",\"desc\":\"列名\"}," +
                    "{\"name\":\"INDNAME\",\"desc\":\"索引名\"},{\"name\":\"UNIQUERULE\",\"desc\":\"唯一性\"}," +
                    "{\"name\":\"IID\",\"desc\":\"列序列\"},{\"name\":\"INDCARD\",\"desc\":\"基数\"}," +
                    "{\"name\":\"NULLKEYS\",\"desc\":\"是否可以为空\"},{\"name\":\"INDEXTYPE\",\"desc\":\"索引类型\"}," +
                    "{\"name\":\"REMARKS\",\"desc\":\"备注\"}]," +
                    "\"rows\":[{\"items\":[\"NAME\",\"IDX_NAME\",\"NO\",\"1\",\"-1\",\"YES\",\"REG\",\"-\"]}]}}," +
                    "\"createTableSQL\":\"\\nCREATE TABLE T1.TABLE1  (\\n\\t\\t  ID " +
                    "INTEGER , \\n\\t\\t  NAME VARCHAR(100 OCTETS) )   \\n\\t\\t IN " +
                    "TABLE41_TABLESPACE  \\n\\t\\t ORGANIZE BY ROW; \\n\"," +
                    "\"message\":\"\"}}"}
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
                    .setSession(session).setTable(Table.newBuilder().setName("TABLE1").setSchema("T1").build())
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
        when(conn.getSchema()).thenReturn("T1");

        // 模拟查询
        String sql = String.format("SELECT TABNAME FROM SYSCAT.TABLES WHERE TABSCHEMA =;");
        // Mock 查询语句和结果集
        Statement stmt = mock(Statement.class);
        ResultSet rs = mock(ResultSet.class);
        // 设置当 Connection.createStatement() 方法被调用时返回 Mock Statement 对象
        when(conn.createStatement()).thenReturn(stmt);
        // 设置当 Statement.executeQuery(sql) 方法被调用时返回 Mock ResultSet 对象
        when(stmt.executeQuery(contains(sql))).thenReturn(rs);
        // 设置当 ResultSet.next() 方法被调用时返回 true 和 false，模拟结果集中的多行行数据
        when(rs.next()).thenReturn(true, false);
        // 设置当 ResultSet.getString(columnIndex) 方法被调用时返回指定的列数据，模拟结果集中的多列数据
        when(rs.getString(1)).thenReturn("TABLE1");
        doNothing().when(stmt).close();
        doNothing().when(rs).close();

        // mock SELECT * FROM SYSCAT.COLUMNS T WHERE T.TABSCHEMA = ? AND T.TABNAME = ?;
        sql = "SELECT * FROM SYSCAT.COLUMNS T WHERE T.TABSCHEMA = ? AND T.TABNAME = ?;";
        PreparedStatement pstmt = mock(PreparedStatement.class);
        rs = mock(ResultSet.class);
        when(conn.prepareStatement(sql)).thenReturn(pstmt);
        doNothing().when(pstmt).setString(1, "T1");
        doNothing().when(pstmt).setString(2, "TABLE1");
        when(pstmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true, true, false);
        when(rs.getString("COLNAME")).thenReturn("ID","NAME");
        when(rs.getString("TYPENAME")).thenReturn("INTEGER", "VARCHAR");
        when(rs.getString("LENGTH")).thenReturn("4", "100");
        when(rs.getString("NULLS")).thenReturn("Y", "Y");
        when(rs.getString("KEYSEQ")).thenReturn(null, null);
        when(rs.getString("DEFAULT")).thenReturn("", "");
        when(rs.getString("REMARKS")).thenReturn("", "");
        doNothing().when(pstmt).close();
        doNothing().when(rs).close();

        // mock SELECT SUBSTR(COLNAMES ,2) AS COLUMN_NAME,* FROM syscat.INDEXES WHERE TABNAME  = ? with ur;
        sql = String.format("SELECT SUBSTR(COLNAMES ,2) AS COLUMN_NAME,* FROM syscat.INDEXES " +
                "WHERE TABSCHEMA = ? AND TABNAME  = ? with ur;");
        // Mock 查询语句和结果集
        pstmt = mock(PreparedStatement.class);
        rs = mock(ResultSet.class);
        when(conn.prepareStatement(sql)).thenReturn(pstmt);
        doNothing().when(pstmt).setString(1, "T1");
        doNothing().when(pstmt).setString(2, "TABLE1");
        when(pstmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true, false);
        when(rs.getString("COLUMN_NAME")).thenReturn("NAME");
        when(rs.getString("INDNAME")).thenReturn("IDX_NAME");
        when(rs.getString("UNIQUERULE")).thenReturn("NO");
        when(rs.getString("IID")).thenReturn("1");
        when(rs.getString("INDCARD")).thenReturn("-1");
        when(rs.getString("NULLKEYS")).thenReturn("Y");
        when(rs.getString("INDEXTYPE")).thenReturn("REG");
        when(rs.getString("REMARKS")).thenReturn("-");
        doNothing().when(pstmt).close();
        doNothing().when(rs).close();

        // mock createTableSQL
        // 创建CallableStatement的Mock对象
        CallableStatement callableStatement = mock(CallableStatement.class);
        // 设置mock对象在调用prepareCall方法时返回CallableStatement的mock对象
        when(conn.prepareCall(anyString())).thenReturn(callableStatement);
        // 设置mock对象的执行结果
        doNothing().when(callableStatement).setString(eq(1), anyString());
        when(callableStatement.execute()).thenReturn(true);
        when(callableStatement.getString(1)).thenReturn("123456789");
        doNothing().when(callableStatement).close();
        sql = String.format("SELECT OP_TOKEN,OBJ_SCHEMA,OBJ_NAME,OBJ_TYPE,SQL_OPERATION," +
                "sql_stmt FROM SYSTOOLS.DB2LOOK_INFO WHERE OBJ_SCHEMA = ? and OBJ_NAME = ? " +
                "AND OP_TOKEN= ? order by OP_SEQUENCE ASC;");
        pstmt = mock(PreparedStatement.class);
        rs = mock(ResultSet.class);
        when(conn.prepareStatement(sql)).thenReturn(pstmt);
        doNothing().when(pstmt).setString(1, "T1");
        doNothing().when(pstmt).setString(2, "TABLE1");
        doNothing().when(pstmt).setString(3, "123456789");
        when(pstmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true, false);
        when(rs.getString("sql_stmt")).thenReturn("\nCREATE TABLE T1.TABLE1  " +
                "(\n\t\t  ID INTEGER , \n\t\t  NAME VARCHAR(100 OCTETS) )   \n\t\t IN " +
                "TABLE41_TABLESPACE  \n\t\t ORGANIZE BY ROW; ");
        doNothing().when(pstmt).close();
        doNothing().when(rs).close();

        return conn;
    }
}
