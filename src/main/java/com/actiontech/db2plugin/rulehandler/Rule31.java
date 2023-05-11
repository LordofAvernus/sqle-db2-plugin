package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.antlr4.DB2Lexer;
import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseListener;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.ParserTypeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 审核规则31
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule31 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);

    String name = "Db2_031";
    String desc = "在SQL中使用悲观锁";
    String annotation = "禁止使用select ... for update，因为这种语句会在事务提交前对表进行锁定，其他事务无法访问该表，从而可能导致其他事务无法执行。";
    String category = RuleConstant.RULE_TYPE_DML_CONVENTION;
    String level = RuleConstant.ERROR;

    @Override
    public void maintenanceParams() {
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        List<String> parseTree = AuthorityConstraintListener.authorityRule(sql);
        if (CollectionUtils.isNotEmpty(parseTree)) {
            for (String x : parseTree) {
                if (StringUtils.isNotEmpty(x)) {
                    if (x.toLowerCase().contains(RuleConstant.FOR_UPDATE)) {
                        response.setLevel(level);
                        response.setMessage(desc);
                        return response;
                    }
                }
            }
        }
        return response;
    }

    @Data
    static class AuthorityConstraintListener extends DB2ParserBaseListener {

        private List<String> parseTree;

        public static List<String> authorityRule(String sql) {
            CharStream input = CharStreams.fromString(sql);
            DB2Lexer lexer = new DB2Lexer(input);
            CommonTokenStream tokens = new CommonTokenStream(lexer);
            DB2Parser parser = new DB2Parser(tokens);
            ParseTreeWalker walker = new ParseTreeWalker();
            AuthorityConstraintListener listener = new AuthorityConstraintListener();
            walker.walk(listener, parser.sqlStatement());
            return listener.getParseTree();
        }

        @Override
        public void enterSqlStatement(DB2Parser.SqlStatementContext ctx) {
            List<ParseTree> children = ctx.children;
            List<String> list = new ArrayList<>();
            children.stream().forEach(x -> {
                list.add(x.getText());
            });
            parseTree = list;
        }
    }
}
