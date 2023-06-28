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

import java.sql.Connection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 审核规则42
 *
 * @author zhsy
 * @Date 2023-05-30
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule42 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DML);
    String name = "Db2_042";
    String desc = "禁止对大表进行全表扫描";
    String annotation = "对大表进行全表扫描，会影响SQL性能。";
    String category = RuleConstant.RULE_TYPE_DML_CONVENTION;
    String level = RuleConstant.ERROR;

    @Override
    public void maintenanceParams() {
        params = new ArrayList<>();
        Param param = new Param();
        param.setKey(RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME);
        param.setValue("5");
        param.setDesc("表空间阈值默认值(单位:GB)");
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
            Rule42Listener listener = new Rule42Listener(sessionId, connection, sql);
            walker.walk(listener, parser.sqlStatement());
            List<String> list = listener.tableSpaceSize;
            if (CollectionUtils.isNotEmpty(list)) {
                for (String spaceSize : list) {
                    Integer tableSpaceSize = Integer.valueOf(spaceSize);
                    if (tableSpaceSize > 0) {
                        float size = tableSpaceSize.floatValue() / 1024 / 1024;
                        if (size > value) {
                            response.setLevel(level);
                            response.setMessage(desc);
                            return response;
                        }
                    }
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
    private static class Rule42Listener extends DB2ParserBaseListener {
        private List<String> tableSpaceSize = new ArrayList<>();
        private String sessionId;
        Connection connection;
        String query = "";

        public Rule42Listener(String sessionId, Connection connection, String query) {
            this.sessionId = sessionId;
            this.connection = connection;
            this.query = query;
        }

        @Override
        public void enterTableReference(DB2Parser.TableReferenceContext ctx) {
            String schemaName = "";
            String tableName = "";
            DB2Parser.TableNameContext tableNameContext = ctx.singleTableReference().tableName();
            tableName = tableNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            if (tableNameContext.schemaName() != null) {
                schemaName = tableNameContext.schemaName().getText();
            }
            boolean result = isFullTableScan(sessionId, connection, query);
            computerTableSpaceSize(schemaName, tableName, result);
        }

        @Override
        public void enterInsertStatement(DB2Parser.InsertStatementContext ctx) {
            String schemaName = "";
            String tableName;
            DB2Parser.TableNameContext tableNameContext = ctx.tableName();
            tableName = tableNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            if (tableNameContext.schemaName() != null) {
                schemaName = tableNameContext.schemaName().getText();
            }
            boolean result = isFullTableScan(sessionId, connection, query);
            computerTableSpaceSize(schemaName, tableName, result);
        }

        @Override
        public void enterUpdateStatement(DB2Parser.UpdateStatementContext ctx) {
            String schemaName = "";
            DB2Parser.TableNameContext tableNameContext = ctx.searchedUpdate().tableName();
            String tableName = tableNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            if (tableNameContext.schemaName() != null) {
                schemaName = tableNameContext.schemaName().getText();
            }
            boolean result = isFullTableScan(sessionId, connection, query);
            computerTableSpaceSize(schemaName, tableName, result);
        }

        @Override
        public void enterDeleteStatement(DB2Parser.DeleteStatementContext ctx) {
            String schemaName = "";
            DB2Parser.TableNameContext tableNameContext = ctx.searchedDelete().tableName();
            String tableName = tableNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            if (tableNameContext.schemaName() != null) {
                schemaName = tableNameContext.schemaName().getText();
            }
            boolean result = isFullTableScan(sessionId, connection, query);
            computerTableSpaceSize(schemaName, tableName, result);
        }

        /**
         * 是否全表扫描
         *
         * @param sessionId 会话id
         * @param connection 数据库连接
         * @param query      sql
         * @return true：是全表；false：不是全表
         */
        private boolean isFullTableScan(String sessionId, Connection connection, String query) {
            String userSchema = Db2PluginGrpcServer.sessionMap.get(sessionId).getUserSchema();
            return Db2Util.isFullTableScanByExplain(connection, userSchema, query);
        }

        /**
         * 计算表空间大小
         *
         * @param schemaName schema
         * @param tableName  表名
         * @param result     是否执行计划
         */
        private void computerTableSpaceSize(String schemaName, String tableName, boolean result) {
            if (result) {
                // 通过表名获取当前表对应的表空间名称
                String tableSpaceName = Db2Util.getTableSpace(connection, schemaName, tableName, 1);
                if (StringUtils.isNotEmpty(tableSpaceName)) {
                    // 获取表空间大小
                    String tableSpace = Db2Util.getTableSpace(connection, schemaName, tableSpaceName, 2);
                    tableSpaceSize.add(tableSpace);
                }
            }
        }
    }
}
