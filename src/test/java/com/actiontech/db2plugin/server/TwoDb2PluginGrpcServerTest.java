package com.actiontech.db2plugin.server;

import com.actiontech.db2plugin.grpc.*;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.rulehandler.AbstractRuleHandler;
import io.grpc.testing.GrpcServerRule;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/***
 * 第二套测试用例
 * 测试说明：1.测试成功，说明规则校验是成功的；
 *         2.测试失败，说明不执行规则校验或规则校验失败。
 * @author zhsy
 * @Date 2023-04-23
 */
@Slf4j
@RunWith(JUnit4.class)
public class TwoDb2PluginGrpcServerTest {
    /**
     * io.grpc.testing包中的Rule
     */
    @org.junit.Rule
    public final GrpcServerRule grpcServerRule = new GrpcServerRule().directExecutor();
    /***
     * sql是否执行到数据库中，true：运行；false：不运行
     */
    private final boolean isExecuteDb = false;
    @org.junit.Rule
    public ExpectedException expectedEx = ExpectedException.none();
    /**
     * db2插件服务类
     */
    private DB2PluginGrpcServer db2PluginGrpcServer;

    @Before
    public void start() {
        try {
            // 初始参数值
            Vo.dsn = DSN.newBuilder()
                    .setHost("10.186.64.107")
                    .setPort("50000")
                    .setUser("db2inst1")
                    .setPassword("pkslow")
                    .setDatabase("testdb")
                    .addAdditionalParams(Param.newBuilder()
                            .setKey(RuleConstant.SERVICE_NAME)
                            .setValue("testdb")
                            .setDesc(RuleConstant.SERVICE_DESC)
                            .setType(RuleConstant.SERVICE_TYPE)
                            .build())
                    .build();
            db2PluginGrpcServer = new DB2PluginGrpcServer();
            db2PluginGrpcServer.start();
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
        } catch (Throwable e) {
            log.error("invoke stop() exception:{}", ExceptionUtils.getFullStackTrace(e));
        }
    }

