package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.antlr4.DB2Lexer;
import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseListener;
import com.actiontech.db2plugin.bean.Param;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import com.actiontech.db2plugin.util.CommonUtil;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.db2.ast.stmt.DB2SelectQueryBlock;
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
public class Rule36 extends AbstractRuleHandler {

    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);
    String name = "Db2_036";
    String desc = "表名、列名、索引名的长度不能大于指定字节";
    String annotation = "通过配置该规则可以规范指定业务的对象命名长度，DB2规定表名、列名、索引名最大长度为128字节。具体长度可以自定义设置，默认最大长度：128字节。";
    String category = RuleConstant.RULE_TYPE_NAMING_CONVENTION;
    String level = RuleConstant.ERROR;

    @Override
    public void maintenanceParams() {
        params = new ArrayList<>();
        Param param = new Param();
        param.setKey(RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME);
        param.setValue("128");
        param.setDesc("最大长度");
        param.setType(RuleConstant.PARAM_TYPE_INT);
        params.add(param);
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        int maxLength = CommonUtil.getRuleValue(params, RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME, 128);
        List<String> list = ByteListener.authorityRule(sql);
        if (CollectionUtils.isNotEmpty(list)){
            for (String name : list) {
                if (StringUtils.isNotEmpty(name)) {
                    if (name.length() > maxLength) {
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
    static class ByteListener extends DB2ParserBaseListener {
        private List<String> parseTree = new ArrayList<>();

        public static List<String> authorityRule(String sql) {
            CharStream input = CharStreams.fromString(sql);
            DB2Lexer lexer = new DB2Lexer(input);
            CommonTokenStream tokens = new CommonTokenStream(lexer);
            DB2Parser parser = new DB2Parser(tokens);
            ParseTreeWalker walker = new ParseTreeWalker();
            ByteListener listener = new ByteListener();
            walker.walk(listener, parser.sqlStatement());
            return listener.getParseTree();
        }

        // 表名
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
        public void enterCreateIndexStatement(DB2Parser.CreateIndexStatementContext ctx) {
            if (!ctx.indexName().isEmpty()) {
                parseTree.add(ctx.indexName().getText());
            }
        }
        // 列名
        @Override
        public void enterCreateTableColumnDefinition(DB2Parser.CreateTableColumnDefinitionContext ctx) {
            if (!ctx.columnName().isEmpty()) {
                parseTree.add(ctx.columnName().getText());
            }
        }
       // 修改
        @Override
        public void enterAlterTableStatement(DB2Parser.AlterTableStatementContext ctx) {
            if (ctx.alterTableName() != null) {
                parseTree.add(ctx.alterTableName().getText());
            }
            List<DB2Parser.AlterTableOptionListContext> contexts = ctx.alterTableOptionList();
            if (CollectionUtils.isNotEmpty(contexts)) {
                List<String> contextsString = new ArrayList<>();
                contexts.forEach(s ->{
                    if (s.columnAlteration() != null && s.columnAlteration().columnName() != null) {
                        contextsString.add(s.columnAlteration().columnName().getText());
                    }
                    if (s.columnName() != null) {
                        contextsString.add(s.columnName().getText());
                    }
                });
                parseTree.addAll(contextsString);
            }
        }
        @Override
        public void enterRenameStatement(DB2Parser.RenameStatementContext ctx) {
            if (CollectionUtils.isNotEmpty(ctx.tableName())){
                List<String> strings = new ArrayList<>();
                ctx.tableName().stream().forEach(x -> {
                    strings.add(x.getText());
                });
                parseTree.addAll(strings);
            }

        }
        // 修改索引
        @Override
        public void exitSqlStatement(DB2Parser.SqlStatementContext ctx) {
            DB2Parser.AlterIndexStatementContext alterIndexContext = ctx.alterIndexStatement();
            if (alterIndexContext != null) {
                if (!alterIndexContext.indexName().isEmpty()) {
                    parseTree.add(alterIndexContext.indexName().getText());
                }
            }
            DB2Parser.RenameStatementContext renameContext = ctx.renameStatement();
            if (renameContext != null) {
                List<DB2Parser.TableNameContext> tableNameContexts = renameContext.tableName();
                if (CollectionUtils.isNotEmpty(tableNameContexts)){
                    List<String> strings = new ArrayList<>();
                    tableNameContexts.stream().forEach(x -> {
                        strings.add(x.getText());
                    });
                    parseTree.addAll(strings);
                }
            }
        }

       // 删除表  索引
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
        }
    }
}
