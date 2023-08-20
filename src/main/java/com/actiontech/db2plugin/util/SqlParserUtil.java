package com.actiontech.db2plugin.util;

import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseListener;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseVisitor;
import com.actiontech.db2plugin.bean.SqlParserResult;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.context.*;
import com.actiontech.db2plugin.enums.JdbcSqlTypeEnum;
import com.actiontech.db2plugin.enums.ParserTypeEnum;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.parser.*;
import com.alibaba.druid.sql.parser.Lexer;
import com.alibaba.druid.sql.parser.Token;
import java.util.*;
import java.util.concurrent.TimeUnit;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.antlr.v4.runtime.tree.TerminalNode;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.exception.ExceptionUtils;

/***
 * sql工具类
 * @author zhsy
 * @Date 2023-04-13
 */
@Slf4j
public class SqlParserUtil {

    /***
     * 解析sql为字符串列表
     * @param sql 待解析的sql
     * @return 字符串列表
     */
    public static List<String> splitStatementToPieces(String sql) {
        if (StringUtils.isEmpty(sql)) {
            return Collections.emptyList();
        }
        final String BEGIN_TOKEN = "BEGIN";
        final String END_TOKEN = "END";
        List<String> pieces = new ArrayList<>();
        StringBuilder stringBuilder = new StringBuilder(sql.length());
        SQLParser sqlParser = new SQLParser(sql, RuleConstant.DB_TYPE);
        Lexer lexer = sqlParser.getLexer();
        Token token = lexer.token();
        int start = 0;
        boolean inBlock = false;
        while (token != Token.EOF) {
            if ((token == Token.IDENTIFIER || token == Token.BEGIN)
                    && lexer.stringVal().equalsIgnoreCase(BEGIN_TOKEN)) {
                inBlock = true;
            }
            if ((token == Token.IDENTIFIER || token == Token.END) && lexer.stringVal().equalsIgnoreCase(END_TOKEN)) {
                inBlock = false;
            }
            if (token == Token.SEMI && !inBlock) {
                int pos = lexer.pos();
                stringBuilder.append(sql, start, pos);
                if (stringBuilder.charAt(stringBuilder.length() - 1) == RuleConstant.SINGLE_SEMICOLON) {
                    stringBuilder.deleteCharAt(stringBuilder.length() - 1);
                }
                start = pos;
                pieces.add(stringBuilder.toString());
                stringBuilder.delete(0, stringBuilder.length());
            }
            lexer.nextToken();
            token = lexer.token();
        }
        // 处理剩余的sql
        if (start < sql.length()) {
            String lastSql = sql.substring(start);
            if (lastSql.charAt(lastSql.length() - 1) == RuleConstant.SINGLE_SEMICOLON) {
                lastSql = lastSql.substring(0, lastSql.length() - 1);
            }
            if (StringUtils.isNotEmpty(lastSql)) {
                pieces.add(lastSql);
            }
        }
        return pieces;
    }

    /**
     * 判断sql类型，ddl，dml
     *
     * @param sql sql语句
     * @return sql类型
     */
    public static String classifySql(String sql) {
        if (StringUtils.isEmpty(sql)) {
            return RuleConstant.SQL_TYPE_DDL;
        }
        SQLParser sqlParser = new SQLParser(sql, RuleConstant.DB_TYPE, SQLParserFeature.SkipComments);
        Lexer lexer = sqlParser.getLexer();
        Token firstToken = lexer.token();
        switch (firstToken) {
            case INSERT:
            case UPDATE:
            case DELETE:
                return RuleConstant.SQL_TYPE_DML;
            default:
                return RuleConstant.SQL_TYPE_DDL;
        }
    }

    /***
     * 判断jdbc sql类型
     * @param sql sql语句
     * @return JdbcSqlTypeEnum枚举
     */
    public static JdbcSqlTypeEnum getJdbcSqlType(String sql) throws ParserException {
        SQLStatement statement = SQLUtils.parseSingleStatement(sql, RuleConstant.DB_TYPE);
        if (statement instanceof SQLSelectStatement) {
            return JdbcSqlTypeEnum.SELECT;
        }
        if (statement instanceof SQLCallStatement) {
            return JdbcSqlTypeEnum.CALLSTOREDPROCEDURE;
        }
        return JdbcSqlTypeEnum.OTHER;
    }

