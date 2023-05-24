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
 * 审核规则35
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule44 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);
    String name = "Db2_044";
    String desc = "禁止使用存储过程";
    String annotation = "存储过程在一定程度上会使程序难以调试和拓展，各种数据库的存储过程语法相差很大，给将来的数据库移植带来很大的困难，且会极大的增加出现BUG的概率";
    String category = RuleConstant.RULE_TYPE_USAGE_SUGGESTION;
    String level = RuleConstant.ERROR;

    @Override
    public void maintenanceParams() {
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        DB2Parser parser = null;
        try {
            parser = Db2PluginGrpcServer.pool.borrowParser(sql, 5, TimeUnit.SECONDS);
            ParseTreeWalker walker = new ParseTreeWalker();
            Rule44Listener listener = new Rule44Listener();
            walker.walk(listener, parser.sqlStatement());
            if (listener.result){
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
    static class Rule44Listener extends DB2ParserBaseListener {
        boolean result = false;
        @Override
        public void enterCreateProcedureSQLPLStatement(DB2Parser.CreateProcedureSQLPLStatementContext ctx) {
            if (ctx.PROCEDURE() != null){
                result = true;
            }
        }
        @Override
        public void enterAlterProcedureSQLPLStatement(DB2Parser.AlterProcedureSQLPLStatementContext ctx) {
            if (ctx.PROCEDURE() != null) {
                result = true;
            }
        }

        @Override
        public void enterDropProcedureClause(DB2Parser.DropProcedureClauseContext ctx) {
            if (ctx.PROCEDURE() != null){
                result = true;
            }
        }
    }

}
