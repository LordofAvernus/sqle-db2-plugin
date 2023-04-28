package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.bean.ExplainRecord;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.actiontech.db2plugin.util.DB2Util;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import java.util.Arrays;
import java.util.List;


/**
 * 审核规则24
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule24 extends AbstractRuleHandler {
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DML);
    String name = "Db2_024";
    String desc = "表连接时缺少连接条件";
    String annotation = "缺少连接条件，会导致SQL使用笛卡尔积的方式进行处理，影响性能";
    String category = RuleConstant.RULE_TYPE_DML_CONVENTION;
    String level = RuleConstant.WARN;

    @Override
    public void maintenanceParams() {
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        List<ExplainRecord> explainPlanRecords = DB2Util.getExplainRecords(sessionId,sql);
        for (ExplainRecord s : explainPlanRecords) {
            if (s.option != null && s.option.toUpperCase().contains(RuleConstant.MERGE_JOIN_TABLES_WITHOUT_ANY_CONDITIONS)) {
                response.setLevel(level);
                response.setMessage(desc);
                return response;
            }
        }
        return response;
    }
}
