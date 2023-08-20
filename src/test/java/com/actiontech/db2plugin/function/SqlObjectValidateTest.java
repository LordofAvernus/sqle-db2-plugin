package com.actiontech.db2plugin.function;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import com.actiontech.db2plugin.bean.PluginCache;
import com.actiontech.db2plugin.context.Context;
import com.actiontech.db2plugin.context.ContextResponse;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import com.actiontech.db2plugin.util.ValidateBasicObject;
import com.alibaba.druid.mock.MockConnection;
import com.alibaba.druid.mock.MockDriver;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collection;
import java.util.Properties;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

/**
 * sql基本对象校验测试类
 * @author zhsy
 * @date 2023-06-18
 */
@RunWith(Parameterized.class)
public class SqlObjectValidateTest {
    private final String inputSql;
    private final String expectedResult;

    public SqlObjectValidateTest(String inputSql, String expectedResult) {
        this.inputSql = inputSql;
        this.expectedResult = expectedResult;
    }

    @Parameters
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][]{
        // create schema
        {"create schema schema1;", "true"},
        // drop schema
        {"drop schema schema1;", "false"},
        // create table
        {"create table t1(id integer,name varchar(100));", "true"},
        // drop table
        {"drop table t1;", "false"},
        // create index
        {"CREATE INDEX t1_index_name ON t1(name);", "false"},
        // drop index
        {"DROP INDEX t1_index_name;", "true"},
        });
    }

    @Test
    public void testSqlObjectValidate() {
        String result = "";
        MockDriver mockDriver = new MockDriver();
        Connection mockConn = new TestMockConnection(mockDriver, null, null, "T1");
        try {
            String sessionId = "123e4567-e89b-12d3-a456-426614174000";
            PluginCache pluginCache = new PluginCache();
            pluginCache.setCurrentSchema("T1");
            pluginCache.setConn(mockConn);
            Context context = Context.init(mockConn);
            context.getCurrentSchema().set("T1");
            pluginCache.getContext().set(context);
            Db2PluginGrpcServer.sessionMap.put(sessionId, pluginCache);
            ContextResponse contextResponse = ValidateBasicObject.validateBasicObject(sessionId, inputSql);
            switch (inputSql) {
                case "create schema schema1;":
                case "drop schema schema1;":
                case "create table t1(id integer,name varchar(100));":
                case "drop table t1;":
                case "CREATE INDEX t1_index_name ON t1(name);":
                case "DROP INDEX t1_index_name;":
                    result = contextResponse.getCode() == 1 ? "true" : "false";
                    break;
                default:
                    break;
            }
            assertEquals(expectedResult, result);
        } catch (Throwable e) {
            fail(ExceptionUtils.getFullStackTrace(e) + "测试sql:" + inputSql + "\n目标结果:" + expectedResult);
        }
    }

    private static class TestMockConnection extends MockConnection {
        private final String schema;
        public TestMockConnection(MockDriver driver, String url, Properties connectProperties, String schema) {
            super(driver, url, connectProperties);
            this.schema = schema;
        }
        @Override
        public void setSchema(String schema) throws SQLException {
            super.setSchema(schema);
        }
        @Override
        public String getSchema() {
            return this.schema;
        }
    }
}
