package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.db2.ast.stmt.DB2SelectQueryBlock;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.List;

/**
 * 审核规则13
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule13 extends AbstractRuleHandler {

    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DML);

    String name = "Db2_013";
    String desc = "禁止where条件中出现1=1";
    String annotation = "SQL缺少where条件在执行时会进行全表扫描产生额外开销，建议在大数据量高并发环境下开启，避免影响数据库查询性能";
    String category = RuleConstant.RULE_TYPE_DML_CONVENTION;
    String level = RuleConstant.ERROR;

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
                if (sqlSelectStatement.getSelect() == null) {
                    continue;
                }
                SQLSelectQuery sqlSelectQuery = sqlSelectStatement.getSelect().getQuery();
                if (sqlSelectQuery instanceof SQLSelectQueryBlock) {
                    SQLSelectQueryBlock sqlSelectQueryBlock = (SQLSelectQueryBlock) sqlSelectQuery;
                    if (sqlSelectQueryBlock.getWhere() == null) {
                        continue;
                    }
                    String queryWhere = sqlSelectQueryBlock.getWhere().toString();
                    if (queryWhere.contains(RuleConstant.ONE_EQUAL_ONE)) {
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
                    DB2SelectQueryBlock queryBlock = (DB2SelectQueryBlock) query;
                    String queryWhere = queryBlock.getWhere().toString();
                    if (queryWhere.contains(RuleConstant.ONE_EQUAL_ONE)) {
                        response.setLevel(level);
                        response.setMessage(desc);
                        return response;
                    }
                }
            }
            if (sqlStatement instanceof SQLUpdateStatement) {
                SQLUpdateStatement sqlUpdateStatement = (SQLUpdateStatement) sqlStatement;
                if (sqlUpdateStatement.getWhere() == null) {
                    continue;
                }
                String queryWhere = sqlUpdateStatement.getWhere().toString();
                if (queryWhere.contains(RuleConstant.ONE_EQUAL_ONE)) {
                    response.setLevel(level);
                    response.setMessage(desc);
                    return response;
                }
            }
            if (sqlStatement instanceof SQLDeleteStatement) {
                SQLDeleteStatement sqlDeleteStatement = (SQLDeleteStatement) sqlStatement;
                if (sqlDeleteStatement.getWhere() == null) {
                    continue;
                }
                String queryWhere =  sqlDeleteStatement.getWhere().toString();
                if (queryWhere.contains(RuleConstant.ONE_EQUAL_ONE)) {
                    response.setLevel(level);
                    response.setMessage(desc);
                    return response;
                }
            }
        }
        return response;
    }
}