    /***
     * 参数化db2 sql
     * @param sql sql语句
     * @return 替换后的sql
     */
    public static String parameterizeDb2Sql(String sql) throws Throwable {
        DB2Parser parser = null;
        try {
            parser = Db2PluginGrpcServer.pool.borrowParser(sql, 5, TimeUnit.SECONDS);
            // 解析SQL为语法树
            ParseTree tree = parser.sqlStatement();
            Db2SqlVisitor visitor = new Db2SqlVisitor();
            visitor.visit(tree);
            return visitor.parameterizeSql.toString().replaceAll("\\s+\\(", "(")
                    .replaceAll("\\(\\s+", "(").replaceAll("\\s+\\)", ")");
        } catch (Throwable e) {
            throw new Throwable(e);
        } finally {
            if (parser != null) {
                Db2PluginGrpcServer.pool.releaseParser(parser);
            }
        }
    }

    /**
     * 判断是否为Db2 sql
     *
     * @param sql sql语句
     * @return true:db2;false:非db2
     */
    public static boolean isDb2Sql(String sql) {
        DB2Parser parser = null;
        try {
            parser = Db2PluginGrpcServer.pool.borrowParser(sql.trim(), 5, TimeUnit.SECONDS);
            Db2ErrorListener errorListener = new Db2ErrorListener();
            parser.addErrorListener(errorListener);
            parser.sqlStatement();
            return !errorListener.hasSyntaxError;
        } catch (Throwable e) {
            return false;
        } finally {
            if (parser != null) {
                Db2PluginGrpcServer.pool.releaseParser(parser);
            }
        }
    }

    @Data
    private static class Db2ErrorListener extends BaseErrorListener {
        private Boolean hasSyntaxError = false;

