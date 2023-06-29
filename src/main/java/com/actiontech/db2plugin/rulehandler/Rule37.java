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
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/**
 * 审核规则37
 *
 * @author zhsy
 * @Date 2023-05-29
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule37 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);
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
        DB2Parser parser = null;
        try {
            parser = Db2PluginGrpcServer.pool.borrowParser(sql, 5, TimeUnit.SECONDS);
            ParseTreeWalker walker = new ParseTreeWalker();
            SchemaListener listener = new SchemaListener();
            walker.walk(listener, parser.sqlStatement());
            List<String> list = listener.parseTree;
            if (CollectionUtils.isNotEmpty(list)) {
                for (String name : list) {
                    if (StringUtils.isNotEmpty(name)) {
                        if (name.contains(".") && name.toLowerCase().startsWith(RuleConstant.SCHEMA)) {
                            response.setLevel(level);
                            response.setMessage(desc);
                            return response;
                        }
                    }
                }
            }
            // 校验schema是否为DBeaver一样的命名方式
            if (StringUtils.isNotEmpty(listener.schema)) {
                String pattern = "^[a-zA-Z][a-zA-Z0-9@#$_]{0,127}$";
                if (!Pattern.matches(pattern, listener.schema.toUpperCase())) {
                    response.setLevel(RuleConstant.WARN);
                    response.setMessage(RuleConstant.NOT_SUPPORT_SQL);
                    return response;
                }
            }
            // 校验schema是否以SYS开头
            if (listener.schema.toUpperCase().startsWith("SYS")) {
                response.setLevel(level);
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
    static class SchemaListener extends DB2ParserBaseListener {
        private List<String> parseTree = new ArrayList<>();
        private String schema = "";

        @Override
        public void enterCreateSchemaStatement(DB2Parser.CreateSchemaStatementContext ctx) {
            schema = ctx.schemaName().getText();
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
            if (ctx.tableName() != null) {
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
        public void enterCreateDatabaseStatement(DB2Parser.CreateDatabaseStatementContext ctx) {
            if (ctx.databaseName() != null) {
                parseTree.add(ctx.databaseName().getText());
            }
        }

        @Override
        public void enterCreateSequenceStatement(DB2Parser.CreateSequenceStatementContext ctx) {
            if (ctx.sequenceName() != null) {
                parseTree.add(ctx.sequenceName().getText());
            }
        }
        @Override
        public void enterAlterSequenceStatement(DB2Parser.AlterSequenceStatementContext ctx) {
            if (ctx.sequenceName() != null) {
                parseTree.add(ctx.sequenceName().getText());
            }
        }

        @Override
        public void enterCreateProcedureSQLPLStatement(DB2Parser.CreateProcedureSQLPLStatementContext ctx) {
            if (ctx.PROCEDURE() != null) {
                parseTree.add(ctx.procedureName().getText());
            }
        }

        @Override
        public void enterAlterProcedureSQLPLStatement(DB2Parser.AlterProcedureSQLPLStatementContext ctx) {
            if (ctx.PROCEDURE() != null) {
                parseTree.add(ctx.procedureName().getText());
            }
        }

        @Override
        public void enterCreateFunctionStatement(DB2Parser.CreateFunctionStatementContext ctx) {
            if (ctx.createFunctionStatementSqlTable() != null) {
                parseTree.add(ctx.createFunctionStatementSqlTable().functionName().getText());
            }
            if (ctx.createFunctionStatementSourced() != null) {
                parseTree.add(ctx.createFunctionStatementSourced().functionName().getText());
            }
            if (ctx.createFunctionStatementExternalScalar() != null) {
                parseTree.add(ctx.createFunctionStatementExternalScalar().functionName().getText());
            }
            if (ctx.createFunctionStatementExternalTable() != null) {
                parseTree.add(ctx.createFunctionStatementExternalTable().functionName().getText());
            }
            if (ctx.createFunctionStatementInlineSqlScalar() != null) {
                parseTree.add(ctx.createFunctionStatementInlineSqlScalar().functionName().getText());
            }
            if (ctx.createFunctionStatementCompiledSqlScalar() != null) {
                parseTree.add(ctx.createFunctionStatementCompiledSqlScalar().functionName().getText());
            }
        }

        @Override
        public void enterAlterFunctionStatement(DB2Parser.AlterFunctionStatementContext ctx) {
            if (ctx.alterFunctionStatementExternal() != null) {
                parseTree.add(ctx.alterFunctionStatementExternal().functionDesignator1().functionName().getText());
            }
            if (ctx.alterFunctionStatementCompiledSqlScalar() != null) {
                parseTree.add(ctx.alterFunctionStatementCompiledSqlScalar().functionDesignator2().functionName().getText());
            }
            if (ctx.alterFunctionStatementInlineSqlScalar() != null) {
                parseTree.add(ctx.alterFunctionStatementInlineSqlScalar().functionDesignator2().functionName().getText());
            }
            if (ctx.alterFunctionStatementSqlTable() != null) {
                parseTree.add(ctx.alterFunctionStatementSqlTable().functionDesignator2().functionName().getText());
            }
        }
    }
}
