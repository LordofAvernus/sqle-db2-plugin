package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.db2.ast.stmt.DB2SelectQueryBlock;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;

import java.util.List;

/**
 * 审核规则25
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule25 extends AbstractRuleHandler {
    String name = "Db2_025";
    String desc = "查询语句禁止使用union";
    String annotation = "union需要对数据排序去重，对性能会产生一定的影响";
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
                if (sqlSelectStatement.getSelect().getQuery() instanceof SQLUnionQuery) {
                    SQLUnionQuery sqlUnionQuery = (SQLUnionQuery) sqlSelectStatement.getSelect().getQuery();
                    if (sqlUnionQuery != null) {
                        String name = sqlUnionQuery.getOperator().name();
                        if (StringUtils.isNotEmpty(name) && name.toLowerCase().equals(RuleConstant.UNION)) {
                            response.setLevel(level);
                            response.setMessage(desc);
                            return response;
                        }
                    }
                }
            }
            if (sqlStatement instanceof SQLInsertStatement) {
                SQLInsertStatement sqlInsertStatement = (SQLInsertStatement) sqlStatement;
                if (sqlInsertStatement.getQuery() != null ||
                        (sqlInsertStatement.getQuery() != null && sqlInsertStatement.getQuery().getQuery() != null)) {
                    SQLSelectQuery query = sqlInsertStatement.getQuery().getQuery();
                    DB2SelectQueryBlock queryBlock = (DB2SelectQueryBlock) query;
                    SQLExpr where = queryBlock.getWhere();
                    if (where != null) {
                        Boolean isSqlExpr = splitStringCount(where);
                        if (isSqlExpr) {
                            response.setLevel(level);
                            response.setMessage(desc);
                            return response;
                        }

                    }
                }
            }
            if (sqlStatement instanceof SQLUpdateStatement) {
                SQLUpdateStatement sqlUpdateStatement = (SQLUpdateStatement) sqlStatement;
                SQLExpr where = sqlUpdateStatement.getWhere();
                if (where != null) {
                    Boolean isSqlExpr = splitStringCount(where);
                    if (isSqlExpr) {
                        response.setLevel(level);
                        response.setMessage(desc);
                        return response;
                    }
                }
            }
            if (sqlStatement instanceof SQLDeleteStatement) {
                SQLDeleteStatement sqlDeleteStatement = (SQLDeleteStatement) sqlStatement;
                SQLExpr where = sqlDeleteStatement.getWhere();
                if (where != null) {
                    Boolean isSqlExpr = splitStringCount(where);
                    if (isSqlExpr) {
                        response.setLevel(level);
                        response.setMessage(desc);
                        return response;
                    }
                }
            }
        }
        return response;
    }

    private Boolean splitStringCount(SQLExpr where) {
        String wheres = where.toString().replaceAll("UNION ALL", " ");
        String replace = wheres.toString().replaceAll("[\n\t]", " ");
        String[] split = replace.split(" ");
        int count = 0;
        for (int i = 0; i < split.length; i++) {
            if (split[i].toLowerCase().equals(RuleConstant.UNION)) {
                return true;
            }
        }
        return false;
    }

}
