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

import java.util.Arrays;
import java.util.List;

/**
 * 审核规则8
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule8 extends AbstractRuleHandler {
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);
    String name = "Db2_008";
    String desc = "表不建议使用外键";
    String annotation = "外键在高并发场景下性能较差，容易造成死锁，同时不利于后期维护（拆分、迁移）";
    String category = RuleConstant.RULE_TYPE_DDL_CONVENTION;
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
            if (sqlStatement instanceof DB2CreateTableStatement) {
                DB2CreateTableStatement sqlCreateTableStatement = (DB2CreateTableStatement) sqlStatement;
                List<SQLTableElement> tableElementList = sqlCreateTableStatement.getTableElementList();
                if (CollectionUtils.isEmpty(tableElementList)) {
                    continue;
                }
                for (SQLTableElement sqlTableElement : tableElementList) {
                    if (sqlTableElement instanceof SQLColumnDefinition) {
                        SQLColumnDefinition columnDefinition = (SQLColumnDefinition) sqlTableElement;
                        List<SQLColumnConstraint> constraints = columnDefinition.getConstraints();
                        if (CollectionUtils.isNotEmpty(constraints)) {
                            for (SQLColumnConstraint sqlColumnConstraint : constraints) {
                                if (sqlColumnConstraint instanceof SQLColumnReference) {
                                    return new Response(level, desc);
                                }
                            }
                        }
                    }
                }
            }
            if (sqlStatement instanceof SQLAlterTableStatement) {
                SQLAlterTableStatement sqlAlterTableStatement = (SQLAlterTableStatement) sqlStatement;
                List<SQLAlterTableItem> sqlAlterTableItems = sqlAlterTableStatement.getItems();
                if (CollectionUtils.isNotEmpty(sqlAlterTableItems)) {
                    for (SQLAlterTableItem sqlAlterTableItem : sqlAlterTableItems) {
                        if (sqlAlterTableItem instanceof SQLAlterTableAddConstraint) {
                            SQLAlterTableAddConstraint sqlAlterTableAddConstraint = (SQLAlterTableAddConstraint) sqlAlterTableItem;
                            if (sqlAlterTableAddConstraint.getConstraint() instanceof SQLForeignKeyImpl) {
                                return new Response(level, desc);
                            }
                        }
                    }
                }
            }
        }
        return response;
    }
}
