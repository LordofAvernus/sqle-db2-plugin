package com.actiontech.db2plugin.server;

import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.grpc.*;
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
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

/***
 * 第一条套测试用例
 * 测试说明：1.测试成功，说明规则校验是成功的；
 *         2.测试失败，说明不执行规则校验或规则校验失败。
 * @author zhsy
 * @Date 2023-04-23
 */
@Slf4j
@RunWith(JUnit4.class)
public class OneDb2PluginGrpcServerTest {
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
    private Db2PluginGrpcServer db2PluginGrpcServer;

    @Before
    public void start() {
        try {
            // 初始参数值
            Vo.dsn = DSN.newBuilder()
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
            db2PluginGrpcServer = new Db2PluginGrpcServer();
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
        //Vo.parseSql = "select * from TABKE1;";
        Vo.parseSql = "SELECT id, score ,(SELECT COUNT(*) FROM table3 WHERE table3.id = table2.id) AS count FROM table3;";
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
        Vo.parseSql = "update TABKE2 set id = 1;";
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
        Vo.parseSql = "SELECT  * FROM TABKE3 t GROUP BY t.ID HAVING COUNT(t.ID) > 1;";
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
        Vo.parseSql = "DROP TABLE TABKE4;";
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
        Vo.parseSql = "CREATE VIEW TABKE5_1  AS SELECT ID  FROM TABKE5 t  WHERE  NAME = 'Brazil';";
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
    public void testRule6() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_006")
                .setDesc("禁止使用触发器")
                .setAnnotation("触发器难以开发和维护，不能高效移植，且在复杂的逻辑以及高并发下，容易出现死锁影响业务")
                .setCategory(RuleConstant.RULE_TYPE_USAGE_SUGGESTION)
                .setLevel(RuleConstant.ERROR)
                .build());
        //Vo.parseSql = "CREATE TRIGGER table6_trigger no cascade before insert on table6 referencing new as obj for each row set obj.id=nextval for sales1_seq;";
        //Vo.parseSql = "create trigger table6_trigger no cascade before insert on table7 referencing new as newrow for each ROW mode DB2SQL begin atomic select * from table7;END;";
        //Vo.parseSql = "CREATE TRIGGER table6_trigger before update on table6 referencing old as o new as n for each row when ( n.name = '2' ) set n.name = '3';";
        Vo.parseSql = "CREATE TRIGGER table6_trigger NO CASCADE BEFORE INSERT on table6 REFERENCING NEW as obj FOR EACH ROW MODE DB2SQL BEGIN ATOMIC (select * from table7 SEMICOLON); END";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = "drop TRIGGER table6_trigger;";
        Vo.rollbackSql = "";
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execSuggestionOperate(RuleConstant.ERROR, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule7() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_007")
                .setDesc("表建议使用主键")
                .setAnnotation("主键有利于后期数据维护，且可提高SQL的执行效率")
                .setCategory(RuleConstant.RULE_TYPE_DDL_CONVENTION)
                .setLevel(RuleConstant.ERROR)
                .build());
        Vo.parseSql = "create table table7 (id char(8) not null, name char(8));";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDdlOperate(RuleConstant.ERROR, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule8() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_008")
                .setDesc("表不建议使用外键")
                .setAnnotation("外键在高并发场景下性能较差，容易造成死锁，同时不利于后期维护（拆分、迁移）")
                .setCategory(RuleConstant.RULE_TYPE_DDL_CONVENTION)
                .setLevel(RuleConstant.WARN)
                .build());
        Vo.parseSql = "CREATE TABLE table8 (\n" +
                "    bookid integer NOT NULL PRIMARY KEY,\n" +
                "    bookName char(20) NOT NULL,\n" +
                "    categoryId integer NOT NULL REFERENCES table8_1(id)\n" +
                ");";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = "drop table table8;";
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
    public void testRule9() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_009")
                .setDesc("不推荐使用子查询")
                .setAnnotation("有些情况下，子查询并不能使用到索引，同时对于返回结果集比较大的子查询，会产生大量的临时表，消耗过多的CPU和IO资源，产生大量的慢查询")
                .setCategory(RuleConstant.RULE_TYPE_DQL_CONVENTION)
                .setLevel(RuleConstant.WARN)
                .build());
        Vo.parseSql = "select name from (select name from table9);";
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
    public void testRule10() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_010")
                .setDesc("单条SQL不建议过长")
                .setAnnotation("过长的sql可读性较差，难以维护，且容易引发性能问题，默认长度：1024")
                .setCategory(RuleConstant.RULE_TYPE_USAGE_SUGGESTION)
                .setLevel(RuleConstant.WARN)
                .addParams(com.actiontech.db2plugin.grpc.Param.newBuilder()
                        .setKey(RuleConstant.CONSTANT_SQL_LENGTH)
                        .setValue("25")
                        .setDesc("SQL长度")
                        .setType(RuleConstant.PARAM_TYPE_INT).build())
                .build());
        Vo.parseSql = "select id,name,hobby from table10;";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execSuggestionOperate(RuleConstant.WARN, isExecuteDb);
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
        Vo.parseSql = "create table table11 (id integer  primary key NOT NULL);";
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
        Vo.parseSql = "CREATE TABLE TABLE12 (ID INT primary key NOT NULL,NAME VARCHAR(10));";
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
        Vo.parseSql = "select id from table13 where id > 4 and 1=1; ";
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
        Vo.parseSql = "select * from table14; ";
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
        Vo.parseSql = "CREATE TABLE table15(id INTEGER, select VARCHAR(50));CREATE TABLE table15 ( id INTEGER , name VARCHAR(250) );";
        Vo.auditSqls.addAll(Arrays.asList(Vo.parseSql.split(";")));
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
        Vo.parseSql = "CREATE INDEX table16Index ON table16 (id,name,age,gender,class);";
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
        Vo.parseSql = "insert into table17  values(1);";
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
        Vo.parseSql = "create table table18 (id char(8) not null primary key, name char(8));";
        //Vo.parseSql = "CREATE TABLE TB1 ( ID INTEGER , NAME VARCHAR(50 OCTETS) , JOBROLE VARCHAR(30 OCTETS) , JOINDATE DATE , SALARY DOUBLE ) ORGANIZE BY ROW;";
        //Vo.parseSql = "drop table DB2INST1.table18,table18_1";
        //Vo.parseSql = "drop index index_name;";
        //Vo.parseSql = "drop view view_name;";
        //Vo.parseSql = "alter table slc.tb1 drop primary key;";
        //Vo.parseSql = "alter view view_sales1 alter id add scope shopper.sales1";
        //Vo.parseSql = "alter index table_index alter id add scope shopper.sales1";
        //Vo.parseSql  = "create view view_sales1(id, itemname, qty, price) as select id, itemname, qty, price from shopper.sales1;";
        //Vo.parseSql = "create unique index sales1_indx on shopper.sales1(id) include (itemname);";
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
        Vo.parseSql = "UPDATE TABLE19 SET COL1 = (SELECT id FROM TABLE19_1  WHERE ID = (SELECT id FROM TABLE19_2 WHERE id = (SELECT id FROM TABLE19_3 WHERE id =1))) WHERE ID  = 1;";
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
        Vo.parseSql = "select id from table20 where id > 10 or age > 20 or age < 10 or name = '测试20';";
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
        Vo.parseSql = "select column1 + column2 AS sum,id from table21;";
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
        Vo.parseSql = "select * from table22 where name NOT IN('test','aaa');";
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
        Vo.parseSql = "select * from table23 where age < (select min(age) from table23_1 where age < (select min(age) from table23_2 where age < (select min(age) from table23_3 where age < (select min(age) from table23_4 ))));";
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
    public void testRule24() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_024")
                .setDesc("表连接时缺少连接条件")
                .setAnnotation("缺少连接条件，会导致SQL使用笛卡尔积的方式进行处理，影响性能")
                .setCategory(RuleConstant.RULE_TYPE_DML_CONVENTION)
                .setLevel(RuleConstant.WARN)
                .build());
        //Vo.parseSql = "SELECT t.ID,t2.ID FROM TABLE24 t,TABLE24_1 t2 where t.id =1 and t2.id =2;";
        //Vo.parseSql = "SELECT t.ID,t2.ID FROM TABLE24 t,TABLE24_1 t2 where t.id = t2.id;";
        //Vo.parseSql = "select t.id,t2.id from table24 left join table24_1 on t.id = t2.id;";
        Vo.parseSql = "SELECT t.ID,t2.ID FROM TABLE24 t,TABLE24_1 t2;";
        //Vo.parseSql = "insert into table24 (id) SELECT t.ID,t2.ID FROM TABLE24 t,TABLE24_1 t2;";
        //Vo.parseSql = "insert into table24 (id) values (1,2)";
        //Vo.parseSql = "delete from table24 where id in SELECT t.ID,t2.ID FROM TABLE24_1 t,TABLE24_2 t2;";
        //Vo.parseSql = "delete from table24 where id =1;";
        //Vo.parseSql = "delete from table24 where id in (SELECT t.ID,t2.ID FROM TABLE24_1 t,TABLE24_2 t2 );";
        //Vo.parseSql = "update table24 a,table24_1 b set id = 1 where a.id =b.id;";
        //Vo.parseSql = "update table24 set name = 2 where id in (SELECT t.ID,t2.ID FROM TABLE24_1 t,TABLE24_2 t2);";
        //Vo.parseSql = "update table24 set name=(select name from table24_1 );";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDmlOperate(RuleConstant.WARN, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule25() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_025")
                .setDesc("查询语句禁止使用union")
                .setAnnotation("union需要对数据排序去重，对性能会产生一定的影响")
                .setCategory(RuleConstant.RULE_TYPE_DML_CONVENTION)
                .setLevel(RuleConstant.WARN)
                .build());
        Vo.parseSql = "select name from table25 union select name from table25_1;";
        //Vo.parseSql = "delete from table25 where name in (select name from table25_1 union select name from table25_2 union all select name from table25_3)";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDmlOperate(RuleConstant.WARN, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule26() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_026")
                .setDesc("查询索引列上不建议使用NOT")
                .setAnnotation("查询索引列上不能使用NOT，包括!=，NOT，NOT IN，NOT LIKE，因为使用这些操作符会降低查询性能")
                .setCategory(RuleConstant.RULE_TYPE_DML_CONVENTION)
                .setLevel(RuleConstant.WARN)
                .build());
        Vo.parseSql = "SELECT id,name FROM table26 WHERE id != 1;";
        //Vo.parseSql = "delete from table26 where id != 1;";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDmlOperate(RuleConstant.WARN, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule27() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_027")
                .setDesc("禁止删除列")
                .setAnnotation("业务逻辑与删除列依赖未完全消除，列被删除后可能导致程序异常（无法正常读写）的情况；开启该规则，SQLE将提醒删除列为高危操作")
                .setCategory(RuleConstant.RULE_TYPE_DDL_CONVENTION)
                .setLevel(RuleConstant.ERROR)
                .build());
        Vo.parseSql = "alter table table27 drop column name;";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = "";
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDdlOperate(RuleConstant.ERROR, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule28() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_028")
                .setDesc("禁止删除主键")
                .setAnnotation("删除已有约束会影响已有业务逻辑；开启该规则，SQLE将提醒删除主键为高危操作")
                .setCategory(RuleConstant.RULE_TYPE_DDL_CONVENTION)
                .setLevel(RuleConstant.ERROR)
                .build());
        Vo.parseSql = "alter table table28 drop primary key;";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = "";
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDdlOperate(RuleConstant.ERROR, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule29() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_029")
                .setDesc("使用了左模糊查询")
                .setAnnotation("使用左模糊查询，类似：like '%abc'，会导致SQL无法使用索引")
                .setCategory(RuleConstant.RULE_TYPE_DML_CONVENTION)
                .setLevel(RuleConstant.WARN)
                .build());
        //Vo.parseSql = "select name from table29 where name like '%abc' and id like '' and value = 2;";
        Vo.parseSql = "select name from table29 where name like '%abc' and id like '' and value = 2;";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = "";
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
    public void testRule30() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_030")
                .setDesc("创建表时未指定表空间")
                .setAnnotation("创建表时不指定表空间，将放在用户默认表空间")
                .setCategory(RuleConstant.RULE_TYPE_DDL_CONVENTION)
                .setLevel(RuleConstant.NOTICE)
                .build());
        Vo.parseSql = "create table table30 (id INTEGER);";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = "DROP TABLE table30;";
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
    public void testRule31() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_031")
                .setDesc("在SQL中使用悲观锁")
                .setAnnotation("禁止使用select ... for update，因为这种语句会在事务提交前对表进行锁定，其他事务无法访问该表，从而可能导致其他事务无法执行。")
                .setCategory(RuleConstant.RULE_TYPE_DML_CONVENTION)
                .setLevel(RuleConstant.ERROR)
                .build());
        Vo.parseSql = "select * from table31 for update";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDdlOperate(RuleConstant.ERROR, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule32() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_032")
                .setDesc("使用了标量子查询")
                .setAnnotation("在大数据量时，标量子查询影响性能")
                .setCategory(RuleConstant.RULE_TYPE_DML_CONVENTION)
                .setLevel(RuleConstant.WARN)
                .build());
        //Vo.parseSql = "SELECT stuNo,results FROM table32 WHERE results>(SELECT AVG(results) FROM score);";
        //Vo.parseSql = "SELECT * FROM table32 WHERE age = (SELECT MAX(age) FROM t2)";
        //Vo.parseSql = "insert into table32(id) select id  from table32_1  where age = (SELECT MAX(age) FROM table32_2);";
        //Vo.parseSql = "UPDATE table32 SET name = select name from table32_1 where age = (SELECT MAX(age) FROM table32_2);";
        Vo.parseSql = "SELECT * FROM table32 WHERE age = (SELECT MAX(age) FROM table32_1);";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDmlOperate(RuleConstant.WARN, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule33() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_033")
                .setDesc("使用不存在的列")
                .setAnnotation("使用不存在的列可能导致SQL执行报错")
                .setCategory(RuleConstant.RULE_TYPE_USAGE_SUGGESTION)
                .setLevel(RuleConstant.WARN)
                .build());
        //Vo.parseSql = "SELECT a.id,b.age FROM db2inst1.EMPLOYEE_SALARY a,db2inst1.ceshi b where a.age = (select id from TABLE_1) order by a.value;";
        //Vo.parseSql = "SELECT a.DEPTNO FROM db2inst1.EMPLOYEE_SALARY a;";
        //Vo.parseSql = "insert into db2inst1.EMPLOYEE_SALARY (DEPTNO, name) VALUES ('1','2');";
        //Vo.parseSql = "delete FROM db2inst1.EMPLOYEE_SALARY a where a.name = 1;";
        Vo.parseSql = "SELECT a.id FROM table33 a;";
        //Vo.parseSql = "SELECT a.id FROM table33 a;";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execSuggestionOperate(RuleConstant.WARN, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule34() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_034")
                .setDesc("表扫描行数过多(超过配置的阈值)")
                .setAnnotation("查询的扫描行数多大，可能会导致优化器选择错误的索引甚至不走索引；具体规则阈值可以根据业务需求调整。")
                .setCategory(RuleConstant.RULE_TYPE_DML_CONVENTION)
                .setLevel(RuleConstant.ERROR)
                .addParams(com.actiontech.db2plugin.grpc.Param.newBuilder()
                        .setKey(RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME)
                        .setValue("2")
                        .setDesc("最大表扫描行数")
                        .setType(RuleConstant.PARAM_TYPE_INT).build())
                .build());
        //Vo.parseSql = "SELECT id FROM table34;";
        Vo.parseSql = "SELECT id FROM DB2INST1.TABLE34 ;";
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
    public void testRule35() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_035")
                .setDesc("使用嵌套子查询")
                .setAnnotation("过多嵌套子查询会导致执行计划选择错误，对SQL性能有影响")
                .setCategory(RuleConstant.RULE_TYPE_DML_CONVENTION)
                .setLevel(RuleConstant.NOTICE)
                .build());
        //Vo.parseSql = "select * from table35 where id in (select id from table35_1 where ids in (select ids from table35_2 )) ;";
        //Vo.parseSql = "select * from table35 where id in (select id from table35_1) ;";
        //Vo.parseSql = "select * from table35 where id in (1,2) ;";
        Vo.parseSql = "select * from table35 where id in (select id from table35_1);";
        //Vo.parseSql = "insert into table35 (id) values ('1');";
        //Vo.parseSql = "update table35 a,(select * from B where xx='xxx') b set id = 1 where a.id =b.id;";
        //Vo.parseSql = "update table35 a,table35_1 b set id = 1 where a.id =b.id;";
        //Vo.parseSql = "delete id from table35 where id in (select id from table35_1);";
        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDmlOperate(RuleConstant.NOTICE, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule49() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_049")
                .setDesc("对象命名只能使用英文、下划线或数字，首字母必须是英文")
                .setAnnotation("通过配置该规则可以规范指定业务的数据对象命名规则")
                .setCategory(RuleConstant.RULE_TYPE_NAMING_CONVENTION)
                .setLevel(RuleConstant.ERROR)
                .build());


        //Vo.parseSql = "CREATE TABLE TABLE50( id bigint,name varchar(25));";
        Vo.parseSql = "CREATE view _table50View as select * from table60;";
        //Vo.parseSql = "CREATE INDEX table50_index ON table50(id,name);";
        //Vo.parseSql = "create sequence table50_sequence as int start with 1 increment by 1;";
        //Vo.parseSql = "CREATE TRIGGER table50_trigger NO CASCADE BEFORE INSERT on table60 REFERENCING NEW as obj FOR EACH ROW MODE DB2SQL BEGIN ATOMIC (select * from table60 SEMICOLON); END";
        //Vo.parseSql = "create function Ttable50_function() returns  VARCHAR(10) LANGUAGE SQL begin atomic return select name from table60;END";
        //Vo.parseSql = "CREATE  PROCEDURE  TABLE60_PROCEDURE(IN  emp_id  INTEGER,  OUT  emp_name  VARCHAR(50)) BEGIN SELECT  name  INTO  emp_name  FROM  table60  WHERE  id  =  emp_id; END";
        //Vo.parseSql = "CREATE TABLESPACE TABLE60_TABLESPACE;";

        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDdlOperate(RuleConstant.ERROR, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule50() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_050")
                .setDesc("对象命名不建议大小写字母混合")
                .setAnnotation("数据库对象命名规范，不推荐采用大小写混用的形式建议词语之间使用下划线连接，提高代码可读性")
                .setCategory(RuleConstant.RULE_TYPE_NAMING_CONVENTION)
                .setLevel(RuleConstant.NOTICE)
                .build());


        //Vo.parseSql = "CREATE TABLE TABLE50( id bigint,name varchar(25));";
        Vo.parseSql = "CREATE view table50View as select * from table60;";
        //Vo.parseSql = "CREATE INDEX table50_index ON table50(id,name);";
        //Vo.parseSql = "create sequence table50_sequence as int start with 1 increment by 1;";
        //Vo.parseSql = "CREATE TRIGGER table50_trigger NO CASCADE BEFORE INSERT on table60 REFERENCING NEW as obj FOR EACH ROW MODE DB2SQL BEGIN ATOMIC (select * from table60 SEMICOLON); END";
        //Vo.parseSql = "create function Ttable50_function() returns  VARCHAR(10) LANGUAGE SQL begin atomic return select name from table60;END";
        //Vo.parseSql = "CREATE  PROCEDURE  TABLE60_PROCEDURE(IN  emp_id  INTEGER,  OUT  emp_name  VARCHAR(50)) BEGIN SELECT  name  INTO  emp_name  FROM  table60  WHERE  id  =  emp_id; END";
        //Vo.parseSql = "CREATE TABLESPACE TABLE60_TABLESPACE;";

        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDdlOperate(RuleConstant.ERROR, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule51() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_051")
                .setDesc("建议主键命名为PK_表名")
                .setAnnotation("通过配置该规则可以规范指定业务的主键命名规则")
                .setCategory(RuleConstant.RULE_TYPE_NAMING_CONVENTION)
                .setLevel(RuleConstant.NOTICE)
                .build());
        Vo.parseSql = "alter table DB2INST1.table51 add primary key(PK_table51);";
        //Vo.parseSql = "alter table table51.PK_table51 drop primary key;";
        //Vo.parseSql = "create table DB2INST1.table51(pk_table51 INTEGER primary key NOT NULL,age INTEGER);";

        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDmlOperate(RuleConstant.NOTICE, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule52() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_052")
                .setDesc("JOIN字段类型不一致")
                .setAnnotation("JOIN字段类型不一致会导致类型不匹配发生隐式准换，建议开启此规则，避免索引失效")
                .setCategory(RuleConstant.RULE_TYPE_DML_CONVENTION)
                .setLevel(RuleConstant.WARN)
                .build());
        Vo.parseSql = "select * from table52 t1 left join table52_1 t2  on t1.id = t2.id join table52_2 t3 on t2.id = t3.name;";
        //Vo.parseSql = "select * from table52 t1 left join table52_2 t2  on t1.id = t2.id;";
        //Vo.parseSql = "select * from table52 t1 left join table52_2 t2  on t1.id = t2.name;";

        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDmlOperate(RuleConstant.WARN, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }


    @Test
    public void testRule53() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_053")
                .setDesc("unique索引必须使用固定前缀")
                .setAnnotation("通过配置该规则可以规范指定业务的unique索引命名规则，具体命名规范可以自定义设置，默认提示值: uniq_")
                .setCategory(RuleConstant.RULE_TYPE_NAMING_CONVENTION)
                .setLevel(RuleConstant.ERROR)
                .addParams(com.actiontech.db2plugin.grpc.Param.newBuilder()
                        .setKey(RuleConstant.CONSTANT_UNIQUE)
                        .setValue("uniq_")
                        .setDesc("可配置索引前缀，默认uniq_")
                        .setType(RuleConstant.PARAM_TYPE_STRING).build())
                .build());
        //Vo.parseSql = "CREATE unique INDEX table53Index ON table53 (id,name);";
        //Vo.parseSql = "CREATE INDEX table53Index ON table53 (id,name);";
        //Vo.parseSql = "CREATE unique INDEX Uniq_table53Index ON table53 (id,name);";
        //Vo.parseSql = "CREATE unique INDEX Uniq2_table53Index ON table53 (id,name);";
        //Vo.parseSql = "alter table table53 add constraint index_name unique (name);";
        //Vo.parseSql = "alter table table53 add constraint uniq_table53Index unique (name);";
        Vo.parseSql = "CREATE TABLE table53 (id integer,name varchar(18) NOT null,CONSTRAINT uniq_table53Index UNIQUE (name));";
        //Vo.parseSql = "CREATE TABLE table53 (id integer,name varchar(18) NOT null,UNIQUE (name));";
        //Vo.parseSql = "CREATE TABLE table53 (id integer,name varchar(18) NOT null);";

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
    public void testRule54() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_054")
                .setDesc("复合索引的列数量不建议超过阀值")
                .setAnnotation("复合索引会根据索引列数创建对应组合的索引，列数越多，创建的索引越多，每个索引都会增加磁盘空间的开销，同时增加索引维护的开销；具体规则阈值可以根据业务需求调整，最大索引列数量默认值：3")
                .setCategory(RuleConstant.RULE_TYPE_INDEXING_CONVENTION)
                .setLevel(RuleConstant.WARN)
                .addParams(com.actiontech.db2plugin.grpc.Param.newBuilder()
                        .setKey(RuleConstant.INDEX_COLUMN_COUNT)
                        .setValue("3")
                        .setDesc("可配置最大索引列数量，默认3")
                        .setType(RuleConstant.PARAM_TYPE_INT).build())
                .build());
        //Vo.parseSql = "CREATE TABLE table54 (id integer,name varchar(18) NOT null,CONSTRAINT uniq_table53Index UNIQUE (name,id,age,value));";
        //Vo.parseSql = "CREATE TABLE table54 (id integer,name varchar(18) NOT null,CONSTRAINT uniq_table53Index UNIQUE (name,id,age));";
        //Vo.parseSql = "CREATE TABLE table54 (id integer,name varchar(18) NOT null);";
        //Vo.parseSql = "CREATE TABLE table54 (id integer,name varchar(18) NOT null,age varchar(18),unique(id,name,age,value) );";
        //Vo.parseSql = "alter table table54 add constraint uniq_table53Index unique (id,name,age,value);";
        Vo.parseSql = "CREATE INDEX table54Index ON table54 (id,name,age,value);";
        //Vo.parseSql = "CREATE INDEX table54Index ON table54 (id,name,age);";
        //Vo.parseSql = "alter table table54 add primary key(id,name,age,value);";
        //Vo.parseSql = "CREATE TABLE table54 (id integer,name varchar(18) NOT null,age varchar(18),primary key(id,name,age,value) );";
        //Vo.parseSql = "alter table table54 add primary key(value,ce,abi,cesa);";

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
    public void testRule55() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_055")
                .setDesc("请使用'<>'代替'!='")
                .setAnnotation("'!='是非标准的运算符，'<>'才是SQL中标准的不等于运算符")
                .setCategory(RuleConstant.RULE_TYPE_DML_CONVENTION)
                .setLevel(RuleConstant.NOTICE)
                .build());

        Vo.parseSql = "select * from table55 where id != 1 and name = 2;";
        //Vo.parseSql = "select * from table55 where  name <> 2;";
        Vo.parseSql = "insert into table55 select * from table55 where name != 2;";
        Vo.parseSql = "update table55 set id = 1 where id != 2;";
        Vo.parseSql = "update table55 set id = 1 where id <> 2;";
        Vo.parseSql = "delete from table55 where id != 2 and name <> 3;";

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
    public void testRule56() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_056")
                .setDesc("禁止进行删除外键的操作")
                .setAnnotation("删除已有约束会影响已有业务逻辑；开启该规则，SQLE将提醒删除外键为高危操作")
                .setCategory(RuleConstant.RULE_TYPE_DDL_CONVENTION)
                .setLevel(RuleConstant.ERROR)
                .build());

        Vo.parseSql = "alter table table56_1 drop foreign KEY table56_1_fk;";

        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDdlOperate(RuleConstant.ERROR, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule57() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_057")
                .setDesc("select语句必须带limit")
                .setAnnotation("如果查询的扫描行数很大，可能会导致优化器选择错误的索引甚至不走索引；最大查询行数可以根据业务需求调整，默认值：1000")
                .setCategory(RuleConstant.RULE_TYPE_DML_CONVENTION)
                .setLevel(RuleConstant.ERROR)
                .addParams(com.actiontech.db2plugin.grpc.Param.newBuilder()
                        .setKey(RuleConstant.LIMIT_ROW_COUNT)
                        .setValue("3")
                        .setDesc("最大查询行数可以根据业务需求调整，默认值：1000")
                        .setType(RuleConstant.PARAM_TYPE_INT).build())
                .build());

        Vo.parseSql = "select * from table57 limit 4,4;";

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
    public void testRule58() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_058")
                .setDesc("避免创建冗余索引")
                .setAnnotation("创建冗余索引可能会导致索引过大，并且降低表的性能。")
                .setCategory(RuleConstant.RULE_TYPE_DDL_CONVENTION)
                .setLevel(RuleConstant.WARN)
                .build());

        Vo.parseSql = "CREATE INDEX TABLE58_index2 ON TABLE58 (id);";
        Vo.parseSql = "alter table TABLE58 add constraint uniq_table53Index unique (id,name);";

        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDdlOperate(RuleConstant.ERROR, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule59() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_059")
                .setDesc("禁止使用自定义函数")
                .setAnnotation("自定义函数，维护成本较高")
                .setCategory(RuleConstant.RULE_TYPE_USAGE_SUGGESTION)
                .setLevel(RuleConstant.ERROR)
                .build());

        Vo.parseSql = "create function table59_function()\n" +
                "       returns  VARCHAR(10)\n" +
                "       LANGUAGE SQL\n" +
                "begin atomic\n" +
                "     return select name from table56;\n" +
                "END";

        Vo.parseSql = "CREATE FUNCTION table59_function(\"A_ID\" BIGINT)\n" +
                "  RETURNS VARCHAR(9000)\n" +
                "  LANGUAGE SQL\n" +
                "BEGIN\n" +
                "\tATOMIC\n" +
                "  DECLARE A_CURR_ID BIGINT DEFAULT 0 ;\n" +
                "--返回值\n" +
                "  RETURN A_CURR_ID;\n" +
                "END";
        //Vo.parseSql = "create table table24(id int);";

        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDdlOperate(RuleConstant.ERROR, isExecuteDb);
        } catch (Throwable e) {
            expectedEx.expect(Throwable.class);
            // 所抛出的错误信息
            expectedEx.expectMessage(
                    String.format("规则'%s'异常:%s", Vo.ruleList.get(0).getName(), ExceptionUtils.getFullStackTrace(e)));
        }
    }

    @Test
    public void testRule60() {
        Vo.ruleList = new ArrayList<>();
        Vo.ruleList.add(com.actiontech.db2plugin.grpc.Rule.newBuilder()
                .setName("Db2_060")
                .setDesc("对象名称已被占用")
                .setAnnotation("创建对象时，使用已存在的对象名称会使创建失败")
                .setCategory(RuleConstant.RULE_TYPE_DDL_CONVENTION)
                .setLevel(RuleConstant.ERROR)
                .build());


        Vo.parseSql = "CREATE TABLE TABLE60( id bigint,name varchar(25));";
        Vo.parseSql = "CREATE view table60_view as select * from table60;";
        Vo.parseSql = "CREATE INDEX table60_index ON table60(id,name);";
        Vo.parseSql = "create sequence table60_sequence as int start with 1 increment by 1;";
        Vo.parseSql = "CREATE TRIGGER table60_trigger NO CASCADE BEFORE INSERT on table60 REFERENCING NEW as obj FOR EACH ROW MODE DB2SQL BEGIN ATOMIC (select * from table60 SEMICOLON); END";
        //Vo.parseSql = "create function table60_function() returns  VARCHAR(10) LANGUAGE SQL begin atomic return select name from table60;END";
        //Vo.parseSql = "CREATE  PROCEDURE  TABLE60_PROCEDURE(IN  emp_id  INTEGER,  OUT  emp_name  VARCHAR(50)) BEGIN SELECT  name  INTO  emp_name  FROM  table60  WHERE  id  =  emp_id; END";
        //Vo.parseSql = "CREATE TABLESPACE TABLE60_TABLESPACE;";

        Vo.auditSqls.add(Vo.parseSql);
        Vo.execSql = Vo.parseSql;
        Vo.rollbackSql = null;
        Vo.txSqlList = null;

        try {
            // 执行校验规则
            execDdlOperate(RuleConstant.ERROR, isExecuteDb);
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
            grpcServerRule.getServiceRegistry().addService(new Db2PluginGrpcServer.DriverImpl());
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
                    String[] execSqls = Vo.execSql.split(RuleConstant.SEMICOLON);
                    for (String sql : execSqls) {
                        driverBlockingStub.exec(ExecRequest.newBuilder().setSession(initResponse.getSession())
                                .setSql(ExecSQL.newBuilder().setQuery(sql)).build());
                    }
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
            grpcServerRule.getServiceRegistry().addService(new Db2PluginGrpcServer.DriverImpl());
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
                    String[] execSqls = Vo.execSql.split(RuleConstant.SEMICOLON);
                    for (String sql : execSqls) {
                        driverBlockingStub.exec(ExecRequest.newBuilder().setSession(initResponse.getSession())
                                .setSql(ExecSQL.newBuilder().setQuery(sql)).build());
                    }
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
            grpcServerRule.getServiceRegistry().addService(new Db2PluginGrpcServer.DriverImpl());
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
                    String[] execSqls = Vo.execSql.split(RuleConstant.SEMICOLON);
                    for (String sql : execSqls) {
                        driverBlockingStub.exec(ExecRequest.newBuilder().setSession(initResponse.getSession())
                                .setSql(ExecSQL.newBuilder().setQuery(sql)).build());
                    }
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
            grpcServerRule.getServiceRegistry().addService(new Db2PluginGrpcServer.DriverImpl());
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
            grpcServerRule.getServiceRegistry().addService(new Db2PluginGrpcServer.DriverImpl());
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
            grpcServerRule.getServiceRegistry().addService(new Db2PluginGrpcServer.DriverImpl());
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
                    String[] execSqls = Vo.execSql.split(RuleConstant.SEMICOLON);
                    for (String sql : execSqls) {
                        driverBlockingStub.exec(ExecRequest.newBuilder().setSession(initResponse.getSession())
                                .setSql(ExecSQL.newBuilder().setQuery(sql)).build());
                    }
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
        static List<com.actiontech.db2plugin.grpc.Rule> ruleList;
        static String parseSql = "";
        static List<String> auditSqls = new ArrayList<>();
        static String execSql = "";
        static List<String> txSqlList;
        static String rollbackSql = "";
    }
}