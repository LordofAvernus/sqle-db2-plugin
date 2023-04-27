package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.bean.Param;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.actiontech.db2plugin.util.CommonUtil;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.SQLSelect;
import com.alibaba.druid.sql.dialect.db2.visitor.DB2ASTVisitorAdapter;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 审核规则1
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule23 extends AbstractRuleHandler {
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DML,SqlTypeEnum.DML);

    String name = "Db2_023";
    String desc = "from子句中存在多层次嵌套";
    String annotation = "from 子句中存在多层次嵌套，可能会导致查询性能降低和增加理解难度";
    String category = RuleConstant.RULE_TYPE_DML_CONVENTION;
    String level = RuleConstant.WARN;

    @Override
    public void maintenanceParams() {
        params = new ArrayList<>();
        Param param = new Param();
        param.setKey(RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME);
        param.setValue("3");
        param.setDesc("最大嵌套数");
        param.setType(RuleConstant.PARAM_TYPE_INT);
        params.add(param);
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        int maxValue = CommonUtil.getRuleValue(params, RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME, 3);
        List<SQLStatement> list = SQLUtils.parseStatements(sql, RuleConstant.DB_TYPE);
        for (SQLStatement sqlStatement : list) {
            NestedSelectVisitor visitor = new NestedSelectVisitor();
            sqlStatement.accept(visitor);
            int levels = visitor.getLevel();
            if (levels > maxValue) {
                response.setLevel(level);
                response.setMessage(desc);
                return response;
            }
        }
        return response;
    }

    class NestedSelectVisitor extends DB2ASTVisitorAdapter {
        private int level = 0;

        @Override
        public boolean visit(SQLSelect subSelect) {
            level++;
            return true;
        }

        @Override
        public void endVisit(SQLSelect subSelect) {
        }

        public int getLevel() {
            return level;
        }
    }
}
