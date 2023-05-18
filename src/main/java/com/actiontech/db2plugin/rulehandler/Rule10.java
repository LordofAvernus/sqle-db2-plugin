package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.antlr4.DB2Lexer;
import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseListener;
import com.actiontech.db2plugin.bean.Param;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.ParserTypeEnum;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 审核规则10
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule10 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL, SqlTypeEnum.DML, SqlTypeEnum.DCL);
    String name = "Db2_010";
    String desc = "单条SQL不建议过长";
    String annotation = "过长的sql可读性较差，难以维护，且容易引发性能问题，默认长度：1024";
    String category = RuleConstant.RULE_TYPE_USAGE_SUGGESTION;
    String level = RuleConstant.WARN;


    @Override
    public void maintenanceParams() {
        params = new ArrayList<>();
        Param param = new Param();
        param.setKey(RuleConstant.CONSTANT_SQL_LENGTH);
        param.setValue("1024");
        param.setDesc("SQL长度");
        param.setType(RuleConstant.PARAM_TYPE_INT);
        params.add(param);
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        // 获取目标值
        int targetSqlLength = Integer.parseInt(params.stream()
                .filter(x -> RuleConstant.CONSTANT_SQL_LENGTH.equals(x.getKey()))
                .collect(Collectors.toList()).get(0).getValue());
        DB2Parser parser = null;
        try {
            parser = Db2PluginGrpcServer.pool.borrowParser(sql, 5, TimeUnit.SECONDS);
            ParseTreeWalker walker = new ParseTreeWalker();
            SqlLengthListener listener = new SqlLengthListener();
            walker.walk(listener, parser.sqlStatement());
            if (listener.sqlLength > targetSqlLength) {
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
    private static class SqlLengthListener extends DB2ParserBaseListener {
        private int sqlLength;

        @Override
        public void enterSqlStatement(DB2Parser.SqlStatementContext ctx) {
            int start = ctx.start.getStartIndex();
            int stop = ctx.stop.getStopIndex();
            sqlLength += (stop - start + 1);
        }
    }
}
