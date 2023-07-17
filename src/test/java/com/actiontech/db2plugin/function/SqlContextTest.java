package com.actiontech.db2plugin.function;

import com.actiontech.db2plugin.bean.PluginCache;
import com.actiontech.db2plugin.context.ColumnInfo;
import com.actiontech.db2plugin.context.Context;
import com.actiontech.db2plugin.context.IndexInfo;
import com.actiontech.db2plugin.context.TableInfo;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import com.actiontech.db2plugin.util.SqlParserUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * sql上下文测试类
 * @author zhsy
 * @date 2023-06-18
 */
@RunWith(Parameterized.class)
public class SqlContextTest {
    private final String inputSql;
    private final String expectedResult;

    public SqlContextTest(String inputSql, String expectedResult) {
        this.inputSql = inputSql;
        this.expectedResult = expectedResult;
    }

    @Parameters
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][]{
        // create schema
        {"create schema schema1;", "SCHEMA1"},
        // drop schema
        {"create schema schema1;drop schema schema1;", ""},
        // create table
        {"create table t1(id integer,name varchar(100));", "T1"},
        // drop table
        {"create table t1(id integer,name varchar(100));drop table t1;", ""},
        // 表名重命名,目标表名:t2
        {"create table t1(id integer,name varchar(100));RENAME TABLE t1 TO t2;", "T2"},
        // 列重命名,目标列:id, name2
        {"create table t1(id integer,name varchar(100));ALTER TABLE t1 RENAME COLUMN name TO name2;", "ID,NAME2"},
        // 添加列,目标列:id,name,name2
        {"create table t1(id integer,name varchar(100));ALTER TABLE t1 ADD COLUMN NAME2 VARCHAR(50);", "ID,NAME,NAME2"},
        // 删除列,目标列:id
        {"create table t1(id integer,name varchar(100));ALTER TABLE t1 DROP COLUMN name;", "ID"},
        // create index
        {"create table t1(id integer,name varchar(100));CREATE INDEX t1_index_name ON t1(name);", "T1_INDEX_NAME"},
        // drop index
        {"create table t1(id integer,name varchar(100));DROP INDEX t1_index_name;", ""},
        });
    }

    @Test
    public void testContext() {
        String result = "";
        List<TableInfo> tableList = null;
        try {
            DatabaseMetaData metaData = mock(DatabaseMetaData.class);
            Connection mockConn = mock(Connection.class);
            ResultSet rs = mock(ResultSet.class);
            when(mockConn.getMetaData()).thenReturn(metaData);
            when(metaData.getColumns(null, "T1", "T1", null))
                    .thenReturn(rs);
            when(rs.next()).thenReturn(true, true, false);
            // 模拟循环遍历 rs 的逻辑
            when(rs.getString("COLUMN_NAME")).thenReturn("ID", "NAME");
            when(metaData.getPrimaryKeys(null, "T1", "T1"))
                    .thenReturn(rs);
            when(rs.next()).thenReturn(true, false);
            when(metaData.getIndexInfo(null, "T1", "T1", false, false))
                    .thenReturn(rs);
            when(rs.next()).thenReturn(true, false);
            when(metaData.getImportedKeys(null, "T1", "T1")).thenReturn(rs);
            when(rs.next()).thenReturn(true, false);

            String sessionId = "123e4567-e89b-12d3-a456-426614174000";
            PluginCache pluginCache = new PluginCache();
            pluginCache.setCurrentSchema("T1");
            pluginCache.setConn(mockConn);
            Context context = Context.init(mockConn);
            context.getCurrentSchema().set("T1");
            pluginCache.getContext().set(context);
            Db2PluginGrpcServer.sessionMap.put(sessionId, pluginCache);
            String[] sqls = inputSql.split(";");
            for (String sql : sqls) {
                SqlParserUtil.handleSqlContext(sessionId, sql);
            }
            switch (inputSql) {
                case "create schema schema1;":
                    result = context.getSchemas().get("SCHEMA1").getSchemaName();
                    break;
                case "create schema schema1;drop schema schema1;":
                    result = context.getSchemas().containsKey("SCHEMA1") ?
                            context.getSchemas().get("SCHEMA1").getSchemaName() : "";
                    break;
                case "create table t1(id integer,name varchar(100));":
                case "create table t1(id integer,name varchar(100));drop table t1;":
                    tableList = context.getSchemas().get("T1").getTableInfoList().stream()
                            .filter(q -> q.getTableName().equalsIgnoreCase("t1"))
                            .collect(Collectors.toList());
                    if (CollectionUtils.isNotEmpty(tableList)) {
                        result = tableList.get(0).getTableName();
                    }
                    break;
                case "create table t1(id integer,name varchar(100));RENAME TABLE t1 TO t2;":
                    tableList = context.getSchemas().get("T1").getTableInfoList();
                    if (CollectionUtils.isNotEmpty(tableList)) {
                        for (TableInfo tableInfo : tableList) {
                            if (tableInfo.getTableName().equals("T2")) {
                                result = "T2";
                                break;
                            }
                        }
                    }
                    break;
                case "create table t1(id integer,name varchar(100));ALTER TABLE t1 RENAME COLUMN name TO name2;":
                case "create table t1(id integer,name varchar(100));ALTER TABLE t1 ADD COLUMN NAME2 VARCHAR(50);":
                case "create table t1(id integer,name varchar(100));ALTER TABLE t1 DROP COLUMN name;":
                    StringBuilder stringBuilder = new StringBuilder(20);
                    tableList = context.getSchemas().get("T1").getTableInfoList();
                    if (CollectionUtils.isNotEmpty(tableList)) {
                        for (TableInfo tableInfo : tableList) {
                            if (tableInfo.getTableName().equalsIgnoreCase("t1")) {
                                List<ColumnInfo> columnInfoList = tableInfo.getColumnInfoList();
                                for (ColumnInfo columnInfo : columnInfoList) {
                                    stringBuilder.append(columnInfo.getColumnName().toUpperCase()).append(",");
                                }
                            }
                        }
                    }
                    result = StringUtils.removeEnd(stringBuilder.toString(), ",");
                    break;
                case "create table t1(id integer,name varchar(100));CREATE INDEX t1_index_name ON t1(name);":
                case "create table t1(id integer,name varchar(100));DROP INDEX t1_index_name;":
                    List<IndexInfo> indexInfoList = context.getSchemas().get("T1").getIndexInfoList().stream()
                            .filter(q -> q.getIndexName().equalsIgnoreCase("T1_INDEX_NAME"))
                            .collect(Collectors.toList());
                    if (CollectionUtils.isNotEmpty(indexInfoList)) {
                        result = indexInfoList.get(0).getIndexName();
                    }
                    break;
                default:
                    break;
            }
            assertEquals(expectedResult, result);
        } catch (Throwable e) {
            fail(ExceptionUtils.getFullStackTrace(e) + "测试sql:" + inputSql + "\n目标结果:" + expectedResult);
        }
    }
}
