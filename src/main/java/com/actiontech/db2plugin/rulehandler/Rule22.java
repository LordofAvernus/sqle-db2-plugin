package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.expr.SQLQueryExpr;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.db2.ast.stmt.DB2SelectQueryBlock;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;

import java.util.Arrays;
import java.util.List;

/**
 * 审核规则22
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule22 extends AbstractRuleHandler {
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DML);

    String name = "Db2_022";
    String desc = "使用了反向查询";
    String annotation = "反向查询增加理解难度，同时也可能降低查询性能。";
    String category = RuleConstant.RULE_TYPE_DML_CONVENTION;
    String level = RuleConstant.NOTICE;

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
                SQLSelectQuery query = sqlSelectStatement.getSelect().getQuery();
                if (query instanceof SQLSelectQueryBlock) {
                    SQLSelectQueryBlock queryBlock = (SQLSelectQueryBlock) query;
                    SQLExpr where = queryBlock.getWhere();
                    if (where == null) {
                        continue;
                    }
                    Boolean isSqlExpr = sqlExprWhere(where);
                    if (isSqlExpr) {
                        response.setLevel(level);
                        response.setMessage(desc);
                        return response;
                    }
                }
            }
            if (sqlStatement instanceof SQLInsertStatement) {
                SQLInsertStatement sqlInsertStatement = (SQLInsertStatement) sqlStatement;
                if (sqlInsertStatement.getQuery() == null || sqlInsertStatement.getQuery().getQuery() == null) {
                    continue;
                }
                SQLSelectQuery query = sqlInsertStatement.getQuery().getQuery();
                if (query instanceof DB2SelectQueryBlock) {
                    DB2SelectQueryBlock queryBlock = (DB2SelectQueryBlock) query;
                    SQLExpr where = queryBlock.getWhere();
                    if (where == null) {
                        continue;
                    }
                    Boolean isSqlExpr = sqlExprWhere(where);
                    if (isSqlExpr) {
                        response.setLevel(level);
                        response.setMessage(desc);
                        return response;
                    }
                }
            }
            if (sqlStatement instanceof SQLUpdateStatement) {
                SQLUpdateStatement sqlUpdateStatement = (SQLUpdateStatement) sqlStatement;
                List<SQLUpdateSetItem> items = sqlUpdateStatement.getItems();
                if (CollectionUtils.isEmpty(items)){
                    continue;
                }
                for (SQLUpdateSetItem updateSetItem : items) {
                    SQLExpr value = updateSetItem.getValue();
                    if (value == null) {
                        continue;
                    }
                    if (value instanceof SQLQueryExpr) {
                        SQLQueryExpr queryExpr = (SQLQueryExpr) value;
                        SQLSelectQuery query = queryExpr.getSubQuery().getQuery();
                        if (query instanceof SQLSelectQueryBlock) {
                            SQLSelectQueryBlock queryBlock = (SQLSelectQueryBlock)query;
                            SQLExpr where = queryBlock.getWhere();
                            if (where == null) {
                                continue;
                            }
                            Boolean isSqlExpr = sqlExprWhere(where);
                            if (isSqlExpr) {
                                response.setLevel(level);
                                response.setMessage(desc);
                                return response;
                            }
                        }
                    }
                }
            }
            if (sqlStatement instanceof SQLDeleteStatement) {
                SQLDeleteStatement sqlDeleteStatement = (SQLDeleteStatement) sqlStatement;
                SQLExpr where = sqlDeleteStatement.getWhere();
                if (where == null) {
                     continue;
                }
                Boolean isSqlExpr = sqlExprWhere(where);
                if (isSqlExpr) {
                    response.setLevel(level);
                    response.setMessage(desc);
                    return response;
                }
            }
        }
        return response;
    }

    private Boolean sqlExprWhere(SQLExpr where) {
        String wheres = where.toString();
        if (StringUtils.isNotEmpty(wheres)) {
            while (wheres.contains(RuleConstant.NOT_IN) || wheres.contains(RuleConstant.NOT_LIKE) ||
                    wheres.contains(RuleConstant.NOT_EXISTS) || wheres.contains(RuleConstant.IS_NOT_NULL)||
                    wheres.contains(RuleConstant.NOT_BETWEEN)) {
                return true;
            }
        }
        return false;
    }
}
