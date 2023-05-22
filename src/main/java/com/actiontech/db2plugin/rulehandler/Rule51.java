package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.antlr4.DB2Lexer;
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
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 审核规则51
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule51 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);
    String name = "Db2_051";
    String desc = "建议主键命名为PK_表名";
    String annotation = "通过配置该规则可以规范指定业务的主键命名规则";
    String category = RuleConstant.RULE_TYPE_NAMING_CONVENTION;
    String level = RuleConstant.NOTICE;

    @Override
    public void maintenanceParams() {
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        DB2Parser parser = null;
        try {
            parser = Db2PluginGrpcServer.pool.borrowParser(sql, 5, TimeUnit.SECONDS);
            ParseTreeWalker walker = new ParseTreeWalker();
            PKListener listener = new PKListener();
            walker.walk(listener, parser.sqlStatement());
            boolean pkBoolean = listener.pkBoolean;
            if (pkBoolean) {
                return new Response(level, annotation);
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
    static class PKListener extends DB2ParserBaseListener {

        boolean pkBoolean = false;

        @Override
        public void enterCreateTableStatement(DB2Parser.CreateTableStatementContext ctx) {
            List<ParseTree> children = ctx.children;
            String tabName = "";
            String pkColumn = "";
            for (ParseTree tree : children) {
                if (tree instanceof DB2Parser.TableNameContext) {
                    DB2Parser.TableNameContext tableNameContext = (DB2Parser.TableNameContext) tree;
                    tabName = tableNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
                }
                if (tree instanceof DB2Parser.CreateTableColumnDefinitionContext) {
                    DB2Parser.CreateTableColumnDefinitionContext context = (DB2Parser.CreateTableColumnDefinitionContext) tree;
                    if (context.PRIMARY() != null) {
                        if (context.columnName().identifier1().sqlKeyword() != null) {
                            pkColumn = context.columnName().identifier1().sqlKeyword().getText();
                        } else if (context.columnName().identifier1().sqlidentifier().SQLIDENTIFIER() != null) {
                            pkColumn = context.columnName().identifier1().sqlidentifier().SQLIDENTIFIER().getText();
                        }
                    }
                }
            }
            if (StringUtils.isNotEmpty(tabName) && StringUtils.isNotEmpty(pkColumn)) {
                String pkN = "PK_" + tabName;
                if (!pkN.equalsIgnoreCase(pkColumn)) {
                    pkBoolean = true;
                }
            }
        }

        @Override
        public void enterAlterTableStatement(DB2Parser.AlterTableStatementContext ctx) {
            List<ParseTree> children = ctx.children;
            String alterTableName = "";
            List<String> pkName = new ArrayList<>();
            for (ParseTree tree : children) {
                if (tree instanceof DB2Parser.AlterTableNameContext) {
                    DB2Parser.AlterTableNameContext alterTableNameContext = (DB2Parser.AlterTableNameContext) tree;
                    alterTableName = alterTableNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
                }
                if (tree instanceof DB2Parser.AlterTableOptionListContext) {
                    DB2Parser.AlterTableOptionListContext alterTableOptionListContext = (DB2Parser.AlterTableOptionListContext) tree;
                    if (alterTableOptionListContext.ADD() != null) {
                        List<DB2Parser.ColumnNameContext> columns = alterTableOptionListContext.uniqueConstraint().columnName();
                        columns.stream().forEach(x -> {
                            pkName.add(x.identifier1().sqlidentifier().SQLIDENTIFIER().getText());
                        });
                    }
                }
            }
            if (CollectionUtils.isNotEmpty(pkName) && StringUtils.isNotEmpty(alterTableName)) {
                String pkN = "PK_" + alterTableName;
                pkName.stream().forEach(x -> {
                    if (StringUtils.isNotEmpty(x)) {
                        if (!x.equalsIgnoreCase(pkN)) {
                            pkBoolean = true;
                        }
                    }
                });
            }
        }
    }
}
