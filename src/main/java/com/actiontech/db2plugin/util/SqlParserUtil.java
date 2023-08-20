package com.actiontech.db2plugin.util;

import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseListener;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseVisitor;
import com.actiontech.db2plugin.bean.PluginCache;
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
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.antlr.v4.runtime.tree.TerminalNode;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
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

    /**
     * 处理sql上下文，包括：库，表，索引
     *
     * @param sessionId 会话id
     * @param sql       sql语句
     */
    public static void handleSqlContext(String sessionId, String sql) {
        DB2Parser parser = null;
        Context context = null;
        try {
            PluginCache ruleCache = Db2PluginGrpcServer.sessionMap.get(sessionId);
            if (ruleCache != null && ruleCache.getContext() != null) {
                context = ruleCache.getContext().get();
            }
            parser = Db2PluginGrpcServer.pool.borrowParser(sql.trim(), 5, TimeUnit.SECONDS);
            ParseTreeWalker walker = new ParseTreeWalker();
            SqlContextListener listener = new SqlContextListener(context);
            walker.walk(listener, parser.sqlStatement());
        } catch (Throwable e) {
            System.err.println("sql上下文校验库表索引异常:" + ExceptionUtils.getFullStackTrace(e));
        } finally {
            if (parser != null) {
                Db2PluginGrpcServer.pool.releaseParser(parser);
            }
        }
    }

    /**
     * 校验基础对象，包括：库，表，索引
     *
     * @param sessionId 会话id
     * @param sql       sql语句
     */
    public static ContextResponse validateBasicObject(String sessionId, String sql) {
        ContextResponse contextResponse = new ContextResponse(1, "校验基础对象成功");
        DB2Parser parser = null;
        Context context = null;
        try {
            PluginCache ruleCache = Db2PluginGrpcServer.sessionMap.get(sessionId);
            if (ruleCache != null && ruleCache.getContext() != null) {
                context = ruleCache.getContext().get();
            }
            parser = Db2PluginGrpcServer.pool.borrowParser(sql.trim(), 5, TimeUnit.SECONDS);
            ParseTreeWalker walker = new ParseTreeWalker();
            ValidateBasicObjectListener listener = new ValidateBasicObjectListener(context);
            walker.walk(listener, parser.sqlStatement());
            return listener.contextResponse;
        } catch (Throwable e) {
            System.err.println("sql上下文校验库表索引异常:" + ExceptionUtils.getFullStackTrace(e));
        } finally {
            if (parser != null) {
                Db2PluginGrpcServer.pool.releaseParser(parser);
            }
        }
        return contextResponse;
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

    /**
     * sql上下文Listener
     */
    public static class SqlContextListener extends DB2ParserBaseListener {
        private final Context context;

        public SqlContextListener(Context context) {
            this.context = context;
        }

        @Override
        public void enterCreateSchemaStatement(DB2Parser.CreateSchemaStatementContext ctx) {
            String schema = ctx.schemaName().getText().trim().toUpperCase();
            Boolean existSchema = context.isExistSchema(schema);
            if (!existSchema) {
                SchemaInfo schemaInfo = new SchemaInfo();
                schemaInfo.setSchemaName(schema);
                schemaInfo.setIsLoadFromDb(false);
                context.getSchemas().put(schema, schemaInfo);
            }
        }

        @Override
        public void enterDropSchemaClause(DB2Parser.DropSchemaClauseContext ctx) {
            String schema = ctx.schemaName().getText().trim().toUpperCase();
            Boolean existSchema = context.isExistSchema(schema);
            if (existSchema) {
                context.getSchemas().remove(schema);
            }
        }

        @Override
        public void enterCreateTableStatement(DB2Parser.CreateTableStatementContext ctx) {
            boolean isExistTable = false;
            String schemaName;
            String tableName;
            DB2Parser.TableNameContext tableNameContext = ctx.tableName().get(0);
            schemaName = tableNameContext.schemaName() != null ? tableNameContext.schemaName().getText() : "";
            schemaName = schemaName.trim();
            if (StringUtils.isEmpty(schemaName)) {
                schemaName = context.getCurrentSchema().get();
            }
            schemaName = schemaName.toUpperCase();
            tableName = CommonUtil.getNameWithoutSchema(tableNameContext.getText());
            TableInfo tableInfo = null;
            if (!this.context.isExistTable(schemaName, tableName)) {
                tableInfo = new TableInfo();
                tableInfo.setTableName(tableName);
                tableInfo.setOwnerName(schemaName);
                tableInfo.setIsLoadFromDb(false);
            } else {
                isExistTable = true;
                List<TableInfo> tableInfoList = this.context.getSchemas().get(schemaName).getTableInfoList().stream()
                        .filter(q -> q.getTableName().equalsIgnoreCase(tableName)).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(tableInfoList)) {
                    tableInfo = tableInfoList.get(0);
                }
            }

            List<String> constraintList = new ArrayList<>(20);
            // 将主键约束，唯一约束写到表中
            if (CollectionUtils.isNotEmpty(ctx.uniqueConstraint())) {
                StringBuilder builder = new StringBuilder(200);
                for (DB2Parser.UniqueConstraintContext constraintContext : ctx.uniqueConstraint()) {
                    if (constraintContext.constraintName() == null) {
                        continue;
                    }
                    builder.append("CONSTRAINT ").append(constraintContext.constraintName().getText().toUpperCase());
                    if (constraintContext.PRIMARY() != null) {
                        builder.append(" PRIMARY KEY (");
                    } else if (constraintContext.UNIQUE() != null) {
                        builder.append(" UNIQUE (");
                    } else {
                        continue;
                    }
                    List<DB2Parser.ColumnNameContext> columnNameContexts = constraintContext.columnName();
                    for (DB2Parser.ColumnNameContext columnNameContext : columnNameContexts) {
                        builder.append(columnNameContext.getText().toUpperCase());
                        builder.append(RuleConstant.COMMA);
                    }
                    if (builder.charAt(builder.length() - 1) == RuleConstant.SINGLE_COMMA) {
                        builder.deleteCharAt(builder.length() - 1);
                    }
                    builder.append(")");
                    constraintList.add(builder.toString());
                    builder.setLength(0);
                }
            }
            // 将外键约束写到表中
            if (CollectionUtils.isNotEmpty(ctx.referentialConstraint())) {
                StringBuilder builder = new StringBuilder(200);
                for (DB2Parser.ReferentialConstraintContext constraintContext : ctx.referentialConstraint()) {
                    if (constraintContext != null && constraintContext.FOREIGN() != null) {
                        builder.append("FOREIGN KEY (");
                        List<DB2Parser.ColumnNameContext> columnNameContextsList
                                = constraintContext.columnName();
                        for (DB2Parser.ColumnNameContext columnNameContext : columnNameContextsList) {
                            builder.append(columnNameContext.getText()).append(RuleConstant.COMMA);
                        }
                        if (builder.charAt(builder.length() - 1) == RuleConstant.SINGLE_COMMA) {
                            builder.deleteCharAt(builder.length() - 1);
                        }
                        builder.append(") REFERENCES ");
                        DB2Parser.ReferencesClauseContext referencesClauseContext
                                = constraintContext.referencesClause();
                        DB2Parser.TableNameContext tableNameContextRef = referencesClauseContext.tableName();
                        builder.append(tableNameContextRef.getText());
                        builder.append("(");
                        List<DB2Parser.ColumnNameContext> columnNameContexts = referencesClauseContext.columnName();
                        for (DB2Parser.ColumnNameContext columnNameContext : columnNameContexts) {
                            builder.append(columnNameContext.getText()).append(RuleConstant.COMMA);
                        }
                        if (builder.charAt(builder.length() - 1) == RuleConstant.SINGLE_COMMA) {
                            builder.deleteCharAt(builder.length() - 1);
                        }
                        builder.append(")");
                        constraintList.add(builder.toString());
                        builder.setLength(0);
                    }
                }
            }
            // 将check约束写到表中
            List<DB2Parser.CreateTableColumnDefinitionContext> createTableColumnDefinitionContextList
                    = ctx.createTableColumnDefinition();
            if (CollectionUtils.isNotEmpty(createTableColumnDefinitionContextList)) {
                for (DB2Parser.CreateTableColumnDefinitionContext context : createTableColumnDefinitionContextList) {
                    if (context.createTableColumnConstraint() == null) {
                        continue;
                    }
                    if (context.createTableColumnConstraint().CHECK() != null) {
                        String constraintName = context.dataType().distinctTypeName().getText();
                        StringBuilder builder = new StringBuilder(200);
                        builder.append("CONSTRAINT ");
                        builder.append(constraintName.toUpperCase());
                        builder.append(RuleConstant.BLANK_SPACE);
                        builder.append("CHECK (");
                        DB2Parser.CheckConditionContext checkConditionContext
                                = context.createTableColumnConstraint().checkCondition();
                        if (checkConditionContext != null && checkConditionContext.searchCondition() != null) {
                            DB2Parser.SearchConditionContext searchConditionContext
                                    = checkConditionContext.searchCondition();
                            builder.append(getCheckCondition(searchConditionContext));
                        }
                        if (builder.charAt(builder.length() - 1) == ' ') {
                            builder.deleteCharAt(builder.length() - 1);
                        }
                        builder.append(")");
                        constraintList.add(builder.toString());
                        builder.setLength(0);
                    }
                }
            }

            if (CollectionUtils.isNotEmpty(constraintList)) {
                if (isExistTable) {
                    assert tableInfo != null;
                    tableInfo.getConstraintNameList().clear();
                }
                tableInfo.getConstraintNameList().addAll(constraintList);
            }

            if (!this.context.getSchemas().containsKey(schemaName)) {
                SchemaInfo schemaInfo = new SchemaInfo();
                schemaInfo.setSchemaName(schemaName);
                schemaInfo.setIsLoadFromDb(false);
                this.context.getSchemas().put(schemaName, schemaInfo);
            }

            // 添加表到context中
            List<TableInfo> tableInfoList = this.context.getSchemas().get(schemaName).getTableInfoList();
            String finalTableName = tableName;
            if (isExistTable) {
                String finalSchemaName = schemaName;
                tableInfoList.stream().filter(q -> q.getTableName().equalsIgnoreCase(finalTableName)).findFirst()
                        .ifPresent(q-> this.context.getSchemas().get(finalSchemaName).getTableInfoList().remove(q));
            }
            this.context.getSchemas().get(schemaName).getTableInfoList().add(tableInfo);
        }

        @Override
        public void enterCreateTableColumnDefinition(DB2Parser.CreateTableColumnDefinitionContext ctx) {
            boolean isExistTable = false;
            String schemaName;
            String tableName = ctx.getParent().getChild(2).getText();
            List<String> schemaAndTableName = getSchemaAndTableName(tableName);
            if (CollectionUtils.isEmpty(schemaAndTableName)) {
                return;
            }
            schemaName = schemaAndTableName.get(0).trim().toUpperCase();
            tableName = schemaAndTableName.get(1).trim().toUpperCase();
            TableInfo tableInfo;
            if (!this.context.isExistTable(schemaName, tableName)) {
                tableInfo = new TableInfo();
                tableInfo.setTableName(tableName);
                tableInfo.setOwnerName(schemaName);
                tableInfo.setIsLoadFromDb(false);
            } else {
                isExistTable = true;
                String finalTableName = tableName;
                List<TableInfo> tableInfoList = this.context.getSchemas().get(schemaName).getTableInfoList().stream()
                        .filter(q -> q.getTableName().equalsIgnoreCase(finalTableName)).collect(Collectors.toList());
                tableInfo = tableInfoList.get(0);
                if (tableInfo.getColumnInfoList().stream()
                        .anyMatch(q -> q.getColumnName().equalsIgnoreCase(ctx.columnName().getText()))) {
                    return;
                }
            }

            String columnName = ctx.columnName().getText().trim().toUpperCase();
            // 过滤掉约束CONSTRAINT作为列名
            if ("CONSTRAINT".equalsIgnoreCase(columnName)) {
                return;
            }
            // 将列添加到context中
            ColumnInfo columnInfo = new ColumnInfo();
            columnInfo.setColumnName(columnName);
            columnInfo.setColumnType(ctx.dataType().getText());
            columnInfo.setTableName(tableName);
            columnInfo.setOwnerName(schemaName);
            columnInfo.setIsNullable(ctx.NOT() == null);
            columnInfo.setIsLoadFromDb(false);
            columnInfo.setIsPrimayColumn(ctx.PRIMARY() != null);
            if (ctx.createTableColumnConstraint() != null && ctx.createTableColumnConstraint().UNIQUE() != null) {
                columnInfo.setIsUnique(true);
            }
            columnInfo.setConstraintName(ctx.createTableColumnConstraint() != null
                    && ctx.createTableColumnConstraint().constraintName() != null ?
                    ctx.createTableColumnConstraint().constraintName().getText() : "");
            columnInfo.setDefaultValue(ctx.defaultClause() != null
                    ? ctx.defaultClause().getChild(1).getText() : "");
            tableInfo.getColumnInfoList().add(columnInfo);

            if (!this.context.getSchemas().containsKey(schemaName)) {
                SchemaInfo schemaInfo = new SchemaInfo();
                this.context.getSchemas().put(schemaName, schemaInfo);
            }

            // 添加表到context中
            List<TableInfo> tableInfoList = this.context.getSchemas().get(schemaName).getTableInfoList();
            String finalTableName = tableName;
            if (isExistTable) {
                tableInfoList.stream().filter(q -> q.getTableName().equalsIgnoreCase(finalTableName)).findFirst()
                        .ifPresent(q-> this.context.getSchemas().get(schemaName).getTableInfoList().remove(q));
            }
            this.context.getSchemas().get(schemaName).getTableInfoList().add(tableInfo);
        }

        @Override
        public void enterAlterTableOptionList(DB2Parser.AlterTableOptionListContext ctx) {
            if (ctx.ADD() == null && ctx.RENAME() == null && ctx.DROP() == null) {
                return;
            }
            String schemaName;
            String tableName = ctx.getParent().getChild(2).getText().trim().toUpperCase();
            List<String> schemaAndTableName = getSchemaAndTableName(tableName);
            schemaName = schemaAndTableName.get(0);
            tableName = schemaAndTableName.get(1);
            if (CollectionUtils.isEmpty(schemaAndTableName)) {
                return;
            }

            TableInfo tableInfo;
            if (!this.context.isExistTable(schemaName, tableName)) {
                return;
            }

            String finalTableName = tableName;
            tableInfo = this.context.getSchemas().get(schemaName).getTableInfoList().stream()
                    .filter(q -> q.getTableName().equals(finalTableName)).collect(Collectors.toList()).get(0);

            // 将列添加到context中
            ColumnInfo columnInfo;
            switch (ctx.getChild(0).getText().toUpperCase()) {
                case "ADD":
                    if (ctx.alterTableColumnDefinition() == null) {
                        return;
                    }
                    String columnName = ctx.alterTableColumnDefinition().columnName().getText().trim().toUpperCase();
                    if (StringUtils.isEmpty(columnName)) {
                        return;
                    }

                    // 列不存在，才插入该列
                    if (tableInfo.getColumnInfoList()
                            .stream().noneMatch(q -> q.getColumnName().equalsIgnoreCase(columnName))) {
                        columnInfo = new ColumnInfo();
                        columnInfo.setColumnName(columnName);
                        columnInfo.setColumnType(ctx.alterTableColumnDefinition().builtInType().getText());
                        columnInfo.setTableName(tableName);
                        columnInfo.setOwnerName(schemaName);
                        columnInfo.setIsLoadFromDb(false);
                        tableInfo.getColumnInfoList().add(columnInfo);
                    }
                    break;
                case "DROP":
                    String columnNameDrop = ctx.columnName().getText().trim().toUpperCase();
                    if (StringUtils.isEmpty(columnNameDrop)) {
                        return;
                    }

                    // 列不存在，才插入该列
                    if (tableInfo.getColumnInfoList()
                            .stream().anyMatch(q -> q.getColumnName().equalsIgnoreCase(columnNameDrop))) {
                        List<ColumnInfo> columnInfoList = tableInfo.getColumnInfoList().stream()
                                .filter(q -> !q.getColumnName().equalsIgnoreCase(columnNameDrop))
                                .collect(Collectors.toList());
                        tableInfo.setColumnInfoList(columnInfoList);
                    }
                    break;
                case "RENAME":
                    String sourceColumnName = ctx.sourceColumnName().getText().trim().toUpperCase();
                    String targetColumnName = ctx.targetColumnName().getText().trim().toUpperCase();
                    // 列存在，才修改该列
                    if (tableInfo.getColumnInfoList()
                            .stream().anyMatch(q -> q.getColumnName().equalsIgnoreCase(sourceColumnName))
                            && tableInfo.getColumnInfoList()
                            .stream().noneMatch(q -> q.getColumnName().equalsIgnoreCase(targetColumnName))) {
                        List<ColumnInfo> columnInfoList = tableInfo.getColumnInfoList()
                                .stream().filter(q -> q.getColumnName().equalsIgnoreCase(sourceColumnName))
                                .collect(Collectors.toList());
                        columnInfo = columnInfoList.get(0);
                        tableInfo.getColumnInfoList().remove(columnInfoList.get(0));
                        columnInfo.setColumnName(targetColumnName);
                        columnInfo.setIsLoadFromDb(false);
                        tableInfo.getColumnInfoList().add(columnInfo);
                    }
                    break;
                default:
                    break;
            }

            // 添加表到context中
            List<TableInfo> tableInfoList = this.context.getSchemas().get(schemaName).getTableInfoList();
            // 先删除该表，后面重新加入修改后的表
            tableInfoList = tableInfoList.stream()
                    .filter(q -> !q.getTableName().equals(finalTableName)).collect(Collectors.toList());
            tableInfoList.add(tableInfo);
            this.context.getSchemas().get(schemaName).setTableInfoList(tableInfoList);
        }

        @Override
        public void enterDropTableClause(DB2Parser.DropTableClauseContext ctx) {
            String schemaName;
            DB2Parser.TableNameContext tableNameContext = ctx.tableName();
            if (tableNameContext != null) {
                if (tableNameContext.schemaName() == null) {
                    schemaName = this.context.getCurrentSchema().get();
                } else {
                    schemaName = tableNameContext.schemaName().getText().trim().toUpperCase();
                }
                String tableName = CommonUtil.getNameWithoutSchema(tableNameContext.getText());
                Boolean existTable = this.context.isExistTable(schemaName, tableName);
                if (Boolean.TRUE.equals(existTable)) {
                    this.context.deleteTable(schemaName, tableName);
                }
            }
        }

        @Override
        public void enterCreateIndexStatement(DB2Parser.CreateIndexStatementContext ctx) {
            String schemaName;
            String tableName;
            String indexName = ctx.indexName().getText();
            List<String> columnList = new CopyOnWriteArrayList<>();
            DB2Parser.TableNameContext tableNameContext = ctx.tableName();
            if (tableNameContext.schemaName() == null) {
                schemaName = this.context.getCurrentSchema().get();
            } else {
                schemaName = tableNameContext.schemaName().getText();
            }

            // 校验表是否存在
            tableName = CommonUtil.getNameWithoutSchema(tableNameContext.getText());
            schemaName = schemaName.trim().toUpperCase();
            if (Boolean.FALSE.equals(this.context.isExistTable(schemaName, tableName))) {
                return;
            }

            indexName = CommonUtil.getNameWithoutSchema(indexName);
            // 校验索引是否存在
            Boolean existIndex = this.context.isExistIndex(schemaName, tableName, indexName);
            if (Boolean.TRUE.equals(existIndex)) {
                return;
            }

            // 校验列是否存在
            List<DB2Parser.ColumnNameContext> columnNameContexts = ctx.columnName();
            boolean isColumnExist = true;
            for (DB2Parser.ColumnNameContext columnNameContext : columnNameContexts) {
                String columnName = columnNameContext.getText().trim().toUpperCase();
                if (Boolean.FALSE.equals(this.context.isExistColumn(schemaName, tableName, columnName))) {
                    isColumnExist = false;
                    break;
                }
                columnList.add(columnNameContext.getText().trim().toUpperCase());
            }
            if (!isColumnExist) {
                return;
            }

            // 添加索引到context
            IndexInfo indexInfo = new IndexInfo();
            indexInfo.setIndexName(indexName);
            indexInfo.setOwnerName(schemaName);
            indexInfo.setTableName(tableName);
            indexInfo.setIndexType(ctx.UNIQUE() != null ? RuleConstant.INDEX_TYPE_UNIQUE : "");
            indexInfo.getColumnList().addAll(columnList);
            indexInfo.setIsLoadFromDb(false);
            this.context.getSchemas().get(schemaName).getIndexInfoList().add(indexInfo);
        }

        @Override
        public void enterRenameStatement(DB2Parser.RenameStatementContext ctx) {
            String schemaName;
            String tableNameOld;
            String tableNameNew;
            String indexNameOld;
            String indexNameNew;
            List<DB2Parser.TableNameContext> tableNameContexts = ctx.tableName();
            if (CollectionUtils.isNotEmpty(tableNameContexts)) {
                DB2Parser.TableNameContext tableNameContextOld = tableNameContexts.get(0);
                DB2Parser.TableNameContext tableNameContextNew = tableNameContexts.get(1);
                if (tableNameContextOld.schemaName() == null) {
                    schemaName = this.context.getCurrentSchema().get();
                } else {
                    schemaName = tableNameContextOld.schemaName().getText().trim().toUpperCase();
                }
                tableNameOld = CommonUtil.getNameWithoutSchema(tableNameContextOld.getText());
                if (Boolean.FALSE.equals(this.context.isExistTable(schemaName, tableNameOld.trim().toUpperCase()))) {
                    return;
                }
                if (tableNameContextNew.schemaName() == null) {
                    schemaName = this.context.getCurrentSchema().get();
                } else {
                    schemaName = tableNameContextNew.schemaName().getText().trim().toUpperCase();
                }
                tableNameNew = CommonUtil.getNameWithoutSchema(tableNameContextNew.getText());
                if (Boolean.TRUE.equals(this.context.isExistTable(schemaName, tableNameNew.trim().toUpperCase()))) {
                    return;
                }

                String finalTableNameOld = tableNameOld;
                String finalTableNameNew = tableNameNew;
                this.context.getSchemas().get(schemaName).getTableInfoList().forEach(tableInfo -> {
                    if (finalTableNameOld.equalsIgnoreCase(tableInfo.getTableName())) {
                        tableInfo.setTableName(finalTableNameNew.trim().toUpperCase());
                    }
                });
            }

            // 索引名修改的处理
            List<DB2Parser.IndexNameContext> indexNameContexts = ctx.indexName();
            if (CollectionUtils.isNotEmpty(indexNameContexts)) {
                DB2Parser.IndexNameContext indexNameContextOld = indexNameContexts.get(0);
                DB2Parser.IndexNameContext indexNameContextNew = indexNameContexts.get(1);
                if (indexNameContextOld.schemaName() == null) {
                    schemaName = this.context.getCurrentSchema().get();
                } else {
                    schemaName = indexNameContextOld.schemaName().getText().trim().toUpperCase();
                }
                indexNameOld = CommonUtil.getNameWithoutSchema(indexNameContextOld.getText());
                String finalIndexNameOld = indexNameOld;
                List<IndexInfo> indexInfoList = this.context.getSchemas().get(schemaName).getIndexInfoList()
                        .stream().filter(q -> q.getIndexName().equalsIgnoreCase(finalIndexNameOld))
                        .collect(Collectors.toList());
                if (CollectionUtils.isEmpty(indexInfoList)) {
                    return;
                }

                if (indexNameContextNew.schemaName() == null) {
                    schemaName = this.context.getCurrentSchema().get();
                } else {
                    schemaName = indexNameContextNew.schemaName().getText().trim().toUpperCase();
                }
                indexNameNew = CommonUtil.getNameWithoutSchema(indexNameContextNew.getText());
                String finalIndexNameNew = indexNameNew;
                indexInfoList = this.context.getSchemas().get(schemaName).getIndexInfoList()
                        .stream().filter(q -> q.getIndexName().equalsIgnoreCase(finalIndexNameNew))
                        .collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(indexInfoList)) {
                    return;
                }

                this.context.getSchemas().get(schemaName).getIndexInfoList().forEach(indexInfo -> {
                    if (finalIndexNameOld.equalsIgnoreCase(indexInfo.getIndexName())) {
                        indexInfo.setIndexName(finalIndexNameNew);
                    }
                });
            }
        }

        @Override
        public void enterDropIndexClause(DB2Parser.DropIndexClauseContext ctx) {
            String schemaName;
            String indexName;
            DB2Parser.IndexNameContext indexNameContext = ctx.indexName();
            if (indexNameContext.schemaName() == null) {
                schemaName = this.context.getCurrentSchema().get();
            } else {
                schemaName = indexNameContext.schemaName().getText().trim().toUpperCase();
            }
            indexName = indexNameContext.getText().trim().toUpperCase();
            indexName = CommonUtil.getNameWithoutSchema(indexName);
            if (this.context.getSchemas().get(schemaName) == null) {
                return;
            }

            if (Boolean.FALSE.equals(this.context.isExistIndex(schemaName, "", indexName))) {
                return;
            }

            String finalIndexName = indexName;
            List<IndexInfo> indexInfoList = this.context.getSchemas().get(schemaName).getIndexInfoList()
                    .stream().filter(q -> q.getIndexName().equalsIgnoreCase(finalIndexName))
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(indexInfoList)) {
                for (IndexInfo indexInfo : indexInfoList) {
                    this.context.deleteIndex(schemaName, indexInfo.getTableName(), indexName);
                }
            }
        }

        /***
         * 递归方法用于获取实际的CHECK条件
         * @param searchConditionContext 搜索条件上下文
         * @return 条件字符串
         */
        private String getCheckCondition(DB2Parser.SearchConditionContext searchConditionContext) {
            StringBuilder builder = new StringBuilder();
            int childCount = searchConditionContext.getChildCount();
            for (int i = 0; i < childCount; i++) {
                ParseTree child = searchConditionContext.getChild(i);
                if (child instanceof DB2Parser.PredicateContext) {
                    builder.append(getPredicate((DB2Parser.PredicateContext) child));
                } else if (child instanceof DB2Parser.SearchConditionContext) {
                    builder.append(getCheckCondition((DB2Parser.SearchConditionContext) child));
                } else {
                    int size = child.getChildCount();
                    if (size == 0) {
                        builder.append(child.getText()).append(RuleConstant.BLANK_SPACE);
                        continue;
                    }
                    for (int j = 0;j < size;j++) {
                        builder.append(child.getChild(j).getText().toUpperCase()).append(RuleConstant.BLANK_SPACE);
                    }
                }
            }
            return builder.toString();
        }

        /***
         * 递归方法用于获取实际的谓词条件
         * @param predicateContext 上下文
         * @return 字符串
         */
        private String getPredicate(DB2Parser.PredicateContext predicateContext) {
            StringBuilder builder = new StringBuilder(100);
            int childCount = predicateContext.getChildCount();
            for (int i = 0; i < childCount; i++) {
                ParseTree child = predicateContext.getChild(i);
                if (child instanceof DB2Parser.PredicateContext || child instanceof DB2Parser.SearchConditionContext) {
                    assert child instanceof DB2Parser.SearchConditionContext;
                    builder.append("(").append(getCheckCondition((DB2Parser.SearchConditionContext) child)).append(")");
                } else {
                    int size = child.getChildCount();
                    if (size == 0) {
                        continue;
                    }
                    for (int j = 0;j < size;j++) {
                        builder.append(child.getChild(j).getText().toUpperCase()).append(RuleConstant.BLANK_SPACE);
                    }
                }
            }
            return builder.toString();
        }

        /**
         * 获取schema和tableName
         *
         * @param tableName 表名
         * @return schema和tableName的列表
         */
        private List<String> getSchemaAndTableName(String tableName) {
            List<String> result = new ArrayList<>(2);
            String[] tableNameSplit = StringUtils.split(tableName, ".");
            if (tableNameSplit.length == 1) {
                result.add(this.context.getCurrentSchema().get());
                result.add(tableNameSplit[0].trim().toUpperCase());
            }
            if (tableNameSplit.length == 2) {
                result.add(tableNameSplit[0].trim().toUpperCase());
                result.add(tableNameSplit[1].trim().toUpperCase());
            }
            return result;
        }
    }

    /**
     * 校验基础对象Listener
     */
    public static class ValidateBasicObjectListener extends DB2ParserBaseListener {
        /***
         * 是否是select，true：是；false：否 默认：false
         */
        private boolean isSelect = false;
        private final Context context;
        private final ContextResponse contextResponse = new ContextResponse(1, "");

        public ValidateBasicObjectListener(Context context) {
            this.context = context;
        }

        @Override
        public void enterCreateSchemaStatement(DB2Parser.CreateSchemaStatementContext ctx) {
            String schema = ctx.schemaName().getText().trim().toUpperCase();
            Boolean existSchema = context.isExistSchema(schema);
            if (Boolean.TRUE.equals(existSchema)) {
                contextResponse.setCode(0);
                contextResponse.setMessage(String.format("schema:%s已存在", schema));
            }
        }

        @Override
        public void enterDropSchemaClause(DB2Parser.DropSchemaClauseContext ctx) {
            String schema = ctx.schemaName().getText().trim().toUpperCase();
            Boolean existSchema = context.isExistSchema(schema);
            if (Boolean.FALSE.equals(existSchema)) {
                contextResponse.setCode(0);
                contextResponse.setMessage(String.format(RuleConstant.SCHEMA_NOT_EXIST, schema));
            }
        }

        @Override
        public void enterCreateTableStatement(DB2Parser.CreateTableStatementContext ctx) {
            String schemaName;
            String tableName = ctx.tableName(0).getText();
            List<String> schemaAndTableName = getSchemaAndTableName(tableName);
            schemaName = schemaAndTableName.get(0);
            tableName = schemaAndTableName.get(1);
            Boolean existTable = context.isExistTable(schemaName, tableName);
            if (Boolean.TRUE.equals(existTable)) {
                contextResponse.setCode(0);
                contextResponse.setMessage(String.format("表名:%s已存在", tableName));
            }
        }

        @Override
        public void enterCreateTableColumnDefinition(DB2Parser.CreateTableColumnDefinitionContext ctx) {
            String schemaName;
            String tableName = ctx.getParent().getChild(2).getText();
            List<String> schemaAndTableName = getSchemaAndTableName(tableName);
            schemaName = schemaAndTableName.get(0);
            tableName = schemaAndTableName.get(1);
            TableInfo tableInfo;
            String finalTableName = tableName;
            if (!this.context.getSchemas().containsKey(schemaName.trim().toUpperCase())) {
                SchemaInfo schemaInfo = new SchemaInfo();
                this.context.getSchemas().put(schemaName.trim().toUpperCase(), schemaInfo);
            }
            List<TableInfo> tableInfoList = this.context.getSchemas().get(schemaName).getTableInfoList().stream()
                    .filter(q -> q.getTableName().equalsIgnoreCase(finalTableName)).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(tableInfoList)) {
                tableInfo = tableInfoList.get(0);
                if (tableInfo.getColumnInfoList().stream()
                        .anyMatch(q -> q.getColumnName().equals(ctx.columnName().getText()))) {
                    contextResponse.setCode(0);
                    contextResponse.setMessage(String.format("列:%s已存在", tableName));
                }
            }
        }

        @Override
        public void enterAlterTableStatement(DB2Parser.AlterTableStatementContext ctx) {
            String schemaName;
            String tableName = ctx.alterTableName().getText();
            List<String> schemaAndTableName = getSchemaAndTableName(tableName);
            schemaName = schemaAndTableName.get(0);
            tableName = schemaAndTableName.get(1);
            Boolean existTable = context.isExistTable(schemaName, tableName);
            if (Boolean.FALSE.equals(existTable)) {
                contextResponse.setCode(0);
                contextResponse.setMessage(String.format(RuleConstant.TABLENAME_NOT_EXIST,
                        ctx.alterTableName().getText()));
            }
        }

        @Override
        public void enterAlterTableOptionList(DB2Parser.AlterTableOptionListContext ctx) {
            String schemaName;
            String tableName = ctx.getParent().getChild(2).getText();
            List<String> schemaAndTableName = getSchemaAndTableName(tableName);
            schemaName = schemaAndTableName.get(0);
            tableName = schemaAndTableName.get(1);
            TableInfo tableInfo;
            if (Boolean.FALSE.equals(this.context.isExistTable(schemaName, tableName))) {
                contextResponse.setCode(0);
                contextResponse.setMessage(String.format(RuleConstant.TABLENAME_NOT_EXIST, tableName));
                return;
            }

            String finalTableName = tableName;
            String columnName = "";
            tableInfo = this.context.getSchemas().get(schemaName).getTableInfoList().stream()
                    .filter(q -> q.getTableName().equals(finalTableName)).collect(Collectors.toList()).get(0);
            switch (ctx.getChild(0).getText().toUpperCase()) {
                case "ADD":
                    if (ctx.columnAlteration() != null && ctx.columnAlteration().columnName() != null) {
                        columnName = ctx.columnAlteration().columnName().getText().trim().toUpperCase();
                    }

                    // 列已存在，不能新增
                    String finalColumnName = columnName;
                    if (tableInfo.getColumnInfoList()
                            .stream().anyMatch(q -> q.getColumnName().equalsIgnoreCase(finalColumnName))) {
                        contextResponse.setCode(0);
                        contextResponse.setMessage(String.format("列名:%s已存在",
                                ctx.columnAlteration().columnName().getText()));
                        return;
                    }
                    break;
                case "RENAME":
                    String sourceColumnName = ctx.sourceColumnName().getText().trim().toUpperCase();
                    String targetColumnName = ctx.targetColumnName().getText().trim().toUpperCase();
                    // 源列不存在
                    if (tableInfo.getColumnInfoList()
                            .stream().noneMatch(q -> q.getColumnName().equalsIgnoreCase(sourceColumnName))) {
                        contextResponse.setCode(0);
                        contextResponse.setMessage(String.format("列名:%s不存在", ctx.sourceColumnName().getText()));
                        return;
                    }
                    // 目标列存在
                    if (tableInfo.getColumnInfoList()
                            .stream().anyMatch(q -> q.getColumnName().equalsIgnoreCase(targetColumnName))) {
                        contextResponse.setCode(0);
                        contextResponse.setMessage(String.format("列名:%s已存在", ctx.targetColumnName().getText()));
                    }
                    break;
                case "DROP":
                    columnName = ctx.columnName().getText();
                    // 列不存在，不能删除
                    String realColumnName = columnName;
                    if (tableInfo.getColumnInfoList()
                            .stream().noneMatch(q -> q.getColumnName().equalsIgnoreCase(realColumnName))) {
                        contextResponse.setCode(0);
                        contextResponse.setMessage(String.format("列名:%s不存在", columnName));
                    }
                    break;
                default:
                    break;
            }
        }

        @Override
        public void enterDropTableClause(DB2Parser.DropTableClauseContext ctx) {
            String schemaName;
            DB2Parser.TableNameContext tableNameContext = ctx.tableName();
            if (tableNameContext != null) {
                if (tableNameContext.schemaName() == null) {
                    schemaName = this.context.getCurrentSchema().get();
                } else {
                    schemaName = tableNameContext.schemaName().getText().trim().toUpperCase();
                    if (StringUtils.isNotEmpty(schemaName)) {
                        // 校验schema是否存在
                        Boolean existSchema = context.isExistSchema(schemaName.trim().toUpperCase());
                        if (Boolean.FALSE.equals(existSchema)) {
                            contextResponse.setCode(0);
                            contextResponse.setMessage(String.format(RuleConstant.SCHEMA_NOT_EXIST, schemaName));
                        }
                    }
                }
                String tableName = CommonUtil.getNameWithoutSchema(tableNameContext.getText());
                Boolean existTable = this.context.isExistTable(schemaName, tableName);
                if (Boolean.FALSE.equals(existTable)) {
                    contextResponse.setCode(0);
                    contextResponse.setMessage(String.format(RuleConstant.TABLENAME_NOT_EXIST,
                            tableNameContext.getText()));
                }
            }
        }

        @Override
        public void enterCreateIndexStatement(DB2Parser.CreateIndexStatementContext ctx) {
            String schemaName;
            String tableName;
            String indexName = CommonUtil.getNameWithoutSchema(ctx.indexName().getText());
            DB2Parser.TableNameContext tableNameContext = ctx.tableName();
            if (tableNameContext.schemaName() == null) {
                schemaName = this.context.getCurrentSchema().get();
            } else {
                schemaName = tableNameContext.schemaName().getText();
                if (StringUtils.isNotEmpty(schemaName.trim())) {
                    // 校验schema是否存在
                    Boolean existSchema = context.isExistSchema(schemaName.trim().toUpperCase());
                    if (Boolean.FALSE.equals(existSchema)) {
                        contextResponse.setCode(0);
                        contextResponse.setMessage(String.format(RuleConstant.SCHEMA_NOT_EXIST, schemaName));
                    }
                }
            }

            // 校验表是否存在
            tableName = CommonUtil.getNameWithoutSchema(tableNameContext.getText());
            if (Boolean.FALSE.equals(this.context.isExistTable(schemaName, tableName))) {
                contextResponse.setCode(0);
                contextResponse.setMessage(String.format(RuleConstant.TABLENAME_NOT_EXIST,
                        tableNameContext.getText()));
                return;
            }

            // 校验索引是否存在
            Boolean existIndex = this.context.isExistIndex(schemaName, tableName, indexName);
            if (Boolean.TRUE.equals(existIndex)) {
                contextResponse.setCode(0);
                contextResponse.setMessage(String.format("索引:%s已存在", indexName));
                return;
            }

            // 校验列是否存在
            List<DB2Parser.ColumnNameContext> columnNameContexts = ctx.columnName();
            for (DB2Parser.ColumnNameContext columnNameContext : columnNameContexts) {
                String columnName = columnNameContext.getText().trim().toUpperCase();
                if (Boolean.FALSE.equals(this.context.isExistColumn(schemaName, tableName, columnName))) {
                    contextResponse.setCode(0);
                    contextResponse.setMessage(String.format("列:%s不存在", columnNameContext.getText()));
                    return;
                }
            }
        }

        @Override
        public void enterRenameStatement(DB2Parser.RenameStatementContext ctx) {
            String schemaName;
            String tableNameOld;
            String tableNameNew;
            String indexNameOld;
            String indexNameNew;
            List<DB2Parser.TableNameContext> tableNameContexts = ctx.tableName();
            if (CollectionUtils.isNotEmpty(tableNameContexts)) {
                DB2Parser.TableNameContext tableNameContextOld = tableNameContexts.get(0);
                DB2Parser.TableNameContext tableNameContextNew = tableNameContexts.get(1);
                if (tableNameContextOld.schemaName() == null) {
                    schemaName = this.context.getCurrentSchema().get();
                } else {
                    schemaName = tableNameContextOld.schemaName().getText().trim().toUpperCase();
                    if (StringUtils.isNotEmpty(schemaName)) {
                        // 校验schema是否存在
                        Boolean existSchema = context.isExistSchema(schemaName.trim().toUpperCase());
                        if (Boolean.FALSE.equals(existSchema)) {
                            contextResponse.setCode(0);
                            contextResponse.setMessage(String.format(RuleConstant.SCHEMA_NOT_EXIST, schemaName));
                        }
                    }
                }
                tableNameOld = CommonUtil.getNameWithoutSchema(tableNameContextOld.getText());
                if (Boolean.FALSE.equals(this.context.isExistTable(schemaName, tableNameOld))) {
                    contextResponse.setCode(0);
                    contextResponse.setMessage(String.format("表:%s不存在", tableNameOld));
                    return;
                }
                if (tableNameContextNew.schemaName() == null) {
                    schemaName = this.context.getCurrentSchema().get();
                } else {
                    schemaName = tableNameContextNew.schemaName().getText().trim().toUpperCase();
                    if (StringUtils.isNotEmpty(schemaName)) {
                        // 校验schema是否存在
                        Boolean existSchema = context.isExistSchema(schemaName.trim().toUpperCase());
                        if (Boolean.FALSE.equals(existSchema)) {
                            contextResponse.setCode(0);
                            contextResponse.setMessage(String.format(RuleConstant.SCHEMA_NOT_EXIST, schemaName));
                        }
                    }
                }
                tableNameNew = CommonUtil.getNameWithoutSchema(tableNameContextNew.getText());
                if (Boolean.TRUE.equals(this.context.isExistTable(schemaName, tableNameNew))) {
                    contextResponse.setCode(0);
                    contextResponse.setMessage(String.format("表:%s已存在", tableNameNew));
                    return;
                }
            }

            // 索引名修改的处理
            List<DB2Parser.IndexNameContext> indexNameContexts = ctx.indexName();
            if (CollectionUtils.isNotEmpty(indexNameContexts)) {
                DB2Parser.IndexNameContext indexNameContextOld = indexNameContexts.get(0);
                DB2Parser.IndexNameContext indexNameContextNew = indexNameContexts.get(1);
                if (indexNameContextOld.schemaName() == null) {
                    schemaName = this.context.getCurrentSchema().get();
                } else {
                    schemaName = indexNameContextOld.schemaName().getText().trim().toUpperCase();
                    if (StringUtils.isNotEmpty(schemaName)) {
                        // 校验schema是否存在
                        Boolean existSchema = context.isExistSchema(schemaName.trim().toUpperCase());
                        if (Boolean.FALSE.equals(existSchema)) {
                            contextResponse.setCode(0);
                            contextResponse.setMessage(String.format(RuleConstant.SCHEMA_NOT_EXIST, schemaName));
                        }
                    }
                }
                indexNameOld = CommonUtil.getNameWithoutSchema(indexNameContextOld.getText());
                String finalIndexNameOld = indexNameOld;
                List<IndexInfo> indexInfoList = this.context.getSchemas().get(schemaName).getIndexInfoList()
                        .stream().filter(q -> q.getIndexName().equalsIgnoreCase(finalIndexNameOld))
                        .collect(Collectors.toList());
                if (CollectionUtils.isEmpty(indexInfoList)) {
                    contextResponse.setCode(0);
                    contextResponse.setMessage(String.format("索引:%s不存在", indexNameOld));
                    return;
                }

                if (indexNameContextNew.schemaName() == null) {
                    schemaName = this.context.getCurrentSchema().get();
                } else {
                    schemaName = indexNameContextNew.schemaName().getText().trim().toUpperCase();
                    if (StringUtils.isNotEmpty(schemaName)) {
                        // 校验schema是否存在
                        Boolean existSchema = context.isExistSchema(schemaName.trim().toUpperCase());
                        if (Boolean.FALSE.equals(existSchema)) {
                            contextResponse.setCode(0);
                            contextResponse.setMessage(String.format(RuleConstant.SCHEMA_NOT_EXIST, schemaName));
                        }
                    }
                }
                indexNameNew = CommonUtil.getNameWithoutSchema(indexNameContextNew.getText());
                String finalIndexNameNew = indexNameNew;
                indexInfoList = this.context.getSchemas().get(schemaName).getIndexInfoList()
                        .stream().filter(q -> q.getIndexName().equalsIgnoreCase(finalIndexNameNew))
                        .collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(indexInfoList)) {
                    contextResponse.setCode(0);
                    contextResponse.setMessage(String.format("索引:%s已存在", indexNameNew));
                }
            }
        }

        @Override
        public void enterDropIndexClause(DB2Parser.DropIndexClauseContext ctx) {
            String schemaName;
            String indexName;
            DB2Parser.IndexNameContext indexNameContext = ctx.indexName();
            if (indexNameContext.schemaName() == null) {
                schemaName = this.context.getCurrentSchema().get().trim().toUpperCase();
            } else {
                schemaName = indexNameContext.schemaName().getText().trim().toUpperCase();
                if (StringUtils.isNotEmpty(schemaName)) {
                    // 校验schema是否存在
                    Boolean existSchema = context.isExistSchema(schemaName.trim().toUpperCase());
                    if (Boolean.FALSE.equals(existSchema)) {
                        contextResponse.setCode(0);
                        contextResponse.setMessage(String.format(RuleConstant.SCHEMA_NOT_EXIST, schemaName));
                    }
                }
            }
            indexName = CommonUtil.getNameWithoutSchema(indexNameContext.getText());
            if (this.context.getSchemas().get(schemaName) == null) {
                this.context.getSchemas().put(schemaName, new SchemaInfo());
                contextResponse.setCode(1);
                return;
            }

            if (Boolean.FALSE.equals(this.context.isExistIndex(schemaName, "", indexName))) {
                contextResponse.setCode(0);
                contextResponse.setMessage(String.format("Drop索引:%s不存在", indexNameContext.getText()));
            }
        }

        /**
         * 1.基础对象校验增加对schema和table的insert、update、delete，select校验
         * 2.对于列的修改要求如下：
         * update：只检查set后的列是否存在，列后面条件中的列不校验，where条件中的列不校验
         * delete：校验where后面的列，列关联子查询中列不校验
         * insert：校验insert into test(column1,...),中的column1...，where条件后的列不校验
         * select：列不校验
         */
        @Override
        public void enterInsertStatement(DB2Parser.InsertStatementContext ctx) {
            String schemaName;
            String tableName;
            DB2Parser.TableNameContext tableNameContext = ctx.tableName();
            List<String> schemaAndTableName = getSchemaAndTableName(tableNameContext.getText());
            schemaName = schemaAndTableName.get(0);
            tableName = schemaAndTableName.get(1);
            // 校验schema和table是否存在
            if (validateSchemaAndTableExist(schemaName, tableName)) {
                return;
            }
            // 校验insert into 表名(列列表)中的列是否存在，不存在报错
            List<String> columnNameList = ctx.columnName().stream()
                    .map(RuleContext::getText).collect(Collectors.toList());
            validateColumnExist(columnNameList, schemaName, tableName);
        }

        @Override
        public void enterUpdateStatement(DB2Parser.UpdateStatementContext ctx) {
            String schemaName;
            String tableName;
            DB2Parser.TableNameContext tableNameContext = ctx.searchedUpdate().tableName();
            List<String> schemaAndTableName = getSchemaAndTableName(tableNameContext.getText());
            schemaName = schemaAndTableName.get(0);
            tableName = schemaAndTableName.get(1);
            // 校验schema和table是否存在
            if (validateSchemaAndTableExist(schemaName, tableName)) {
                return;
            }
            // 校验update：只检查set后的列是否存在，列后面条件中的列不校验，where条件中的列不校验
            List<String> columnNameList = ctx.searchedUpdate().assignmentClause().columnName().stream()
                    .map(RuleContext::getText).collect(Collectors.toList());
            validateColumnExist(columnNameList, schemaName, tableName);
        }

        @Override
        public void enterDeleteStatement(DB2Parser.DeleteStatementContext ctx) {
            String schemaName;
            String tableName;
            DB2Parser.TableNameContext tableNameContext = ctx.searchedDelete().tableName();
            List<String> schemaAndTableName = getSchemaAndTableName(tableNameContext.getText());
            schemaName = schemaAndTableName.get(0);
            tableName = schemaAndTableName.get(1);
            // 校验schema和table是否存在
            if (validateSchemaAndTableExist(schemaName, tableName)) {
                return;
            }
            // 校验delete：校验where后面的列，列关联子查询中列不校验
            List<DB2Parser.PredicateContext> predicateContextList = ctx.searchedDelete().searchCondition().predicate();
            if (CollectionUtils.isNotEmpty(predicateContextList)) {
                List<String> columnNameList = predicateContextList.stream()
                        .map(q->q.getChild(0).getChild(0).getText()).collect(Collectors.toList());
                validateColumnExist(columnNameList, schemaName, tableName);
            }
        }

        // select：列不校验,只校验from后的schema和table是否存在
        @Override
        public void enterSqlStatement(DB2Parser.SqlStatementContext ctx) {
            if (ctx.query() != null) {
                isSelect = true;
            }
        }

        @Override
        public void exitFromClause(DB2Parser.FromClauseContext ctx) {
            if (Boolean.FALSE.equals(isSelect)) {
                return;
            }
            List<DB2Parser.TableReferenceContext> tableReferenceContexts = ctx.tableReference();
            if (CollectionUtils.isEmpty(tableReferenceContexts)) {
                return;
            }
            for (DB2Parser.TableReferenceContext tableReferenceContext : tableReferenceContexts) {
                String table = tableReferenceContext.singleTableReference().tableName().getText();
                List<String> schemaAndTableName = getSchemaAndTableName(table);
                String schemaName = schemaAndTableName.get(0);
                String tableName = schemaAndTableName.get(1);
                // 校验schema和table是否存在
                if (validateSchemaAndTableExist(schemaName, tableName)) {
                    return;
                }
            }
        }

        @Override
        public void visitTerminal(TerminalNode node) {
            ParseTree parent = node.getParent();
            if (parent instanceof DB2Parser.TableReferenceContext) {
                List<DB2Parser.TableReferenceContext> tableNameContexts =
                        ((DB2Parser.TableReferenceContext) parent).tableReference();
                for (DB2Parser.TableReferenceContext tableReferenceContext : tableNameContexts) {
                    String tableName = tableReferenceContext.singleTableReference().tableName().getText();
                    List<String> schemaAndTableName = getSchemaAndTableName(tableName);
                    String schemaName = schemaAndTableName.get(0);
                    String actualTableName = schemaAndTableName.get(1);
                    // 校验schema和table是否存在
                    validateSchemaAndTableExist(schemaName, actualTableName);
                }
            }
        }

        @Override
        public void exitSubSelect(DB2Parser.SubSelectContext ctx) {
            if (Boolean.FALSE.equals(isSelect)) {
                return;
            }
            List<DB2Parser.TableReferenceContext> tableReferenceContexts = ctx.fromClause().tableReference();
            if (CollectionUtils.isEmpty(tableReferenceContexts)) {
                return;
            }
            for (DB2Parser.TableReferenceContext tableReferenceContext : tableReferenceContexts) {
                String table = tableReferenceContext.singleTableReference().tableName().getText();
                List<String> schemaAndTableName = getSchemaAndTableName(table);
                String schemaName = schemaAndTableName.get(0);
                String tableName = schemaAndTableName.get(1);
                // 校验schema和table是否存在
                if (validateSchemaAndTableExist(schemaName, tableName)) {
                    return;
                }
            }
        }

        /**
         * 获取schema和tableName
         *
         * @param tableName 表名
         * @return schema和tableName的列表
         */
        private List<String> getSchemaAndTableName(String tableName) {
            String schemaName = "";
            String realTableName = "";
            List<String> result = new ArrayList<>();
            String[] tableNameSplit = StringUtils.split(tableName, ".");
            if (tableNameSplit.length == 1) {
                result.add(context.getCurrentSchema().get());
                result.add(tableNameSplit[0].trim().toUpperCase());
            }
            if (tableNameSplit.length == 2) {
                result.add(tableNameSplit[0].trim().toUpperCase());
                result.add(tableNameSplit[1].trim().toUpperCase());
                if (StringUtils.isNotEmpty(tableNameSplit[0].trim())) {
                schemaName = this.context.getCurrentSchema().get();
                realTableName = tableNameSplit[0].replaceAll("\"", "").trim().toUpperCase();
            } else if (tableNameSplit.length == 2) {
                schemaName = tableNameSplit[0].replaceAll("\"", "").trim().toUpperCase();
                realTableName = tableNameSplit[1].replaceAll("\"", "").trim().toUpperCase();
                if (StringUtils.isNotEmpty(schemaName)) {
                    // 校验schema是否存在
                    Boolean existSchema = context.isExistSchema(tableNameSplit[0].trim().toUpperCase());
                    if (Boolean.FALSE.equals(existSchema)) {
                    Boolean existSchema = context.isExistSchema(schemaName);
                    if (!existSchema) {
                        contextResponse.setCode(0);
                        contextResponse.setMessage(String.format(RuleConstant.SCHEMA_NOT_EXIST,
                                tableNameSplit[0].trim()));
                        contextResponse.setMessage(String.format("schema:%s不存在", schemaName));
                    }
                }
            }
            result.add(schemaName);
            result.add(realTableName);
            return result;
        }

        /**
         * 校验schema和table是否存在
         * @param schemaName schema名
         * @param tableName 表名
         */
        private boolean validateSchemaAndTableExist(String schemaName, String tableName) {
            Boolean existSchema = context.isExistSchema(schemaName);
            if (Boolean.FALSE.equals(existSchema)) {
                contextResponse.setCode(0);
                contextResponse.setMessage(String.format(RuleConstant.SCHEMA_NOT_EXIST, schemaName));
                return true;
            }
            Boolean existTable = context.isExistTable(schemaName, tableName);
            if (Boolean.FALSE.equals(existTable)) {
                contextResponse.setCode(0);
                contextResponse.setMessage(String.format(RuleConstant.TABLENAME_NOT_EXIST, tableName));
                return true;
            }
            return false;
        }

        /**
         * 校验列是否存在
         * @param columnNameList 列列表
         * @param schemaName schema名
         * @param tableName 表名
         */
        private void validateColumnExist(List<String> columnNameList, String schemaName, String tableName) {
            if (MapUtils.isEmpty(context.getSchemas()) || !context.getSchemas().containsKey(schemaName)) {
                return;
            }
            List<TableInfo> tableInfoList = context.getSchemas().get(schemaName).getTableInfoList();
            final String finalTableName = tableName;
            if (CollectionUtils.isNotEmpty(tableInfoList)
                    && tableInfoList.stream().anyMatch(q->q.getTableName().equalsIgnoreCase(finalTableName))) {
                Optional<TableInfo> tableInfoOptional = tableInfoList.stream()
                        .filter(q -> q.getTableName().equalsIgnoreCase(finalTableName)).findFirst();
                if (tableInfoOptional.isPresent()) {
                    List<ColumnInfo> columnInfoList = tableInfoOptional.get().getColumnInfoList();
                    if (CollectionUtils.isEmpty(columnInfoList)) {
                        return;
                    }
                    for (String columnName : columnNameList) {
                        if (columnInfoList.stream().noneMatch(q->q.getColumnName().equalsIgnoreCase(columnName))) {
                            contextResponse.setCode(0);
                            contextResponse.setMessage(String.format("列:%s不存在", columnName));
                            break;
                        }
                    }
                }
            }
        }
    }
}
