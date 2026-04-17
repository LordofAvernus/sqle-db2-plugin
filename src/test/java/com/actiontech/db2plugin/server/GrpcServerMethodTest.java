package com.actiontech.db2plugin.server;

import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.grpc.*;
import com.actiontech.db2plugin.rulehandler.AbstractRuleHandler;
import io.grpc.StatusRuntimeException;
import io.grpc.testing.GrpcServerRule;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/***
 * 第一条套测试用例
 * 测试说明：1.测试成功，说明规则校验是成功的；
 *         2.测试失败，说明不执行规则校验或规则校验失败。
 * @author zhsy
 * @Date 2023-04-23
 */
@Slf4j
@RunWith(JUnit4.class)
public class GrpcServerMethodTest {
    /**
     * io.grpc.testing包中的Rule
     */
    @org.junit.Rule
    public final GrpcServerRule grpcServerRule = new GrpcServerRule().directExecutor();
    @org.junit.Rule
    public ExpectedException expectedEx = ExpectedException.none();
    /**
     * db2插件服务类
     */
    private Db2PluginGrpcServer db2PluginGrpcServer;
    /**
     * 会话id
     */
    private ThreadLocal<String> sessionIdThreadLocal = new ThreadLocal<>();

    @Before
    public void start() {
        try {
            // 初始参数值
            /*Vo.dsn = DSN.newBuilder()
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
                    .build();*/
            db2PluginGrpcServer = new Db2PluginGrpcServer();
            db2PluginGrpcServer.start();
            testInit();
        } catch (Throwable e) {
            log.error("invoke start() exception:{}", ExceptionUtils.getFullStackTrace(e));
        }
    }

    @After
    public void stop() {
        try {
            if (db2PluginGrpcServer != null) {
                db2PluginGrpcServer.stop();
            }
            // 清除会话id
            sessionIdThreadLocal.remove();
        } catch (Throwable e) {
            log.error("invoke stop() exception:{}", ExceptionUtils.getFullStackTrace(e));
        }
    }

    /***
     * 启动阶段：【启用插件进程】--【Metas接口】--【关闭插件进程】
     */
    @Test
    public void testMetas() {
        grpcServerRule.getServiceRegistry().addService(new Db2PluginGrpcServer.DriverImpl());
        DriverGrpc.DriverBlockingStub driverBlockingStub = DriverGrpc.newBlockingStub(grpcServerRule.getChannel());
        // metas方法
        MetasResponse response = driverBlockingStub.metas(Empty.newBuilder().build());
        assertEquals("规则总数不正确:", AbstractRuleHandler.rules.size(), response.getRulesCount());
        List<com.actiontech.db2plugin.grpc.Rule> rulesList = response.getRulesList();
        // 校验规则的详细内容是否正确
        for (com.actiontech.db2plugin.grpc.Rule rpcRule : rulesList) {
            // 校验name是否存在
            boolean isNameExist = false;
            for (AbstractRuleHandler rule : AbstractRuleHandler.rules) {
                if (rpcRule.getName().equals(rule.getName())) {
                    isNameExist = true;
                    break;
                }
            }
            if (!isNameExist) {
                fail(String.format("规则名:%s不存在", rpcRule.getName()));
            }
            // 校验同一名称规则其他信息是否一致
            for (AbstractRuleHandler rule : AbstractRuleHandler.rules) {
                if (rpcRule.getName().equals(rule.getName())) {
                    // desc属性不匹配
                    if (!rpcRule.getDesc().equals(rule.getDesc())) {
                        fail(String.format("规则名:%s的desc属性值%s不匹配", rpcRule.getName(), rpcRule.getDesc()));
                    }
                    // annotation属性不匹配
                    if (!rpcRule.getAnnotation().equals(rule.getAnnotation())) {
                        fail(String.format("规则名:%s的annotation属性值%s不匹配", rpcRule.getName(),
                                rpcRule.getAnnotation()));
                    }
                    // category属性不匹配
                    if (!rpcRule.getCategory().equals(rule.getCategory())) {
                        fail(String.format("规则名:%s的category属性值%s不匹配", rpcRule.getName(), rpcRule.getCategory()));
                    }
                    // level属性不匹配
                    if (!rpcRule.getLevel().equals(rule.getLevel())) {
                        fail(String.format("规则名:%s的level属性值%s不匹配", rpcRule.getName(), rpcRule.getLevel()));
                    }
                    // params不匹配
                    boolean isNoMatchForParams = false;
                    isNoMatchForParams = rpcRule.getParamsList().size() != rule.getParams().size();
                    if (!isNoMatchForParams) {
                        // 将grpc param列表转成服务端param列表
                        List<com.actiontech.db2plugin.bean.Param> paramList = new ArrayList<>();
                        rpcRule.getParamsList().forEach(q -> {
                            com.actiontech.db2plugin.bean.Param temp = new com.actiontech.db2plugin.bean.Param();
                            // 中文转换
                            temp.setKey(q.getKeyBytes().toStringUtf8());
                            temp.setValue(q.getValueBytes().toStringUtf8());
                            temp.setDesc(q.getDescBytes().toStringUtf8());
                            temp.setType(q.getTypeBytes().toStringUtf8());
                            paramList.add(temp);
                        });
                        isNoMatchForParams = !((paramList.size() == rule.getParams().size())
                                && paramList.containsAll(rule.getParams())
                                && rule.getParams().containsAll(paramList));
                    }
                    if (isNoMatchForParams) {
                        fail(String.format("规则名:%s的参数值%s不匹配源参数值%s", rpcRule.getName(), rpcRule.getParamsList(),
                                rule.getParams()));
                    }
                }
            }
        }
    }

