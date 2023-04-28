package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.db2.ast.stmt.DB2SelectQueryBlock;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleSchemaStatVisitor;
import com.alibaba.druid.stat.TableStat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * 审核规则35
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule35 extends AbstractRuleHandler {

    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DML);
    String name = "Db2_035";
    String desc = "使用嵌套子查询";
    String annotation = "过多嵌套子查询会导致执行计划选择错误，对SQL性能有影响";
    String category = RuleConstant.RULE_TYPE_DML_CONVENTION;
    String level = RuleConstant.NOTICE;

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
                SQLSelectQuery query = sqlSelectStatement.getSelect().getQuery();
                if (query instanceof SQLSelectQueryBlock) {
                    SQLSelectQueryBlock queryBlock = (SQLSelectQueryBlock) query;
                    String quer = queryBlock.toString();
                    if (StringUtils.isNotEmpty(quer)) {
                        int count = 0;
                        while (quer.contains(RuleConstant.SELECT)) {
                            count++;
                            // 由于已经取过一次值，下次取值在SELECT之后
                            quer = quer.substring(quer.indexOf(RuleConstant.SELECT) + 6);
                        }
                        if (count > RuleConstant.CONST_1) {
                            response.setLevel(level);
                            response.setMessage(desc);
                            return response;
                        }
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
                    if (queryBlock != null) {
                        if (queryBlock.toString().contains(RuleConstant.SELECT)) {
                            response.setLevel(level);
                            response.setMessage(desc);
                            return response;
                        }
                    }
                }

            }
            if (sqlStatement instanceof SQLUpdateStatement) {
                SQLUpdateStatement sqlUpdateStatement = (SQLUpdateStatement) sqlStatement;
                if (StringUtils.isNotEmpty(sqlUpdateStatement.toString())) {
                    if (sqlUpdateStatement.toString().contains(RuleConstant.SELECT)){
                        response.setLevel(level);
                        response.setMessage(desc);
                        return response;
                    }
                }
            }
            if (sqlStatement instanceof SQLDeleteStatement) {
                SQLDeleteStatement sqlDeleteStatement = (SQLDeleteStatement) sqlStatement;
                SQLExpr where = sqlDeleteStatement.getWhere();
                if (where == null) {
                    continue;
                }
                String wheres = where.toString();
                if (StringUtils.isNotEmpty(wheres)) {
                    if (wheres.contains(RuleConstant.SELECT)){
                        response.setLevel(level);
                        response.setMessage(desc);
                        return response;
                    }
                }
            }
        }
        return response;
    }
}
