package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.antlr4.DB2Lexer;
import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseListener;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 审核规则35
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule37 extends AbstractRuleHandler {

    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL,SqlTypeEnum.DML,SqlTypeEnum.DCL);
    String name = "Db2_037";
    String desc = "schema名称禁止以SYS开头";
    String annotation = "DB2官方声明，使用以 SYS 开头的schema名称可能会对将来升级数据库带来潜在的问题。";
    String category = RuleConstant.RULE_TYPE_NAMING_CONVENTION;
    String level = RuleConstant.ERROR;

    @Override
    public void maintenanceParams() {
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        List<String> list = SchemaListener.authorityRule(sql);
        if (CollectionUtils.isNotEmpty(list)){
            for (String name : list) {
                if (StringUtils.isNotEmpty(name)) {
                    if (name.indexOf(".") != -1 && name.toLowerCase().startsWith(RuleConstant.SCHEMA)) {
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
    static class SchemaListener extends DB2ParserBaseListener {
        private List<String> parseTree = new ArrayList<>();

        public static List<String> authorityRule(String sql) {
            CharStream input = CharStreams.fromString(sql);
            DB2Lexer lexer = new DB2Lexer(input);
            CommonTokenStream tokens = new CommonTokenStream(lexer);
            DB2Parser parser = new DB2Parser(tokens);
            ParseTreeWalker walker = new ParseTreeWalker();
            SchemaListener listener = new SchemaListener();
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
            if (ctx.tableName() != null ) {
                parseTree.add(ctx.tableName().getText());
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
            if (ctx.dropTableClause() != null) {
                parseTree.add(ctx.dropTableClause().tableName().getText());
            }
            if (ctx.dropIndexClause() != null) {
                parseTree.add(ctx.dropIndexClause().indexName().getText());
            }
            if (ctx.dropViewClause() != null) {
                parseTree.add(ctx.dropViewClause().viewName().getText());
            }
        }

        @Override
        public void enterCreateDatabaseStatement(DB2Parser.CreateDatabaseStatementContext ctx) {
            if (ctx.databaseName() != null){
                parseTree.add(ctx.databaseName().getText());
            }
        }

        @Override
        public void enterSubSelect(DB2Parser.SubSelectContext ctx) {
            if(ctx.fromClause() != null){
                List<DB2Parser.TableReferenceContext> tableReferenceContexts = ctx.fromClause().tableReference();
                if (CollectionUtils.isNotEmpty(tableReferenceContexts)) {
                    List<String> tableReferenceList = new ArrayList<>();
                    tableReferenceContexts.stream().forEach(x -> {
                        tableReferenceList.add(x.getText());
                    });
                    parseTree.addAll(tableReferenceList);
                }
            }
        }

        @Override
        public void enterInsertStatement(DB2Parser.InsertStatementContext ctx) {
            if (ctx.tableName() != null) {
                parseTree.add(ctx.tableName().getText());
            }
        }

        @Override
        public void enterSearchedUpdate(DB2Parser.SearchedUpdateContext ctx) {
            if (ctx.tableName() != null) {
                parseTree.add(ctx.tableName().getText());
            }
        }

        @Override
        public void enterSearchedDelete(DB2Parser.SearchedDeleteContext ctx) {
            if (ctx.tableName() != null) {
                parseTree.add(ctx.tableName().getText());
            }
        }

        @Override
        public void enterCreateSequenceStatement(DB2Parser.CreateSequenceStatementContext ctx) {
            if (ctx.sequenceName() != null) {
                parseTree.add(ctx.sequenceName().getText());
            }
        }
    }
}
