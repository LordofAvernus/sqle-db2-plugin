package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.antlr4.DB2Lexer;
import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseListener;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.apache.commons.collections4.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 审核规则1
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule1 extends AbstractRuleHandler {
    String name = "Db2_001";
    String desc = "避免查询所有的列";
    String annotation = "当表结构变更时，使用*通配符选择所有列将导致查询行为会发生更改，与业务期望不符，同时select * 中的无用字段会带来不必要的磁盘I/O，以及网络开销";
    String category = RuleConstant.RULE_TYPE_DQL_CONVENTION;
    String level = RuleConstant.ERROR;

    @Override
    public void maintenanceParams() {
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        List<String> parseTree = AuthorityConstraintListener.authorityRule(sql);
        if (CollectionUtils.isNotEmpty(parseTree)) {
            for (String colname : parseTree) {
                if (RuleConstant.ASTERISK.equals(colname) || colname.toLowerCase().contains(RuleConstant.SELECT_ALL)) {
                    response.setLevel(level);
                    response.setMessage(desc);
                    return response;
                }
            }
        }
        return response;
    }

    @Data
    static class AuthorityConstraintListener extends DB2ParserBaseListener {
        private List<String> parseTree = new ArrayList<>();

        public static List<String> authorityRule(String sql) {
            CharStream input = CharStreams.fromString(sql);
            DB2Lexer lexer = new DB2Lexer(input);
            CommonTokenStream tokens = new CommonTokenStream(lexer);
            DB2Parser parser = new DB2Parser(tokens);
            ParseTreeWalker walker = new ParseTreeWalker();
            AuthorityConstraintListener listener = new AuthorityConstraintListener();
            //walker.walk(listener, parser.createTriggerStatement());
            walker.walk(listener, parser.sqlStatement());
            return listener.getParseTree();
        }

        @Override
        public void enterSelectColumns(DB2Parser.SelectColumnsContext ctx) {
            List<ParseTree> list = ctx.children;
            list.stream().forEach(x -> {
                parseTree.add(x.getText());
            });
        }

        @Override
        public void enterSelectStatement(DB2Parser.SelectStatementContext ctx) {
            List<ParseTree> list = ctx.children;
            list.stream().forEach(x -> {
                parseTree.add(x.getText());
            });
        }

        @Override
        public void enterSqlStatement(DB2Parser.SqlStatementContext ctx) {
            List<ParseTree> list = ctx.children;
            list.stream().forEach(x -> {
                parseTree.add(x.getText());
            });
        }
    }
}
