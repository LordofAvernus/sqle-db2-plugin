package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseListener;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.ParserTypeEnum;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import com.actiontech.db2plugin.util.Db2Util;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.tree.ParseTreeWalker;

import java.sql.Connection;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 审核规则60
 *
 * @author zhsy
 * @Date 2023-05-24
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule60 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);
    String name = "Db2_060";
    String desc = "对象名称已被占用";
    String annotation = "创建对象时，使用已存在的对象名称会使创建失败";
    String category = RuleConstant.RULE_TYPE_DDL_CONVENTION;
    String level = RuleConstant.ERROR;

    @Override
    public void maintenanceParams() {
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        DB2Parser parser = null;
        try {
            parser = Db2PluginGrpcServer.pool.borrowParser(sql, 5, TimeUnit.SECONDS);
            ParseTreeWalker walker = new ParseTreeWalker();
            RuleListener listener = new RuleListener();
            listener.connection = connection;
            walker.walk(listener, parser.sqlStatement());
            boolean flag = listener.flag;
            if (flag) {
                return new Response(level, desc);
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
    static class RuleListener extends DB2ParserBaseListener {

        boolean flag = false;

        Connection connection;


        @Override
        public void enterCreateTableStatement(DB2Parser.CreateTableStatementContext ctx) {
            List<DB2Parser.TableNameContext> list = ctx.tableName();
            for (DB2Parser.TableNameContext tabName : list) {
                String schemaName = "";
                String tableName = "";
                if (tabName.schemaName() != null) {
                    schemaName = tabName.schemaName().getText();
                }
                tableName = tabName.identifier().sqlidentifier().SQLIDENTIFIER().getText();
                flag = Db2Util.getFlag(connection, schemaName, tableName, 1);
            }
        }

        @Override
        public void enterCreateViewStatement(DB2Parser.CreateViewStatementContext ctx) {
            DB2Parser.ViewNameContext viewNameContext = ctx.viewName();
            String schemaName = "";
            String tableName = "";
            if (viewNameContext.schemaName() != null) {
                schemaName = viewNameContext.schemaName().getText();
            }
            tableName = viewNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            flag = Db2Util.getFlag(connection, schemaName, tableName, 2);
        }

        @Override
        public void enterCreateIndexStatement(DB2Parser.CreateIndexStatementContext ctx) {
            DB2Parser.TableNameContext tableNameContext = ctx.tableName();
            DB2Parser.IndexNameContext indexNameContext = ctx.indexName();
            String schemaName = "";
            String tableName = "";
            if (tableNameContext.schemaName() != null) {
                schemaName = tableNameContext.schemaName().getText();
            }
            tableName = indexNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            flag = Db2Util.getFlag(connection, schemaName, tableName, 3);
        }

        @Override
        public void enterCreateSequenceStatement(DB2Parser.CreateSequenceStatementContext ctx) {
            DB2Parser.SequenceNameContext sequenceNameContext = ctx.sequenceName();
            String schemaName = "";
            String tableName = "";
            if (sequenceNameContext.schemaName() != null) {
                schemaName = sequenceNameContext.schemaName().getText();
            }
            tableName = sequenceNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            flag = Db2Util.getFlag(connection, schemaName, tableName, 4);
        }

        @Override
        public void enterCreateTriggerStatement(DB2Parser.CreateTriggerStatementContext ctx) {
            DB2Parser.TriggerNameContext triggerNameContext = ctx.triggerName();
            String schemaName = "";
            String tableName = "";
            tableName = triggerNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            flag = Db2Util.getFlag(connection, schemaName, tableName, 5);
        }

        @Override
        public void enterCreateFunctionStatement(DB2Parser.CreateFunctionStatementContext ctx) {
            String schemaName = "";
            String tableName = "";
            if (ctx.createFunctionStatementSqlTable() != null) {
                if (ctx.createFunctionStatementSqlTable().functionName().schemaName() != null) {
                    schemaName = ctx.createFunctionStatementSqlTable().functionName().schemaName().getText();
                }
                tableName = ctx.createFunctionStatementSqlTable().functionName().identifier().sqlidentifier().SQLIDENTIFIER().getText();
            }
            if (ctx.createFunctionStatementSourced() != null) {
                if (ctx.createFunctionStatementSourced().functionName().schemaName() != null) {
                    schemaName = ctx.createFunctionStatementSourced().functionName().schemaName().getText();
                }
                tableName = ctx.createFunctionStatementSourced().functionName().identifier().sqlidentifier().SQLIDENTIFIER().getText();
            }
            if (ctx.createFunctionStatementExternalScalar() != null) {
                if (ctx.createFunctionStatementExternalScalar().functionName().schemaName() != null) {
                    schemaName = ctx.createFunctionStatementExternalScalar().functionName().schemaName().getText();
                }
                tableName = ctx.createFunctionStatementExternalScalar().functionName().identifier().sqlidentifier().SQLIDENTIFIER().getText();
            }
            if (ctx.createFunctionStatementExternalTable() != null) {
                if (ctx.createFunctionStatementExternalTable().functionName().schemaName() != null) {
                    schemaName = ctx.createFunctionStatementExternalTable().functionName().schemaName().getText();
                }
                tableName = ctx.createFunctionStatementExternalTable().functionName().identifier().sqlidentifier().SQLIDENTIFIER().getText();
            }
            if (ctx.createFunctionStatementInlineSqlScalar() != null) {
                if (ctx.createFunctionStatementInlineSqlScalar().functionName().schemaName() != null) {
                    schemaName = ctx.createFunctionStatementInlineSqlScalar().functionName().schemaName().getText();
                }
                tableName = ctx.createFunctionStatementInlineSqlScalar().functionName().identifier().sqlidentifier().SQLIDENTIFIER().getText();
            }
            if (ctx.createFunctionStatementCompiledSqlScalar() != null) {
                if (ctx.createFunctionStatementCompiledSqlScalar().functionName().schemaName() != null) {
                    schemaName = ctx.createFunctionStatementCompiledSqlScalar().functionName().schemaName().getText();
                }
                tableName = ctx.createFunctionStatementCompiledSqlScalar().functionName().identifier().sqlidentifier().SQLIDENTIFIER().getText();
            }
            flag = Db2Util.getFlag(connection, schemaName, tableName, 6);
        }

        @Override
        public void enterCreateDatabaseStatement(DB2Parser.CreateDatabaseStatementContext ctx) {
            DB2Parser.DatabaseNameContext databaseNameContext = ctx.databaseName();
            String schemaName = "";
            String tableName = "";
            tableName = databaseNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            flag = Db2Util.getFlag(connection, schemaName, tableName, 7);
        }

        @Override
        public void enterCreateProcedureSQLPLStatement(DB2Parser.CreateProcedureSQLPLStatementContext ctx) {
            String schemaName = "";
            String tableName = "";
            DB2Parser.ProcedureNameContext procedureNameContext = ctx.procedureName();
            if (procedureNameContext.schemaName() != null) {
                schemaName = procedureNameContext.schemaName().getText();
            }
            tableName = procedureNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            flag = Db2Util.getFlag(connection, schemaName, tableName, 8);
        }

        @Override
        public void enterCreateTablespaceStatement(DB2Parser.CreateTablespaceStatementContext ctx) {
            String schemaName = "";
            String tableName = "";
            DB2Parser.TablespaceNameContext tablespaceNameContext = ctx.tablespaceName();
            tableName = tablespaceNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            flag = Db2Util.getFlag(connection, schemaName, tableName, 9);
        }
    }
}
