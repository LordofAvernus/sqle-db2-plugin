package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.grpc.ColumnsInfo;
import com.actiontech.db2plugin.grpc.TabularData;
import com.actiontech.db2plugin.grpc.TabularDataHead;
import com.actiontech.db2plugin.grpc.TabularDataRows;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.expr.SQLPropertyExpr;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.ast.statement.SQLSelectQuery;
import com.alibaba.druid.sql.ast.statement.SQLSelectStatement;
import com.alibaba.druid.sql.dialect.db2.visitor.DB2SchemaStatVisitor;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleSchemaStatVisitor;
import com.alibaba.druid.stat.TableStat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * 审核规则33
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule33 extends AbstractRuleHandler {
    String name = "Db2_033";
    String desc = "使用不存在的列";
    String annotation = "使用不存在的列可能导致SQL执行报错";
    String category = RuleConstant.RULE_TYPE_USAGE_SUGGESTION;
    String level = RuleConstant.WARN;

    @Override
    public void maintenanceParams() {
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        List<SQLStatement> list = SQLUtils.parseStatements(sql, RuleConstant.DB_TYPE);
        for (SQLStatement sqlStatement : list) {
            if (sqlStatement instanceof SQLSelectStatement) {
                SQLSelectStatement sqlSelectStatement = (SQLSelectStatement) sqlStatement;
                DB2SchemaStatVisitor visitor = new DB2SchemaStatVisitor();
                sqlSelectStatement.accept(visitor);
                List<SQLName> sqlNames = visitor.getOriginalTables();
                Collection<TableStat.Column> columns = visitor.getColumns();
                List<String> columnList = new ArrayList<>();
                sqlNames.stream().forEach(x -> {
                    if (x instanceof SQLPropertyExpr) {
                        SQLPropertyExpr expr = (SQLPropertyExpr) x;
                        List<String> infoList = getColumnInfo(connection, expr.getOwnerName().toUpperCase(), expr.getName().toUpperCase());
                        columnList.addAll(infoList);
                    }
                    if (x instanceof SQLIdentifierExpr) {
                        SQLIdentifierExpr expr = (SQLIdentifierExpr) x;
                        List<String> infoList = getColumnInfo(connection, "", expr.getName().toUpperCase());
                        columnList.addAll(infoList);
                    }
                });
                columns.stream().forEach(x -> {
                    if (!columnList.contains(x.toString().toUpperCase())) {
                        response.setLevel(level);
                        response.setMessage(desc);
                    }
                });
            }
        }
        return response;
    }

    public static List<String> getColumnInfo(Connection conn, String schema, String table) {
        DatabaseMetaData metaData = null;
        ResultSet rs = null;
        List<String> list = new ArrayList<>();
        try {
            metaData = conn.getMetaData();
            String columnName = "COLUMN_NAME";
            // get columns from db
            rs = metaData.getColumns(null, null, table, null);
            while (rs.next()) {
                // column name
                String vColumnName = rs.getString(columnName);
                if (StringUtils.isNotEmpty(schema)) {
                    list.add(vColumnName != null ? schema + "." + table + "." + vColumnName : "");
                } else {
                    list.add(vColumnName != null ? table + "." + vColumnName : "");
                }

            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return list;
    }
}
