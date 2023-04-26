package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.expr.SQLBinaryOperator;
import com.alibaba.druid.sql.ast.statement.SQLSelectStatement;
import com.alibaba.druid.sql.dialect.db2.visitor.DB2SchemaStatVisitor;
import com.alibaba.druid.stat.TableStat;
import org.apache.commons.lang.StringUtils;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * 审核规则29
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule29 extends AbstractRuleHandler {
    String name = "Db2_029";
    String desc = "使用了左模糊查询";
    String annotation = "使用左模糊查询，类似：like '%abc'，会导致SQL无法使用索引";
    String category = RuleConstant.RULE_TYPE_DML_CONVENTION;
    String level = RuleConstant.WARN;

    @Override
    public void maintenanceParams() {
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        List<SQLStatement> list = SQLUtils.parseStatements(sql, RuleConstant.DB_TYPE);
        for (SQLStatement sqlStatement : list) {
            if (sqlStatement instanceof SQLSelectStatement) {
                SQLSelectStatement sqlSelectStatement = (SQLSelectStatement) sqlStatement;
                DB2SchemaStatVisitor visitor = new DB2SchemaStatVisitor();
                sqlSelectStatement.accept(visitor);
                List<TableStat.Condition> conditions = visitor.getConditions();
                conditions.stream().filter(x -> SQLBinaryOperator.Like.name.equals(x.getOperator())).forEach(y -> {
                    y.getValues().stream().forEach(z -> {
                        if (StringUtils.isNotEmpty(z.toString())) {
                            String a = String.valueOf(z.toString().charAt(0));
                            if (RuleConstant.PERCENT_SIGN.equals(a)) {
                                response.setLevel(level);
                                response.setMessage(desc);
                            }
                        }
                    });
                });
            }
        }
        return response;
    }
}