    /***
     * 启动阶段：【启用插件进程】--【Metas接口】--【关闭插件进程】
     */
    @Test
    public void testMetas() {
        grpcServerRule.getServiceRegistry().addService(new DB2PluginGrpcServer.DriverImpl());
        DriverGrpc.DriverBlockingStub driverBlockingStub = DriverGrpc.newBlockingStub(grpcServerRule.getChannel());
        // metas方法
        MetasResponse response = driverBlockingStub.metas(Empty.newBuilder().build());
        assertEquals("规则总数不正确:", AbstractRuleHandler.rules.size(), response.getRulesCount());
        List<Rule> rulesList = response.getRulesList();
        // 校验规则的详细内容是否正确
        for (Rule rpcRule : rulesList) {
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
                        fail(String.format("规则名:%s的annotation属性值%s不匹配", rpcRule.getName(), rpcRule.getAnnotation()));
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
                    boolean isNoMatchForParams;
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
                        fail(String.format("规则名:%s的参数值%s不匹配源参数值%s", rpcRule.getName(), rpcRule.getParamsList(), rule.getParams()));
                    }
                }
            }
        }
    }


    @Test
    public void testRule1() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_001")
                .setDesc("避免查询所有的列")
                .setAnnotation("当表结构变更时，使用*通配符选择所有列将导致查询行为会发生更改，与业务期望不符，同时select * 中的无用字段会带来不必要的磁盘I/O，以及网络开销")
                .setCategory(RuleConstant.RULE_TYPE_DQL_CONVENTION)
                .setLevel(RuleConstant.ERROR)
                .build());
        Vo.parseSql = "select ta.*,tb.* from table1 ta,table1_1 tb where ta.id = tb.id;";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDqlOperate(RuleConstant.ERROR, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule2() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_002")
                .setDesc("delete 和 update 语句，必须带where条件")
                .setAnnotation("update、delete语句缺少where条件，存在错误更新全表数据的风险")
                .setCategory(RuleConstant.RULE_TYPE_DQL_CONVENTION)
                .setLevel(RuleConstant.ERROR)
                .build());
        Vo.parseSql = "delete from table2;";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDqlOperate(RuleConstant.ERROR, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule3() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_003")
                .setDesc("避免使用having子句")
                .setAnnotation("HAVING 只会在检索出所有记录之后才对结果集进行过滤，这个处理需要排序、统计等操作，使用WHERE子句限制记录的数目，减少这方面的开销")
                .setCategory(RuleConstant.RULE_TYPE_DQL_CONVENTION)
                .setLevel(RuleConstant.ERROR)
                .build());
        Vo.parseSql = "select b.name from ta a,tb b group by b.name having count(b.name)>1;";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDqlOperate(RuleConstant.ERROR, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule4() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_004")
                .setDesc("禁止除索引外的drop操作")
                .setAnnotation("存在误删除的风险；建议在执行DROP操作之前，对数据进行备份以及与业务进行操作确认，防止误操作")
                .setCategory(RuleConstant.RULE_TYPE_USAGE_SUGGESTION)
                .setLevel(RuleConstant.ERROR)
                .build());
        Vo.parseSql = "drop view table4;";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDqlOperate(RuleConstant.ERROR, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule5() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_005")
                .setDesc("禁止使用视图")
                .setAnnotation("视图的查询性能较差，同时基表结构变更，都需要对视图进行维护，如果视图可读性差且包含复杂的逻辑，都会增加维护的成本")
                .setCategory(RuleConstant.RULE_TYPE_USAGE_SUGGESTION)
                .setLevel(RuleConstant.ERROR)
                .build());
        Vo.parseSql = "CREATE VIEW table5 AS select name from table5_1;";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDqlOperate(RuleConstant.ERROR, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }


    @Test
    public void testRule11() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_011")
                .setDesc("表缺少注释")
                .setAnnotation("表添加注释能够使表的意义更明确，方便日后的维护")
                .setCategory(RuleConstant.RULE_TYPE_DDL_CONVENTION)
                .setLevel(RuleConstant.NOTICE)
                .build());
        Vo.parseSql = "create table table11 (id int,name varchar2(10));";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDdlOperate(RuleConstant.NOTICE, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule12() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_012")
                .setDesc("列缺少注释")
                .setAnnotation("列添加注释能够使列的意义更明确，方便日后的维护")
                .setCategory(RuleConstant.RULE_TYPE_DDL_CONVENTION)
                .setLevel(RuleConstant.NOTICE)
                .build());
        Vo.parseSql = "ALTER TABLE table12 ADD birth DATE NOT NULL;";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDdlOperate(RuleConstant.NOTICE, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule13() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_013")
                .setDesc("禁止where条件中出现1=1")
                .setAnnotation("SQL缺少where条件在执行时会进行全表扫描产生额外开销，建议在大数据量高并发环境下开启，避免影响数据库查询性能")
                .setCategory(RuleConstant.RULE_TYPE_DML_CONVENTION)
                .setLevel(RuleConstant.ERROR)
                .build());
        Vo.parseSql = "insert into table13(id) select id from table13_1  where  1 = 1;";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDqlOperate(RuleConstant.ERROR, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule14() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_014")
                .setDesc("执行计划中存在全表扫描")
                .setAnnotation("全表扫描通常需要遍历大量数据，因此它可能导致查询性能变得非常低。")
                .setCategory(RuleConstant.RULE_TYPE_DML_CONVENTION)
                .setLevel(RuleConstant.ERROR)
                .build());
        Vo.parseSql = "select id from table14;";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDqlOperate(RuleConstant.ERROR, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule15() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_015")
                .setDesc("对象命名禁止使用保留关键字")
                .setAnnotation("通过配置该规则可以规范指定业务的数据对象命名规则，避免发生冲突，以及混淆")
                .setCategory(RuleConstant.RULE_TYPE_NAMING_CONVENTION)
                .setLevel(RuleConstant.WARN)
                .build());
        Vo.parseSql = "CREATE TABLE table15 ( id NUMBER(10) primary key NOT NULL, \"AFTER\" VARCHAR2(50) unique NOT NULL );";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDdlOperate(RuleConstant.WARN, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }


    @Test
    public void testRule16() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_016")
                .setDesc("创建索引时字段过多")
                .setAnnotation("如果索引的字段过多，查询语句可能需要扫描更多的数据，从而降低查询性能。同时增加索引的维护成本")
                .setCategory(RuleConstant.RULE_TYPE_INDEXING_CONVENTION)
                .setLevel(RuleConstant.WARN)
                .addParams(com.actiontech.db2plugin.grpc.Param.newBuilder()
                        .setKey("index_count")
                        .setValue("3")
                        .setDesc("最大索引个数")
                        .setType(RuleConstant.PARAM_TYPE_INT).build())
                .build());
        Vo.parseSql = "CREATE TABLE test16 (\n" +
                "id NUMBER ( 10 ) constraint uniq_index_uni16_1 UNIQUE,\n" +
                "name VARCHAR2 ( 10 ) constraint uniq_index_uni16_2 UNIQUE,\n" +
                "age VARCHAR2 ( 10 ) constraint uniq_index_uni16_3 UNIQUE,\n" +
                "gender VARCHAR2 ( 10 ) constraint uniq_index_uni6_4 UNIQUE,\n" +
                "class VARCHAR2 ( 10 ) constraint uniq_index_uni16_5 UNIQUE,\n" +
                "sex NUMBER ( 2 ) constraint uniq_index_uni16_6 UNIQUE,\n" +
                "teacher VARCHAR2 ( 10 ),\n" +
                "CONSTRAINT uniq_pk_uni_16_2 UNIQUE ( teacher ) \n" +
                ");";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDqlOperate(RuleConstant.WARN, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule17() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_017")
                .setDesc("insert语句缺少列信息")
                .setAnnotation("insert不指定具体列时，如果表上增加了字段可能会导致SQL报错")
                .setCategory(RuleConstant.RULE_TYPE_DML_CONVENTION)
                .setLevel(RuleConstant.ERROR)
                .build());
        Vo.parseSql = "insert into table17  values(1,'hello');";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDmlOperate(RuleConstant.ERROR, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule18() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_018")
                .setDesc("对象缺少属主")
                .setAnnotation("对表、索引、视图对象进行新建、修改、删除操作时需要指定用户名")
                .setCategory(RuleConstant.RULE_TYPE_DDL_CONVENTION)
                .setLevel(RuleConstant.NOTICE)
                .build());
        Vo.parseSql = "drop table SYSCAT.table18,table18_1 ;";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execSuggestionOperate(RuleConstant.NOTICE, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }
    @Test
    public void testRule19() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_019")
                .setDesc("表连接个数不建议超过阈值")
                .setAnnotation("表关联越多，意味着各种驱动关系组合就越多，比较各种结果集的执行成本的代价也就越高，进而SQL查询性能会大幅度下降；具体规则阈值可以根据业务需求调整，默认值：3")
                .setCategory(RuleConstant.RULE_TYPE_DML_CONVENTION)
                .setLevel(RuleConstant.WARN)
                .addParams(com.actiontech.db2plugin.grpc.Param.newBuilder()
                        .setKey(RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME)
                        .setValue("3")
                        .setDesc("最大连接表数")
                        .setType(RuleConstant.PARAM_TYPE_INT).build())
                .build());
        Vo.parseSql = "select 1 from table19,table19_1,table19_2,table19_3;";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDqlOperate(RuleConstant.WARN, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule20() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_020")
                .setDesc("多个条件OR查询")
                .setAnnotation("多个条件OR查询可能会导致SQL无法使用正确的索引")
                .setCategory(RuleConstant.RULE_TYPE_DML_CONVENTION)
                .setLevel(RuleConstant.NOTICE)
                .addParams(com.actiontech.db2plugin.grpc.Param.newBuilder()
                        .setKey(RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME)
                        .setValue("2")
                        .setDesc("最大OR连接数")
                        .setType(RuleConstant.PARAM_TYPE_INT).build())
                .build());
        Vo.parseSql = "delete from table20 where id > 10 or age > 20 or age < 10 or name = '测试20';";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execSuggestionOperate(RuleConstant.NOTICE, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule21() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_021")
                .setDesc("不建议在查询列上使用表达式")
                .setAnnotation("在查询列上使用表达式，可能会导致无法使用列上的索引，影响SQL性能")
                .setCategory(RuleConstant.RULE_TYPE_DML_CONVENTION)
                .setLevel(RuleConstant.NOTICE)
                .build());
        Vo.parseSql = "UPDATE table21 SET col1 = select column1 * column2 AS sum from table21_1;";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execSuggestionOperate(RuleConstant.NOTICE, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule22() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_022")
                .setDesc("使用了反向查询")
                .setAnnotation("反向查询增加理解难度，同时也可能降低查询性能。")
                .setCategory(RuleConstant.RULE_TYPE_DML_CONVENTION)
                .setLevel(RuleConstant.NOTICE)
                .build());
