package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.antlr4.DB2Lexer;
import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseListener;
import com.actiontech.db2plugin.antlr4.DB2ParserVisitor;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.ParserTypeEnum;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.SQLCreateTriggerStatement;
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
 * 审核规则6
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule6 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);

    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);

    String name = "Db2_006";
    String desc = "禁止使用触发器";
    String annotation = "触发器难以开发和维护，不能高效移植，且在复杂的逻辑以及高并发下，容易出现死锁影响业务";
    String category = RuleConstant.RULE_TYPE_USAGE_SUGGESTION;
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
            for (String string : parseTree) {
                if (StringUtils.isNotEmpty(string)) {
                    if (RuleConstant.TRIGGER.equals(string.toLowerCase())) {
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
            DB2Lexer lexer = new DB2Lexer(CharStreams.fromString(sql));
            CommonTokenStream tokens = new CommonTokenStream(lexer);
            DB2Parser parser = new DB2Parser(tokens);
            ParseTreeWalker walker = new ParseTreeWalker();
            AuthorityConstraintListener listener = new AuthorityConstraintListener();
            walker.walk(listener, parser.sqlStatement());
            return listener.getParseTree();
        }

        @Override
        public void enterCreateTriggerStatement(DB2Parser.CreateTriggerStatementContext ctx) {
            List<ParseTree> list = ctx.children;
            List<String> strings = new ArrayList<>();
            list.stream().forEach(x -> {
                strings.add(x.getText());
            });
            parseTree = strings;
        }

        @Override
        public void enterAlterTriggerStatement(DB2Parser.AlterTriggerStatementContext ctx) {
            List<ParseTree> list = ctx.children;
            List<String> strings = new ArrayList<>();
            list.stream().forEach(x -> {
                strings.add(x.getText());
            });
            parseTree = strings;
        }

        @Override
        public void enterDropTriggerClause(DB2Parser.DropTriggerClauseContext ctx) {
            List<ParseTree> list = ctx.children;
            List<String> strings = new ArrayList<>();
            list.stream().forEach(x -> {
                strings.add(x.getText());
            });
            parseTree = strings;
        }
        }
}
