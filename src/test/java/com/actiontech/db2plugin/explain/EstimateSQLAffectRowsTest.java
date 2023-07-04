package com.actiontech.db2plugin.explain;

import com.actiontech.db2plugin.bean.PluginCache;
import com.actiontech.db2plugin.context.Context;
import com.actiontech.db2plugin.grpc.*;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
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
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.*;

/**
 * Estimate SQL Affect Rows测试类
 * @author zhsy
 * @date 2023-06-18
 */
@Slf4j
@RunWith(Parameterized.class)
public class EstimateSQLAffectRowsTest {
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

    public EstimateSQLAffectRowsTest(String inputSql, String expectedResult) {
        this.inputSql = inputSql;
        this.expectedResult = expectedResult;
    }

    @Parameterized.Parameters
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][]{
            // 查询table1
            {"select * from table1;", "{\"count\":\"0\",\"errMessage\":\"\"}"}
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
    public void testEstimateSQLAffectRows() {
        DriverGrpc.DriverBlockingStub driverBlockingStub;
        StringBuilder realResultBuilder = new StringBuilder(100);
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
            EstimateSQLAffectRowsResponse estimateSQLAffectRowsResponse = driverBlockingStub.estimateSQLAffectRows(
                    EstimateSQLAffectRowsRequest.newBuilder()
                    .setSession(session).setSql(AffectRowsSQL.newBuilder().setQuery(inputSql).build()).build());
            JSONObject result= new JSONObject();
            if (estimateSQLAffectRowsResponse != null) {
                Long count = estimateSQLAffectRowsResponse.getCount();
                String errMessage = estimateSQLAffectRowsResponse.getErrMessage();
                result.put("count", count.toString());
                result.put("errMessage", errMessage);
            }
            realResultBuilder.append(result.toJSONString());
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

        // 模拟查询
        String querySql = "SELECT count(*)\nFROM table1";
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
        when(rs.getInt(1)).thenReturn(0);
        doNothing().when(stmt).close();
        doNothing().when(rs).close();

        return conn;
    }
}
