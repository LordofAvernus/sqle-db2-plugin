package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseListener;
import com.actiontech.db2plugin.bean.Param;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.ParserTypeEnum;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import com.actiontech.db2plugin.util.CommonUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 审核规则41
 *
 * @author zhsy
 * @Date 2023-04-26
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule41 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);
    String name = "Db2_041";
    String desc = "大表上存在修改列操作";
    String annotation = "对大表执行ALTER TABLE操作可能引发性能、数据丢失的问题。";
    String category = RuleConstant.RULE_TYPE_DML_CONVENTION;
    String level = RuleConstant.WARN;

    @Override
    public void maintenanceParams() {
        params = new ArrayList<>();
        Param param = new Param();
        param.setKey(RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME);
        param.setValue("5");
        param.setDesc("大表阈值定义，单位GB");
        param.setType(RuleConstant.PARAM_TYPE_STRING);
        params.add(param);
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        Float value = CommonUtil.getRuleFloatValue(params, RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME, 5);
        DB2Parser parser = null;
        try {
            parser = Db2PluginGrpcServer.pool.borrowParser(sql, 5, TimeUnit.SECONDS);
            ParseTreeWalker walker = new ParseTreeWalker();
            Rule41Listener listener = new Rule41Listener();
            listener.connection = connection;
            walker.walk(listener, parser.sqlStatement());
            Integer tableSpaceSize = Integer.valueOf(listener.tableSpaceSize);
            if (tableSpaceSize > 0) {
                float size = tableSpaceSize.floatValue() / 1024 / 1024;
                if (size > value) {
                    response.setLevel(level);
                    response.setMessage(desc);
                    return response;
                }
            }
        } catch (Throwable e) {
            throw e;
        } finally {
            if (parser != null) {
                Db2PluginGrpcServer.pool.releaseParser(parser);
            }
        }
        return response;
    }

    @Data
    static class Rule41Listener extends DB2ParserBaseListener {
        String tableSpaceSize = "";
        Connection connection;

        @Override
        public void enterAlterTableStatement(DB2Parser.AlterTableStatementContext ctx) {
            String schemaName = "";
            String tableName = "";
            List<DB2Parser.AlterTableOptionListContext> contexts = ctx.alterTableOptionList();
            if (CollectionUtils.isNotEmpty(contexts)) {
                for (DB2Parser.AlterTableOptionListContext s : contexts){
                    DB2Parser.ColumnAlterationContext columnAlterationContext = s.columnAlteration();
                    //  列的数据类型修改
                    if (columnAlterationContext != null) {
                        packageSpace(ctx,schemaName,tableName);
                    }
                    // 列的名称修改
                    if (s.sourceColumnName() != null || s.targetColumnName() != null){
                        packageSpace(ctx,schemaName,tableName);
                    }
                    // 列的删除
                    if (s.columnName() != null) {
                        packageSpace(ctx,schemaName,tableName);
                    }
                    // 列的添加
                    if (s.alterTableColumnDefinition() != null) {
                        packageSpace(ctx,schemaName,tableName);
                    }
                    // 列添加索引
                    DB2Parser.UniqueConstraintContext uniqueConstraintContext = s.uniqueConstraint();
                    if (uniqueConstraintContext != null) {
                        if (CollectionUtils.isNotEmpty(uniqueConstraintContext.columnName())) {
                            packageSpace(ctx,schemaName,tableName);
                        }
                    }
                    // 删除主键索引
                    if (CollectionUtils.isNotEmpty(s.DROP())) {
                        packageSpace(ctx,schemaName,tableName);
                    }
                }
            }
        }

        private void packageSpace(DB2Parser.AlterTableStatementContext ctx, String schemaName, String tableName) {
            DB2Parser.AlterTableNameContext alterTableNameContext = ctx.alterTableName();
            tableName = alterTableNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            if (alterTableNameContext.schemaName() != null) {
                schemaName = alterTableNameContext.schemaName().getText();
            }
            // 通过表名获取当前表对应的表空间名称
            String tableSpaceName = Rule41Util.getTableSpace(connection, schemaName, tableName, 1);
            if (StringUtils.isNotEmpty(tableSpaceName)) {
                // 获取表空间大小
                tableSpaceSize = Rule41Util.getTableSpace(connection, schemaName, tableSpaceName, 2);
            }
        }
    }

    static class Rule41Util {

        public static String getTableSpace(Connection connection, String schemaName, String tableName,Integer type) {
            String flag = "";
            Statement st = null;
            ResultSet rs = null;
            String querySql = "";
            try {
                if (StringUtils.isEmpty(schemaName)) {
                    schemaName = connection.getSchema();
                }
                switch (type) {
                    case 1:
                        // 获取表的空间名称
                        querySql = String.format(" SELECT TBSPACE FROM SYSCAT.TABLES WHERE  tabschema = '%s' AND tabname = '%s';",schemaName.toUpperCase(),tableName.toUpperCase());
                        st = connection.createStatement();
                        rs = st.executeQuery(querySql);
                        while (rs.next()) {
                            flag = rs.getString("TBSPACE");
                        }
                        break;
                    case 2:
                        //是否存在表空间
                        querySql = String.format("SELECT tbsp_total_size_kb from SYSIBMADM.TBSP_UTILIZATION WHERE tbsp_name = '%s';", tableName.toUpperCase());
                        st = connection.createStatement();
                        rs = st.executeQuery(querySql);
                        while (rs.next()) {
                            flag = rs.getString("tbsp_total_size_kb");
                        }
                        break;
                    default:
                        break;
                }
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                if (rs != null) {
                    try {
                        rs.close();
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
                if (st != null) {
                    try {
                        st.close();
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
            }
            return flag;
        }
    }

}
