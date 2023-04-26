package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.actiontech.db2plugin.util.CommonUtil;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLIndexDefinition;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 审核规则1
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule15 extends AbstractRuleHandler {
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);

    String name = "Db2_015";
    String desc = "对象命名禁止使用保留关键字";
    String annotation = "通过配置该规则可以规范指定业务的数据对象命名规则，避免发生冲突，以及混淆";
    String category = RuleConstant.RULE_TYPE_NAMING_CONVENTION;
    String level = RuleConstant.WARN;

    @Override
    public void maintenanceParams() {
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        List<String> nameList = new ArrayList<>();
        List<SQLStatement> list = SQLUtils.parseStatements(sql, RuleConstant.DB_TYPE);
        for (SQLStatement sqlStatement : list) {
            if (sqlStatement instanceof SQLCreateTableStatement) {
                SQLCreateTableStatement createTableStatement = (SQLCreateTableStatement) sqlStatement;
                nameList.add(createTableStatement.getTableName());
                List<SQLTableElement> sqlCreateTableElements = createTableStatement.getTableElementList();
                for (SQLTableElement sqlCreateTableElement : sqlCreateTableElements) {
                    if (sqlCreateTableElement instanceof SQLColumnDefinition) {
                        nameList.add(((SQLColumnDefinition) sqlCreateTableElement).getName().toString());
                        for (SQLColumnConstraint sqlColumnConstraint : ((SQLColumnDefinition) sqlCreateTableElement).getConstraints()) {
                            if (sqlColumnConstraint.getName() != null) {
                                nameList.add(sqlColumnConstraint.getName().toString());
                            }
                        }
                        continue;
                    }
                    if (sqlCreateTableElement instanceof SQLUnique) {
                        nameList.add(((SQLUnique) sqlCreateTableElement).getName().toString());
                    }
                }
            }
            if (sqlStatement instanceof SQLAlterIndexStatement) {
                SQLAlterIndexStatement sqlAlterIndexStatement = (SQLAlterIndexStatement) list.get(0);
                if (sqlAlterIndexStatement.getRenameTo() != null) {
                    nameList.add(sqlAlterIndexStatement.getRenameTo().toString());
                }
            }
            if (sqlStatement instanceof SQLCreateIndexStatement) {
                SQLCreateIndexStatement sqlCreateIndexStatement = (SQLCreateIndexStatement) sqlStatement;
                SQLIndexDefinition columns = sqlCreateIndexStatement.getIndexDefinition();
                nameList.add(columns.getName().toString());
            }
            if (sqlStatement instanceof SQLAlterTableStatement) {
                SQLAlterTableStatement sqlAlterTableStatement = (SQLAlterTableStatement) sqlStatement;
                nameList.add(sqlAlterTableStatement.getTableName());
                List<SQLAlterTableItem> sqlAlterTableItems = sqlAlterTableStatement.getItems();
                for (SQLAlterTableItem sqlAlterTableItem : sqlAlterTableItems) {
                    if (sqlAlterTableItem instanceof SQLAlterTableRenameColumn) {
                        SQLAlterTableRenameColumn alterTableRenameColumn = (SQLAlterTableRenameColumn) sqlAlterTableItem;
                        nameList.add(alterTableRenameColumn.getColumn().getSimpleName());
                        nameList.add(alterTableRenameColumn.getTo().getSimpleName());
                        continue;
                    }
                    if (sqlAlterTableItem instanceof SQLAlterTableAddColumn) {
                        List<SQLColumnDefinition> columns = ((SQLAlterTableAddColumn) sqlAlterTableItem).getColumns();
                        for (SQLColumnDefinition s : columns) {
                            nameList.add(s.getName().toString());
                            List<SQLColumnConstraint> constraints = s.getConstraints();
                            for (SQLColumnConstraint sqlColumnConstraint : constraints) {
                                if (sqlColumnConstraint.getName() == null || sqlColumnConstraint.getName().getSimpleName() == null) {
                                    continue;
                                }
                                nameList.add(sqlColumnConstraint.getName().getSimpleName());
                            }
                        }
                        continue;
                    }
                    if (sqlAlterTableItem instanceof SQLAlterTableAddConstraint) {
                        SQLAlterTableAddConstraint alterTableAddConstraint = (SQLAlterTableAddConstraint) sqlAlterTableItem;
                        nameList.add(alterTableAddConstraint.getConstraint().getName().getSimpleName());
                    }
                }
            }
        }
        for (String name : nameList) {
            if (CommonUtil.isOracleKeywords(name)) {
                response.setLevel(level);
                response.setMessage(desc);
                return response;
            }
        }
        return response;
    }
}
