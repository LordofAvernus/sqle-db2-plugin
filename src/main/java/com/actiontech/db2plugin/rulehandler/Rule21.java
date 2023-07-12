package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.expr.SQLBinaryOpExpr;
import com.alibaba.druid.sql.ast.expr.SQLBinaryOperator;
import com.alibaba.druid.sql.ast.expr.SQLQueryExpr;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.db2.ast.stmt.DB2SelectQueryBlock;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Arrays;
import java.util.List;

/**
 * 审核规则21
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule21 extends AbstractRuleHandler {
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DML);

    String name = "Db2_021";
    String desc = "不建议在查询列上使用表达式";
    String annotation = "在查询列上使用表达式，可能会导致无法使用列上的索引，影响SQL性能";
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
                    List<SQLSelectItem> selectList = queryBlock.getSelectList();
                    if (CollectionUtils.isEmpty(selectList)){
                        continue;
                    }
                    Boolean operator = sqlOperator(selectList);
                    if (operator) {
                        response.setLevel(level);
                        response.setMessage(desc);
                        return response;
                    }
                }
            }
            if (sqlStatement instanceof SQLInsertStatement) {
                SQLInsertStatement sqlInsertStatement = (SQLInsertStatement) sqlStatement;
                if (sqlInsertStatement.getQuery() != null ||
                        (sqlInsertStatement.getQuery() != null && sqlInsertStatement.getQuery().getQuery() != null)) {
                    SQLSelectQuery query = sqlInsertStatement.getQuery().getQuery();
                    if (query instanceof DB2SelectQueryBlock) {
                        DB2SelectQueryBlock queryBlock = (DB2SelectQueryBlock) query;
                        List<SQLSelectItem> selectList = queryBlock.getSelectList();
                        if (CollectionUtils.isEmpty(selectList)){
                            continue;
                        }
                        Boolean operator = sqlOperator(selectList);
                        if (operator) {
                            response.setLevel(level);
                            response.setMessage(desc);
                            return response;
                        }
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
                            List<SQLSelectItem> selectList = queryBlock.getSelectList();
                            if (CollectionUtils.isEmpty(selectList)){
                                continue;
                            }
                            Boolean operator = sqlOperator(selectList);
                            if (operator) {
                                response.setLevel(level);
                                response.setMessage(desc);
                                return response;
                            }
                        }
                    }
                }
            }
        }
        return response;
    }

    private Boolean sqlOperator(List<SQLSelectItem> selectList) {
        for (SQLSelectItem item : selectList) {
            SQLExpr expr = item.getExpr();
            if (expr != null) {
                if (expr instanceof SQLBinaryOpExpr){
                    SQLBinaryOpExpr sqlBinaryOpExpr = (SQLBinaryOpExpr) expr;
                    SQLBinaryOperator operator = sqlBinaryOpExpr.getOperator();
                    if (operator != null) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