    @Test
    public void testInit() {
        DriverGrpc.DriverBlockingStub driverBlockingStub = null;
        InitResponse initResponse;
        try {
            Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                    .setName("Db2_001")
                    .setDesc("避免查询所有的列")
                    .setAnnotation("当表结构变更时，使用*通配符选择所有列将导致查询行为会发生更改，与业务期望不符，" +
                            "同时select * 中的无用字段会带来不必要的磁盘I/O，以及网络开销")
                    .setCategory(RuleConstant.RULE_TYPE_DQL_CONVENTION)
                    .setLevel(RuleConstant.ERROR)
                    .build());
            grpcServerRule.getServiceRegistry().addService(new Db2PluginGrpcServer.DriverImpl());
            driverBlockingStub = DriverGrpc.newBlockingStub(grpcServerRule.getChannel());
            // init方法
            initResponse = driverBlockingStub.init(InitRequest.newBuilder().setDsn(Vo.dsn).addAllRules(Vo.ruleList)
                    .build());
            Assert.assertTrue(initResponse != null && initResponse.getSession() != null);
            sessionIdThreadLocal.set(initResponse.getSession().getId());
        } catch (Throwable e) {
            fail(ExceptionUtils.getFullStackTrace(e));
        }
    }

    @Test
    public void testClose() {
        DriverGrpc.DriverBlockingStub driverBlockingStub = null;
        try {
            grpcServerRule.getServiceRegistry().addService(new Db2PluginGrpcServer.DriverImpl());
            driverBlockingStub = DriverGrpc.newBlockingStub(grpcServerRule.getChannel());
            driverBlockingStub.close(CloseRequest.newBuilder()
                    .setSession(Session.newBuilder().setId(sessionIdThreadLocal.get())).build());
            Assert.assertTrue(!Db2PluginGrpcServer.sessionMap.containsKey(sessionIdThreadLocal.get()));
        } catch (Throwable e) {
            fail(ExceptionUtils.getFullStackTrace(e));
        }
    }

    @Test
    public void testParser() {
        DriverGrpc.DriverBlockingStub driverBlockingStub;
        ParseResponse parseResponse;
        try {
            Vo.parseSql = "select * from dual;update test set name = 'test' where id > 0;";
            Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                    .setName("Db2_001")
                    .setDesc("避免查询所有的列")
                    .setAnnotation("当表结构变更时，使用*通配符选择所有列将导致查询行为会发生更改，与业务期望不符，" +
                            "同时select * 中的无用字段会带来不必要的磁盘I/O，以及网络开销")
                    .setCategory(RuleConstant.RULE_TYPE_DQL_CONVENTION)
                    .setLevel(RuleConstant.ERROR)
                    .build());
            grpcServerRule.getServiceRegistry().addService(new Db2PluginGrpcServer.DriverImpl());
            driverBlockingStub = DriverGrpc.newBlockingStub(grpcServerRule.getChannel());
            parseResponse = driverBlockingStub.parse(ParseRequest.newBuilder()
                    // 设置会话
                    .setSession(Session.newBuilder().setId(sessionIdThreadLocal.get()).build())
                    .setSql(ParsedSQL.newBuilder().setQuery(Vo.parseSql)).build());
            Assert.assertTrue(parseResponse != null);
            Assert.assertEquals("parser sql条数是否正确：", 2, parseResponse.getNodesCount());
        } catch (Throwable e) {
            fail(ExceptionUtils.getFullStackTrace(e));
        }
    }

    @Test
    public void testAudit() {
        DriverGrpc.DriverBlockingStub driverBlockingStub;
        try {
            Vo.auditSqls.add("select * from dual;");
            Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                    .setName("Db2_001")
                    .setDesc("避免查询所有的列")
                    .setAnnotation("当表结构变更时，使用*通配符选择所有列将导致查询行为会发生更改，与业务期望不符，" +
                            "同时select * 中的无用字段会带来不必要的磁盘I/O，以及网络开销")
                    .setCategory(RuleConstant.RULE_TYPE_DQL_CONVENTION)
                    .setLevel(RuleConstant.ERROR)
                    .build());
            grpcServerRule.getServiceRegistry().addService(new Db2PluginGrpcServer.DriverImpl());
            driverBlockingStub = DriverGrpc.newBlockingStub(grpcServerRule.getChannel());
            // audit sql改成列表
            List<AuditSQL> auditSQLList = new ArrayList<>();
            for (String auditSql : Vo.auditSqls) {
                auditSQLList.add(AuditSQL.newBuilder().setQuery(auditSql).build());
            }
            AuditResponse auditRes = driverBlockingStub.audit(AuditRequest.newBuilder()
                    // 设置会话
                    .setSession(Session.newBuilder().setId(sessionIdThreadLocal.get()).build())
                    .addAllSqls(auditSQLList).build());
            if (auditRes.getAuditResultsList().get(0) != null
                    && CollectionUtils.isNotEmpty(auditRes.getAuditResultsList().get(0).getResultsList())) {
                assertEquals("规则校验成功", RuleConstant.ERROR,
                        auditRes.getAuditResultsList().get(0).getResults(0).getLevel());
            }
        } catch (Throwable e) {
            fail(ExceptionUtils.getFullStackTrace(e));
        }
    }

    @Test
    public void killProcess_sessionNotFound() {
        grpcServerRule.getServiceRegistry().addService(new Db2PluginGrpcServer.DriverImpl());
        DriverGrpc.DriverBlockingStub stub = DriverGrpc.newBlockingStub(grpcServerRule.getChannel());
        try {
            stub.killProcess(KillProcessRequest.newBuilder()
                .setSession(Session.newBuilder().setId("non_existent_session_id").build())
                .build());
            fail("Expected StatusRuntimeException for non-existent session");
        } catch (StatusRuntimeException e) {
            assertEquals("INTERNAL", e.getStatus().getCode().name());
            assertTrue(e.getStatus().getDescription().contains("session not found"));
        }
    }

    @Test
    public void killProcess_connectionClosed() {
        grpcServerRule.getServiceRegistry().addService(new Db2PluginGrpcServer.DriverImpl());
        DriverGrpc.DriverBlockingStub stub = DriverGrpc.newBlockingStub(grpcServerRule.getChannel());

        // Put a PluginCache with DSN but null connection into sessionMap
        String testSessionId = "test_kill_session";
        com.actiontech.db2plugin.bean.PluginCache pluginCache = new com.actiontech.db2plugin.bean.PluginCache();
        pluginCache.setDsn(DSN.newBuilder().setHost("localhost").setPort("50000")
            .setUser("user").setPassword("pass").setDatabase("db").build());
        // conn is null, which simulates a closed/unavailable connection
        pluginCache.setConn(null);
        Db2PluginGrpcServer.sessionMap.put(testSessionId, pluginCache);

        try {
            stub.killProcess(KillProcessRequest.newBuilder()
                .setSession(Session.newBuilder().setId(testSessionId).build())
                .build());
            fail("Expected StatusRuntimeException for closed connection");
        } catch (StatusRuntimeException e) {
            assertEquals("INTERNAL", e.getStatus().getCode().name());
            assertTrue(e.getStatus().getDescription().contains("connection is closed"));
        } finally {
            Db2PluginGrpcServer.sessionMap.remove(testSessionId);
        }
    }

    @Test
    public void metas_includesKillProcess() {
        grpcServerRule.getServiceRegistry().addService(new Db2PluginGrpcServer.DriverImpl());
        DriverGrpc.DriverBlockingStub stub = DriverGrpc.newBlockingStub(grpcServerRule.getChannel());
        MetasResponse response = stub.metas(Empty.newBuilder().build());
        List<OptionalModule> modules = response.getEnabledOptionalModuleList();
        assertTrue("metas should include KillProcess module",
            modules.contains(OptionalModule.KillProcess));
    }

    /***
     * 参数类
     */
    static class Vo {
        static DSN dsn = DSN.newBuilder().build();
        static List<com.actiontech.db2plugin.grpc.Rule> ruleList = new CopyOnWriteArrayList<>();
        static String parseSql = "";
        static List<String> auditSqls = new CopyOnWriteArrayList<>();
    }
}