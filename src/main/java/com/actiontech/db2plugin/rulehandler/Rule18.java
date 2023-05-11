package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.antlr4.DB2Lexer;
import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseListener;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.ParserTypeEnum;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.*;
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
 * 审核规则18
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule18 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);

    String name = "Db2_018";
    String desc = "对象缺少属主";
    String annotation = "对表、索引、视图对象进行新建、修改、删除操作时需要指定用户名";
    String category = RuleConstant.RULE_TYPE_DDL_CONVENTION;
    String level = RuleConstant.NOTICE;

    List<Boolean> extractTableOwnerList = new ArrayList<>();

    @Override
    public void maintenanceParams() {
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        List<String> parseTree = AuthorityConstraintListener.authorityRule(sql);
        if (CollectionUtils.isNotEmpty(parseTree)) {
            for (String name : parseTree) {
                if (StringUtils.isNotEmpty(name)) {
                    if (name.indexOf(".") == -1) {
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

        private List<String> parseTree = new ArrayList<>();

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
        public void enterCreateTableStatement(DB2Parser.CreateTableStatementContext ctx) {
            List<DB2Parser.TableNameContext> tableNames = ctx.tableName();
            List<String> strings = new ArrayList<>();
            tableNames.stream().forEach(x -> {
                strings.add(x.getText());
            });
            parseTree.addAll(strings);
        }

        @Override
        public void enterCreateViewStatement(DB2Parser.CreateViewStatementContext ctx) {
            if (!ctx.viewName().isEmpty()) {
                parseTree.add(ctx.viewName().getText());
            }
        }

        @Override
        public void enterCreateIndexStatement(DB2Parser.CreateIndexStatementContext ctx) {
            if (!ctx.indexName().isEmpty()) {
                parseTree.add(ctx.indexName().getText());
            }
        }


        @Override
        public void enterAlterTableStatement(DB2Parser.AlterTableStatementContext ctx) {
            if (ctx.alterTableName() != null) {
                parseTree.add(ctx.alterTableName().getText());
            }
        }

        @Override
        public void enterAlterViewStatement(DB2Parser.AlterViewStatementContext ctx) {
            if (!ctx.viewName().isEmpty()) {
                parseTree.add(ctx.viewName().getText());
            }
        }

        @Override
        public void enterAlterIndexStatement(DB2Parser.AlterIndexStatementContext ctx) {
            if (!ctx.indexName().isEmpty()) {
                parseTree.add(ctx.indexName().getText());
            }
        }

        @Override
        public void enterDropStatement(DB2Parser.DropStatementContext ctx) {
            //表
            if (ctx.dropTableClause() != null) {
                parseTree.add(ctx.dropTableClause().tableName().getText());
            }
            //索引
            if (ctx.dropIndexClause() != null) {
                parseTree.add(ctx.dropIndexClause().indexName().getText());
            }
            //视图
            if (ctx.dropViewClause() != null) {
                parseTree.add(ctx.dropViewClause().viewName().getText());
            }
        }

    }

}
