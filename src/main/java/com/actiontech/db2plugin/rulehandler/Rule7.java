package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.SQLColumnDefinition;
import com.alibaba.druid.sql.ast.statement.SQLPrimaryKey;
import com.alibaba.druid.sql.ast.statement.SQLTableElement;
import com.alibaba.druid.sql.dialect.db2.ast.stmt.DB2CreateTableStatement;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 审核规则7
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule7 extends AbstractRuleHandler {
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);
    String name = "Db2_007";
    String desc = "表建议使用主键";
    String annotation = "主键有利于后期数据维护，且可提高SQL的执行效率";
    String category = RuleConstant.RULE_TYPE_DDL_CONVENTION;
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
            if (sqlStatement instanceof DB2CreateTableStatement) {
                DB2CreateTableStatement sqlCreateTableStatement = (DB2CreateTableStatement) sqlStatement;
                List<SQLTableElement> tableElementList = sqlCreateTableStatement.getTableElementList();
                if (CollectionUtils.isEmpty(tableElementList)) {
                    continue;
                }
                boolean hasPrimaryKey = false;
                for (SQLTableElement sqlTableElement : tableElementList) {
                    if (sqlTableElement instanceof SQLColumnDefinition) {
                        SQLColumnDefinition columnDefinition = (SQLColumnDefinition) sqlTableElement;
                        if (columnDefinition.isPrimaryKey()) {
                            hasPrimaryKey = true;
                            break;
                        }
                    }
                }
                if (!hasPrimaryKey) {
                    response.setLevel(RuleConstant.ERROR);
                    return response;
                }
            }
        }
        return response;
    }
}
