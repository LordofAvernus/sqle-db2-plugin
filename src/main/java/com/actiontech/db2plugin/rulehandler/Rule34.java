package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.bean.Param;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.actiontech.db2plugin.util.CommonUtil;

import com.actiontech.db2plugin.util.DB2Util;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.SQLSelectStatement;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleSchemaStatVisitor;
import com.alibaba.druid.stat.TableStat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * 审核规则34
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule34 extends AbstractRuleHandler {

    String name = "Db2_034";
    String desc = "表扫描行数过多(超过配置的阈值)";
    String annotation = "查询的扫描行数多大，可能会导致优化器选择错误的索引甚至不走索引；具体规则阈值可以根据业务需求调整。";
    String category = RuleConstant.RULE_TYPE_DML_CONVENTION;
    String level = RuleConstant.ERROR;

    @Override
    public void maintenanceParams() {
        params = new ArrayList<>();
        Param param = new Param();
        param.setKey(RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME);
        param.setValue("10000");
        param.setDesc("最大表扫描行数");
        param.setType(RuleConstant.PARAM_TYPE_INT);
        params.add(param);
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        int maxValue = CommonUtil.getRuleValue(params, RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME, 10000);
        Integer integer = DB2Util.estimateSqlAffectRows(connection, sql);
        int affectedRows = integer.intValue();
        if (affectedRows > maxValue) {
            return new Response(level, desc);
        }
        return response;
    }
}
