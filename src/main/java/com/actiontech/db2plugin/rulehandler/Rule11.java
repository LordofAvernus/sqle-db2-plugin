package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.SQLCommentStatement;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.dialect.db2.ast.stmt.DB2CreateTableStatement;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

/**
 * 审核规则11
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule11 extends AbstractRuleHandler {
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);

    String name = "Db2_011";
    String desc = "表缺少注释";
    String annotation = "表添加注释能够使表的意义更明确，方便日后的维护";
    String category = RuleConstant.RULE_TYPE_DDL_CONVENTION;
    String level = RuleConstant.NOTICE;

    @Override
    public void maintenanceParams() {
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        List<SQLStatement> list = SQLUtils.parseStatements(sql, RuleConstant.DB_TYPE);
        boolean isExistCreateTableSql = false;
        String tableName = "";
        for (SQLStatement sqlStatement : list) {
            if (sqlStatement instanceof DB2CreateTableStatement) {
                isExistCreateTableSql = true;
                tableName = ((DB2CreateTableStatement) sqlStatement).getTableName();
                break;
            }
        }
        if (isExistCreateTableSql) {
            boolean isExistComment = false;
            List<SQLStatement> eachSqlList;
            for (String eachSql : sqlList) {
                eachSqlList = SQLUtils.parseStatements(eachSql, RuleConstant.DB_TYPE);
                for (SQLStatement sqlStatement : eachSqlList) {
                    if (sqlStatement instanceof SQLCommentStatement) {
                        SQLCommentStatement sqlCommentStatement = (SQLCommentStatement) sqlStatement;
                        // 反射获取注释类型及表名
                        Class<?> aClass = sqlCommentStatement.getClass();
                        Field typeField = aClass.getDeclaredField(RuleConstant.FIELD_TYPE);
                        typeField.setAccessible(true);
                        SQLCommentStatement.Type commentStatementType = (SQLCommentStatement.Type) typeField.get(sqlCommentStatement);
                        Field onField = aClass.getDeclaredField(RuleConstant.FIELD_ON);
                        onField.setAccessible(true);
                        SQLExprTableSource sqlExprTableSource = (SQLExprTableSource) onField.get(sqlCommentStatement);
                        // 表注释并且表名是对应的表
                        if (sqlCommentStatement.getComment() != null && commentStatementType != null
                                && RuleConstant.CONSTANT_TABLE.equals(commentStatementType.name())
                                && sqlExprTableSource != null && tableName.equals(sqlExprTableSource.getTableName())) {
                            isExistComment = true;
                            break;
                        }
                    }
                }
                if (isExistComment) {
                    break;
                }
            }
            if (!isExistComment) {
                return new Response(level, desc);
            }
        }
        return response;
    }
}
