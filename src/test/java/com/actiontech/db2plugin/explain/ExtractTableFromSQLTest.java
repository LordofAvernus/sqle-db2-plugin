package com.actiontech.db2plugin.explain;

import com.actiontech.db2plugin.bean.PluginCache;
import com.actiontech.db2plugin.context.Context;
import com.actiontech.db2plugin.grpc.*;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import io.grpc.testing.GrpcServerRule;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.*;

/**
 * Extract Table From SQL测试类
 * @author zhsy
 * @date 2023-06-18
 */
@Slf4j
@RunWith(Parameterized.class)
public class ExtractTableFromSQLTest {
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

    public ExtractTableFromSQLTest(String inputSql, String expectedResult) {
        this.inputSql = inputSql;
        this.expectedResult = expectedResult;
    }

    @Parameterized.Parameters
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][]{
            // 查询table1
            {"select * from table1;", "{\"tables\":[{\"schema\":\"T1\",\"name\":\"TABLE1\"}]}"}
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
    public void testExtractTableFromSQL() {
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
            ExtractTableFromSQLResponse extractTableFromSQLResponse = driverBlockingStub.extractTableFromSQL(
                    ExtractTableFromSQLRequest.newBuilder().setSession(session)
                            .setSql(ExtractedSQL.newBuilder().setQuery(inputSql).build()).build());
            JSONObject tablas = new JSONObject();
            JSONArray jsonArray = new JSONArray();
            if (extractTableFromSQLResponse != null) {
                List<Table> tablesList = extractTableFromSQLResponse.getTablesList();
                for (Table table : tablesList) {
                    JSONObject eachObj = new JSONObject();
                    eachObj.put("schema", table.getSchema());
                    eachObj.put("name", table.getName());
                    jsonArray.add(eachObj);
                }
                tablas.put("tables", jsonArray);
            }
            realResultBuilder.append(tablas.toJSONString());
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
        String querySql = String.format("SELECT TABNAME FROM SYSCAT.TABLES WHERE TABSCHEMA = '%s';", "T1");
        // Mock 查询语句和结果集
        Statement stmt = mock(Statement.class);
        ResultSet rs = mock(ResultSet.class);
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
