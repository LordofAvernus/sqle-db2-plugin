package com.actiontech.db2plugin.function;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.*;

import com.actiontech.db2plugin.bean.PluginCache;
import com.actiontech.db2plugin.context.Context;
import com.actiontech.db2plugin.context.ContextResponse;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import com.actiontech.db2plugin.util.ValidateBasicObject;
import com.alibaba.druid.mock.MockConnection;
import com.alibaba.druid.mock.MockDriver;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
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
    return Arrays.asList(
        new Object[][] {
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
          {"DROP INDEX t1_index_name;", "false"},
          // insert,update,delete,select校验schema是否存在
          {"insert into db3.table1(id) values(1);", "false"},
          {"update db3.table1 set id = 1 where id > 0;", "false"},
          {"delete from db3.table1 where id > 0;", "false"},
          {"select t.id from db3.table1 t,db3.table2 x where t.id > 0;", "false"},
          // insert,update,delete,select校验table是否存在
          {"insert into T1.table1(id) values(1);", "false"},
          {"update T1.table1 set id = 1 where id > 0;", "false"},
          {"delete from T1.table1 where id > 0;", "false"},
          {"select t.id from T1.table1 t,T1.table2 x where t.id > 0;", "false"},
          // 列校验如下：
          // update：只检查set后的列是否存在，列后面条件中的列不校验，where条件中的列不校验
          // delete：校验where后面的列，列关联子查询中列不校验
          // insert：校验insert into test(column1,...),中的column1...，where条件后的列不校验
          {"insert into db1.table1(id1) values(1);", "false"},
          {"update db1.table1 set id1 = 1 where id > 0;", "false"},
          {"delete from db1.table1 where id1 > 0;", "false"},
          // select语句支持校验子查询和join的schema和table是否存在: 子查询测试sql，校验schema存在
          {"select t.id from db2.table2 t where t.id in (select id from db3.table3);", "false"},
          // select语句支持校验子查询和join的schema和table是否存在: 子查询测试sql，校验table存在
          {"select t.id from T1.table2 t where t.id in (select id from T1.table3);", "false"},
          // join测试sql，校验schema存在
          {"select t.id from db2.table2 t1 inner join db2.table3 t2 on t1.id = t2.id;", "false"},
          {"select t.id from db2.table2 t1 left join db2.table3 t2 on t1.id = t2.id;", "false"},
          {"select t.id from db2.table2 t1 right join db2.table3 t2 on t1.id = t2.id;", "false"},
          {"select t.id from db2.table2 t1 full join db2.table3 t2 on t1.id = t2.id;", "false"},
          // join测试sql，校验table存在
          {"select t.id from T1.table2 t1 inner join T1.table3 t2 on t1.id = t2.id;", "false"},
          {"select t.id from T1.table2 t1 left join T1.table3 t2 on t1.id = t2.id;", "false"},
          {"select t.id from T1.table2 t1 right join T1.table3 t2 on t1.id = t2.id;", "false"},
          {"select t.id from T1.table2 t1 full join T1.table3 t2 on t1.id = t2.id;", "false"},      
        });
    }

    @Test
    public void testSqlObjectValidate() {
        String result = "";
        Connection mockConn = mock(Connection.class);
        try {
            // mock获取schema
            when(mockConn.getSchema()).thenReturn("T1");
            when(mockConn.getSchema().trim()).thenReturn("T1");
            when(mockConn.getSchema().trim().toUpperCase()).thenReturn("T1");
            // mock获取schema
            String sql = "SELECT NAME FROM SYSIBM.SYSSCHEMATA WHERE NAME NOT LIKE ? AND NAME NOT LIKE ? " +
                    "AND NAME NOT IN(?, ?)";
            PreparedStatement st = mock(PreparedStatement.class);
            ResultSet rs = mock(ResultSet.class);
            when(mockConn.prepareStatement(sql)).thenReturn(st);
            doNothing().when(st).setString(1, "SYS%");
            doNothing().when(st).setString(2, "SYSC%");
            doNothing().when(st).setString(3, "NULLID");
            doNothing().when(st).setString(4, "SQLJ");
            when(st.executeQuery()).thenReturn(rs);
            when(rs.next()).thenReturn(true, true, false);
            when(rs.getString(1)).thenReturn("T1", "SYSCAT");
            doNothing().when(st).close();
            doNothing().when(rs).close();
            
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
                case "insert into db3.table1(id) values(1);":
                case "update db3.table1 set id = 1 where id > 0;":
                case "delete from db3.table1 where id > 0;":
                case "select t.id from db3.table1 t,db3.table2 x where t.id > 0;":
                case "insert into T1.table1(id) values(1);":
                case "update T1.table1 set id = 1 where id > 0;":
                case "delete from T1.table1 where id > 0;":
                case "select t.id from T1.table1 t,T1.table2 x where t.id > 0;":
                case "insert into db1.table1(id1) values(1);":
                case "update db1.table1 set id1 = 1 where id > 0;":
                case "delete from db1.table1 where id1 > 0;":
                case "select t.id from db2.table2 t where t.id in (select id from db3.table3);":
                case "select t.id from T1.table2 t where t.id in (select id from T1.table3);":
                case "select t.id from db2.table2 t1 inner join db2.table3 t2 on t1.id = t2.id;":
                case "select t.id from db2.table2 t1 left join db2.table3 t2 on t1.id = t2.id;":
                case "select t.id from db2.table2 t1 right join db2.table3 t2 on t1.id = t2.id;":
                case "select t.id from db2.table2 t1 full join db2.table3 t2 on t1.id = t2.id;":
                case "select t.id from T1.table2 t1 inner join T1.table3 t2 on t1.id = t2.id;":
                case "select t.id from T1.table2 t1 left join T1.table3 t2 on t1.id = t2.id;":
                case "select t.id from T1.table2 t1 right join T1.table3 t2 on t1.id = t2.id;":
                case "select t.id from T1.table2 t1 full join T1.table3 t2 on t1.id = t2.id;":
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
