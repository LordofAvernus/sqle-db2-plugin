package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.bean.ExplainRecord;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.actiontech.db2plugin.util.Db2Util;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.expr.SQLInSubQueryExpr;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.db2.visitor.DB2SchemaStatVisitor;
import com.alibaba.druid.stat.TableStat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;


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
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DML);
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
                DB2SchemaStatVisitor visitor = new DB2SchemaStatVisitor();
                sqlSelectStatement.accept(visitor);
                List<SQLName> myList = visitor.getOriginalTables();
                List<SQLName> sqlNames = myList.stream().distinct().collect(Collectors.toList());
                if (sqlNames.size() > 1) {
                    Set<TableStat.Relationship> relationships = visitor.getRelationships();
                    if (relationships.size() == 0) {
                        response.setLevel(level);
                        response.setMessage(desc);
                        return response;
                    }
                }
            }
            if (sqlStatement instanceof SQLInsertStatement) {
                SQLInsertStatement sqlInsertStatement = (SQLInsertStatement) sqlStatement;
                SQLSelect select = sqlInsertStatement.getQuery();
                if (select != null) {
                    SQLSelectQuery sqlSelectQuery = select.getQuery();
                    DB2SchemaStatVisitor visitor = new DB2SchemaStatVisitor();
                    sqlSelectQuery.accept(visitor);
                    List<SQLName> myList = visitor.getOriginalTables();
                    List<SQLName> sqlNames = myList.stream().distinct().collect(Collectors.toList());
                    if (sqlNames.size() > 1) {
                        Set<TableStat.Relationship> relationships = visitor.getRelationships();
                        if (relationships.size() == 0) {
                            response.setLevel(level);
                            response.setMessage(desc);
                            return response;
                        }
                    }
                }
            }
            if (sqlStatement instanceof SQLDeleteStatement) {
                SQLDeleteStatement sqlDeleteStatement = (SQLDeleteStatement) sqlStatement;
                SQLExpr sqlExpr = sqlDeleteStatement.getWhere();
                if (sqlExpr != null) {
                    DB2SchemaStatVisitor visitor = new DB2SchemaStatVisitor();
                    sqlExpr.accept(visitor);
                    List<SQLName> myList = visitor.getOriginalTables();
                    List<SQLName> sqlNames = myList.stream().distinct().collect(Collectors.toList());
                    if (sqlNames.size() > 1) {
                        Set<TableStat.Relationship> relationships = visitor.getRelationships();
                        if (relationships.size() == 0) {
                            response.setLevel(level);
                            response.setMessage(desc);
                            return response;
                        }
                    }
                }
            }
            if (sqlStatement instanceof SQLUpdateStatement) {
                SQLUpdateStatement sqlUpdateStatement = (SQLUpdateStatement) sqlStatement;
                SQLExpr sqlExpr = sqlUpdateStatement.getWhere();
                if (sqlExpr != null) {
                    DB2SchemaStatVisitor visitor = new DB2SchemaStatVisitor();
                    sqlExpr.accept(visitor);
                    List<SQLName> myList = visitor.getOriginalTables();
                    List<SQLName> sqlNames = myList.stream().distinct().collect(Collectors.toList());
                    if (sqlNames.size() > 1) {
                        Set<TableStat.Relationship> relationships = visitor.getRelationships();
                        if (relationships.size() == 0) {
                            response.setLevel(level);
                            response.setMessage(desc);
                            return response;
                        }
                    }
                }
                DB2SchemaStatVisitor visitor = new DB2SchemaStatVisitor();
                sqlUpdateStatement.accept(visitor);
                List<SQLName> myList = visitor.getOriginalTables();
                List<SQLName> sqlNames = myList.stream().distinct().collect(Collectors.toList());
                if (sqlNames.size() > 1) {
                    Set<TableStat.Relationship> relationships = visitor.getRelationships();
                    if (relationships.size() == 0) {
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
