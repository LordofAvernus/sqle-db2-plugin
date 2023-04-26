package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import java.util.List;

/**
 * 审核规则31
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule31 extends AbstractRuleHandler {
    String name = "Db2_031";
    String desc = "在SQL中使用悲观锁";
    String annotation = "禁止使用select ... for update，因为这种语句会在事务提交前对表进行锁定，其他事务无法访问该表，从而可能导致其他事务无法执行。";
    String category = RuleConstant.RULE_TYPE_DML_CONVENTION;
    String level = RuleConstant.ERROR;

    @Override
    public void maintenanceParams() {
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        //暂时先跳过，后面使用antlr解析

        return response;
    }
}
