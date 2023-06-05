package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.db2.visitor.DB2SchemaStatVisitor;
import com.alibaba.druid.stat.TableStat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.util.*;


/**
 * 审核规则24
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule24 extends AbstractRuleHandler {
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Collections.singletonList(SqlTypeEnum.DML);
    String name = "Db2_024";
    String desc = "表连接时缺少连接条件";
    String annotation = "缺少连接条件，会导致SQL使用笛卡尔积的方式进行处理，影响性能";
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
                DB2SchemaStatVisitor visitor = new SelfJoinValidatorVisitor();
                sqlSelectStatement.accept(visitor);
                if (!validateTableJoinCondition(visitor)) {
                    return new Response(level, desc);
                }
                continue;
            }
            if (sqlStatement instanceof SQLInsertStatement) {
                SQLInsertStatement sqlInsertStatement = (SQLInsertStatement) sqlStatement;
                SQLSelect select = sqlInsertStatement.getQuery();
                if (select != null) {
                    SQLSelectQuery sqlSelectQuery = select.getQuery();
                    DB2SchemaStatVisitor visitor = new SelfJoinValidatorVisitor();
                    sqlSelectQuery.accept(visitor);
                    if (!validateTableJoinCondition(visitor)) {
                        return new Response(level, desc);
                    }
                }
                continue;
            }
            if (sqlStatement instanceof SQLDeleteStatement) {
                SQLDeleteStatement sqlDeleteStatement = (SQLDeleteStatement) sqlStatement;
                SQLExpr sqlExpr = sqlDeleteStatement.getWhere();
                if (sqlExpr != null) {
                    DB2SchemaStatVisitor visitor = new SelfJoinValidatorVisitor();
                    sqlExpr.accept(visitor);
                    if (!validateTableJoinCondition(visitor)) {
                        return new Response(level, desc);
                    }
                }
                continue;
            }
            if (sqlStatement instanceof SQLUpdateStatement) {
                SQLUpdateStatement sqlUpdateStatement = (SQLUpdateStatement) sqlStatement;
                SQLExpr sqlExpr = sqlUpdateStatement.getWhere();
                if (sqlExpr != null) {
                    DB2SchemaStatVisitor visitor = new SelfJoinValidatorVisitor();
                    sqlExpr.accept(visitor);
                    if (!validateTableJoinCondition(visitor)) {
                        return new Response(level, desc);
                    }
                }
                DB2SchemaStatVisitor visitor = new SelfJoinValidatorVisitor();
                sqlUpdateStatement.accept(visitor);
                if (!validateTableJoinCondition(visitor)) {
                    return new Response(level, desc);
                }
            }
        }
        return response;
    }

    /**
     * 校验表连接条件是否存在
     *
     * @param visitor 访问器
     * @return true:有连接条件;false:没有连接条件
     */
    private Boolean validateTableJoinCondition(DB2SchemaStatVisitor visitor) {
        List<SQLName> tableList = visitor.getOriginalTables();
        if (CollectionUtils.isEmpty(tableList) || tableList.size() == 1) {
            return true;
        }
        Set<TableStat.Relationship> relationships = visitor.getRelationships();
        if (CollectionUtils.isEmpty(relationships)) {
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    private static class SelfJoinValidatorVisitor extends DB2SchemaStatVisitor {
        private final Set<String> aliasedTables = new HashSet<>();

        /**
         * 重写visit方法，记录所有别名以及自连接关系
         */
        @Override
        public boolean visit(SQLSelectQueryBlock x) {
            SQLTableSource from = x.getFrom();
            if (from != null) {
                if (from instanceof SQLExprTableSource) {
                    SQLExprTableSource exprTable = (SQLExprTableSource) from;
                    String tableName = exprTable.getName().getSimpleName();
                    if (aliasedTables.contains(tableName)) {
                        addRelationship(tableName, tableName);
                    } else {
                        aliasedTables.add(tableName);
                        super.visit(x);
                        aliasedTables.remove(tableName);
                    }
                    return false;
                }
            }
            return super.visit(x);
        }

        private void addRelationship(String leftAlias, String rightAlias) {
            TableStat.Column left = new TableStat.Column("dummy", leftAlias);
            TableStat.Column right = new TableStat.Column("dummy", rightAlias);
            String operator = "=";
            TableStat.Relationship relationship = new TableStat.Relationship(left, right, operator);
            this.relationships.add(relationship);
        }
    }
}
