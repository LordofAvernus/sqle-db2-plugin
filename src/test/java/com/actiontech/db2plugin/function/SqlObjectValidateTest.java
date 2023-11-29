package com.actiontech.db2plugin.function;

import com.actiontech.db2plugin.bean.PluginCache;
import com.actiontech.db2plugin.context.*;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import com.actiontech.db2plugin.util.ValidateBasicObject;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.*;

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
          {"create schema T1;", "false"},
          // drop schema
          {"drop schema T1;", "true"},
          {"drop schema schema1;", "false"},
          // create table
          {"create table t2(id integer,name varchar(100));", "true"},
          {"create table T1.t2(id integer,name varchar(100));", "true"},
          {"create table t1(id integer,name varchar(100));", "false"},
          {"create table T1.t1(id integer,name varchar(100));", "false"},
          // drop table
          {"drop table t1;", "true"},
          {"drop table T1.t1;", "true"},
          {"drop table t2;", "false"},
          {"drop table T1.t2;", "false"},
          // create index
          {"CREATE INDEX idx_index_id ON t1(id);", "true"},// schema存在
          {"CREATE INDEX T1.idx_index_id ON t1(id);", "true"},// schema存在
          {"CREATE INDEX T2.idx_index_id ON t1(id);", "false"},// schema不存在
          {"CREATE INDEX T1.idx_index_id ON T2.t1(id);", "false"},// 索引schema和表的schema不一致校验
          // drop index
          {"DROP INDEX T1.idx_index_name;", "true"},
          {"DROP INDEX T2.idx_index_name;", "false"},
          {"DROP INDEX idx_index_name;", "true"},
          {"DROP INDEX idx_index_name1;", "false"},
          // insert,update,delete,select校验schema是否存在
          {"insert into t1(id) values(1);", "true"},
          {"insert into T1.t1(id) values(1);", "true"},
          {"insert into db3.t1(id) values(1);", "false"},
          {"update t1 set id = 1 where id > 0;", "true"},
          {"update T1.t1 set id = 1 where id > 0;", "true"},
          {"update db3.t1 set id = 1 where id > 0;", "false"},
          {"delete from t1 where id > 0;", "true"},
          {"delete from T1.t1 where id > 0;", "true"},
          {"delete from db3.t1 where id > 0;", "false"},
          {"select t.id from t1 t where t.id > 0;", "true"},
          {"select t.id from T1.t1 t where t.id > 0;", "true"},
          {"select t.id from db3.t1 t where t.id > 0;", "false"},
          // insert,update,delete,select校验table是否存在
          {"insert into t1(id) values(1);", "true"},
          {"insert into T1.t1(id) values(1);", "true"},
          {"insert into t2(id) values(1);", "false"},
          {"insert into T1.t2(id) values(1);", "false"},
          {"update t1 set id = 1 where id > 0;", "true"},
          {"update T1.t1 set id = 1 where id > 0;", "true"},
          {"update t2 set id = 1 where id > 0;", "false"},
          {"update T1.t2 set id = 1 where id > 0;", "false"},
          {"delete from t1 where id > 0;", "true"},
          {"delete from T1.t1 where id > 0;", "true"},
          {"delete from t2 where id > 0;", "false"},
          {"delete from T1.t2 where id > 0;", "false"},
          {"select t.id from t1 t where t.id > 0;", "true"},
          {"select t.id from T1.t1 t where t.id > 0;", "true"},
          {"select t.id from t2 t where t.id > 0;", "false"},
          {"select t.id from T1.t2 t where t.id > 0;", "false"},
          // 列校验如下：
          // update：只检查set后的列是否存在，列后面条件中的列不校验，where条件中的列校验，列关联子查询中列不校验
          // delete：校验where后面的列，列关联子查询中列不校验
          // insert：校验insert into test(column1,...),中的column1...，where条件后的列不校验
          {"insert into t1(id1) values(1);", "false"},
          {"insert into T1.t1(id1) values(1);", "false"},
          {"update t1 set id1 = 1 where id > 0;", "false"},
          {"update T1.t1 set id1 = 1 where id > 0;", "false"},
          {"update t1 set id = 1 where id1 > 0;", "false"},
          {"update T1.t1 set id = 1 where id1 > 0;", "false"},
          {"delete from t1 where id1 > 0;", "false"},
          {"delete from T1.t1 where id1 > 0;", "false"},
          // select语句支持校验子查询和join的schema和table是否存在: 子查询测试sql，校验schema存在
          {"select t.id from T1.t1 t where t.id in (select id from T1.t3);", "true"},
          {"select t.id from T1.t1 t where t.id in (select id from T2.t3);", "false"},
          // select语句支持校验子查询和join的schema和table是否存在: 子查询测试sql，校验table存在
          {"select t.id from T1.t1 t where t.id in (select id from T1.t3);", "true"},
          {"select t.id from T1.t1 t where t.id in (select id from T1.table3);", "false"},
          // join测试sql，校验schema存在
          {"select t.id from T1.t1 t1 inner join T1.t3 t2 on t1.id = t2.id;", "true"},
          {"select t.id from T1.t1 t1 inner join T2.t3 t2 on t1.id = t2.id;", "false"},
          {"select t.id from T1.t1 t1 left join T1.t3 t2 on t1.id = t2.id;", "true"},
          {"select t.id from T1.t1 t1 left join T2.t3 t2 on t1.id = t2.id;", "false"},
          {"select t.id from T1.t1 t1 right join T1.t3 t2 on t1.id = t2.id;", "true"},
          {"select t.id from T1.t1 t1 right join T2.t3 t2 on t1.id = t2.id;", "false"},
          {"select t.id from T1.t1 t1 full join T1.t3 t2 on t1.id = t2.id;", "true"},
          {"select t.id from T1.t1 t1 full join T2.t3 t2 on t1.id = t2.id;", "false"},
          // join测试sql，校验table存在
          {"select t.id from T1.t1 t1 inner join T1.t3 t2 on t1.id = t2.id;", "true"},
          {"select t.id from T1.t1 t1 inner join T1.t2 t2 on t1.id = t2.id;", "false"},
          {"select t.id from T1.t1 t1 left join T1.t3 t2 on t1.id = t2.id;", "true"},
          {"select t.id from T1.t1 t1 left join T1.t2 t2 on t1.id = t2.id;", "false"},
          {"select t.id from T1.t1 t1 right join T1.t3 t2 on t1.id = t2.id;", "true"},
          {"select t.id from T1.t1 t1 right join T1.t2 t2 on t1.id = t2.id;", "false"},
          {"select t.id from T1.t1 t1 full join T1.t3 t2 on t1.id = t2.id;", "true"},
          {"select t.id from T1.t1 t1 full join T1.t2 t2 on t1.id = t2.id;", "false"},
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
            List<TableInfo> tableInfoList = new ArrayList<>();
            List<IndexInfo> indexInfoList = new ArrayList<>();
            TableInfo tableInfo = new TableInfo();
            tableInfo.setTableName("t1");
            tableInfo.setOwnerName("T1");
            List<ColumnInfo> columnInfoList = new ArrayList<>();
            ColumnInfo columnInfo = new ColumnInfo();
            columnInfo.setColumnName("ID");
            columnInfo.setColumnType("integer");
            columnInfoList.add(columnInfo);
            columnInfo = new ColumnInfo();
            columnInfo.setColumnName("NAME");
            columnInfo.setColumnType("varchar");
            columnInfo.setColumnLength(100);
            columnInfoList.add(columnInfo);
            tableInfo.setColumnInfoList(columnInfoList);
            tableInfoList.add(tableInfo);
            tableInfo = new TableInfo();
            tableInfo.setTableName("t3");
            tableInfo.setOwnerName("T1");
            columnInfoList = new ArrayList<>();
            columnInfo = new ColumnInfo();
            columnInfo.setColumnName("ID");
            columnInfo.setColumnType("integer");
            columnInfoList.add(columnInfo);
            tableInfo.setColumnInfoList(columnInfoList);
            tableInfoList.add(tableInfo);
            IndexInfo indexInfo = new IndexInfo();
            indexInfo.setIndexName("idx_index_name");
            indexInfo.setOwnerName("T1");
            indexInfo.setTableName("t1");
            indexInfo.setColumnList(Collections.singletonList("name"));
            indexInfoList.add(indexInfo);
            context.getSchemas().get("T1").setTableInfoList(tableInfoList);
            context.getSchemas().get("T1").setIndexInfoList(indexInfoList);
            pluginCache.getContext().set(context);
            Db2PluginGrpcServer.sessionMap.put(sessionId, pluginCache);
            ContextResponse contextResponse = ValidateBasicObject.validateBasicObject(sessionId, inputSql);
            result = contextResponse.getCode() == 1 ? "true" : "false";
            assertEquals(expectedResult, result);
        } catch (Throwable e) {
            fail(ExceptionUtils.getFullStackTrace(e) + "测试sql:" + inputSql + "\n目标结果:" + expectedResult);
        }
    }
}