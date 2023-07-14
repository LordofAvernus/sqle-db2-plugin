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
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 审核规则51
 *
 * @author zhsy
 * @Date 2023-05-23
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
            PrimaryKeyListener listener = new PrimaryKeyListener();
            walker.walk(listener, parser.sqlStatement());
            boolean pkBoolean = listener.pkBoolean;
            if (pkBoolean) {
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
    static class PrimaryKeyListener extends DB2ParserBaseListener {

        boolean pkBoolean = false;

        @Override
        public void enterCreateTableStatement(DB2Parser.CreateTableStatementContext ctx) {
            List<ParseTree> children = ctx.children;
            String tabName = "";
            String pkColumn = "";
            for (ParseTree tree : children) {
                if (tree instanceof DB2Parser.TableNameContext) {
                    DB2Parser.TableNameContext tableNameContext = (DB2Parser.TableNameContext) tree;
                    tabName = tableNameContext.identifier().getText();
                }
                if (tree instanceof DB2Parser.CreateTableColumnDefinitionContext) {
                    DB2Parser.CreateTableColumnDefinitionContext context =
                            (DB2Parser.CreateTableColumnDefinitionContext) tree;
                    if (context.PRIMARY() != null && context.columnName() != null
                            && context.columnName().identifier1() != null) {
                        pkColumn = context.columnName().identifier1().getText();
                    }
                }
                if (tree instanceof DB2Parser.UniqueConstraintContext) {
                    DB2Parser.UniqueConstraintContext uniqueConstraint = (DB2Parser.UniqueConstraintContext) tree;
                    if (uniqueConstraint.PRIMARY() != null
                            && uniqueConstraint.constraintName() != null
                            && uniqueConstraint.constraintName().identifier() != null) {
                        pkColumn = uniqueConstraint.constraintName().identifier().getText();
                    }
                }
            }
            if (StringUtils.isNotEmpty(tabName) && StringUtils.isNotEmpty(pkColumn)) {
                String pkN = RuleConstant.PK + tabName;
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
                    alterTableName = alterTableNameContext.identifier().getText();
                }
                if (tree instanceof DB2Parser.AlterTableOptionListContext) {
                    DB2Parser.AlterTableOptionListContext alterTableOptionListContext
                            = (DB2Parser.AlterTableOptionListContext) tree;
                    if (alterTableOptionListContext.ADD() != null) {
                        DB2Parser.UniqueConstraintContext uniqueConstraint
                                = alterTableOptionListContext.uniqueConstraint();
                        if (uniqueConstraint == null) {
                            continue;
                        }
                        DB2Parser.ConstraintNameContext constraintName = uniqueConstraint.constraintName();
                        if (constraintName != null && constraintName.identifier() != null) {
                            pkName.add(constraintName.identifier().getText());
                        } else {
                            List<DB2Parser.ColumnNameContext> columns = uniqueConstraint.columnName();
                            if (CollectionUtils.isNotEmpty(columns)) {
                                columns.stream().forEach(x -> {
                                    pkName.add(x.identifier1().getText());
                                });
                            }
                        }
                    }
                }
            }
            if (CollectionUtils.isNotEmpty(pkName) && StringUtils.isNotEmpty(alterTableName)) {
                String pkN = RuleConstant.PK + alterTableName;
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
