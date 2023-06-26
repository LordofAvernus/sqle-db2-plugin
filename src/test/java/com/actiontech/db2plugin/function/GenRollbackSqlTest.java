package com.actiontech.db2plugin.function;

import com.actiontech.db2plugin.bean.PluginCache;
import com.actiontech.db2plugin.context.Context;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import com.actiontech.db2plugin.util.GenRollbackSql;
import com.alibaba.druid.mock.MockConnection;
import com.alibaba.druid.mock.MockDriver;
import com.alibaba.druid.mock.MockResultSet;
import com.alibaba.druid.mock.MockStatementBase;
import com.alibaba.druid.util.jdbc.ResultSetMetaDataBase;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

import java.sql.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * 生成回滚sql测试类
 * @author zhsy
 * @date 2023-06-18
 */
@RunWith(Parameterized.class)
public class GenRollbackSqlTest {
    private final String inputSql;
    private final String expectedSql;

    public GenRollbackSqlTest(String inputSql, String expectedSql) {
        this.inputSql = inputSql;
        this.expectedSql = expectedSql;
    }

    @Parameters
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][]{
                // create table
                {"create table T1 (a int)", "DROP TABLE T1.T1;"},
                {"create table T13.T1 (a int);", "DROP TABLE T13.T1;"},

                // create user
                {"create user t1 identified by t1", "DROP USER t1;"},

                // create index
                {"create index idx_01 on T10.T1(a)", "DROP INDEX T10.idx_01;"},
                {"create index idx_t1 on T1(a)", "DROP INDEX T1.idx_t1;"},

                // drop index
                {"drop index idx_t1", "CREATE INDEX T1.IDX_T1 ON T1.T1(a);"},
                // drop unique index
                {"drop index idx_t2", "CREATE UNIQUE INDEX T1.IDX_T2 ON T1.T1(b);"},

                // drop table
                {"drop table T1", "CREATE TABLE T1.T1 (ID int NOT NULL, NAME varchar(255) NOT NULL, AGE int, CONSTRAINT con_unique PRIMARY KEY (id, name));"},
                {"drop table T1.T1", "CREATE TABLE T1.T1 (ID int NOT NULL, NAME varchar(255) NOT NULL, AGE int, CONSTRAINT con_unique PRIMARY KEY (id, name));"},

                // add primary key constraint
                {"alter table T1 add constraint pk_t1 primary key (a)", "ALTER TABLE T1.T1 DROP PRIMARY KEY;"},
                {"alter table t13.T1 add constraint pk_t1 primary key (a)", "ALTER TABLE t13.T1 DROP PRIMARY KEY;"},

                // add unique constraint
                {"alter table T1 add constraint uk_t1 unique(a)", "ALTER TABLE T1.T1 DROP CONSTRAINT uk_t1;"},
                {"alter table t13.T1 add constraint uk_t1 unique(a)", "ALTER TABLE t13.T1 DROP CONSTRAINT uk_t1;"},

                // add foreign key constraint
                {"alter table T1 add constraint fk_t1 FOREIGN KEY(a) REFERENCES t2(a)", "ALTER TABLE T1.T1 DROP CONSTRAINT fk_t1;"},
                {"alter table t13.T1 add constraint fk_t1 FOREIGN KEY(a) REFERENCES t2(a)", "ALTER TABLE t13.T1 DROP CONSTRAINT fk_t1;"},

                // add check constraint
                {"alter table T1 add constraint ck_t1 CHECK(a >= 18)", "ALTER TABLE T1.T1 DROP CONSTRAINT ck_t1;"},
                {"alter table t13.T1 add constraint ck_t1 CHECK(a >= 18)", "ALTER TABLE t13.T1 DROP CONSTRAINT ck_t1;"},

                // add column
                {"alter table T1 add column b int", "ALTER TABLE T1.T1 DROP COLUMN b;"},
                {"alter table T1.T1 add column b int", "ALTER TABLE T1.T1 DROP COLUMN b;"},

                // drop column
                {"alter table T1 drop column NAME", "ALTER TABLE T1.T1 ADD NAME varchar(255) NOT NULL;"},
                {"alter table T1.T1 drop column NAME", "ALTER TABLE T1.T1 ADD NAME varchar(255) NOT NULL;"},

                // rename column
                {"alter table T1 rename column t1 to t2", "ALTER TABLE T1.T1 RENAME t2 TO t1;"},
                {"alter table T12.T1 rename column t1 to t2", "ALTER TABLE T12.T1 RENAME t2 TO t1;"},

                // insert
                {"insert into T1 (ID,NAME) values (1, 'a')", "DELETE FROM T1.T1 WHERE ID = '1' AND NAME = 'a';"},
                {"insert into T1.T1 (ID,NAME) values (1, 'a')", "DELETE FROM T1.T1 WHERE ID = '1' AND NAME = 'a';"},

                // update
                {"update T1 set age = 12 where age = 11", "UPDATE T1.T1 SET AGE = '11' WHERE ID = '1' AND NAME = 'zhang';"},
                {"update T1.T1 set ID = 3 where id = 1", "UPDATE T1.T1 SET ID = '1' WHERE ID = '3' AND NAME = 'zhang';"},

                // delete
                {"delete from T1.T1 where age = 11", "INSERT INTO T1.T1 (ID,NAME,AGE) VALUES ('1','zhang','11');"},
                {"delete from T1 where id = 1", "INSERT INTO T1.T1 (ID,NAME,AGE) VALUES ('1','zhang','11');"},
        });
    }

    @Test
    public void testRollbackSql() {
        MockDriver mockDriver = new TestMockDriver();
        Connection mockConn = new TestMockConnection(mockDriver, null, null, "T1");
        String rollbackSql = "";
        try {
            Context context = Context.init(mockConn);
            context.getCurrentSchema().set("T1");
            PluginCache pluginCache = new PluginCache();
            pluginCache.setCurrentSchema("T1");
            pluginCache.setMaxRollbackRowNum(1000);
            pluginCache.setSchemaTableColumnMap(new ConcurrentHashMap<>());
            pluginCache.setSchemaTablePkIdxMap(new ConcurrentHashMap<>());
            pluginCache.setSchemaTableDDLMap(new ConcurrentHashMap<>());
            pluginCache.setSchemaIndexDDLMap(new ConcurrentHashMap<>());
            pluginCache.setConn(mockConn);
            pluginCache.getContext().set(context);
            String sessionId = "123456";
            Db2PluginGrpcServer.sessionMap.put(sessionId, pluginCache);
            Connection connection = mockMetaData(inputSql);
            if (connection != null) {
                mockConn = connection;
            }
            GenRollbackSql rollback = new GenRollbackSql(mockConn, sessionId);
            rollbackSql = rollback.getRollbackSql(inputSql);
            assertEquals(expectedSql, rollbackSql);
        } catch (Throwable e) {
            fail(ExceptionUtils.getFullStackTrace(e) + "测试sql:" + inputSql + "\n目标sql:" + expectedSql
                    + "\n实际sql:" + rollbackSql);
        }
    }

    /**
     * mock metaData数据
     * @param inputSql 输入sql
     * @return mock connection
     * @throws SQLException sql异常
     */
    private static Connection mockMetaData(String inputSql) throws SQLException {
        Connection conn = mock(Connection.class);
        DatabaseMetaData metaData = mock(DatabaseMetaData.class);
        ResultSet rsTable = mock(ResultSet.class);
        ResultSet rsColumns = mock(ResultSet.class);
        ResultSet rsPk = mock(ResultSet.class);
        // 配置mock表和列
        when(conn.getMetaData()).thenReturn(metaData);
        when(metaData.getTables(null, "T1", "T1", new String[]{"TABLE"}))
                .thenReturn(rsTable);
        when(rsTable.next()).thenReturn(true);
        when(metaData.getColumns(null, "T1", "T1", null))
                .thenReturn(rsColumns);
        when(rsColumns.next()).thenReturn(true, true, true, false);
        when(rsColumns.getString("COLUMN_NAME")).thenReturn("ID", "NAME", "AGE");
        when(rsColumns.getString("TYPE_NAME")).thenReturn("int", "varchar", "int");
        when(rsColumns.getInt("COLUMN_SIZE")).thenReturn(0, 255, 0);
        when(rsColumns.getInt("DECIMAL_DIGITS")).thenReturn(0, 0, 0);
        when(rsColumns.getInt("NULLABLE")).thenReturn(DatabaseMetaData.columnNoNulls)
                .thenReturn(DatabaseMetaData.columnNoNulls).thenReturn(DatabaseMetaData.columnNullable);
        when(rsColumns.getInt("ORDINAL_POSITION")).thenReturn(1, 2, 3);
        when(metaData.getPrimaryKeys(null, "T1", "T1")).thenReturn(rsPk);
        when(rsPk.next()).thenReturn(true,true, false);
        when(rsPk.getString("PK_NAME")).thenReturn("con_unique");
        when(rsPk.getString("COLUMN_NAME")).thenReturn("id").thenReturn("name");
        doNothing().when(rsTable).close();
        doNothing().when(rsColumns).close();
        doNothing().when(rsPk).close();

        // 插入一条数据
        PreparedStatement pstmt = mock(PreparedStatement.class);
        when(conn.prepareStatement(anyString())).thenReturn(pstmt);
        // 执行 PreparedStatement.executeUpdate 方法，返回影响的行数 1
        when(pstmt.executeUpdate()).thenReturn(1);
        // 设置参数的值
        doNothing().when(pstmt).setInt(1, 1);
        doNothing().when(pstmt).setString(2, "zhang");
        doNothing().when(pstmt).setInt(3, 11);
        // 执行 PreparedStatement.close 方法
        doNothing().when(pstmt).close();

        // Mock 查询语句和结果集
        Statement stmt = mock(Statement.class);
        ResultSet rs = mock(ResultSet.class);
        // 设置当 Connection.createStatement() 方法被调用时返回 Mock Statement 对象
        when(conn.createStatement()).thenReturn(stmt);
        // 设置当 Statement.executeQuery(sql) 方法被调用时返回 Mock ResultSet 对象
        when(stmt.executeQuery(anyString())).thenReturn(rs);
        // 设置当 ResultSet.next() 方法被调用时返回 true 和 false，模拟结果集中的多行行数据
        when(rs.next()).thenReturn(true, false);
        // 设置当 ResultSet.getString(columnIndex) 方法被调用时返回指定的列数据，模拟结果集中的多列数据
        when(rs.getString(1)).thenReturn("1");
        when(rs.getString(2)).thenReturn("zhang");
        when(rs.getString(3)).thenReturn("30");
        doNothing().when(pstmt).close();
        doNothing().when(rs).close();

        // 模拟一个 PreparedStatement 对象
        pstmt = mock(PreparedStatement.class);
        // 模拟一个 ResultSet 对象
        rs = mock(ResultSet.class);
        // 模拟一个 ResultSetMetaData 对象
        ResultSetMetaData resultSetMetaData = mock(ResultSetMetaData.class);
        // 设置当 Connection.prepareStatement(sql) 方法被调用时返回 Mock PreparedStatement 对象
        when(conn.prepareStatement(anyString())).thenReturn(pstmt);
        // 设置当 PreparedStatement.executeQuery() 方法被调用时返回 Mock ResultSet 对象
        when(pstmt.executeQuery()).thenReturn(rs);
        // 设置当 ResultSet.getMetaData() 方法被调用时返回 Mock ResultSetMetaData 对象
        when(rs.getMetaData()).thenReturn(resultSetMetaData);
        // 设置当 ResultSet.next() 方法被调用时返回 true 和 false，模拟结果集中的多行数据
        when(rs.next()).thenReturn(true, false);
        // 设置当 ResultSet.getString(columnIndex) 方法被调用时返回指定的列数据，模拟结果集中的多列数据
        when(rs.getString("ID")).thenReturn("1");
        when(rs.getString("NAME")).thenReturn("zhang");
        when(rs.getString("AGE")).thenReturn("11");
        // 设置当 ResultSetMetaData.getColumnCount() 方法被调用时返回 3，模拟结果集中包含 3 列数据
        when(resultSetMetaData.getColumnCount()).thenReturn(3);
        // 设置当 ResultSetMetaData.getColumnName(column) 方法被调用时返回指定的列名，模拟结果集的列名信息
        when(resultSetMetaData.getColumnName(1)).thenReturn("ID");
        when(resultSetMetaData.getColumnName(2)).thenReturn("NAME");
        when(resultSetMetaData.getColumnName(3)).thenReturn("AGE");
        doNothing().when(pstmt).close();
        doNothing().when(rs).close();

        // 模拟列名获取查询
        String sql = "SELECT COLNAME FROM SYSCAT.COLUMNS WHERE TABSCHEMA = ? AND TABNAME = ?";
        pstmt = mock(PreparedStatement.class);
        rs = mock(ResultSet.class);
        ResultSetMetaData rsMetaData = mock(ResultSetMetaData.class);
        when(conn.prepareStatement(sql)).thenReturn(pstmt);
        when(pstmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true, true, true, false);
        when(rs.getString("COLNAME")).thenReturn("ID", "NAME", "AGE");
        when(rs.getMetaData()).thenReturn(rsMetaData);
        when(rsMetaData.getColumnCount()).thenReturn(3);
        when(rsMetaData.getColumnName(1)).thenReturn("COLNAME");
        when(rsMetaData.getColumnName(2)).thenReturn("COLNAME");
        when(rsMetaData.getColumnName(3)).thenReturn("COLNAME");
        // 设置查询参数
        doNothing().when(pstmt).setString(1, "T1");
        doNothing().when(pstmt).setString(2, "T1");
        doNothing().when(pstmt).close();
        doNothing().when(rs).close();

        switch (inputSql) {
            case "drop table T1":
            case "drop table T1.T1":
            case "alter table T1 add column b int":
            case "alter table T1.T1 add column b int":
            case "alter table T1 drop column NAME":
            case "alter table T1.T1 drop column NAME":
            case "insert into T1 (ID,NAME) values (1, 'a')":
            case "insert into T1.T1 (ID,NAME) values (1, 'a')":
            case "update T1 set age = 12 where age = 11":
            case "update T1.T1 set ID = 3 where id = 1":
                return conn;
            case "drop index idx_t1":
                // 配置mock索引
                rs = mock(ResultSet.class);
                // 模拟 getIndexInfo() 方法
                when(metaData.getIndexInfo(null, "T1", "T1", false, false))
                        .thenReturn(rs);
                // 模拟 indexRs的行为
                when(rs.next()).thenReturn(true).thenReturn(false);
                when(rs.getString("TABNAME")).thenReturn("T1");
                when(rs.getString("UNIQUERULE")).thenReturn("NOTUNIQUE");
                when(rs.getString("COLNAMES")).thenReturn("a");
                when(rs.getString("INDEX_NAME")).thenReturn("idx_t1");
                doNothing().when(rs).close();

                // 模拟索引查询
                String indexQuerySql = "SELECT T.TABNAME, I.COLNAMES, I.UNIQUERULE " +
                        " FROM SYSCAT.TABLES T JOIN SYSCAT.INDEXES I" +
                        " ON T.TABSCHEMA = I.TABSCHEMA AND T.TABNAME = I.TABNAME " +
                        " WHERE T.TABSCHEMA = ? AND I.INDNAME = ?";
                pstmt = mock(PreparedStatement.class);
                rs = mock(ResultSet.class);
                ResultSetMetaData rsIndexMetaData = mock(ResultSetMetaData.class);
                when(conn.prepareStatement(indexQuerySql)).thenReturn(pstmt);
                when(pstmt.executeQuery()).thenReturn(rs);
                when(rs.next()).thenReturn(true, true, true, false);
                when(rs.getString("TABNAME")).thenReturn("T1");
                when(rs.getString("COLNAMES")).thenReturn("a");
                when(rs.getString("UNIQUERULE")).thenReturn("NOTUNIQUE");
                when(rs.getMetaData()).thenReturn(rsIndexMetaData);
                when(rsIndexMetaData.getColumnCount()).thenReturn(3);
                when(rsIndexMetaData.getColumnName(1)).thenReturn("TABNAME");
                when(rsIndexMetaData.getColumnName(2)).thenReturn("COLNAMES");
                when(rsIndexMetaData.getColumnName(3)).thenReturn("UNIQUERULE");
                // 设置查询参数
                doNothing().when(pstmt).setString(1, "T1");
                doNothing().when(pstmt).setString(2, "IDX_T1");
                doNothing().when(pstmt).close();
                doNothing().when(rs).close();
                return conn;
            case "drop index idx_t2":
                // 配置mock unique索引
                rs = mock(ResultSet.class);
                // 模拟 getIndexInfo() 方法
                when(metaData.getIndexInfo(null, "T1", "T1", true, false))
                        .thenReturn(rs);
                // 模拟 indexRs的行为
                when(rs.next()).thenReturn(true).thenReturn(false);
                when(rs.getString("TABNAME")).thenReturn("T1");
                when(rs.getString("UNIQUERULE")).thenReturn("U");
                when(rs.getString("COLNAMES")).thenReturn("b");
                when(rs.getString("INDEX_NAME")).thenReturn("idx_t2");
                doNothing().when(rs).close();

                // 模拟unique索引查询
                indexQuerySql = "SELECT T.TABNAME, I.COLNAMES, I.UNIQUERULE " +
                        " FROM SYSCAT.TABLES T JOIN SYSCAT.INDEXES I" +
                        " ON T.TABSCHEMA = I.TABSCHEMA AND T.TABNAME = I.TABNAME " +
                        " WHERE T.TABSCHEMA = ? AND I.INDNAME = ?";
                pstmt = mock(PreparedStatement.class);
                rs = mock(ResultSet.class);
                rsIndexMetaData = mock(ResultSetMetaData.class);
                when(conn.prepareStatement(indexQuerySql)).thenReturn(pstmt);
                when(pstmt.executeQuery()).thenReturn(rs);
                when(rs.next()).thenReturn(true, true, true, false);
                when(rs.getString("TABNAME")).thenReturn("T1");
                when(rs.getString("COLNAMES")).thenReturn("b");
                when(rs.getString("UNIQUERULE")).thenReturn("U");
                when(rs.getMetaData()).thenReturn(rsIndexMetaData);
                when(rsIndexMetaData.getColumnCount()).thenReturn(3);
                when(rsIndexMetaData.getColumnName(1)).thenReturn("TABNAME");
                when(rsIndexMetaData.getColumnName(2)).thenReturn("COLNAMES");
                when(rsIndexMetaData.getColumnName(3)).thenReturn("UNIQUERULE");
                // 设置查询参数
                doNothing().when(pstmt).setString(1, "T1");
                doNothing().when(pstmt).setString(2, "IDX_T2");
                doNothing().when(pstmt).close();
                doNothing().when(rs).close();
                return conn;
            case "delete from T1.T1 where age = 11":
                String queryCountSql = "SELECT count(*)\n" +
                        "FROM T1.T1\n" +
                        "WHERE age = 11";
                // Mock 查询语句和结果集
                stmt = mock(Statement.class);
                rs = mock(ResultSet.class);
                // 设置当 Connection.createStatement() 方法被调用时返回 Mock Statement 对象
                when(conn.createStatement()).thenReturn(stmt);
                // 设置当 Statement.executeQuery(sql) 方法被调用时返回 Mock ResultSet 对象
                when(stmt.executeQuery(queryCountSql)).thenReturn(rs);
                // 设置当 ResultSet.next() 方法被调用时返回 true 和 false，模拟结果集中的多行行数据
                when(rs.next()).thenReturn(true, false);
                // 设置当 ResultSet.getString(columnIndex) 方法被调用时返回指定的列数据，模拟结果集中的多列数据
                when(rs.getInt(1)).thenReturn(1);
                doNothing().when(pstmt).close();
                doNothing().when(rs).close();
                return conn;
            case "delete from T1 where id = 1":
                queryCountSql = "SELECT count(*)\n" +
                        "FROM T1\n" +
                        "WHERE id = 1";
                // Mock 查询语句和结果集
                stmt = mock(Statement.class);
                rs = mock(ResultSet.class);
                // 设置当 Connection.createStatement() 方法被调用时返回 Mock Statement 对象
                when(conn.createStatement()).thenReturn(stmt);
                // 设置当 Statement.executeQuery(sql) 方法被调用时返回 Mock ResultSet 对象
                when(stmt.executeQuery(queryCountSql)).thenReturn(rs);
                // 设置当 ResultSet.next() 方法被调用时返回 true 和 false，模拟结果集中的多行行数据
                when(rs.next()).thenReturn(true, false);
                // 设置当 ResultSet.getString(columnIndex) 方法被调用时返回指定的列数据，模拟结果集中的多列数据
                when(rs.getInt(1)).thenReturn(1);
                doNothing().when(pstmt).close();
                doNothing().when(rs).close();
                return conn;
            default:
                return null;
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

    public static class TestMockDriver extends MockDriver {
        @Override
        public ResultSet executeQuery(MockStatementBase stmt, String sql) throws SQLException {
            switch (sql) {
                case "SELECT * FROM T1.T1 WHERE age = 11":
                    return new ResultSetWithMetaData(stmt, Arrays.asList(new Object[][]{{"1", "zhang", "11"}}));
                case "SELECT * FROM T1.T1 WHERE id = 1":
                    return new ResultSetWithMetaData(stmt,
                            Arrays.asList(new Object[][]{{"1", "zhang", "11"}, {"1", "li", "19"}}));
                case "SELECT count(*)\n" +
                        "FROM T1\n" +
                        "WHERE age = 11":
                    return new MockResultSet(stmt, Arrays.asList(new Object[][]{{12}}));
                case "SELECT count(*)\n" +
                        "FROM T1.T1\n" +
                        "WHERE id = 1":
                    return new MockResultSet(stmt, Arrays.asList(new Object[][]{{112}}));
                case "SELECT count(*)\n" +
                        "FROM T1.T1\n" +
                        "WHERE age = 11":
                    return new MockResultSet(stmt, Arrays.asList(new Object[][]{{123}}));
                case "SELECT count(*)\n" +
                        "FROM T1\n" +
                        "WHERE id = 1":
                    return new MockResultSet(stmt, Arrays.asList(new Object[][]{{1}}));
                default:
                    throw new SQLException("not match sql:" + sql);
            }
        }
    }

    public static class ResultSetWithMetaData extends MockResultSet {
        public ResultSetWithMetaData(MockStatementBase stmt, List<Object[]> rows) {
            super(stmt, rows);
        }

        @Override
        public ResultSetMetaData getMetaData() throws SQLException {
            if (closed) {
                throw new SQLException("resultSet closed");
            }
            return new MetaData();
        }
    }

    public static class MetaData extends ResultSetMetaDataBase {
        @Override
        public int getColumnCount() {
            return 3;
        }

        @Override
        public String getColumnName(int column) {
            LinkedList<String> columnNameList = new LinkedList<>();
            columnNameList.add("ID");
            columnNameList.add("NAME");
            columnNameList.add("AGE");
            return columnNameList.get(column - 1);
        }
    }
}
