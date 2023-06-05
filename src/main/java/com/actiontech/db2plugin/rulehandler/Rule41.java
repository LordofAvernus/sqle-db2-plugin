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
import com.actiontech.db2plugin.util.Db2Util;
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
 * @Date 2023-05-30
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
    String category = RuleConstant.RULE_TYPE_DDL_CONVENTION;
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
        DB2Parser parser = null;
        try {
            Float value = CommonUtil.getRuleFloatValue(params, RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME, 5);
            parser = Db2PluginGrpcServer.pool.borrowParser(sql, 5, TimeUnit.SECONDS);
            ParseTreeWalker walker = new ParseTreeWalker();
            Rule41Listener listener = new Rule41Listener(connection);
            walker.walk(listener, parser.sqlStatement());
            int tableSpaceSize = Integer.valueOf(listener.tableSpaceSize);
            if (tableSpaceSize > 0) {
                float size = (float)tableSpaceSize / 1024 / 1024;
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
    private static class Rule41Listener extends DB2ParserBaseListener {
        String tableSpaceSize = "";
        Connection connection;

        public Rule41Listener(Connection connection) {
            this.connection = connection;
        }

        @Override
        public void enterAlterTableStatement(DB2Parser.AlterTableStatementContext ctx) {
            String schemaName = "";
            List<DB2Parser.AlterTableOptionListContext> contexts = ctx.alterTableOptionList();
            if (CollectionUtils.isEmpty(contexts)) {
                return;
            }
            for (DB2Parser.AlterTableOptionListContext context : contexts) {
                DB2Parser.ColumnAlterationContext columnAlterationContext = context.columnAlteration();
                //  列的数据类型修改
                if (columnAlterationContext != null) {
                    packageSpace(ctx, schemaName);
                }
                // 列的名称修改
                if (context.sourceColumnName() != null || context.targetColumnName() != null) {
                    packageSpace(ctx, schemaName);
                }
                // 列的删除
                if (context.columnName() != null) {
                    packageSpace(ctx, schemaName);
                }
                // 列的添加
                if (context.alterTableColumnDefinition() != null) {
                    packageSpace(ctx, schemaName);
                }
                // 列添加索引
                DB2Parser.UniqueConstraintContext uniqueConstraintContext = context.uniqueConstraint();
                if (uniqueConstraintContext != null) {
                    if (CollectionUtils.isNotEmpty(uniqueConstraintContext.columnName())) {
                        packageSpace(ctx, schemaName);
                    }
                }
                // 删除主键索引
                if (CollectionUtils.isNotEmpty(context.DROP())) {
                    packageSpace(ctx, schemaName);
                }
            }
        }

        private void packageSpace(DB2Parser.AlterTableStatementContext ctx, String schemaName) {
            DB2Parser.AlterTableNameContext alterTableNameContext = ctx.alterTableName();
            String tableName = alterTableNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            if (alterTableNameContext.schemaName() != null) {
                schemaName = alterTableNameContext.schemaName().getText();
            }
            // 通过表名获取当前表对应的表空间名称
            String tableSpaceName = Db2Util.getTableSpace(connection, schemaName, tableName, 1);
            if (StringUtils.isNotEmpty(tableSpaceName)) {
                // 获取表空间大小
                tableSpaceSize = Db2Util.getTableSpace(connection, schemaName, tableSpaceName, 2);
            }
        }
    }
}
