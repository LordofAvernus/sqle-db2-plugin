package com.actiontech.db2plugin.rule;

import com.actiontech.db2plugin.bean.PluginCache;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.context.ColumnInfo;
import com.actiontech.db2plugin.context.Context;
import com.actiontech.db2plugin.context.SchemaInfo;
import com.actiontech.db2plugin.context.TableInfo;
import com.actiontech.db2plugin.grpc.*;
import com.actiontech.db2plugin.rule.bean.Case;
import com.actiontech.db2plugin.rule.bean.Rule;
import com.actiontech.db2plugin.rule.bean.Sql;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import io.grpc.testing.GrpcServerRule;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;
import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;

/***
 * 规则单元测试类
 * @author zhsy2
 * @Date 2023-06-08
 */
@Slf4j
@RunWith(Parameterized.class)
public class RuleUnitTest {
    /**
     * 常量字符串类型：true
     */
    private static final String CONST_TRUE = "true";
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
    /**
     * 单元测试->输入参数
     */
    private String ruleName;
    /**
     * 单元测试->输入参数
     */
    private Case ruleCase;
    /**
     * 单元测试->输出参数
     */
    private String ruleDesc;

    // 单元测试xml中dml操作涉及的表
    private List<String> tableNameList = Arrays.asList("TABLE1", "TABLE1_1", "TABLE2", "TABLE3", "TABLE3_1", "TABLE9",
            "TABLE10", "TABLE13", "TABLE14", "TABLE17", "TABLE19", "TABLE19", "TABLE19", "TABLE19_1", "TABLE19_2",
            "TABLE19_3", "TABLE20", "TABLE21", "TABLE21_1", "TABLE22", "TABLE23", "TABLE23_1", "TABLE23_2", "TABLE23_3",
            "TABLE23_4", "TABLE24", "TABLE24_1", "TABLE24_2", "TABLE25", "TABLE25_1", "TABLE26", "TABLE29",
            "TABLE31", "TABLE32", "TABLE32_1", "TABLE33", "TABLE34", "TABLE35", "TABLE35_1", "TABLE40", "OTHER_TABLE",
            "MY_TABLE", "TABLE42", "TABLE42_1", "ORDERS", "table43", "table43_1", "table43_2", "table43_3", "table43_4",
            "table43_5", "ORDER_ITEMS", "CUSTOMERS", "PRODUCTS", "TABLE52", "TABLE52_1", "TABLE52_2", "EMPLOYEES",
            "DEPARTMENTS", "TABLE55", "TABLE_NAME", "TABLE57");

    public RuleUnitTest(String ruleName, Case ruleCase, String ruleDesc) {
        this.ruleName = ruleName;
        this.ruleCase = ruleCase;
        this.ruleDesc = ruleDesc;
    }

