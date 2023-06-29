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


/**
 * 审核规则45
 *
 * @author zhsy
 * @Date 2023-05-29
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule45 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);
    String name = "Db2_045";
    String desc = "表索引个数建议不超过阈值";
    String annotation = "在表上建立的每个索引都会增加存储开销，索引对于插入、删除、更新操作也会增加处理上的开销，太多与不充分、不正确的索引对性能都毫无益处；具体规则阈值可以根据业务需求调整，默认值：5";
    String category = RuleConstant.RULE_TYPE_INDEXING_CONVENTION;
    String level = RuleConstant.NOTICE;

    @Override
    public void maintenanceParams() {
        params = new ArrayList<>();
        Param param = new Param();
        param.setKey(RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME);
        param.setValue("5");
        param.setDesc("可配置阈值");
        param.setType(RuleConstant.PARAM_TYPE_INT);
        params.add(param);
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        Integer maxIndex = CommonUtil.getRuleValue(params, RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME, 5);
        DB2Parser parser = null;
        try {
            parser = Db2PluginGrpcServer.pool.borrowParser(sql, 5, TimeUnit.SECONDS);
            ParseTreeWalker walker = new ParseTreeWalker();
            Rule45Listener listener = new Rule45Listener(connection, sessionId);
            walker.walk(listener, parser.sqlStatement());
            if (listener.indexCount > maxIndex) {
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
    static class Rule45Listener extends DB2ParserBaseListener {
        Integer indexCount = 0;
        Connection connection;
        String sessionId;

        public Rule45Listener(Connection connection, String sessionId) {
            this.connection = connection;
            this.sessionId = sessionId;
        }

        @Override
        public void enterCreateTableStatement(DB2Parser.CreateTableStatementContext ctx) {
            List<DB2Parser.UniqueConstraintContext> uniqueConstraintContexts = ctx.uniqueConstraint();
            if (CollectionUtils.isNotEmpty(uniqueConstraintContexts)) {
                uniqueConstraintContexts.forEach(s -> {
                    indexCount = s.columnName().size();
                });
            }
            List<DB2Parser.CreateTableColumnDefinitionContext> tableColumnDefinition = ctx.createTableColumnDefinition();
            if (CollectionUtils.isNotEmpty(tableColumnDefinition)) {
                tableColumnDefinition.forEach(s -> {
                    DB2Parser.CreateTableColumnConstraintContext tableColumnConstraint = s.createTableColumnConstraint();
                    if (tableColumnConstraint != null && tableColumnConstraint.UNIQUE() != null) {
                        if (s.columnName() != null) {
                            indexCount++;
                        }
                    }
                });
            }

            List<DB2Parser.ReferentialConstraintContext> referentialConstraintContexts = ctx.referentialConstraint();
            if (CollectionUtils.isNotEmpty(referentialConstraintContexts)) {
                referentialConstraintContexts.forEach(s -> {
                    List<DB2Parser.ColumnNameContext> columnNameContexts = s.columnName();
                    if (CollectionUtils.isNotEmpty(columnNameContexts) && columnNameContexts.size() > 1) {
                        indexCount = columnNameContexts.size();
                    } else {
                        indexCount++;
                    }
                });
            }
        }

        @Override
        public void enterAlterTableStatement(DB2Parser.AlterTableStatementContext ctx) {
            Integer count = 0;
            List<DB2Parser.AlterTableOptionListContext> contexts = ctx.alterTableOptionList();
            if (CollectionUtils.isNotEmpty(contexts)) {
                for (DB2Parser.AlterTableOptionListContext context : contexts) {
                    // 只处理add和alter的sql
                    if (context.ADD() == null && context.ALTER() == null) {
                        continue;
                    }
                    DB2Parser.ReferentialConstraintContext referentialConstraintContext = context.referentialConstraint();
                    if (referentialConstraintContext != null) {
                        indexCount = referentialConstraintContext.columnName().size();
                        count = indexCount(ctx);
                    }
                    DB2Parser.UniqueConstraintContext uniqueConstraintContext = context.uniqueConstraint();
                    if (uniqueConstraintContext != null) {
                        indexCount = uniqueConstraintContext.columnName().size();
                        count = indexCount(ctx);
                    }
                }
                indexCount = count + indexCount;
            }
        }

        @Override
        public void enterCreateIndexStatement(DB2Parser.CreateIndexStatementContext ctx) {
            int count;
            DB2Parser.TableNameContext tableNameContext = ctx.tableName();
            String schemaName = "";
            String tableName = "";
            if (tableNameContext.schemaName() != null) {
                schemaName = tableNameContext.schemaName().getText();
            }
            tableName = tableNameContext.identifier().getText();
            count = Db2Util.getIndexCount(this.sessionId, connection, schemaName, tableName);
            indexCount = count + 1;
        }

        private int indexCount(DB2Parser.AlterTableStatementContext ctx) {
            String schemaName = "";
            String tableName;
            int count;
            DB2Parser.AlterTableNameContext alterTableNameContext = ctx.alterTableName();
            tableName = alterTableNameContext.identifier().getText();
            if (alterTableNameContext.schemaName() != null) {
                schemaName = alterTableNameContext.schemaName().getText();
            }
            count = Db2Util.getIndexCount(this.sessionId, connection, schemaName, tableName);
            return count;
        }
    }
}
