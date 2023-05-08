package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.antlr4.DB2Lexer;
import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseListener;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.ParserTypeEnum;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.actiontech.db2plugin.util.CommonUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 审核规则15
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule15 extends AbstractRuleHandler {

    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);

    String name = "Db2_015";
    String desc = "对象命名禁止使用保留关键字";
    String annotation = "通过配置该规则可以规范指定业务的数据对象命名规则，避免发生冲突，以及混淆";
    String category = RuleConstant.RULE_TYPE_NAMING_CONVENTION;
    String level = RuleConstant.WARN;

    @Override
    public void maintenanceParams() {
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        List<String> authorityName = AuthorityConstraintListener.authorityRule(sql);
        for (String name : authorityName) {
            if (CommonUtil.isDb2Keywords(name)) {
                response.setLevel(level);
                response.setMessage(desc);
                return response;
            }
        }
        return response;
    }

    @Data
    static class AuthorityConstraintListener extends DB2ParserBaseListener {
         List<String> authorityName = new ArrayList<>();
        public static List<String> authorityRule(String sql) {
            CharStream input = CharStreams.fromString(sql);
            DB2Lexer lexer = new DB2Lexer(input);
            CommonTokenStream tokens = new CommonTokenStream(lexer);
            DB2Parser parser = new DB2Parser(tokens);
            ParseTreeWalker walker = new ParseTreeWalker();
            AuthorityConstraintListener listener = new AuthorityConstraintListener();
            walker.walk(listener, parser.sqlStatement());
            return listener.getAuthorityName();
        }

        @Override
        public void enterSqlKeyword(DB2Parser.SqlKeywordContext ctx) {
            List<ParseTree> children = ctx.children;
            children.stream().forEach(x -> {
                authorityName.add(x.getText());
            });
        }
    }
}
