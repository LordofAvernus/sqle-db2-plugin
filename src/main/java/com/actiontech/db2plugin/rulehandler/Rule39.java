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

import java.sql.Connection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 审核规则39
 *
 * @author zhsy
 * @Date 2023-05-29
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule39 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);
    String name = "Db2_039";
    String desc = "表字段过多";
    String annotation = "过度的宽表，会造成数据的大量冗余，后期对性能影响很大，默认值：100";
    String category = RuleConstant.RULE_TYPE_DDL_CONVENTION;
    String level = RuleConstant.WARN;

    @Override
    public void maintenanceParams() {
        params = new ArrayList<>();
        Param param = new Param();
        param.setKey(RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME);
        param.setValue("100");
        param.setDesc("可配置最大表字段数");
        param.setType(RuleConstant.PARAM_TYPE_INT);
        params.add(param);
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        DB2Parser parser = null;
        try {
            int maxCount = CommonUtil.getRuleValue(params, RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME, 100);
            parser = Db2PluginGrpcServer.pool.borrowParser(sql, 5, TimeUnit.SECONDS);
            ParseTreeWalker walker = new ParseTreeWalker();
            Rule39Listener listener = new Rule39Listener(connection, sessionId);
            walker.walk(listener, parser.sqlStatement());
            if (listener.fieldCount > maxCount) {
                response.setLevel(level);
                response.setMessage(desc);
                return response;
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
    static class Rule39Listener extends DB2ParserBaseListener {
        Integer fieldCount = 0;
        Connection connection;
        String sessionId;

        public Rule39Listener(Connection connection, String sessionId) {
            this.connection = connection;
            this.sessionId = sessionId;
        }

        @Override
        public void enterCreateTableStatement(DB2Parser.CreateTableStatementContext ctx) {
            List<DB2Parser.CreateTableColumnDefinitionContext> tableColumnDefinition = ctx.createTableColumnDefinition();
            if (CollectionUtils.isNotEmpty(tableColumnDefinition)) {
                fieldCount = tableColumnDefinition.size();
            }
        }

        @Override
        public void enterAlterTableStatement(DB2Parser.AlterTableStatementContext ctx) {
            Integer count = 0;
            List<DB2Parser.AlterTableOptionListContext> contexts = ctx.alterTableOptionList();
            if (CollectionUtils.isNotEmpty(contexts)) {
                // 过来掉非新增列的sql
                contexts = contexts.stream().filter(q -> q.ADD() != null).collect(Collectors.toList());
                for (DB2Parser.AlterTableOptionListContext s : contexts) {
                    DB2Parser.AlterTableColumnDefinitionContext alterTableColumnDefinitionContext
                            = s.alterTableColumnDefinition();
                    if (alterTableColumnDefinitionContext != null) {
                        if (alterTableColumnDefinitionContext.columnName() != null) {
                            fieldCount++;
                            count = columnCount(ctx);
                        }
                    }
                }
            }
            fieldCount = count + fieldCount;
        }

        private int columnCount(DB2Parser.AlterTableStatementContext ctx) {
            String schemaName = "";
            String tableName;
            int count;
            DB2Parser.AlterTableNameContext alterTableNameContext = ctx.alterTableName();
            tableName = alterTableNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            if (alterTableNameContext.schemaName() != null) {
                schemaName = alterTableNameContext.schemaName().getText();
            }
            // 统计当前表在数据库存在存在多少列
            count = Db2Util.getColumnCount(this.sessionId, connection, schemaName, tableName);
            return count;
        }
    }
}