        @Override
        public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol, int line,
                                int charPositionInLine, String msg, RecognitionException e) {
            System.err.println("Syntax error at line " + line + ", position " + charPositionInLine + ": " + msg);
            hasSyntaxError = true;
        }
    }

    /***
     * 解析sql
     * 说明：1.如果不传解析器类型，默认解析顺序：先druid解析，解析报错，使用antlr解析
     *      2.如果传解析器类型，使用当前解析器解析。
     *      3.为什么选择druid和antlr两种解析器类型，因为druid解析dml语句会比较快，所以首选druid解析
     * @param sql sql语句
     * @param parserTypeEnum 指定接卸器类型
     * @return sql类型，ddl,dml,dql,dcl的枚举类型
     */
    public static SqlParserResult parserSqlResult(String sql, ParserTypeEnum parserTypeEnum) {
        SqlParserResult sqlParserResult = new SqlParserResult(ParserTypeEnum.UNKNOWN, SqlTypeEnum.UNKNOWN);
        if (parserTypeEnum != null) {
            try {
                switch (parserTypeEnum) {
                    case DRUID:
                        return druidParserSql(sql);
                    case ANTLR:
                        return antlrParserSql(sql);
                    default:
                        break;
                }
            } catch (Throwable e) {
                System.err.printf("%s parser failed:%s,sql=%s\n",
                        parserTypeEnum.name(), ExceptionUtils.getFullStackTrace(e), sql);
                // 解析器无法解析类型
                sqlParserResult.setParserTypeEnum(ParserTypeEnum.UNKNOWN);
                sqlParserResult.setSqlTypeEnum(SqlTypeEnum.UNKNOWN);
            }
        } else {
            try {
                return druidParserSql(sql);
            } catch (Throwable e) {
                System.err.printf("druid parser failed:%s,sql=%s\n", ExceptionUtils.getFullStackTrace(e), sql);
                // 判断是否为db2 sql,不是db2就报语法不支持；是继续后面的操作
                if (!SqlParserUtil.isDb2Sql(sql)) {
                    return sqlParserResult;
                }
                try {
                    return antlrParserSql(sql);
                } catch (Throwable exc) {
                    System.err.printf("antlr parser failed:%s,sql=%s\n", ExceptionUtils.getFullStackTrace(exc), sql);
                    // 解析器无法解析类型
                    sqlParserResult.setParserTypeEnum(ParserTypeEnum.UNKNOWN);
                    sqlParserResult.setSqlTypeEnum(SqlTypeEnum.UNKNOWN);
                }
                return sqlParserResult;
            }
        }
        return sqlParserResult;
    }

    private static SqlParserResult antlrParserSql(String sql) throws Throwable {
        SqlParserResult sqlParserResult = new SqlParserResult(ParserTypeEnum.ANTLR, SqlTypeEnum.UNKNOWN);
        DB2Parser parser = null;
        try {
            if (sql.charAt(sql.length() - 1) != RuleConstant.SINGLE_SEMICOLON) {
                sql += RuleConstant.SEMICOLON;
            }
            parser = Db2PluginGrpcServer.pool.borrowParser(sql.trim(), 5, TimeUnit.SECONDS);
            Db2ErrorListener errorListener = new Db2ErrorListener();
            parser.addErrorListener(errorListener);
            ParseTree tree = parser.sqlStatement();
            // 有语法错误，就返回
            if (errorListener.hasSyntaxError) {
                return sqlParserResult;
            }
            ParseTreeWalker walker = new ParseTreeWalker();
            SqlTypeExtractor extractor = new SqlTypeExtractor();
            walker.walk(extractor, tree);
            sqlParserResult.setParserTypeEnum(ParserTypeEnum.ANTLR);
            sqlParserResult.setSqlTypeEnum(extractor.getSqlTypeEnum());
            return sqlParserResult;
        } catch (Throwable e) {
            throw new Throwable(e);
        } finally {
            if (parser != null) {
                Db2PluginGrpcServer.pool.releaseParser(parser);
            }
        }
    }

    private static SqlParserResult druidParserSql(String sql) {
        SqlParserResult sqlParserResult = new SqlParserResult(ParserTypeEnum.UNKNOWN, SqlTypeEnum.UNKNOWN);
        // 用druid进行解析
        List<SQLStatement> list = SQLUtils.parseStatements(sql, RuleConstant.DB_TYPE);
        if (CollectionUtils.isNotEmpty(list)) {
            sqlParserResult.setParserTypeEnum(ParserTypeEnum.DRUID);
            for (SQLStatement sqlStatement : list) {
                if (sqlStatement instanceof SQLCreateStatement || sqlStatement instanceof SQLAlterStatement
                        || sqlStatement instanceof SQLDropStatement) {
                    sqlParserResult.setSqlTypeEnum(SqlTypeEnum.DDL);
                    return sqlParserResult;
                }
                if (sqlStatement instanceof SQLGrantStatement) {
                    sqlParserResult.setSqlTypeEnum(SqlTypeEnum.DCL);
                    return sqlParserResult;
                }
                if (sqlStatement instanceof SQLInsertStatement || sqlStatement instanceof SQLUpdateStatement
                        || sqlStatement instanceof SQLDeleteStatement || sqlStatement instanceof SQLSelectStatement) {
                    sqlParserResult.setSqlTypeEnum(SqlTypeEnum.DML);
                    return sqlParserResult;
                }
                sqlParserResult.setSqlTypeEnum(SqlTypeEnum.DML);
            }
        }
        return sqlParserResult;
    }

    /***
     * DB2值替换为?的visitor
     */
    @Data
    @EqualsAndHashCode(callSuper = false)
    static class Db2SqlVisitor extends DB2ParserBaseVisitor<String> {
        /***
         * 返回参数处理后的sql
         */
        private StringBuilder parameterizeSql = new StringBuilder(100);

        @Override
        public String visitTerminal(TerminalNode node) {
            String originalText = node.getText();
            // 日期格式字符串不替换为?
            String regex = ".*(yyyy).*|(.*mm.*)|(.*dd.*)|(.*hh.*)|(.*mi.*)|(.*ss.*)";
            boolean isMatch = originalText.toLowerCase().matches(regex);
            if (isMatch) {
                parameterizeSql.append(RuleConstant.BLANK_SPACE).append(originalText);
                return originalText;
            }
            // 数值替换为?
            if (node.getSymbol().getType() == 2237 || node.getSymbol().getType() == 2238
                    || node.getSymbol().getType() == 2239 || node.getSymbol().getType() == 1638
                    || node.getSymbol().getType() == 1782 || node.getSymbol().getType() == 21
                    || node.getSymbol().getType() == 22) {
                if (node.getSymbol().getType() == 21) {
                    parameterizeSql.append(" ");
                }
                parameterizeSql.append("?").append(" ");
                return "?";
            } else if (node.getSymbol().getType() == -1) {
                parameterizeSql.append(RuleConstant.SEMICOLON);
            } else {
                if (!originalText.equals(RuleConstant.SEMICOLON)
                        && !"<EOF>".equalsIgnoreCase(originalText)) {
                    if (parameterizeSql.length() > 0 && parameterizeSql.charAt(parameterizeSql.length() - 1) == ' ') {
                        parameterizeSql.deleteCharAt(parameterizeSql.length() - 1);
                    }
                    if (parameterizeSql.length() > 0 && !originalText.trim().equals(RuleConstant.COMMA)) {
                        parameterizeSql.append(RuleConstant.BLANK_SPACE);
                    }
                    parameterizeSql.append(originalText.trim());
                }
            }
            switch (originalText) {
                case ">":
                case ">=":
                case "<":
                case "<=":
                case "=":
                case "<>":
                case "!=":
                    parameterizeSql.append(RuleConstant.BLANK_SPACE);
                    break;
                default:
                    break;
            }
            return originalText;
        }
    }

    @Data
    @EqualsAndHashCode(callSuper = false)
    private static class SqlTypeExtractor extends DB2ParserBaseListener {
        private SqlTypeEnum sqlTypeEnum = SqlTypeEnum.UNKNOWN;

        @Override
        public void enterSelectStatement(DB2Parser.SelectStatementContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DML;
        }

        @Override
        public void enterSubSelect(DB2Parser.SubSelectContext ctx) {
            if (sqlTypeEnum.compareTo(SqlTypeEnum.UNKNOWN) == 0) {
                sqlTypeEnum = SqlTypeEnum.DML;
            }
        }

        @Override
        public void enterInsertStatement(DB2Parser.InsertStatementContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DML;
        }

        @Override
        public void enterUpdateStatement(DB2Parser.UpdateStatementContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DML;
        }

        @Override
        public void enterDeleteStatement(DB2Parser.DeleteStatementContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DML;
        }

        @Override
        public void enterCreateTableStatement(DB2Parser.CreateTableStatementContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DDL;
        }

        @Override
        public void enterCreateSequenceStatement(DB2Parser.CreateSequenceStatementContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DDL;
        }

        @Override
        public void enterCreateIndexStatement(DB2Parser.CreateIndexStatementContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DDL;
        }

        @Override
        public void enterCreateViewStatement(DB2Parser.CreateViewStatementContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DDL;
        }

        @Override
        public void enterCreateProcedureStatement(DB2Parser.CreateProcedureStatementContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DDL;
        }

        @Override
        public void enterCreateFunctionStatement(DB2Parser.CreateFunctionStatementContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DDL;
        }

        @Override
        public void enterCreateTriggerStatement(DB2Parser.CreateTriggerStatementContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DDL;
        }

        @Override
        public void enterAlterTableStatement(DB2Parser.AlterTableStatementContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DDL;
        }

        @Override
        public void enterAlterIndexStatement(DB2Parser.AlterIndexStatementContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DDL;
        }

        @Override
        public void enterAlterSequenceStatement(DB2Parser.AlterSequenceStatementContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DDL;
        }

        @Override
        public void enterAlterViewStatement(DB2Parser.AlterViewStatementContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DDL;
        }

        @Override
        public void enterAlterTriggerStatement(DB2Parser.AlterTriggerStatementContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DDL;
        }

        @Override
        public void enterAlterProcedureStatement(DB2Parser.AlterProcedureStatementContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DDL;
        }

        @Override
        public void enterAlterFunctionStatement(DB2Parser.AlterFunctionStatementContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DDL;
        }

        @Override
        public void enterDropTableClause(DB2Parser.DropTableClauseContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DDL;
        }

        @Override
        public void enterDropIndexClause(DB2Parser.DropIndexClauseContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DDL;
        }

        @Override
        public void enterDropViewClause(DB2Parser.DropViewClauseContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DDL;
        }

        @Override
        public void enterDropSequenceClause(DB2Parser.DropSequenceClauseContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DDL;
        }

        @Override
        public void enterDropProcedureClause(DB2Parser.DropProcedureClauseContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DDL;
        }

        @Override
        public void enterCreateProcedureSQLPLStatement(DB2Parser.CreateProcedureSQLPLStatementContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DDL;
        }

        @Override
        public void enterDropTriggerClause(DB2Parser.DropTriggerClauseContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DDL;
        }

        @Override
        public void enterDropFunctionClause(DB2Parser.DropFunctionClauseContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DDL;
        }

        @Override
        public void enterGrantStatement(DB2Parser.GrantStatementContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DCL;
        }

        @Override
        public void enterGrantDatabaseAuthority(DB2Parser.GrantDatabaseAuthorityContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DCL;
        }

        @Override
        public void enterGrantFunctionOrProcedureStatement(DB2Parser.GrantFunctionOrProcedureStatementContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DCL;
        }

        @Override
        public void enterGrantSchemaStatement(DB2Parser.GrantSchemaStatementContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DCL;
        }

        @Override
        public void enterGrantSequenceStatement(DB2Parser.GrantSequenceStatementContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DCL;
        }

        @Override
        public void enterGrantTableStatement(DB2Parser.GrantTableStatementContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DCL;
        }

        @Override
        public void enterAlterProcedureSQLPLStatement(DB2Parser.AlterProcedureSQLPLStatementContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DDL;
        }

        @Override
        public void enterViewName(DB2Parser.ViewNameContext ctx) {
            if (sqlTypeEnum.compareTo(SqlTypeEnum.UNKNOWN) == 0) {
                sqlTypeEnum = SqlTypeEnum.DML;
            }
        }

        @Override
        public void enterRenameStatement(DB2Parser.RenameStatementContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DDL;
        }

        @Override
        public void enterAlterTableOptionList(DB2Parser.AlterTableOptionListContext ctx) {
            if (sqlTypeEnum.compareTo(SqlTypeEnum.UNKNOWN) == 0) {
                sqlTypeEnum = SqlTypeEnum.DDL;
            }
        }

        @Override
        public void enterCreateSchemaStatement(DB2Parser.CreateSchemaStatementContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DDL;
        }

        @Override
        public void enterDropSchemaClause(DB2Parser.DropSchemaClauseContext ctx) {
            sqlTypeEnum = SqlTypeEnum.DDL;
        }
    }

    @Data
    @EqualsAndHashCode(callSuper = false)
    public static class ObjectNameParserListener extends DB2ParserBaseListener {

        List<String> list = new ArrayList<>();

        @Override
        public void enterCreateSchemaStatement(DB2Parser.CreateSchemaStatementContext ctx) {
            list.add(ctx.schemaName().getText());
        }

        @Override
        public void enterCreateTableStatement(DB2Parser.CreateTableStatementContext ctx) {
            List<DB2Parser.TableNameContext> tableNameContexts = ctx.tableName();
            if (CollectionUtils.isNotEmpty(tableNameContexts)) {
                for (DB2Parser.TableNameContext nameContext : tableNameContexts) {
                    String name = nameContext.identifier().getText();
                    list.add(name);
                }
            }
        }

        @Override
        public void enterCreateViewStatement(DB2Parser.CreateViewStatementContext ctx) {
            DB2Parser.ViewNameContext viewNameContext = ctx.viewName();
            if (viewNameContext != null) {
                String name = viewNameContext.identifier().getText();
                list.add(name);
            }
        }

        @Override
        public void enterCreateIndexStatement(DB2Parser.CreateIndexStatementContext ctx) {
            DB2Parser.IndexNameContext indexNameContext = ctx.indexName();
            if (ctx.tableName() != null) {
                String tabName = ctx.tableName().identifier().getText();
                list.add(tabName);
            }
            if (indexNameContext != null) {
                String name = indexNameContext.identifier().getText();
                list.add(name);
            }
        }

        @Override
        public void enterCreateSequenceStatement(DB2Parser.CreateSequenceStatementContext ctx) {
            DB2Parser.SequenceNameContext sequenceNameContext = ctx.sequenceName();
            if (sequenceNameContext != null) {
                String name = sequenceNameContext.identifier().getText();
                list.add(name);
            }
        }

        @Override
        public void enterCreateTriggerStatement(DB2Parser.CreateTriggerStatementContext ctx) {
            DB2Parser.TriggerNameContext triggerNameContext = ctx.triggerName();
            if (ctx.triggerDefinition().tableName() != null) {
                String tabName = ctx.triggerDefinition().tableName().identifier().getText();
                list.add(tabName);
            }
            if (triggerNameContext != null) {
                String name = triggerNameContext.identifier().getText();
                list.add(name);
            }
        }

        @Override
        public void enterCreateFunctionStatement(DB2Parser.CreateFunctionStatementContext ctx) {
            String name = "";
            if (ctx.createFunctionStatementSqlTable() != null) {
                name = ctx.createFunctionStatementSqlTable().functionName().identifier().getText();
            }
            if (ctx.createFunctionStatementSourced() != null) {
                name = ctx.createFunctionStatementSourced().functionName().identifier().getText();
            }
            if (ctx.createFunctionStatementExternalScalar() != null) {
                name = ctx.createFunctionStatementExternalScalar().functionName().identifier().getText();
            }
            if (ctx.createFunctionStatementExternalTable() != null) {
                name = ctx.createFunctionStatementExternalTable().functionName().identifier().getText();
            }
            if (ctx.createFunctionStatementInlineSqlScalar() != null) {
                name = ctx.createFunctionStatementInlineSqlScalar().functionName().identifier().getText();
            }
            if (ctx.createFunctionStatementCompiledSqlScalar() != null) {
                name = ctx.createFunctionStatementCompiledSqlScalar().functionName().identifier().getText();
            }
            list.add(name);
        }

        @Override
        public void enterCreateProcedureSQLPLStatement(DB2Parser.CreateProcedureSQLPLStatementContext ctx) {
            DB2Parser.ProcedureNameContext procedureNameContext = ctx.procedureName();
            if (procedureNameContext != null) {
                String name = procedureNameContext.identifier().getText();
                list.add(name);
            }
        }

        @Override
        public void enterCreateTablespaceStatement(DB2Parser.CreateTablespaceStatementContext ctx) {
            DB2Parser.TablespaceNameContext tablespaceNameContext = ctx.tablespaceName();
            if (tablespaceNameContext != null) {
                String name = tablespaceNameContext.identifier().getText();
                list.add(name);
            }
        }

        @Override
        public void enterRenameStatement(DB2Parser.RenameStatementContext ctx) {
            List<DB2Parser.TableNameContext> tableNameContexts = ctx.tableName();
            if (CollectionUtils.isNotEmpty(tableNameContexts)) {
                for (DB2Parser.TableNameContext tableNameContext : tableNameContexts) {
                    String name = tableNameContext.identifier().getText();
                    list.add(name);
                }
            }
            List<DB2Parser.IndexNameContext> indexNameContexts = ctx.indexName();
            if (CollectionUtils.isNotEmpty(indexNameContexts)) {
                for (DB2Parser.IndexNameContext indexNameContext : indexNameContexts) {
                    String name = indexNameContext.identifier().getText();
                    list.add(name);
                }
            }
        }

        @Override
        public void enterTableReference(DB2Parser.TableReferenceContext ctx) {
            if (ctx.singleTableReference() != null) {
                String name = ctx.singleTableReference().tableName().identifier().getText();
                list.add(name);
            }
        }
    }
}
