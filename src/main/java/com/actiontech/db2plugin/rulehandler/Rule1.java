package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.bean.ExplainRecord;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.util.Db2Util;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.SQLSelectStatement;
import com.alibaba.druid.sql.dialect.db2.visitor.DB2SchemaStatVisitor;
import com.alibaba.druid.stat.TableStat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.util.Collection;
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
public class Rule1 extends AbstractRuleHandler {
    String name = "Db2_001";
    String desc = "避免查询所有的列";
    String annotation = "当表结构变更时，使用*通配符选择所有列将导致查询行为会发生更改，与业务期望不符，同时select * 中的无用字段会带来不必要的磁盘I/O，以及网络开销";
    String category = RuleConstant.RULE_TYPE_DQL_CONVENTION;
    String level = RuleConstant.ERROR;

    @Override
    public void maintenanceParams() {
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        List<ExplainRecord> explainRecords = Db2Util.getExplainRecords(sessionId, sql);
        Response response = new Response();
        response.setMessage(desc);
        List<SQLStatement> list = SQLUtils.parseStatements(sql, RuleConstant.DB_TYPE);
        for (SQLStatement sqlStatement : list) {
            if (sqlStatement instanceof SQLSelectStatement) {
                SQLSelectStatement sqlSelectStatement = (SQLSelectStatement) sqlStatement;
                DB2SchemaStatVisitor visitor = new DB2SchemaStatVisitor();
                sqlSelectStatement.accept(visitor);
                Collection<TableStat.Column> columns = visitor.getColumns();
                for (TableStat.Column column : columns) {
                    if (RuleConstant.ASTERISK.equals(column.getName())) {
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
