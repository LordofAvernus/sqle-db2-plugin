package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.alibaba.druid.pool.DruidDataSource;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.expr.SQLPropertyExpr;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.oracle.ast.stmt.OracleSelectJoin;
import com.alibaba.druid.sql.dialect.oracle.ast.stmt.OracleSelectTableReference;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleSchemaStatVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitorAdapter;
import com.alibaba.druid.stat.DruidDataSourceStatManager;
import com.alibaba.druid.stat.TableStat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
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
public class Rule18 extends AbstractRuleHandler {
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);

    String name = "Db2_018";
    String desc = "对象缺少属主";
    String annotation = "对表、索引、视图对象进行新建、修改、删除操作时需要指定用户名";
    String category = RuleConstant.RULE_TYPE_DDL_CONVENTION;
    String level = RuleConstant.NOTICE;

    List<Boolean> extractTableOwnerList = new ArrayList<>();

    @Override
    public void maintenanceParams() {
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        List<SQLStatement> list = SQLUtils.parseStatements(sql, RuleConstant.DB_TYPE);
        for (SQLStatement sqlStatement : list) {
            if (sqlStatement instanceof SQLCreateTableStatement) {
                SQLCreateTableStatement sqlCreateTableStatement = (SQLCreateTableStatement) sqlStatement;
                SQLExprTableSource tableSource = sqlCreateTableStatement.getTableSource();
                if (tableSource != null) {
                    if (tableSource.toString().indexOf(".") == -1) {
                        response.setLevel(level);
                        response.setMessage(desc);
                        return response;
                    }
                }
            }
            if (sqlStatement instanceof SQLAlterTableStatement) {
                SQLAlterTableStatement sqlAlterTableStatement = (SQLAlterTableStatement) sqlStatement;
                SQLExprTableSource tableSource = sqlAlterTableStatement.getTableSource();
                if (tableSource != null) {
                    if (tableSource.toString().indexOf(".") == -1) {
                        response.setLevel(level);
                        response.setMessage(desc);
                        return response;
                    }
                }
            }
            if (sqlStatement instanceof SQLDropTableStatement) {
                SQLDropTableStatement sqlDropTableStatement = (SQLDropTableStatement) sqlStatement;
                List<SQLExprTableSource> tableSources = sqlDropTableStatement.getTableSources();
                if (CollectionUtils.isNotEmpty(tableSources)) {
                    for (SQLExprTableSource source : tableSources) {
                        if (source.toString().indexOf(".") == -1) {
                            response.setLevel(level);
                            response.setMessage(desc);
                            return response;
                        }
                    }
                }
            }
        }
        return response;
    }


}
