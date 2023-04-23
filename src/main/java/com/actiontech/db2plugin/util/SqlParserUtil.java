package com.actiontech.db2plugin.util;

import com.actiontech.db2plugin.bean.SqlParserResult;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.ParserTypeEnum;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.actiontech.db2plugin.grpc.Table;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.oracle.ast.stmt.OracleMultiInsertStatement;
import com.alibaba.druid.sql.dialect.oracle.ast.stmt.OracleSelectTableReference;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitorAdapter;
import com.alibaba.druid.sql.parser.Lexer;
import com.alibaba.druid.sql.parser.SQLParser;
import com.alibaba.druid.sql.parser.SQLParserFeature;
import com.alibaba.druid.sql.parser.Token;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.exception.ExceptionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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
        List<String> pieces = new ArrayList<>();
        StringBuilder stringBuilder = new StringBuilder();
        SQLParser sqlParser = new SQLParser(sql, RuleConstant.DB_TYPE);
        Lexer lexer = sqlParser.getLexer();
        Token token = lexer.token();
        int start = 0;
        while (token != Token.EOF) {
            if (token == Token.SEMI) {
                int pos = lexer.pos();
                stringBuilder.append(sql.substring(start, pos));
                if (stringBuilder.charAt(stringBuilder.length() - 1) == ';') {
                    stringBuilder.deleteCharAt(stringBuilder.length() - 1);
                }
                start = pos;
                pieces.add(stringBuilder.toString());
                stringBuilder.delete(0, stringBuilder.length());
            }
            lexer.nextToken();
            token = lexer.token();
        }
        if (start < sql.length()) {
            String lastSql = sql.substring(start, sql.length());
            if (lastSql.charAt(lastSql.length() - 1) == ';') {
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
    public static String classifySQL(String sql) {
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
     * 参数化oracle sql
     * @param sql sql语句
     * @return 替换后的sql
     */
    public static String parameterizeOracleSql(String sql) {
        // TODO
        return sql;
    }

    /**
    Oracle 里面库表对象命名可能是两种形式，一种是双引号包裹，另一种是无双引号包裹。例如: "t1", t1 都是可行的。
    区别:
    在 Oracle 里默认是不区分大小写的, t1、T1 在数据库里都是指代的T1, 即转化为大写形式；只有带双引号才显式的申明大小写，
    即 "t1" 在数据库里为t1, "T1" 在数据库里为T1。另外对象名为数据库关键字时也必须使用双引号, 不过一般不建议这么用。
    */
    public static String normalizeName(String name) {
        if (name == null) {
            return null;
        } else {
            if (name.length() > 2) {
                char c0 = name.charAt(0);
                char x0 = name.charAt(name.length() - 1);
                if (c0 == '"' && x0 == '"') {
                    return name.substring(1, name.length() - 1);
                }
            }
            return name.toUpperCase();
        }
    }

    public static List<Table> extractTableFromSQL(String sql, String currentSchema) {
        List<Table> tables = new ArrayList<>();

        SQLStatement stmt = SQLUtils.parseSingleStatement(sql, RuleConstant.DB_TYPE);
        TableVisitor visitor = new TableVisitor();
        stmt.accept(visitor);
        List<SQLExprTableSource> tablesSources = visitor.getTables();

        for (SQLExprTableSource tableSource : tablesSources) {
            //  获取表名
            String tableName = normalizeName(tableSource.getTableName());
            //  获取库名
            String schemaName = normalizeName((tableSource.getSchema()));

            Table table = Table.newBuilder().setName(tableName).setSchema(
                    StringUtils.isNotEmpty(schemaName) ? schemaName : currentSchema).build();

            if (!tables.stream().anyMatch(t -> t.equals(table))) {
                tables.add(table);
            }
        }
        return tables;
    }

    /***
     * 解析sql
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
                log.error("{} parser failed:{},sql={}", parserTypeEnum.name(), ExceptionUtils.getFullStackTrace(e), sql);
                // 解析器无法解析类型
                sqlParserResult.setParserTypeEnum(ParserTypeEnum.UNKNOWN);
                sqlParserResult.setSqlTypeEnum(SqlTypeEnum.UNKNOWN);
            }
        } else {
            try {
                return druidParserSql(sql);
            } catch (Throwable e) {
                log.error("druid parser failed:{},sql={}", ExceptionUtils.getFullStackTrace(e), sql);
                try {
                    return antlrParserSql(sql);
                } catch (Throwable exc) {
                    log.error("antlr parser failed:{},sql={}", ExceptionUtils.getFullStackTrace(exc), sql);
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
        // TODO
        return new SqlParserResult(ParserTypeEnum.ANTLR,SqlTypeEnum.DQL);
    }

    private static SqlParserResult druidParserSql(String sql) throws Throwable {
        SqlParserResult sqlParserResult = new SqlParserResult(ParserTypeEnum.UNKNOWN, SqlTypeEnum.UNKNOWN);
        // 用druid进行解析
        List<SQLStatement> list = SQLUtils.parseStatements(sql, RuleConstant.DB_TYPE);
        if (CollectionUtils.isNotEmpty(list)) {
            sqlParserResult.setParserTypeEnum(ParserTypeEnum.DRUID);
            for (SQLStatement sqlStatement : list) {
                if (sqlStatement instanceof SQLSelectStatement) {
                    sqlParserResult.setSqlTypeEnum(SqlTypeEnum.DQL);
                    return sqlParserResult;
                }
                if (sqlStatement instanceof SQLCreateStatement || sqlStatement instanceof SQLAlterStatement
                        || sqlStatement instanceof SQLDropStatement) {
                    sqlParserResult.setSqlTypeEnum(SqlTypeEnum.DDL);
                    return sqlParserResult;
                }
                if (sqlStatement instanceof SQLInsertStatement || sqlStatement instanceof SQLUpdateStatement
                        || sqlStatement instanceof SQLDeleteStatement
                        || sqlStatement instanceof OracleMultiInsertStatement) {
                    sqlParserResult.setSqlTypeEnum(SqlTypeEnum.DML);
                    return sqlParserResult;
                }
                if (sqlStatement instanceof SQLGrantStatement) {
                    sqlParserResult.setSqlTypeEnum(SqlTypeEnum.DCL);
                    return sqlParserResult;
                }
            }
        }
        return sqlParserResult;
    }

    private static class TableVisitor extends OracleASTVisitorAdapter {
        private final List<SQLExprTableSource> tables = new ArrayList<>();

        @Override
        public boolean visit(OracleSelectTableReference x) {
            tables.add(x);
            return super.visit(x);
        }

        @Override
        public boolean visit(SQLExprTableSource x) {
            tables.add(x);
            return super.visit(x);
        }

        public List<SQLExprTableSource> getTables() {
            return tables;
        }
    }
}