    @Parameters(name = "{index}: 规则名={0},规则说明={2}")
    public static Collection<Object[]> data() throws JAXBException {
        List<Object[]> list = new ArrayList<>();
        // 创建 JAXBContext 实例，指定要解析的类
        JAXBContext jaxbContext = JAXBContext.newInstance(Rule.class);
        // 创建 Unmarshaller 对象
        Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();

        File folder = new File(RuleUnitTest.class.getClassLoader().getResource("rules/").getFile());
        File[] ruleFiles = folder.listFiles(file -> file.isFile() && file.getName().toLowerCase().endsWith(".xml"));
        // 文件为空直接返回
        if (ruleFiles == null || ruleFiles.length == 0) {
            return list;
        }
        for (File file : ruleFiles) {
            // 解析 XML 文件
            Rule rule = (Rule) unmarshaller.unmarshal(file);
            for (Case aCase : rule.getCases()) {
                Sql sql = aCase.getSql();
                list.add(new Object[]{rule.getRuleName(), aCase, sql.getDesc()});
            }
        }
        return list;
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
    public void test() {
        DriverGrpc.DriverBlockingStub driverBlockingStub = null;
        InitResponse initResponse = null;
        try {
            if (StringUtils.isEmpty(this.ruleName) || (this.ruleCase == null || this.ruleCase.getSql() == null)) {
                throw new RuntimeException("输入参数不能为空");
            }
            grpcServerRule.getServiceRegistry().addService(new Db2PluginGrpcServer.DriverImpl());
            driverBlockingStub = DriverGrpc.newBlockingStub(grpcServerRule.getChannel());
            // metas方法
            MetasResponse response = driverBlockingStub.metas(Empty.newBuilder().build());
            // 获取到所有的规则列表
            List<com.actiontech.db2plugin.grpc.Rule> rulesList = response.getRulesList();

            // 处理rule数据
            handleRuleData(rulesList);

            // 创建 Mock Connection 对象
            Connection mockConnection;
            if (Vo.isMockDb2) {
                mockConnection = ruleMockDb2();
                when(mockConnection.getSchema()).thenReturn("DB2INST1");
            } else {
                mockConnection = null;
            }

            // init方法
            initResponse = driverBlockingStub.init(InitRequest.newBuilder().addAllRules(Vo.ruleList).build());
            assertNotNull("init结果不能为空", initResponse);
            Session session = initResponse.getSession();
            assertNotNull("init中session不能为空", session);
            // 将mock connection写入当前sessionId的缓存中
            PluginCache pluginCache = Db2PluginGrpcServer.sessionMap.get(session.getId());
            pluginCache.setUserSchema("DB2INST1");
            pluginCache.setCurrentSchema("DB2INST1");
            pluginCache.setConn(mockConnection);
            Context context = Context.init(mockConnection);
            context.getCurrentSchema().set("DB2INST1");
            SchemaInfo schemaInfo = new SchemaInfo();
            schemaInfo.setSchemaName("DB2INST1");
            schemaInfo.setIsLoadFromDb(true);
            List<TableInfo> tableInfoList = new ArrayList<>(100);
            TableInfo tableInfo;
            for (String tableName : tableNameList) {
                tableInfo = new TableInfo();
                tableInfo.setTableName(tableName);
                if ("TABLE2".equalsIgnoreCase(tableName) || "TABLE13".equalsIgnoreCase(tableName)
                    || "TABLE19".equalsIgnoreCase(tableName) || "TABLE20".equalsIgnoreCase(tableName)
                    || "TABLE21_1".equalsIgnoreCase(tableName) || "TABLE24".equalsIgnoreCase(tableName)
                    || "table24_1".equalsIgnoreCase(tableName) || "table24_2".equalsIgnoreCase(tableName)
                    || "TABLE26".equalsIgnoreCase(tableName) || "TABLE40".equalsIgnoreCase(tableName)
                    || "TABLE55".equalsIgnoreCase(tableName)) {
                    ColumnInfo columnInfo = new ColumnInfo();
                    columnInfo.setColumnName("ID");
                    tableInfo.getColumnInfoList().add(columnInfo);
                }
                if ("TABLE25".equalsIgnoreCase(tableName) || "TABLE25_1".equalsIgnoreCase(tableName)
                    || "TABLE29".equalsIgnoreCase(tableName) || "TABLE35".equalsIgnoreCase(tableName)) {
                    ColumnInfo columnInfo = new ColumnInfo();
                    columnInfo.setColumnName("NAME");
                    tableInfo.getColumnInfoList().add(columnInfo);
                }
                if ("TABLE2".equalsIgnoreCase(tableName) || "TABLE32".equalsIgnoreCase(tableName)) {
                    ColumnInfo columnInfo = new ColumnInfo();
                    columnInfo.setColumnName("AGE");
                    tableInfo.getColumnInfoList().add(columnInfo);
                }
                if ("TABLE17".equalsIgnoreCase(tableName)) {
                    ColumnInfo columnInfo = new ColumnInfo();
                    columnInfo.setColumnName("ID");
                    tableInfo.getColumnInfoList().add(columnInfo);
                    columnInfo = new ColumnInfo();
                    columnInfo.setColumnName("NAME");
                    tableInfo.getColumnInfoList().add(columnInfo);
                }
                if ("TABLE19".equalsIgnoreCase(tableName) || "TABLE21".equalsIgnoreCase(tableName)
                    || "TABLE23".equalsIgnoreCase(tableName)) {
                    ColumnInfo columnInfo = new ColumnInfo();
                    columnInfo.setColumnName("COL1");
                    tableInfo.getColumnInfoList().add(columnInfo);
                }
                tableInfoList.add(tableInfo);
            }
            schemaInfo.getTableInfoList().addAll(tableInfoList);
            context.getSchemas().put("DB2INST1", schemaInfo);

            // schema:SYSCAT及对应的表
            schemaInfo = new SchemaInfo();
            schemaInfo.setSchemaName("SYSCAT");
            schemaInfo.setIsLoadFromDb(true);
            tableInfoList = new ArrayList<>(100);
            tableInfo = new TableInfo();
            tableInfo.setTableName("COLUMNS");
            tableInfoList.add(tableInfo);
            schemaInfo.getTableInfoList().addAll(tableInfoList);
            context.getSchemas().put("SYSCAT", schemaInfo);

            context.getConnection().set(mockConnection);
            pluginCache.getContext().set(context);
            Db2PluginGrpcServer.sessionMap.putIfAbsent(session.getId(), pluginCache);
            // parse方法
            ParseResponse parseResponse = driverBlockingStub.parse(ParseRequest.newBuilder().setSession(session)
                    .setSql(ParsedSQL.newBuilder().setQuery(Vo.sql)).build());
            assertNotNull("parser解析结果不能为空", parseResponse);
            List<Node> nodesList = parseResponse.getNodesList();
            List<String> sqlList = new ArrayList<>();
            for (Node node : nodesList) {
                sqlList.add(node.getText());
            }
            // audit sql改成列表
            List<AuditSQL> auditSQLList = new ArrayList<>();
            for (String auditSql : sqlList) {
                auditSQLList.add(AuditSQL.newBuilder().setQuery(auditSql).build());
            }
            AuditResponse auditRes = driverBlockingStub.audit(AuditRequest.newBuilder().setSession(session)
                    .addAllSqls(auditSQLList).setSession(initResponse.getSession()).build());
            assertNotNull("audit校验结果不能为空", auditRes);
            if (auditRes.getAuditResultsList().get(0) != null
                    && CollectionUtils.isNotEmpty(auditRes.getAuditResultsList().get(0).getResultsList())
                    && !auditRes.getAuditResultsList().get(0).getResultsList().get(0).getExecutionFailed()) {
                List<AuditResult> auditResultList = auditRes.getAuditResultsList().get(0).getResultsList();
                boolean caseCondition = (StringUtils.isNotEmpty(auditResultList.get(0).getLevel()) &&
                        CollectionUtils.isNotEmpty(Vo.targetLevelList) && Vo.targetLevelList.stream()
                        .anyMatch(q -> q.equalsIgnoreCase(auditResultList.get(0).getLevel()))) ||
                        (StringUtils.isEmpty(auditResultList.get(0).getLevel()) &&
                                CollectionUtils.isEmpty(Vo.targetLevelList));
                Assert.assertTrue(caseCondition);
            }
        } catch (Throwable e) {
            fail(ExceptionUtils.getFullStackTrace(e));
        } finally {
            if (driverBlockingStub != null && initResponse != null) {
                // close方法
                driverBlockingStub.close(CloseRequest.newBuilder().setSession(initResponse.getSession()).build());
            }
        }
    }

    /**
     * rule mock db2
     *
     * @return 数据库连接
     * @throws SQLException sql异常
     */
    private Connection ruleMockDb2() throws SQLException {
        // 创建模拟的DatabaseMetaData对象
        DatabaseMetaData metaData = mock(DatabaseMetaData.class);
        Connection connection = mock(Connection.class);
        when(connection.getMetaData()).thenReturn(metaData);
        Statement stmt;
        ResultSet rs = mock(ResultSet.class);
        // mock获取schema
        when(connection.getSchema()).thenReturn("DB2INST1");
        when(connection.getSchema().trim()).thenReturn("DB2INST1");
        when(connection.getSchema().trim().toUpperCase()).thenReturn("DB2INST1");

        String sql;
        String [] stringArray;
        String schema = "DB2INST1";
        String table = null;
        stringArray = new String[]{"TABLE"};
        when(metaData.getTables(null, schema, null, stringArray)).thenReturn(rs);
        when(rs.next()).thenReturn(true, false);
        // 模拟循环遍历 rs 的逻辑
        when(rs.getString("TABLE_NAME")).thenReturn("TABLE1");

        // mock获取schema
        sql = "SELECT NAME FROM SYSIBM.SYSSCHEMATA WHERE NAME NOT LIKE ? AND NAME NOT LIKE ? "
                + "AND NAME NOT IN(?, ?)";
        PreparedStatement st = mock(PreparedStatement.class);
        rs = mock(ResultSet.class);
        when(connection.prepareStatement(sql)).thenReturn(st);
        doNothing().when(st).setString(1, "SYS%");
        doNothing().when(st).setString(2, "SYSC%");
        doNothing().when(st).setString(3, "NULLID");
        doNothing().when(st).setString(4, "SQLJ");
        when(st.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true, true, false);
        when(rs.getString(1)).thenReturn("DB2INST1", "SYSCAT");
        doNothing().when(st).close();
        doNothing().when(rs).close();

        switch (this.ruleName) {
            case "Db2_033":
                table = "TABLE33";
                break;
            case "Db2_034":
                table = "TABLE34";
                break;
            case "Db2_041":
                table = "TABLE41";
                break;
            case "Db2_042":
                table = "TABLE42";
                break;
            default:
                break;
        }
        switch (this.ruleName) {
            case "Db2_033":
            case "Db2_034":
                stringArray = new String[]{"TABLE"};
                when(metaData.getTables(null, schema, null, stringArray)).thenReturn(rs);
                when(rs.next()).thenReturn(true, false);
                // 模拟循环遍历 rs 的逻辑
                when(rs.getString("TABLE_NAME")).thenReturn(table);
                when(metaData.getColumns(null, null, table, null)).thenReturn(rs);
                when(rs.next()).thenReturn(true, false);
                // 模拟循环遍历 rs 的逻辑
                when(rs.getString("COLUMN_NAME")).thenReturn("id");
                break;
            case "Db2_052":
                // mock column ID type
                sql = "SELECT * FROM syscat.columns WHERE tabschema = 'DB2INST1' and tabname =";
                stmt = mock(Statement.class);
                rs = mock(ResultSet.class);
                // 设置当 Connection.createStatement() 方法被调用时返回 Mock Statement 对象
                when(connection.createStatement()).thenReturn(stmt);
                // 设置当 Statement.executeQuery(sql) 方法被调用时返回 Mock ResultSet 对象
                when(stmt.executeQuery(contains(sql))).thenReturn(rs);
                // 设置当 ResultSet.next() 方法被调用时返回 true 和 false，模拟结果集中的多行行数据
                when(rs.next()).thenReturn(true, true, true, true, false);
                when(rs.getString("TYPENAME")).thenReturn("INTEGER", "VARCHAR", "VARCHAR", "VARCHAR");
                doNothing().when(stmt).close();
                doNothing().when(rs).close();
                break;
            default:
                break;
        }
        doNothing().when(rs).close();

        // mock Db2Util.getCount
        switch (this.ruleName) {
            case "Db2_034":
                sql = "SELECT count(*)";
                stmt = mock(Statement.class);
                rs = mock(ResultSet.class);
                // 设置当 Connection.createStatement() 方法被调用时返回 Mock Statement 对象
                when(connection.createStatement()).thenReturn(stmt);
                // 设置当 Statement.executeQuery(sql) 方法被调用时返回 Mock ResultSet 对象
                when(stmt.executeQuery(contains(sql))).thenReturn(rs);
                // 设置当 ResultSet.next() 方法被调用时返回 true 和 false，模拟结果集中的多行行数据
                when(rs.next()).thenReturn(true, false);
                // 设置当 ResultSet.getString(columnIndex) 方法被调用时返回指定的列数据，模拟结果集中的多列数据
                when(rs.getInt(1)).thenReturn(3);
                doNothing().when(stmt).close();
                doNothing().when(rs).close();
                break;
            default:
                break;
        }

        // mock indexInfo
        // mock Db2Util.getCount
        switch (this.ruleName) {
            case "Db2_045":
                sql = "SELECT * from syscat.indexes WHERE TABSCHEMA  = 'DB2INST1' AND TABNAME = 'ORDERS';";
                stmt = mock(Statement.class);
                rs = mock(ResultSet.class);
                // 设置当 Connection.createStatement() 方法被调用时返回 Mock Statement 对象
                when(connection.createStatement()).thenReturn(stmt);
                // 设置当 Statement.executeQuery(sql) 方法被调用时返回 Mock ResultSet 对象
                when(stmt.executeQuery(sql)).thenReturn(rs);
                // 设置当 ResultSet.next() 方法被调用时返回 true 和 false，模拟结果集中的多行行数据
                when(rs.next()).thenReturn(true, true, true, false);
                doNothing().when(stmt).close();
                doNothing().when(rs).close();
                break;
            case "Db2_058":
                sql = "SELECT * from syscat.indexes WHERE TABSCHEMA  = 'DB2INST1' and TABNAME =";
                stmt = mock(Statement.class);
                rs = mock(ResultSet.class);
                // 设置当 Connection.createStatement() 方法被调用时返回 Mock Statement 对象
                when(connection.createStatement()).thenReturn(stmt);
                // 设置当 Statement.executeQuery(sql) 方法被调用时返回 Mock ResultSet 对象
                when(stmt.executeQuery(contains(sql))).thenReturn(rs);
                // 设置当 ResultSet.next() 方法被调用时返回 true 和 false，模拟结果集中的多行行数据
                when(rs.next()).thenReturn(true, false);
                when(rs.getString("COLNAMES")).thenReturn("+ID");
                doNothing().when(stmt).close();
                doNothing().when(rs).close();
            default:
                break;
        }

        // mock big table 2GB bytes
        switch (this.ruleName) {
            case "Db2_041":
            case "Db2_042":
                sql = String.format("SELECT SUM(DATA_OBJECT_P_SIZE) + SUM(INDEX_OBJECT_P_SIZE) + " +
                        "SUM(LONG_OBJECT_P_SIZE) + SUM(LOB_OBJECT_P_SIZE) + SUM(XML_OBJECT_P_SIZE) AS DATA_SIZE" +
                        " FROM SYSIBMADM.ADMINTABINFO WHERE TABSCHEMA = ? AND TABNAME = ?;");
                PreparedStatement preparedStatement = mock(PreparedStatement.class);
                ResultSet resultSet = mock(ResultSet.class);
                when(connection.prepareStatement(sql)).thenReturn(preparedStatement);
                doNothing().when(preparedStatement).setString(1, "DB2INST1");
                doNothing().when(preparedStatement).setString(2, table);
                when(preparedStatement.executeQuery()).thenReturn(resultSet);
                when(resultSet.next()).thenReturn(true, false);
                when(resultSet.getString("DATA_SIZE")).thenReturn("1048599");
                doNothing().when(preparedStatement).close();
                doNothing().when(resultSet).close();
                break;
            default:
                break;
        }

        // mock explain
        // mock big table 2GB bytes
        switch (this.ruleName) {
            case "Db2_042":
                PreparedStatement preparedStatement = mock(PreparedStatement.class);
                when(connection.prepareStatement(contains("DELETE FROM DB2INST1.EXPLAIN_INSTANCE")))
                        .thenReturn(preparedStatement);
                doNothing().when(preparedStatement).setInt(1, 123456);
                when(preparedStatement.execute()).thenReturn(true);
                doNothing().when(preparedStatement).close();

                // mock explain tables
                stmt = mock(Statement.class);
                rs = mock(ResultSet.class);
                // 设置当 Connection.createStatement() 方法被调用时返回 Mock Statement 对象
                when(connection.createStatement()).thenReturn(stmt);
                // 设置当 Statement.executeQuery(sql) 方法被调用时返回 Mock ResultSet 对象
                when(stmt.executeQuery("SELECT TABNAME FROM SYSCAT.TABLES WHERE TABSCHEMA = 'DB2INST1';"))
                        .thenReturn(rs);
                // 设置当 ResultSet.next() 方法被调用时返回 true 和 false，模拟结果集中的多行行数据
                when(rs.next()).thenReturn(true, true, true, true, true, true, true, true, true, true, true,
                        true, true, true, true, true, true, false);
                // 设置当 ResultSet.getString(columnIndex) 方法被调用时返回指定的列数据，模拟结果集中的多列数据
                when(rs.getString(1)).thenReturn("ADVISE_INDEX", "ADVISE_INSTANCE", "ADVISE_MQT",
                        "ADVISE_PARTITION", "ADVISE_TABLE", "ADVISE_WORKLOAD", "EXPLAIN_ACTUALS", "EXPLAIN_ARGUMENT",
                        "EXPLAIN_DIAGNOSTIC", "EXPLAIN_DIAGNOSTIC_DATA", "EXPLAIN_INSTANCE", "EXPLAIN_OBJECT",
                        "EXPLAIN_OPERATOR", "EXPLAIN_PREDICATE", "EXPLAIN_STATEMENT", "EXPLAIN_STREAM",
                        "OBJECT_METRICS");
                doNothing().when(stmt).close();
                doNothing().when(rs).close();

                // mock EXPLAIN_GET_MSGS
                sql = "SELECT count(*) count FROM SYSCAT.ROUTINES WHERE ROUTINETYPE = 'F' " +
                        "AND ROUTINENAME = ? AND ROUTINESCHEMA = ?";
                preparedStatement = mock(PreparedStatement.class);
                ResultSet resultSet = mock(ResultSet.class);
                when(connection.prepareStatement(sql)).thenReturn(preparedStatement);
                doNothing().when(preparedStatement).setString(1, "EXPLAIN_GET_MSGS");
                doNothing().when(preparedStatement).setString(2, "DB2INST1");
                when(preparedStatement.executeQuery()).thenReturn(resultSet);
                when(resultSet.next()).thenReturn(true, false);
                when(resultSet.getInt(1)).thenReturn(1);
                doNothing().when(preparedStatement).close();
                doNothing().when(resultSet).close();

                // mock explain query
                preparedStatement = mock(PreparedStatement.class);
                resultSet = mock(ResultSet.class);
                when(connection.prepareStatement(contains("EXPLAIN PLAN SET QUERYNO ="))).thenReturn(preparedStatement);
                when(preparedStatement.execute()).thenReturn(true);
                when(connection.prepareStatement(contains("SELECT * FROM DB2INST1.EXPLAIN_STATEMENT WHERE QUERYNO =")))
                        .thenReturn(preparedStatement);
                doNothing().when(preparedStatement).setInt(1, 123456);
                when(preparedStatement.executeQuery()).thenReturn(resultSet);
                when(resultSet.next()).thenReturn(true, false);
                when(resultSet.getInt(1)).thenReturn(1);
                doNothing().when(preparedStatement).close();
                doNothing().when(resultSet).close();

                // mock query EXPLAIN_STATEMENT
                sql = "SELECT * FROM DB2INST1.EXPLAIN_STATEMENT WHERE QUERYNO = ";
                preparedStatement = mock(PreparedStatement.class);
                rs = mock(ResultSet.class);
                when(connection.prepareStatement(contains(sql))).thenReturn(preparedStatement);
                doNothing().when(preparedStatement).setInt(1, 123456);
                when(preparedStatement.executeQuery()).thenReturn(rs);
                when(rs.next()).thenReturn(true, false);
                when(rs.getString("STATEMENT_TYPE")).thenReturn("S");
                when(rs.getString("EXPLAIN_REQUESTER")).thenReturn("DB2INST1");
                when(rs.getString("EXPLAIN_TIME"))
                        .thenReturn(new Timestamp(System.currentTimeMillis()).toString());
                when(rs.getString("SOURCE_NAME")).thenReturn("SYSSH200");
                when(rs.getString("SOURCE_SCHEMA")).thenReturn("NULLID");
                when(rs.getString("SOURCE_VERSION")).thenReturn("");
                when(rs.getString("EXPLAIN_LEVEL")).thenReturn("P");
                when(rs.getInt("STMTNO")).thenReturn(1);
                when(rs.getInt("SECTNO")).thenReturn(2);
                when(rs.getDouble("TOTAL_COST")).thenReturn(0.0037747863680124283d);
                when(rs.getInt("QUERY_DEGREE")).thenReturn(1);
                when(rs.getString("STATEMENT_TEXT")).thenReturn("SELECT Q1.ID AS \"ID\", " +
                        "Q1.NAME AS \"NAME\" FROM T1.TABLE1 AS Q1");
                doNothing().when(preparedStatement).close();
                doNothing().when(rs).close();

                // mock SELECT *  FROM T1.EXPLAIN_OBJECT WHERE EXPLAIN_REQUESTER = ...
                preparedStatement = mock(PreparedStatement.class);
                rs = mock(ResultSet.class);
                when(connection.prepareStatement(contains("SELECT *  FROM DB2INST1.EXPLAIN_OBJECT " +
                        "WHERE EXPLAIN_REQUESTER ="))).thenReturn(preparedStatement);
                doNothing().when(preparedStatement).setString(1, "T1");
                doNothing().when(preparedStatement).setTimestamp(2, null);
                doNothing().when(preparedStatement).setString(3, "SYSSH200");
                doNothing().when(preparedStatement).setString(4, "NULLID");
                doNothing().when(preparedStatement).setString(5, "");
                doNothing().when(preparedStatement).setString(6, "P");
                doNothing().when(preparedStatement).setInt(7, 123456);
                doNothing().when(preparedStatement).setInt(8, 123456);
                when(preparedStatement.executeQuery()).thenReturn(rs);
                when(rs.next()).thenReturn(true, true, false);
                when(rs.getString("OBJECT_SCHEMA")).thenReturn("DB2INST1", "DB2INST1");
                when(rs.getString("OBJECT_NAME")).thenReturn("TABLE1", "IDX_NAME");
                when(rs.getString("OBJECT_TYPE")).thenReturn("TA", "IX");
                when(rs.getTimestamp("CREATE_TIME")).thenReturn(null, null);
                when(rs.getInt("COLUMN_COUNT")).thenReturn(2, 1);
                when(rs.getInt("ROW_COUNT")).thenReturn(11, 11);
                when(rs.getInt("WIDTH")).thenReturn(21, -1);
                when(rs.getLong("PAGES")).thenReturn(108L, 108L);
                when(rs.getString("DISTINCT")).thenReturn("N", "N");
                when(rs.getString("TABLESPACE_NAME"))
                        .thenReturn("TABLE41_TABLESPACE", "TABLE41_TABLESPACE");
                when(rs.getDouble("OVERHEAD")).thenReturn(6.724999904632568, 6.724999904632568);
                when(rs.getDouble("TRANSFER_RATE"))
                        .thenReturn(0.03999999910593033, 0.03999999910593033);
                when(rs.getInt("PREFETCHSIZE")).thenReturn(32, 32);
                when(rs.getInt("EXTENTSIZE")).thenReturn(32, 32);
                when(rs.getDouble("CLUSTER")).thenReturn(-1.0, 100.0);
                when(rs.getLong("NLEAF")).thenReturn(-1L, 1L);
                when(rs.getInt("NLEVELS")).thenReturn(-1, 1);
                when(rs.getLong("OVERFLOW")).thenReturn(0L, -1L);
                when(rs.getLong("FIRSTKEYCARD")).thenReturn(-1L, 3L);
                when(rs.getLong("FIRST2KEYCARD")).thenReturn(-1L, -1L);
                when(rs.getLong("FIRST3KEYCARD")).thenReturn(-1L, -1L);
                when(rs.getLong("FIRST4KEYCARD")).thenReturn(-1L, -1L);
                when(rs.getLong("SEQUENTIAL_PAGES")).thenReturn(-1L, 0L);
                when(rs.getInt("DENSITY")).thenReturn(-1, 0);
                when(rs.getString("STATS_SRC")).thenReturn("1","1");
                when(rs.getDouble("AVERAGE_SEQUENCE_GAP")).thenReturn(-1.0, 0.0);
                when(rs.getDouble("AVERAGE_SEQUENCE_FETCH_GAP")).thenReturn(-1.0, -1.0);
                when(rs.getDouble("AVERAGE_SEQUENCE_PAGES")).thenReturn(-1.0, 0.0);
                when(rs.getDouble("AVERAGE_SEQUENCE_FETCH_PAGES")).thenReturn(-1.0, -1.0);
                when(rs.getDouble("AVERAGE_RANDOM_FETCH_PAGES")).thenReturn(-1.0, -1.0);
                when(rs.getLong("NUMRIDS")).thenReturn(-1L, 11L);
                when(rs.getLong("NUMRIDS_DELETED")).thenReturn(-1L, 0L);
                when(rs.getLong("NUM_EMPTY_LEAFS")).thenReturn(-1L, 0L);
                when(rs.getLong("ACTIVE_BLOCKS")).thenReturn(-1l, -1L);
                when(rs.getLong("NUM_DATA_PARTS")).thenReturn(1l, -1L);
                when(rs.getString("NULLKEYS")).thenReturn(null, "Y");
                doNothing().when(preparedStatement).close();
                doNothing().when(rs).close();

                // mock SELECT *  FROM T1.EXPLAIN_OPERATOR WHERE EXPLAIN_REQUESTER =
                preparedStatement = mock(PreparedStatement.class);
                rs = mock(ResultSet.class);
                when(connection.prepareStatement(contains("SELECT *  FROM DB2INST1.EXPLAIN_OPERATOR " +
                        "WHERE EXPLAIN_REQUESTER ="))).thenReturn(preparedStatement);
                doNothing().when(preparedStatement).setString(1, "DB2INST1");
                doNothing().when(preparedStatement).setTimestamp(2, null);
                doNothing().when(preparedStatement).setString(3, "SYSSH200");
                doNothing().when(preparedStatement).setString(4, "NULLID");
                doNothing().when(preparedStatement).setString(5, "");
                doNothing().when(preparedStatement).setString(6, "P");
                doNothing().when(preparedStatement).setInt(7, 123456);
                doNothing().when(preparedStatement).setInt(8, 123456);
                when(preparedStatement.executeQuery()).thenReturn(rs);
                when(rs.next()).thenReturn(true, true, true, false);
                when(rs.getString("OPERATOR_TYPE")).thenReturn("RETURN","TBSCAN", "IXSCAN");
                when(rs.getInt("OPERATOR_ID")).thenReturn(1,2, 3);
                when(rs.getDouble("TOTAL_COST"))
                        .thenReturn(6.772822856903076, 6.772822856903076, 0.005563176237046719);
                doNothing().when(preparedStatement).close();
                doNothing().when(rs).close();

                // mock SELECT * FROM T1.EXPLAIN_ARGUMENT WHERE EXPLAIN_REQUESTER =
                preparedStatement = mock(PreparedStatement.class);
                rs = mock(ResultSet.class);
                when(connection.prepareStatement(contains("SELECT * FROM DB2INST1.EXPLAIN_ARGUMENT " +
                        "WHERE EXPLAIN_REQUESTER ="))).thenReturn(preparedStatement);
                doNothing().when(preparedStatement).setString(1, "DB2INST1");
                doNothing().when(preparedStatement).setTimestamp(2, null);
                doNothing().when(preparedStatement).setString(3, "SYSSH200");
                doNothing().when(preparedStatement).setString(4, "NULLID");
                doNothing().when(preparedStatement).setString(5, "");
                doNothing().when(preparedStatement).setString(6, "P");
                doNothing().when(preparedStatement).setInt(7, 123456);
                doNothing().when(preparedStatement).setInt(8, 123456);
                doNothing().when(preparedStatement).setInt(9, 1);
                when(preparedStatement.executeQuery()).thenReturn(rs);
                when(rs.next()).thenReturn(true, false);
                doNothing().when(preparedStatement).close();
                doNothing().when(rs).close();

                // mock SELECT *  FROM T1.EXPLAIN_STREAM WHERE EXPLAIN_REQUESTER =
                preparedStatement = mock(PreparedStatement.class);
                rs = mock(ResultSet.class);
                when(connection.prepareStatement(contains("SELECT *  FROM DB2INST1.EXPLAIN_STREAM " +
                        "WHERE EXPLAIN_REQUESTER ="))).thenReturn(preparedStatement);
                doNothing().when(preparedStatement).setString(1, "T1");
                doNothing().when(preparedStatement).setTimestamp(2, null);
                doNothing().when(preparedStatement).setString(3, "SYSSH200");
                doNothing().when(preparedStatement).setString(4, "NULLID");
                doNothing().when(preparedStatement).setString(5, "");
                doNothing().when(preparedStatement).setString(6, "P");
                doNothing().when(preparedStatement).setInt(7, 123456);
                doNothing().when(preparedStatement).setInt(8, 123456);
                doNothing().when(preparedStatement).setInt(9, 1);
                when(preparedStatement.executeQuery()).thenReturn(rs);
                when(rs.next()).thenReturn(true, true, true, true, false);
                when(rs.getInt("STREAM_ID")).thenReturn(1, 2, 3, 4);
                when(rs.getString("SOURCE_TYPE")).thenReturn("D", "O", "D", "O");
                when(rs.getInt("SOURCE_ID")).thenReturn(-1, 3, -1, 2);
                when(rs.getString("TARGET_TYPE")).thenReturn("O","O", "O", "O");
                when(rs.getInt("TARGET_ID")).thenReturn(3, 2, 2, 1);
                when(rs.getString("OBJECT_SCHEMA"))
                        .thenReturn("DB2INST1", "DB2INST1", "DB2INST1", "DB2INST1");
                when(rs.getString("OBJECT_NAME")).thenReturn("IDX_NAME", "", "TABLE1", "");
                when(rs.getDouble("STREAM_COUNT")).thenReturn(11.0, 11.0, 11.0, 11.0);
                when(rs.getInt("STREAM_NAME")).thenReturn(1, 2, 3, 4);
                doNothing().when(preparedStatement).close();
                doNothing().when(rs).close();

                // mock SELECT * FROM T1.EXPLAIN_PREDICATE WHERE EXPLAIN_REQUESTER =
                preparedStatement = mock(PreparedStatement.class);
                rs = mock(ResultSet.class);
                when(connection.prepareStatement(contains("SELECT * FROM DB2INST1.EXPLAIN_PREDICATE " +
                        "WHERE EXPLAIN_REQUESTER ="))).thenReturn(preparedStatement);
                doNothing().when(preparedStatement).setString(1, "DB2INST1");
                doNothing().when(preparedStatement).setTimestamp(2, null);
                doNothing().when(preparedStatement).setString(3, "SYSSH200");
                doNothing().when(preparedStatement).setString(4, "NULLID");
                doNothing().when(preparedStatement).setString(5, "");
                doNothing().when(preparedStatement).setString(6, "P");
                doNothing().when(preparedStatement).setInt(7, 123456);
                doNothing().when(preparedStatement).setInt(8, 123456);
                when(preparedStatement.executeQuery()).thenReturn(rs);
                when(rs.next()).thenReturn(true, false);
                doNothing().when(preparedStatement).close();
                doNothing().when(rs).close();

                // 模拟连接和执行存储过程
                CallableStatement callableStatement = mock(CallableStatement.class);
                when(connection.prepareCall(String.format("{CALL SYSPROC.SYSINSTALLOBJECTS('EXPLAIN', 'C', NULL, ?)}")))
                        .thenReturn(callableStatement);
                doNothing().doThrow(new RuntimeException()).when(callableStatement)
                        .setString(1, "DB2INST1");
                when(callableStatement.execute()).thenReturn(true);
                doNothing().doThrow(new RuntimeException()).when(callableStatement).close();
                break;
            default:
                break;
        }

        // mock 从数据中获取对象名称
        switch (this.ruleName) {
            case "Db2_060":
                rs = mock(ResultSet.class);
                stringArray = new String[]{"TABLE"};
                when(metaData.getTables(null, schema, "TABLE60", stringArray)).thenReturn(rs);
                when(rs.next()).thenReturn(true, false);
                doNothing().when(rs).close();

                rs = mock(ResultSet.class);
                stringArray = new String[]{"TABLE"};
                when(metaData.getTables(null, schema, "TABLE1", stringArray)).thenReturn(rs);
                when(rs.next()).thenReturn(true, false);
                doNothing().when(rs).close();

                rs = mock(ResultSet.class);
                stringArray = new String[]{"TABLE"};
                when(metaData.getTables(null, schema, "TABLE2", stringArray)).thenReturn(rs);
                when(rs.next()).thenReturn(false);
                doNothing().when(rs).close();

                rs = mock(ResultSet.class);
                stringArray = new String[]{"TABLE"};
                when(metaData.getTables(null, schema, "TABLE60_1", stringArray)).thenReturn(rs);
                when(rs.next()).thenReturn(false);
                doNothing().when(rs).close();

                rs = mock(ResultSet.class);
                stringArray = new String[]{"VIEW"};
                when(metaData.getTables(null, schema, "TABLE60_VIEW", stringArray))
                        .thenReturn(rs);
                when(rs.next()).thenReturn(true, false);
                doNothing().when(rs).close();

                sql = "SELECT * from syscat.indexes WHERE TABSCHEMA  = 'DB2INST1' AND INDNAME =";
                stmt = mock(Statement.class);
                rs = mock(ResultSet.class);
                // 设置当 Connection.createStatement() 方法被调用时返回 Mock Statement 对象
                when(connection.createStatement()).thenReturn(stmt);
                // 设置当 Statement.executeQuery(sql) 方法被调用时返回 Mock ResultSet 对象
                when(stmt.executeQuery(contains(sql))).thenReturn(rs);
                // 设置当 ResultSet.next() 方法被调用时返回 true 和 false，模拟结果集中的多行行数据
                when(rs.next()).thenReturn(true, true, false);
                doNothing().when(stmt).close();
                doNothing().when(rs).close();
                break;
            default:
                break;
        }

        return connection;
    }

    /***
     * 处理rule数据，从xml中读取数据
     */
    private void handleRuleData(List<com.actiontech.db2plugin.grpc.Rule> rulesList) {
        List<Param> paramList = new CopyOnWriteArrayList<>();
        com.actiontech.db2plugin.grpc.Rule currentRule = null;
        List<com.actiontech.db2plugin.grpc.Rule> currentRuleList = rulesList.stream()
                .filter(q -> q.getName().equalsIgnoreCase(this.ruleName)).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(currentRuleList)) {
            currentRule = currentRuleList.get(0);
        }
        List<com.actiontech.db2plugin.rule.bean.Param> params = this.ruleCase.getParams();
        if (CollectionUtils.isNotEmpty(params)) {
            Param param;
            for (com.actiontech.db2plugin.rule.bean.Param paramTemp : params) {
                if (paramTemp == null || StringUtils.isEmpty(paramTemp.getKey())
                        || StringUtils.isEmpty(paramTemp.getValue())) {
                    continue;
                }
                param = Param.newBuilder()
                        .setKey(paramTemp.getKey())
                        .setValue(paramTemp.getValue())
                        .build();
                paramList.add(param);
            }
        }

        Sql sql = this.ruleCase.getSql();
        Vo.sql = sql.getValue();
        com.actiontech.db2plugin.grpc.Rule rule = com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName(currentRule.getName())
                .setDesc(currentRule.getDesc())
                .setAnnotation(currentRule.getAnnotation())
                .setCategory(currentRule.getCategory())
                .setLevel(StringUtils.isNotEmpty(sql.getLevel()) ? sql.getLevel() : currentRule.getLevel())
                .addAllParams(paramList)
                .build();
        // 先清空上一次设值
        Vo.ruleList.clear();
        Vo.ruleList.add(rule);
        // 是否规则匹配，只有值为true时才匹配，其他都不匹配
        if (CONST_TRUE.equals(sql.isMatchRule())) {
            Vo.targetLevelList.addAll(
                    Arrays.asList(RuleConstant.NORMAL, RuleConstant.NOTICE, RuleConstant.WARN, RuleConstant.ERROR));
        } else {
            if (StringUtils.isNotEmpty(sql.getLevel())) {
                Vo.targetLevelList.addAll(Arrays.asList(RuleConstant.WARN));
            } else {
                Vo.targetLevelList.clear();
            }
        }
        // 是否在线解析，即：mock database解析，只有值为true才在线解析，其他都不解析
        if (CONST_TRUE.equals(sql.isOnlineAudit())) {
            Vo.isMockDb2 = Boolean.TRUE;
        }
    }

    /***
     * 参数Vo类
     */
    static class Vo {
        static DSN dsn = DSN.newBuilder().build();
        static List<com.actiontech.db2plugin.grpc.Rule> ruleList = new CopyOnWriteArrayList<>();
        static String sql;
        // 审核规则等级列表
        static List<String> targetLevelList = new CopyOnWriteArrayList<>();
        static boolean isMockDb2 = Boolean.FALSE;
    }
}