//        Vo.parseSql = "select id from table22 where id not like 1;";
//        Vo.parseSql = "insert into table20(id) select id  from table20_1  where id <> 1;";
        Vo.parseSql = "UPDATE table20 SET col1 = select id from table20_1 where id not in (1);";
//        Vo.parseSql = "delete from table20 where id not in (1);";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDqlOperate(RuleConstant.NOTICE, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule23() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_023")
                .setDesc("from子句中存在多层次嵌套")
                .setAnnotation("from 子句中存在多层次嵌套，可能会导致查询性能降低和增加理解难度")
                .setCategory(RuleConstant.RULE_TYPE_DML_CONVENTION)
                .setLevel(RuleConstant.WARN)
                .addParams(com.actiontech.db2plugin.grpc.Param.newBuilder()
                        .setKey(RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME)
                        .setValue("3")
                        .setDesc("最大嵌套数")
                        .setType(RuleConstant.PARAM_TYPE_INT).build())
                .build());
        Vo.parseSql = "UPDATE table23 SET col1 = select id from table23_1 where age < (select min(age) from table23_1 where age < (select min(age) from table23_2 where age < (select min(age) from table23_3 where age < (select min(age) from table23_4 ))));";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDqlOperate(RuleConstant.WARN, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }
    ////////////////////////////////////////////////下面是执行接口方法的具体调用/////////////////////////////////////////////

    /****
     * 执行DML方法
     */
    private void execDmlOperate(String level, boolean isExecuteDb) throws Throwable {
        DriverGrpc.DriverBlockingStub driverBlockingStub = null;
        InitResponse initResponse = null;
        try {
            grpcServerRule.getServiceRegistry().addService(new DB2PluginGrpcServer.DriverImpl());
            driverBlockingStub = DriverGrpc.newBlockingStub(grpcServerRule.getChannel());
            // init方法
            initResponse = driverBlockingStub.init(InitRequest.newBuilder().setDsn(Vo.dsn).addAllRules(Vo.ruleList).build());
            // parse方法
            assertFalse("parseSql值不能为空", Vo.parseSql == null || Vo.parseSql.isEmpty());
            driverBlockingStub.parse(ParseRequest.newBuilder().setSql(ParsedSQL.newBuilder().setQuery(Vo.parseSql)).build());
            // audit sql改成列表
            List<AuditSQL> auditSQLList = new ArrayList<>();
            for (String auditSql : Vo.auditSqls) {
                auditSQLList.add(AuditSQL.newBuilder().setQuery(auditSql).build());
            }
            AuditResponse auditRes = driverBlockingStub.audit(AuditRequest.newBuilder()
                    .addAllSqls(auditSQLList).setSession(initResponse.getSession()).build());
            if (auditRes.getAuditResultsList().get(0) != null
                    && CollectionUtils.isNotEmpty(auditRes.getAuditResultsList().get(0).getResultsList())) {
                assertEquals("规则校验成功", level, auditRes.getAuditResultsList().get(0).getResults(0).getLevel());
            }
            // ping方法
            driverBlockingStub.ping(PingRequest.newBuilder().setSession(initResponse.getSession()).build());
            if (isExecuteDb) {
                if (StringUtils.isNotEmpty(Vo.execSql)) {
                    driverBlockingStub.exec(ExecRequest.newBuilder().setSession(initResponse.getSession())
                            .setSql(ExecSQL.newBuilder().setQuery(Vo.execSql)).build());
                }
            }
        } catch (Throwable e) {
            log.error(ExceptionUtils.getFullStackTrace(e));
            throw new Throwable(e);
        } finally {
            if (driverBlockingStub != null && initResponse != null) {
                // close方法
                driverBlockingStub.close(CloseRequest.newBuilder().setSession(initResponse.getSession()).build());
            }
        }
    }

    /****
     * 执行DDL方法
     */
    private void execDdlOperate(String level, boolean isExecuteDb) throws Throwable {
        DriverGrpc.DriverBlockingStub driverBlockingStub = null;
        InitResponse initResponse = null;
        try {
            grpcServerRule.getServiceRegistry().addService(new DB2PluginGrpcServer.DriverImpl());
            driverBlockingStub = DriverGrpc.newBlockingStub(grpcServerRule.getChannel());
            // init方法
            initResponse = driverBlockingStub.init(InitRequest.newBuilder().setDsn(Vo.dsn).addAllRules(Vo.ruleList).build());
            // parse方法
            assertFalse("parseSql值不能为空", Vo.parseSql == null || Vo.parseSql.isEmpty());
            driverBlockingStub.parse(ParseRequest.newBuilder().setSql(ParsedSQL.newBuilder().setQuery(Vo.parseSql)).build());
            // audit sql改成列表
            List<AuditSQL> auditSQLList = new ArrayList<>();
            for (String auditSql : Vo.auditSqls) {
                auditSQLList.add(AuditSQL.newBuilder().setQuery(auditSql).build());
            }
            AuditResponse auditRes = driverBlockingStub.audit(AuditRequest.newBuilder()
                    .addAllSqls(auditSQLList).setSession(initResponse.getSession()).build());
            if (auditRes.getAuditResultsList().get(0) != null
                    && CollectionUtils.isNotEmpty(auditRes.getAuditResultsList().get(0).getResultsList())) {
                assertEquals("规则校验成功", level, auditRes.getAuditResultsList().get(0).getResults(0).getLevel());
            }
            // ping方法
            driverBlockingStub.ping(PingRequest.newBuilder().setSession(initResponse.getSession()).build());
            if (isExecuteDb) {
                if (StringUtils.isNotEmpty(Vo.execSql)) {
                    driverBlockingStub.exec(ExecRequest.newBuilder().setSession(initResponse.getSession())
                            .setSql(ExecSQL.newBuilder().setQuery(Vo.execSql)).build());
                }
                if (StringUtils.isNotEmpty(Vo.rollbackSql)) {
                    GenRollbackSQLResponse genRollbackSqlResponse = driverBlockingStub
                            .genRollbackSQL(GenRollbackSQLRequest.newBuilder()
                                    .setSql(NeedRollbackSQL.newBuilder().setQuery(Vo.rollbackSql).build()).build());
                    driverBlockingStub.exec(ExecRequest.newBuilder().setSession(initResponse.getSession())
                            .setSql(ExecSQL.newBuilder().setQuery(genRollbackSqlResponse.getSql().getQuery()).build())
                            .build());
                }
            }
        } catch (Throwable e) {
            log.error(ExceptionUtils.getFullStackTrace(e));
            throw new Throwable(e);
        } finally {
            if (driverBlockingStub != null && initResponse != null) {
                // close方法
                driverBlockingStub.close(CloseRequest.newBuilder().setSession(initResponse.getSession()).build());
            }
        }
    }

    /****
     * 执行DQL方法，只有执行，不需要回滚操作
     */
    private void execDqlOperate(String level, boolean isExecuteDb) throws Throwable {
        DriverGrpc.DriverBlockingStub driverBlockingStub = null;
        InitResponse initResponse = null;
        try {
            grpcServerRule.getServiceRegistry().addService(new DB2PluginGrpcServer.DriverImpl());
            driverBlockingStub = DriverGrpc.newBlockingStub(grpcServerRule.getChannel());
            // init方法
            initResponse = driverBlockingStub.init(InitRequest.newBuilder().setDsn(Vo.dsn).addAllRules(Vo.ruleList).build());
            // parse方法
            assertFalse("parseSql值不能为空", Vo.parseSql == null || Vo.parseSql.isEmpty());
            driverBlockingStub.parse(ParseRequest.newBuilder().setSql(ParsedSQL.newBuilder().setQuery(Vo.parseSql)).build());
            // audit sql改成列表
            List<AuditSQL> auditSQLList = new ArrayList<>();
            for (String auditSql : Vo.auditSqls) {
                auditSQLList.add(AuditSQL.newBuilder().setQuery(auditSql).build());
            }
            AuditResponse auditRes = driverBlockingStub.audit(AuditRequest.newBuilder()
                    .addAllSqls(auditSQLList).setSession(initResponse.getSession()).build());
            if (auditRes.getAuditResultsList().get(0) != null
                    && CollectionUtils.isNotEmpty(auditRes.getAuditResultsList().get(0).getResultsList())) {
                assertEquals("规则校验成功", level, auditRes.getAuditResultsList().get(0).getResults(0).getLevel());
            }
            // ping方法
            driverBlockingStub.ping(PingRequest.newBuilder().setSession(initResponse.getSession()).build());
            if (isExecuteDb) {
                if (StringUtils.isNotEmpty(Vo.execSql)) {
                    driverBlockingStub.exec(ExecRequest.newBuilder().setSession(initResponse.getSession())
                            .setSql(ExecSQL.newBuilder().setQuery(Vo.execSql)).build());
                }
            }
        } catch (Throwable e) {
            log.error(ExceptionUtils.getFullStackTrace(e));
            throw new Throwable(e);
        } finally {
            if (driverBlockingStub != null && initResponse != null) {
                // close方法
                driverBlockingStub.close(CloseRequest.newBuilder().setSession(initResponse.getSession()).build());
            }
        }
    }

    /****
     * 执行suggestion方法
     */
    private void execSuggestionOperate(String level, boolean isExecuteDb) throws Throwable {
        DriverGrpc.DriverBlockingStub driverBlockingStub = null;
        InitResponse initResponse = null;
        try {
            grpcServerRule.getServiceRegistry().addService(new DB2PluginGrpcServer.DriverImpl());
            driverBlockingStub = DriverGrpc.newBlockingStub(grpcServerRule.getChannel());
            // init方法
            initResponse = driverBlockingStub.init(InitRequest.newBuilder().setDsn(Vo.dsn).addAllRules(Vo.ruleList).build());
            // parse方法
            assertFalse("parseSql值不能为空", Vo.parseSql == null || Vo.parseSql.isEmpty());
            driverBlockingStub.parse(ParseRequest.newBuilder().setSql(ParsedSQL.newBuilder().setQuery(Vo.parseSql)).build());
            // audit sql改成列表
            List<AuditSQL> auditSQLList = new ArrayList<>();
            for (String auditSql : Vo.auditSqls) {
                auditSQLList.add(AuditSQL.newBuilder().setQuery(auditSql).build());
            }
            AuditResponse auditRes = driverBlockingStub.audit(AuditRequest.newBuilder()
                    .addAllSqls(auditSQLList).setSession(initResponse.getSession()).build());
            if (auditRes.getAuditResultsList().get(0) != null
                    && CollectionUtils.isNotEmpty(auditRes.getAuditResultsList().get(0).getResultsList())) {
                assertEquals("规则校验成功", level, auditRes.getAuditResultsList().get(0).getResults(0).getLevel());
            }
            // ping方法
            driverBlockingStub.ping(PingRequest.newBuilder().setSession(initResponse.getSession()).build());
            if (isExecuteDb) {
                // tx方法
                if (CollectionUtils.isNotEmpty(Vo.txSqlList)) {
                    driverBlockingStub.tx(TxRequest.newBuilder().setSession(initResponse.getSession())
                            .addSqls(ExecSQL.newBuilder().setQuery(StringUtils.join(Vo.txSqlList, ";")).build())
                            .build());
                }
            }
        } catch (Throwable e) {
            log.error(ExceptionUtils.getFullStackTrace(e));
            throw new Throwable(e);
        } finally {
            if (driverBlockingStub != null && initResponse != null) {
                // close方法
                driverBlockingStub.close(CloseRequest.newBuilder().setSession(initResponse.getSession()).build());
            }
        }
    }

    /****
     * 执行namingConvention方法
     */
    private void execNamingConvention(String level, boolean isExecuteDb) throws Throwable {
        DriverGrpc.DriverBlockingStub driverBlockingStub = null;
        InitResponse initResponse = null;
        try {
            grpcServerRule.getServiceRegistry().addService(new DB2PluginGrpcServer.DriverImpl());
            driverBlockingStub = DriverGrpc.newBlockingStub(grpcServerRule.getChannel());
            // init方法
            initResponse = driverBlockingStub.init(InitRequest.newBuilder().setDsn(Vo.dsn).addAllRules(Vo.ruleList).build());
            // parse方法
            assertFalse("parseSql值不能为空", Vo.parseSql == null || Vo.parseSql.isEmpty());
            driverBlockingStub.parse(ParseRequest.newBuilder().setSql(ParsedSQL.newBuilder().setQuery(Vo.parseSql)).build());
            // audit sql改成列表
            List<AuditSQL> auditSQLList = new ArrayList<>();
            for (String auditSql : Vo.auditSqls) {
                auditSQLList.add(AuditSQL.newBuilder().setQuery(auditSql).build());
            }
            AuditResponse auditRes = driverBlockingStub.audit(AuditRequest.newBuilder()
                    .addAllSqls(auditSQLList).setSession(initResponse.getSession()).build());
            if (auditRes.getAuditResultsList().get(0) != null
                    && CollectionUtils.isNotEmpty(auditRes.getAuditResultsList().get(0).getResultsList())) {
                assertEquals("规则校验成功", level, auditRes.getAuditResultsList().get(0).getResults(0).getLevel());
            }
            // ping方法
            driverBlockingStub.ping(PingRequest.newBuilder().setSession(initResponse.getSession()).build());
            if (isExecuteDb) {
                // tx方法
                if (CollectionUtils.isNotEmpty(Vo.txSqlList)) {
                    driverBlockingStub.tx(TxRequest.newBuilder().setSession(initResponse.getSession())
                            .addSqls(ExecSQL.newBuilder().setQuery(StringUtils.join(Vo.txSqlList, ";"))
                                    .build()).build());
                }
            }
        } catch (Throwable e) {
            log.error(ExceptionUtils.getFullStackTrace(e));
            throw new Throwable(e);
        } finally {
            if (driverBlockingStub != null && initResponse != null) {
                // close方法
                driverBlockingStub.close(CloseRequest.newBuilder().setSession(initResponse.getSession()).build());
            }
        }
    }

    /****
     * 执行executePlan方法
     */
    private void execExecutePlan(String level, boolean isExecuteDb) throws Throwable {
        DriverGrpc.DriverBlockingStub driverBlockingStub = null;
        InitResponse initResponse = null;
        try {
            grpcServerRule.getServiceRegistry().addService(new DB2PluginGrpcServer.DriverImpl());
            driverBlockingStub = DriverGrpc.newBlockingStub(grpcServerRule.getChannel());
            // init方法
            initResponse = driverBlockingStub.init(InitRequest.newBuilder().setDsn(Vo.dsn).addAllRules(Vo.ruleList).build());
            // parse方法
            assertFalse("parseSql值不能为空", Vo.parseSql == null || Vo.parseSql.isEmpty());
            driverBlockingStub.parse(ParseRequest.newBuilder().setSql(ParsedSQL.newBuilder().setQuery(Vo.parseSql)).build());
            // audit sql改成列表
            List<AuditSQL> auditSQLList = new ArrayList<>();
            for (String auditSql : Vo.auditSqls) {
                auditSQLList.add(AuditSQL.newBuilder().setQuery(auditSql).build());
            }
            AuditResponse auditRes = driverBlockingStub.audit(AuditRequest.newBuilder()
                    .addAllSqls(auditSQLList).setSession(initResponse.getSession()).build());
            if (auditRes.getAuditResultsList().get(0) != null
                    && CollectionUtils.isNotEmpty(auditRes.getAuditResultsList().get(0).getResultsList())) {
                assertEquals("规则校验成功", level, auditRes.getAuditResultsList().get(0).getResults(0).getLevel());
            }
            // ping方法
            driverBlockingStub.ping(PingRequest.newBuilder().setSession(initResponse.getSession()).build());
            if (isExecuteDb) {
                // exec方法
                if (StringUtils.isNotEmpty(Vo.execSql)) {
                    driverBlockingStub.exec(ExecRequest.newBuilder().setSession(initResponse.getSession())
                            .setSql(ExecSQL.newBuilder().setQuery(Vo.execSql)).build());
                }
            }
        } catch (Throwable e) {
            log.error(ExceptionUtils.getFullStackTrace(e));
            throw new Throwable(e);
        } finally {
            if (driverBlockingStub != null && initResponse != null) {
                // close方法
                driverBlockingStub.close(CloseRequest.newBuilder().setSession(initResponse.getSession()).build());
            }
        }
    }

    /***
     * 参数类
     */
    static class Vo {
        static DSN dsn;
        static List<Rule> ruleList;
        static String parseSql = "";
        static List<String> auditSqls = new ArrayList<>();
        static String execSql = "";
        static List<String> txSqlList;
        static String rollbackSql = "";
    }
}