package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.bean.Param;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.actiontech.db2plugin.util.CommonUtil;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.db2.ast.stmt.DB2SelectQueryBlock;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 审核规则20
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule20 extends AbstractRuleHandler {

    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DML);

    String name = "Db2_020";
    String desc = "多个条件OR查询";
    String annotation = "多个条件OR查询可能会导致SQL无法使用正确的索引";
    String category = RuleConstant.RULE_TYPE_DML_CONVENTION;
    String level = RuleConstant.NOTICE;

    @Override
    public void maintenanceParams() {
        params = new ArrayList<>();
        Param param = new Param();
        param.setKey(RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME);
        param.setValue("2");
        param.setDesc("最大OR连接数");
        param.setType(RuleConstant.PARAM_TYPE_INT);
        params.add(param);
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        List<SQLStatement> list = SQLUtils.parseStatements(sql, RuleConstant.DB_TYPE);
        int maxValue = CommonUtil.getRuleValue(params, RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME, 3);
        for (SQLStatement sqlStatement : list) {
            if (sqlStatement instanceof SQLSelectStatement) {
                SQLSelectStatement sqlSelectStatement = (SQLSelectStatement) sqlStatement;
                SQLSelectQuery sqlSelectQuery = sqlSelectStatement.getSelect().getQuery();
                if (sqlSelectQuery instanceof SQLSelectQueryBlock) {
                    SQLSelectQueryBlock queryBlock = (SQLSelectQueryBlock) sqlSelectQuery;
                    SQLExpr where = queryBlock.getWhere();
                    if (where != null) {
                        Integer count = splitStringCount(where);
                        if(count > maxValue){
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
                        Integer count = splitStringCount(where);
                        if(count > maxValue){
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
                    Integer count = splitStringCount(where);
                    if(count > maxValue){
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
                    Integer count = splitStringCount(where);
                    if(count > maxValue){
                        response.setLevel(level);
                        response.setMessage(desc);
                        return response;
                    }
                }
            }
        }
        return response;
    }

    private Integer splitStringCount(SQLExpr where) {
        String replace = where.toString().replaceAll("[\n\t]", " ");
        String[] split = replace.split(" ");
        int count = 0;
        for (int i = 0; i < split.length; i++) {
            if (split[i].toLowerCase().equals(RuleConstant.FIELD_OR)) {
                count ++;
            }
        }
        return count;
    }
}
