package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseListener;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.ParserTypeEnum;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.tree.ParseTreeWalker;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 审核规则50
 *
 * @author zhsy
 * @Date 2023-05-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule50 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);
    String name = "Db2_050";
    String desc = "对象命名不建议大小写字母混合";
    String annotation = "数据库对象命名规范，不推荐采用大小写混用的形式建议词语之间使用下划线连接，提高代码可读性";
    String category = RuleConstant.RULE_TYPE_NAMING_CONVENTION;
    String level = RuleConstant.NOTICE;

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

        @Override
        public void enterCreateTableStatement(DB2Parser.CreateTableStatementContext ctx) {
            List<DB2Parser.TableNameContext> tableNameContexts = ctx.tableName();
            for (DB2Parser.TableNameContext nameContext : tableNameContexts) {
                String name = nameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
                if (!(name.equals(name.toUpperCase()) || name.equals(name.toLowerCase()))) {
                    flag = true;
                }
            }
        }

        @Override
        public void enterCreateViewStatement(DB2Parser.CreateViewStatementContext ctx) {
            DB2Parser.ViewNameContext viewNameContext = ctx.viewName();
            String name = viewNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            if (!(name.equals(name.toUpperCase()) || name.equals(name.toLowerCase()))) {
                flag = true;
            }
        }

        @Override
        public void enterCreateIndexStatement(DB2Parser.CreateIndexStatementContext ctx) {
            DB2Parser.IndexNameContext indexNameContext = ctx.indexName();
            String name = indexNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            if (!(name.equals(name.toUpperCase()) || name.equals(name.toLowerCase()))) {
                flag = true;
            }
        }

        @Override
        public void enterCreateSequenceStatement(DB2Parser.CreateSequenceStatementContext ctx) {
            DB2Parser.SequenceNameContext sequenceNameContext = ctx.sequenceName();
            String name = sequenceNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            if (!(name.equals(name.toUpperCase()) || name.equals(name.toLowerCase()))) {
                flag = true;
            }
        }

        @Override
        public void enterCreateTriggerStatement(DB2Parser.CreateTriggerStatementContext ctx) {
            DB2Parser.TriggerNameContext triggerNameContext = ctx.triggerName();
            String name = triggerNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            if (!(name.equals(name.toUpperCase()) || name.equals(name.toLowerCase()))) {
                flag = true;
            }
        }

        @Override
        public void enterCreateFunctionStatement(DB2Parser.CreateFunctionStatementContext ctx) {
            String name = "";
            if (ctx.createFunctionStatementSqlTable() != null) {
                name = ctx.createFunctionStatementSqlTable().functionName().identifier().sqlidentifier().SQLIDENTIFIER().getText();
            }
            if (ctx.createFunctionStatementSourced() != null) {
                name = ctx.createFunctionStatementSourced().functionName().identifier().sqlidentifier().SQLIDENTIFIER().getText();
            }
            if (ctx.createFunctionStatementExternalScalar() != null) {
                name = ctx.createFunctionStatementExternalScalar().functionName().identifier().sqlidentifier().SQLIDENTIFIER().getText();
            }
            if (ctx.createFunctionStatementExternalTable() != null) {
                name = ctx.createFunctionStatementExternalTable().functionName().identifier().sqlidentifier().SQLIDENTIFIER().getText();
            }
            if (ctx.createFunctionStatementInlineSqlScalar() != null) {
                name = ctx.createFunctionStatementInlineSqlScalar().functionName().identifier().sqlidentifier().SQLIDENTIFIER().getText();
            }
            if (ctx.createFunctionStatementCompiledSqlScalar() != null) {
                name = ctx.createFunctionStatementCompiledSqlScalar().functionName().identifier().sqlidentifier().SQLIDENTIFIER().getText();
            }
            if (!(name.equals(name.toUpperCase()) || name.equals(name.toLowerCase()))) {
                flag = true;
            }
        }

        @Override
        public void enterCreateDatabaseStatement(DB2Parser.CreateDatabaseStatementContext ctx) {
            DB2Parser.DatabaseNameContext databaseNameContext = ctx.databaseName();
            String name = databaseNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            if (!(name.equals(name.toUpperCase()) || name.equals(name.toLowerCase()))) {
                flag = true;
            }
        }

        @Override
        public void enterCreateProcedureSQLPLStatement(DB2Parser.CreateProcedureSQLPLStatementContext ctx) {
            DB2Parser.ProcedureNameContext procedureNameContext = ctx.procedureName();
            String name = procedureNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            if (!(name.equals(name.toUpperCase()) || name.equals(name.toLowerCase()))) {
                flag = true;
            }
        }

        @Override
        public void enterCreateTablespaceStatement(DB2Parser.CreateTablespaceStatementContext ctx) {
            DB2Parser.TablespaceNameContext tablespaceNameContext = ctx.tablespaceName();
            String name = tablespaceNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            if (!(name.equals(name.toUpperCase()) || name.equals(name.toLowerCase()))) {
                flag = true;
            }
        }
    }
}
