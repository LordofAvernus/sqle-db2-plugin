package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.expr.SQLBinaryOpExpr;
import com.alibaba.druid.sql.ast.expr.SQLBinaryOperator;
import com.alibaba.druid.sql.ast.expr.SQLInListExpr;
import com.alibaba.druid.sql.ast.statement.SQLSelectQuery;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.ast.statement.SQLSelectStatement;
import com.alibaba.druid.sql.dialect.db2.visitor.DB2SchemaStatVisitor;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleSchemaStatVisitor;
import com.alibaba.druid.stat.TableStat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * 审核规则26
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule26 extends AbstractRuleHandler {
    String name = "Db2_026";
    String desc = "查询索引列上不建议使用NOT";
    String annotation = "查询索引列上不能使用NOT，包括!=，NOT，NOT IN，NOT LIKE，因为使用这些操作符会降低查询性能";
    String category = RuleConstant.RULE_TYPE_DML_CONVENTION;
    String level = RuleConstant.WARN;

    @Override
    public void maintenanceParams() {
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        List<SQLStatement> list = SQLUtils.parseStatements(sql, RuleConstant.DB_TYPE);
        for (SQLStatement sqlStatement : list) {
            if (sqlStatement instanceof SQLSelectStatement) {
                SQLSelectStatement sqlSelectStatement = (SQLSelectStatement) sqlStatement;
                DB2SchemaStatVisitor visitor = new DB2SchemaStatVisitor();
                sqlSelectStatement.accept(visitor);
                List<TableStat.Condition> conditions = visitor.getConditions();
                conditions.stream().forEach(x -> {
                    if (RuleConstant.NOT_EQUAL.equals(x.getOperator().toString()) || RuleConstant.NOT.equals(x.getOperator().toString()) || RuleConstant.NOT_IN.equals(x.getOperator().toString()) || RuleConstant.NOT_LIKE.equals(x.getOperator().toString())) {
                        response.setLevel(level);
                        response.setMessage(desc);
                    }
                });
            }
        }
        return response;
    }
}
