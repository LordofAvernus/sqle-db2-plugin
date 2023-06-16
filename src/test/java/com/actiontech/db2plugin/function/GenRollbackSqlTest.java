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

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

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
                {"create table t1 (a int)", "DROP TABLE T1.t1;"},
                {"create table T13.t1 (a int);", "DROP TABLE T13.t1;"},

                // create user
                {"create user t1 identified by t1", "DROP USER t1;"},

                // create index
                {"create index idx_01 on T10.t1(a)", "DROP INDEX T10.idx_01;"},
                {"create index idx_t1 on t1(a)", "DROP INDEX T1.idx_t1;"},

                // drop table
                {"drop table t1", "CREATE TABLE T1.t1 (ID int NOT NULL, NAME varchar(255) NOT NULL, AGE int, CONSTRAINT con_unique PRIMARY KEY (id, name));"},
                {"drop table T1.t1", "CREATE TABLE T1.t1 (ID int NOT NULL, NAME varchar(255) NOT NULL, AGE int, CONSTRAINT con_unique PRIMARY KEY (id, name));"},

                // add constraint
                {"alter table t1 add constraint pk_t1 primary key (a)", "ALTER TABLE T1.t1 DROP CONSTRAINT pk_t1;"},
                {"alter table t13.t1 add constraint pk_t1 primary key (a)", "ALTER TABLE t13.t1 DROP CONSTRAINT pk_t1;"},

                // drop constraint
                {"alter table t1 drop constraint pk_t1", "CREATE INDEX T1.idx_t1 ON T1.t1 (a);"},
                {"alter table T1.t1 drop constraint pk_t1", "CREATE INDEX T1.idx_t1 ON T1.t1 (a);"},

                // add column
                {"alter table t1 add (b int)", "ALTER TABLE T1.t1 DROP COLUMN b;"},
                {"alter table T1.t1 add (b int)", "ALTER TABLE T1.t1 DROP COLUMN b;"},

                // drop column
                {"alter table t1 drop (ID,NAME)", "ALTER TABLE T1.t1 ADD ID int NOT NULL;\nALTER TABLE T1.t1 ADD NAME varchar(255) NOT NULL;"},
                {"alter table T1.t1 drop (ID,name)", "ALTER TABLE T1.t1 ADD ID int NOT NULL;\nALTER TABLE T1.t1 ADD NAME varchar(255) NOT NULL;"},

                // rename column
                {"alter table t1 rename column t1 to t2", "ALTER TABLE T1.t1 RENAME t2 TO t1;"},
                {"alter table T12.t1 rename column t1 to t2", "ALTER TABLE T12.t1 RENAME t2 TO t1;"},

                // insert
                {"insert into t1 (ID,NAME) values (1, 'a')", "DELETE FROM T1.t1 WHERE ID = '1' AND NAME = 'a';"},
                {"insert into T1.t1 (ID,NAME) values (1, 'a')", "DELETE FROM T1.t1 WHERE ID = '1' AND NAME = 'a';"},

                // update
                {"update t1 set age = 12 where age = 11", "UPDATE T1.t1 SET AGE = '11' WHERE ID = '1' AND NAME = 'zhang';"},
                {"update T1.t1 set ID = 3 where id = 1", "UPDATE T1.t1 SET ID = '1' WHERE ID = '3' AND NAME = 'zhang';\nUPDATE T1.t1 SET ID = '1' WHERE ID = '3' AND NAME = 'li';"},

                // delete
                {"delete from T1.t1 where age = 11", "INSERT INTO T1.t1 (ID,NAME,AGE) VALUES ('1','zhang','11');"},
                {"delete from t1 where id = 1", "INSERT INTO T1.t1 (ID,NAME,AGE) VALUES ('1','zhang','11');\nINSERT INTO T1.t1 (ID,NAME,AGE) VALUES ('1','li','19');"},
        });
    }

    @Test
    public void testRollback() {
        MockDriver mockDriver = new TestMockDriver();
        try (Connection mockConn = new MockConnection(mockDriver, null, null)) {
            Context context = Context.init(mockConn);
            PluginCache pluginCache = new PluginCache();
            pluginCache.setMaxRollbackRowNum(1000);
            pluginCache.setConn(mockConn);
            pluginCache.getContext().set(context);
            String uuid = "123e4567-e89b-12d3-a456-426614174000";
            Db2PluginGrpcServer.sessionMap.put(uuid, pluginCache);
            GenRollbackSql rollback = new GenRollbackSql(uuid);
            String rollbackSql = rollback.getRollbackSql(inputSql);
            assertEquals(expectedSql, rollbackSql);
        } catch (Throwable e) {
            fail(ExceptionUtils.getFullStackTrace(e));
        }
    }

    public static class TestMockDriver extends MockDriver {
        @Override
        public ResultSet executeQuery(MockStatementBase stmt, String sql) throws SQLException {
            switch (sql) {
                case "SELECT DBMS_METADATA.GET_DDL('TABLE', ?, ?) FROM DUAL":
                    return new MockResultSet(stmt, Arrays.asList(new Object[][]{{"CREATE TABLE T1.t1 (ID int NOT NULL, NAME varchar(255) NOT NULL, AGE int, CONSTRAINT con_unique PRIMARY KEY (id, name));"}}));
                case "SELECT DBMS_METADATA.GET_DDL('INDEX', ?, ?) FROM DUAL":
                    return new MockResultSet(stmt, Arrays.asList(new Object[][]{{"CREATE INDEX T1.idx_t1 ON T1.t1 (a);"}}));
                case "SELECT cols.column_name\n" +
                        "FROM all_constraints cons,\n" +
                        "     all_cons_columns cols\n" +
                        "WHERE cons.OWNER = UPPER(?)\n" +
                        "  AND cols.table_name = UPPER(?)\n" +
                        "  AND cons.constraint_type = 'P'\n" +
                        "  AND cons.constraint_name = cols.constraint_name\n" +
                        "  AND cons.owner = cols.owner":
                    return new MockResultSet(stmt, Arrays.asList(new Object[][]{{"ID"}, {"NAME"}}));
                case "SELECT * FROM T1.t1 WHERE age = 11":
                    return new ResultSetWithMetaData(stmt, Arrays.asList(new Object[][]{{"1", "zhang", "11"}}));
                case "SELECT * FROM T1.t1 WHERE id = 1":
                    return new ResultSetWithMetaData(stmt, Arrays.asList(new Object[][]{{"1", "zhang", "11"}, {"1", "li", "19"}}));
                case "SELECT COLUMN_NAME FROM ALL_TAB_COLUMNS WHERE OWNER = ? AND TABLE_NAME = ?":
                    return new MockResultSet(stmt, Arrays.asList(new Object[][]{{"ID"}, {"NAME"}, {"AGE"}}));
                case "SELECT count(*)\n" +
                        "FROM t1\n" +
                        "WHERE age = 11":
                    return new MockResultSet(stmt, Arrays.asList(new Object[][]{{12}}));
                case "SELECT count(*)\n" +
                        "FROM T1.t1\n" +
                        "WHERE id = 1":
                    return new MockResultSet(stmt, Arrays.asList(new Object[][]{{112}}));
                case "SELECT count(*)\n" +
                        "FROM T1.t1\n" +
                        "WHERE age = 11":
                    return new MockResultSet(stmt, Arrays.asList(new Object[][]{{123}}));
                case "SELECT count(*)\n" +
                        "FROM t1\n" +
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

            ResultSetMetaDataBase metaData = new MetaData();
            return metaData;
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
