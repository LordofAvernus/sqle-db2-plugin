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
 * 审核规则59
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule59 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL, SqlTypeEnum.DCL, SqlTypeEnum.DML);
    String name = "Db2_059";
    String desc = "禁止使用自定义函数";
    String annotation = "自定义函数，维护成本较高";
    String category = RuleConstant.RULE_TYPE_USAGE_SUGGESTION;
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
        public void enterCreateFunctionStatement(DB2Parser.CreateFunctionStatementContext ctx) {
            flag = true;
        }

        @Override
        public void enterAlterFunctionStatement(DB2Parser.AlterFunctionStatementContext ctx) {
            String schemaName = "";
            String functionName = "";
            DB2Parser.AlterFunctionStatementExternalContext externalContext = ctx.alterFunctionStatementExternal();
            if (externalContext != null && externalContext.functionDesignator1() != null) {
                DB2Parser.FunctionNameContext functionContext = externalContext.functionDesignator1().functionName();
                if (functionContext.identifier() != null) {
                    functionName = functionContext.identifier().getText();
                }
                boolean function = Db2Util.getFunction(connection, schemaName, functionName);
                if (!function) {
                    flag = true;
                }
            }
        }

        @Override
        public void enterDropFunctionClause(DB2Parser.DropFunctionClauseContext ctx) {
            String schemaName = "";
            String functionName = "";
            DB2Parser.FunctionNameContext functionNameContext = ctx.functionName();
            if (functionNameContext != null) {
                if (functionNameContext.schemaName() != null) {
                    schemaName = functionNameContext.schemaName().getText();
                }
                if (functionNameContext.identifier() != null) {
                    functionName = functionNameContext.identifier().getText();
                }
                boolean function = Db2Util.getFunction(connection, schemaName, functionName);
                if (!function) {
                    flag = true;
                }
            }
        }

        @Override
        public void enterExternalFunctionInvocation(DB2Parser.ExternalFunctionInvocationContext ctx) {
            String schemaName = "";
            String functionName = "";
            DB2Parser.SqlidentifierContext sqlidentifier = ctx.sqlidentifier();
            if (sqlidentifier != null) {
                functionName = sqlidentifier.getText();
            }
            boolean function = Db2Util.getFunction(connection, schemaName, functionName);
            if (!function) {
                flag = true;
            }
        }

        @Override
        public void enterAggregateFunctionInvocation(DB2Parser.AggregateFunctionInvocationContext ctx) {
            String schemaName = "";
            String functionName = "";
            DB2Parser.AggregateFunctionContext aggregateFunction = ctx.aggregateFunction();
            if (aggregateFunction != null) {
                functionName = aggregateFunction.getText();
            }
            boolean function = Db2Util.getFunction(connection, schemaName, functionName);
            if (!function) {
                flag = true;
            }

        }
    }
}
