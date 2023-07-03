package com.actiontech.db2plugin.rule;

import com.actiontech.db2plugin.bean.PluginCache;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.context.Context;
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
import org.mockito.Mock;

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
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;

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
     * 常量字符串类型：false
     */
    private static final String CONST_FALSE = "false";
    /**
     * io.grpc.testing包中的Rule
     */
    @org.junit.Rule
    public final GrpcServerRule grpcServerRule = new GrpcServerRule().directExecutor();
    @org.junit.Rule
    public ExpectedException expectedEx = ExpectedException.none();
    @Mock
    ResultSet mockResultSet;
    @Mock
    Statement mockStatement;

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

    @Before
    public void setUp() {
        mockResultSet = mock(ResultSet.class);
        mockStatement = mock(Statement.class);
    }

    @After
    public void tearDown() {
        reset(mockResultSet, mockStatement);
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
            } else {
                mockConnection = mock(Connection.class);
            }
            when(mockConnection.getSchema()).thenReturn("DB2INST1");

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
                    && CollectionUtils.isNotEmpty(auditRes.getAuditResultsList().get(0).getResultsList())) {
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
        Connection mockConnection = mock(Connection.class);
        when(mockConnection.getMetaData()).thenReturn(metaData);
        Statement statement = mock(Statement.class);
        ResultSet rs = mock(ResultSet.class);
        // mock获取schema
        when(mockConnection.getSchema()).thenReturn("DB2INST1");
        when(mockConnection.getSchema().trim()).thenReturn("DB2INST1");

        String [] stringArray;
        String schema;
        String table;
        switch (this.ruleName) {
            case "Db2_033":
                schema = "DB2INST1";
                stringArray = new String[]{"TABLE"};
                when(metaData.getTables(null, schema, null, stringArray)).thenReturn(rs);
                when(rs.next()).thenReturn(true, false);
                // 模拟循环遍历 rs 的逻辑
                when(rs.getString("TABLE_NAME")).thenReturn("TABLE33");
                table = "TABLE33";
                when(metaData.getColumns(null, null, table, null)).thenReturn(rs);
                when(rs.next()).thenReturn(true, false);
                // 模拟循环遍历 rs 的逻辑
                when(rs.getString("COLUMN_NAME")).thenReturn("id");
                break;
            default:
                break;
        }

        // mock 执行计划执行
        when(mockConnection.createStatement()).thenReturn(mockStatement);
        when(mockStatement.execute(contains("explain plan set statement_id ="))).thenReturn(true);
        when(mockStatement.executeQuery(contains("select OPERATION,OPTIONS,OBJECT_NAME,ACCESS_PREDICATES," +
                "FILTER_PREDICATES,COST,BYTES,OPTIMIZER,CARDINALITY,OBJECT_OWNER " +
                "from PLAN_TABLE where STATEMENT_ID ="))).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true, false);
        when(mockResultSet.getString("OBJECT_NAME")).thenReturn("test");
        boolean isMatchRule = CONST_TRUE.equals(this.ruleCase.getSql().isMatchRule());

        // mock 执行计划结果
        switch (this.ruleName) {
            case "Db2_014":
                if (isMatchRule) {
                    when(mockResultSet.getString("OPTIONS"))
                            .thenReturn(RuleConstant.MERGE_JOIN_TABLES_WITHOUT_ANY_CONDITIONS);
                } else {
                    when(mockResultSet.getString("OPTIONS")).thenReturn("");
                }
                break;

            default:
                break;
        }
        doNothing().when(mockStatement).close();
        doNothing().when(mockResultSet).close();

        // mock "select SEGMENT_NAME, INDEX_NAME from USER_LOBS where TABLE_NAME = 'tableName'"
        PreparedStatement pstmt = mock(PreparedStatement.class);
        rs = mock(ResultSet.class);
        when(mockConnection.prepareStatement("select SEGMENT_NAME, INDEX_NAME from USER_LOBS where TABLE_NAME =?"))
                .thenReturn(pstmt);
        when(pstmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(false, false);
        doNothing().when(pstmt).setString(1, "TEST");
        doNothing().when(pstmt).close();
        doNothing().when(rs).close();

        // mock获取列名
        pstmt = mock(PreparedStatement.class);
        rs = mock(ResultSet.class);
        when(mockConnection.prepareStatement("select COLUMN_NAME,DATA_TYPE,DATA_LENGTH,DATA_SCALE " +
                "from user_tab_columns where TABLE_NAME =?")).thenReturn(pstmt);
        when(pstmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true, false);
        when(rs.getString("COLUMN_NAME")).thenReturn("ID");
        when(rs.getString("DATA_TYPE")).thenReturn("int");
        when(rs.getInt("DATA_LENGTH")).thenReturn(10);
        when(rs.getInt("DATA_SCALE")).thenReturn(0);
        doNothing().when(pstmt).setString(1, "TEST");
        doNothing().when(pstmt).close();
        doNothing().when(rs).close();

        return mockConnection;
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
        com.actiontech.db2plugin.grpc.Rule rule = com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName(currentRule.getName())
                .setDesc(currentRule.getDesc())
                .setAnnotation(currentRule.getAnnotation())
                .setCategory(currentRule.getCategory())
                .setLevel(currentRule.getLevel())
                .addAllParams(paramList)
                .build();
        // 先清空上一次设值
        Vo.ruleList.clear();
        Vo.ruleList.add(rule);
        Sql sql = this.ruleCase.getSql();
        Vo.sql = sql.getValue();
        // 是否规则匹配，只有值为true时才匹配，其他都不匹配
        if (CONST_TRUE.equals(sql.isMatchRule())) {
            Vo.targetLevelList.addAll(
                    Arrays.asList(RuleConstant.NORMAL, RuleConstant.NOTICE, RuleConstant.WARN, RuleConstant.ERROR));
        } else {
            Vo.targetLevelList.clear();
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
