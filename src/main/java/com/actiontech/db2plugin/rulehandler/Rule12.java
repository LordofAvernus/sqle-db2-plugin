package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.db2.ast.stmt.DB2CreateTableStatement;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 审核规则12
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule12 extends AbstractRuleHandler {

    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);

    String name = "Db2_012";
    String desc = "列缺少注释";
    String annotation = "列添加注释能够使列的意义更明确，方便日后的维护";
    String category = RuleConstant.RULE_TYPE_DDL_CONVENTION;
    String level = RuleConstant.NOTICE;

    /***
     * 校验列注释是否存在
     * @param commentOnColumnSqlList 列注释AST
     * @param tableName 表名
     * @param columnName 列名
     * @return true：存在；false：不存在
     */
    private static boolean isColumnCommentExist(List<SQLStatement> commentOnColumnSqlList, String tableName, String columnName)
            throws NoSuchFieldException, IllegalAccessException {
        // 遍历注释AST中是否有对应的注释
        // 列注释是否存在，true：存在；false：不存在
        boolean isCommentExist = false;
        for (SQLStatement commentStatement : commentOnColumnSqlList) {
            SQLCommentStatement sqlCommentStatement = (SQLCommentStatement) commentStatement;
            // 反射获取注释类型、表名及字段名
            Class<?> aClass = sqlCommentStatement.getClass();
            Field typeField = aClass.getDeclaredField(RuleConstant.FIELD_TYPE);
            typeField.setAccessible(true);
            SQLCommentStatement.Type commentStatementType = (SQLCommentStatement.Type) typeField.get(sqlCommentStatement);
            Field onField = aClass.getDeclaredField(RuleConstant.FIELD_ON);
            onField.setAccessible(true);
            SQLExprTableSource sqlExprTableSource = (SQLExprTableSource) onField.get(sqlCommentStatement);
            if (sqlCommentStatement.getComment() != null && commentStatementType != null
                    && RuleConstant.CONSTANT_COLUMN.equals(commentStatementType.name())
                    && sqlExprTableSource != null && tableName.equals(sqlExprTableSource.getSchema())
                    && columnName.equals(sqlExprTableSource.getTableName())) {
                isCommentExist = true;
                break;
            }
        }
        return !isCommentExist;
    }

    @Override
    public void maintenanceParams() {
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        List<SQLStatement> list = SQLUtils.parseStatements(sql, RuleConstant.DB_TYPE);
        // 获取所有CREATE TABLE语句
        List<SQLStatement> createTableSqlList = list.stream().filter(q -> q instanceof DB2CreateTableStatement).collect(Collectors.toList());
        // 获取所有的ALTER TABLE ADD COLUMN语句
        List<SQLStatement> alterTableStatementList = list.stream().filter(q -> q instanceof SQLAlterTableStatement).collect(Collectors.toList());
        // 获取所有的COMMENT ON COLUMN语句
        List<SQLStatement> commentOnColumnSqlList = new ArrayList<>();
        List<SQLStatement> eachSqlList;
        for (String sqlStr : sqlList) {
            eachSqlList = SQLUtils.parseStatements(sqlStr, RuleConstant.DB_TYPE);
            commentOnColumnSqlList.addAll(eachSqlList.stream().filter(q -> q instanceof SQLCommentStatement).collect(Collectors.toList()));
        }

        // 创建表时，列注释校验
        if (CollectionUtils.isNotEmpty(createTableSqlList)) {
            for (SQLStatement sqlStatement : createTableSqlList) {
                DB2CreateTableStatement db2CreateTableStatement = (DB2CreateTableStatement) sqlStatement;
                // 表名
                String tableName = db2CreateTableStatement.getTableName();
                List<SQLTableElement> tableElementList = db2CreateTableStatement.getTableElementList();
                for (SQLTableElement sqlTableElement : tableElementList) {
                    SQLColumnDefinition sqlColumnDefinition = (SQLColumnDefinition) sqlTableElement;
                    // 列名
                    String columnName = sqlColumnDefinition.getColumnName();
                    if (isColumnCommentExist(commentOnColumnSqlList, tableName, columnName)) {
                        return new Response(level, desc);
                    }
                }
            }
        }

        // 修改表时，列注释校验
        if (CollectionUtils.isNotEmpty(alterTableStatementList)) {
            for (SQLStatement sqlStatement : alterTableStatementList) {
                SQLAlterTableStatement sqlAlterTableStatement = (SQLAlterTableStatement) sqlStatement;
                // 表名
                String tableName = sqlAlterTableStatement.getTableName();
                List<SQLAlterTableItem> items = sqlAlterTableStatement.getItems();
                if (CollectionUtils.isEmpty(items)) {
                    continue;
                }
                for (SQLAlterTableItem item : items) {
                    if (!item.getClass().equals(SQLAlterTableAddColumn.class)) {
                        continue;
                    }
                    SQLAlterTableAddColumn sqlAlterTableAddColumn = (SQLAlterTableAddColumn) item;
                    List<SQLColumnDefinition> columns = sqlAlterTableAddColumn.getColumns();
                    for (SQLColumnDefinition columnDefinition : columns) {
                        // 列名
                        String columnName = columnDefinition.getColumnName();
                        if (isColumnCommentExist(commentOnColumnSqlList, tableName, columnName)) {
                            return new Response(level, desc);
                        }
                    }
                }
            }
        }
        return response;
    }
}
