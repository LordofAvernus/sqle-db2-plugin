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
import org.apache.commons.collections4.CollectionUtils;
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
public class Rule40 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DML);
    String name = "Db2_040";
    String desc = "避免使用IN (NULL)或者NOT IN (NULL)";
    String annotation = "查询条件永远非真，这将导致查询无匹配到的结果";
    String category = RuleConstant.RULE_TYPE_DDL_CONVENTION;
    String level = RuleConstant.WARN;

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
            Rule40Listener listener = new Rule40Listener();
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
    static class Rule40Listener extends DB2ParserBaseListener {
        boolean result = false;

        @Override
        public void enterInPredicate(DB2Parser.InPredicateContext ctx) {
            if (ctx.IN() != null) {
                List<DB2Parser.ExpressionContext> expression = ctx.expression();
                if (CollectionUtils.isNotEmpty(expression)) {
                    expression.forEach(s ->{
                        if (s.getText().toUpperCase().equals(RuleConstant.NULL)) {
                            result = true;
                        }
                    });
                }
            }
            if (ctx.NOT() != null && ctx.IN() != null ) {
                List<DB2Parser.ExpressionContext> expression = ctx.expression();
                if (CollectionUtils.isNotEmpty(expression)) {
                    expression.forEach(s ->{
                        if (s.getText().toUpperCase().equals(RuleConstant.NULL)) {
                            result = true;
                        }
                    });
                }
            }
        }
    }

}
