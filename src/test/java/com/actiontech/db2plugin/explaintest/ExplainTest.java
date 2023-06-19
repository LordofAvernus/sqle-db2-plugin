package com.actiontech.db2plugin.explaintest;

import com.actiontech.db2plugin.bean.PluginCache;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.grpc.*;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import com.alibaba.druid.mock.MockConnection;
import com.alibaba.druid.mock.MockDriver;
import com.alibaba.druid.mock.MockResultSet;
import com.alibaba.druid.mock.MockStatementBase;
import com.alibaba.druid.support.json.JSONUtils;
import com.alibaba.druid.util.jdbc.ResultSetMetaDataBase;
import io.grpc.testing.GrpcServerRule;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

import java.sql.*;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * 执行计划测试类
 * @author zhsy
 * @date 2023-06-18
 */
@Slf4j
@RunWith(Parameterized.class)
public class ExplainTest {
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

    public ExplainTest(String inputSql, String expectedResult) {
        this.inputSql = inputSql;
        this.expectedResult = expectedResult;
    }

    @Parameters
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][]{
        // 查询table1
        {"select * from table1;", "{\"classicResult\":{\"data\":{\"columns\":[{\"name\":\"operator\",\"desc\":\"Operator\"},{\"name\":\"name\",\"desc\":\"Name\"},{\"name\":\"id\",\"desc\":\"Id\"},{\"name\":\"est_cardinality\",\"desc\":\"Est. Cardinality\"},{\"name\":\"total_cost\",\"desc\":\"Total Cost\"}],\"rows\":[{\"items\":[\"Return\",\"\",\"1\",\"0.000\",\"6.770\"]},{\"items\":[\"Table Scan\",\"\",\"2\",\"0.000\",\"6.770\"]},{\"items\":[\"-\",\"TA: DB2INST1.TABLE1\",\"-\",\"0.000\",\"-\"]}]}}}"}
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
    public void testExplain() {
        DriverGrpc.DriverBlockingStub driverBlockingStub = null;
        InitResponse initResponse = null;
        MockDriver mockDriver = new TestMockDriver();
        Connection mockConn = new TestMockConnection(mockDriver, null, null, "T1");
        StringBuilder realResultBuilder = new StringBuilder(500);
        try {
            DSN dsn = DSN.newBuilder()
                    .setHost("10.186.64.107")
                    .setPort("50000")
                    .setUser("db2inst1")
                    .setPassword("123456")
                    .setDatabase("db2inst1")
                    .addAdditionalParams(Param.newBuilder()
                            .setKey(RuleConstant.DATABASE_NAME)
                            .setValue("testdb")
                            .setDesc(RuleConstant.DATABASE_DESC)
                            .setType(RuleConstant.DATABASE_TYPE)
                            .build())
                    .build();
            grpcServerRule.getServiceRegistry().addService(new Db2PluginGrpcServer.DriverImpl());
            driverBlockingStub = DriverGrpc.newBlockingStub(grpcServerRule.getChannel());
            // metas方法
            MetasResponse response = driverBlockingStub.metas(Empty.newBuilder().build());
            // 获取到所有的规则列表
            List<com.actiontech.db2plugin.grpc.Rule> rulesList = response.getRulesList();
            // init方法
            initResponse = driverBlockingStub.init(InitRequest.newBuilder().setDsn(dsn).addAllRules(rulesList).build());
            assertNotNull("init结果不能为空", initResponse);
            Session session = initResponse.getSession();
            assertNotNull("init中session不能为空", session);
            // 将mock connection写入当前sessionId的缓存中
            PluginCache pluginCache = Db2PluginGrpcServer.sessionMap.get(session.getId());
            pluginCache.setCurrentSchema("T1");
            pluginCache.setConn(mockConn);
            Db2PluginGrpcServer.sessionMap.putIfAbsent(session.getId(), pluginCache);
            ExplainResponse explainResponse = driverBlockingStub.explain(ExplainRequest.newBuilder()
                            .setSession(session).setSql(ExplainSQL.newBuilder().setQuery(inputSql).build()).build());
            if (explainResponse.getClassicResult() != null) {
                realResultBuilder.append(JSONUtils.toJSONString(explainResponse.getClassicResult()));
            }
            assertEquals(expectedResult, realResultBuilder);
        } catch (Throwable e) {
            fail(String.format("%s测试sql:%s\n目标:%s\n实际：%s",
                    ExceptionUtils.getFullStackTrace(e), inputSql, expectedResult, realResultBuilder));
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
        when(metaData.getTables(null, "T1", "t1", new String[]{"TABLE"}))
                .thenReturn(rsTable);
        when(rsTable.next()).thenReturn(true);
        when(metaData.getColumns(null, "T1", "t1", null))
                .thenReturn(rsColumns);
        when(rsColumns.next()).thenReturn(true, true, true, false);
        when(rsColumns.getString("COLUMN_NAME")).thenReturn("ID", "NAME", "AGE");
        when(rsColumns.getString("TYPE_NAME")).thenReturn("int", "varchar", "int");
        when(rsColumns.getInt("COLUMN_SIZE")).thenReturn(0, 255, 0);
        when(rsColumns.getInt("DECIMAL_DIGITS")).thenReturn(0, 0, 0);
        when(rsColumns.getInt("NULLABLE")).thenReturn(DatabaseMetaData.columnNoNulls)
                .thenReturn(DatabaseMetaData.columnNoNulls).thenReturn(DatabaseMetaData.columnNullable);
        when(rsColumns.getInt("ORDINAL_POSITION")).thenReturn(1, 2, 3);
        when(metaData.getPrimaryKeys(null, "T1", "t1")).thenReturn(rsPk);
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
        doNothing().when(pstmt).setString(2, "t1");
        doNothing().when(pstmt).close();
        doNothing().when(rs).close();

        // 配置mock索引
        rs = mock(ResultSet.class);
        // 模拟 getIndexInfo() 方法
        when(metaData.getIndexInfo(null, "T1", "t1", false, false)).thenReturn(rs);
        // 模拟 indexRs的行为
        when(rs.next()).thenReturn(true).thenReturn(false);
        when(rs.getString("COLUMN_NAME")).thenReturn("a");
        when(rs.getString("INDEX_NAME")).thenReturn("idx_t1");
        when(rs.getShort("ORDINAL_POSITION")).thenReturn((short) 1);
        doNothing().when(rs).close();

        switch (inputSql) {
            case "drop table t1":
            case "drop table T1.t1":
            case "alter table t1 add column b int":
            case "alter table T1.t1 add column b int":
            case "alter table t1 drop column NAME":
            case "alter table T1.t1 drop column NAME":
            case "insert into t1 (ID,NAME) values (1, 'a')":
            case "insert into T1.t1 (ID,NAME) values (1, 'a')":
            case "update t1 set age = 12 where age = 11":
            case "update T1.t1 set ID = 3 where id = 1":
            case "delete from T1.t1 where age = 11":
            case "delete from t1 where id = 1":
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
                case "SELECT LOCK_TIME FROM explain_control WHERE SCHEMA_NAME='T1'":
                    return new ResultSetWithMetaData(stmt,
                            Arrays.asList(new Timestamp[][]{{new Timestamp(System.currentTimeMillis()-60001)}}));
                case "SELECT TABNAME FROM SYSCAT.TABLES WHERE TABSCHEMA = 'T1';":
                    return new ResultSetWithMetaData(stmt, Arrays.asList(new Object[][]{{""}}));
                case "SELECT count(*) count FROM SYSCAT.ROUTINES WHERE ROUTINETYPE = 'F' AND ROUTINENAME = 'EXPLAIN_GET_MSGS' AND ROUTINESCHEMA = 'T1';":
                    return new ResultSetWithMetaData(stmt, Arrays.asList(new Object[][]{{0}}));
                case "SELECT * FROM T1.EXPLAIN_STATEMENT WHERE QUERYNO = ? AND EXPLAIN_LEVEL = 'P' WITH UR":
                    return new ResultSetWithMetaData(stmt, Arrays.asList(new Object[][]{{0}}));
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