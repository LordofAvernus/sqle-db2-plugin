package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.bean.Param;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.actiontech.db2plugin.util.CommonUtil;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.dialect.db2.visitor.DB2SchemaStatVisitor;
import com.alibaba.druid.stat.TableStat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;

import java.util.*;

/**
 * 审核规则19
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule19 extends AbstractRuleHandler {
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DML);

    String name = "Db2_019";
    String desc = "表连接个数不建议超过阈值";
    String annotation = "表关联越多，意味着各种驱动关系组合就越多，比较各种结果集的执行成本的代价也就越高，进而SQL查询性能会大幅度下降；具体规则阈值可以根据业务需求调整，默认值：3";
    String category = RuleConstant.RULE_TYPE_DML_CONVENTION;
    String level = RuleConstant.WARN;

    @Override
    public void maintenanceParams() {
        params = new ArrayList<>();
        Param param = new Param();
        param.setKey(RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME);
        param.setValue("3");
        param.setDesc("最大连接表数");
        param.setType(RuleConstant.PARAM_TYPE_INT);
        params.add(param);
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        List<String> tableNameList = new ArrayList<>();
        int maxValue = CommonUtil.getRuleValue(params, RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME, 3);
        List<SQLStatement> list = SQLUtils.parseStatements(sql, RuleConstant.DB_TYPE);
        for (SQLStatement sqlStatement : list) {
            DB2SchemaStatVisitor visitor = new DB2SchemaStatVisitor();
            sqlStatement.accept(visitor);
            Map<TableStat.Name, TableStat> tables = visitor.getTables();
            Set<TableStat.Name> tablenameSet = tables.keySet();
            for (TableStat.Name name : tablenameSet) {
                String tableName = name.getName();
                if (StringUtils.isNotEmpty(tableName)) {
                    tableNameList.add(tableName);
                }
            }
        }
        if (tableNameList.size() > maxValue) {
            response.setLevel(level);
            response.setMessage(desc);
            return response;
        }
        return response;
    }
}
