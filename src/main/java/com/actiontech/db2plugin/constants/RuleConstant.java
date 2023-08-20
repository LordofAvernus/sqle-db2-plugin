package com.actiontech.db2plugin.constants;

import com.alibaba.druid.DbType;

/**
 * 规则常量类
 *
 * @author zhsy
 * @Date 2023-03-03
 */
public class RuleConstant {
    public static final String DEFAULT_SINGLE_PARAM_KEY_NAME = "first_key";
    public static final String PARAM_TYPE_STRING = "string";
    public static final String PARAM_TYPE_INT = "int";
    public static final String PARAM_TYPE_BOOL = "bool";
    public static final String INDEX_COUNT = "index_count";
    public static final String LIKE_LEFT = " like '%";
    public static final String HINT = "/*+";
    public static final String HINT_STR = "--+";
    public static final String PERCENT_SIGN = "%";
    public static final String UNION = "union";
    public static final String BITMAP_AND = "BITMAP AND";
    public static final String PARALLEL = "parallel";
    public static final String SELECT_FOR_UPDATE = "select .* for +update";
    public static final String FOR_UPDATE = "forupdate";
    public static final String TRIGGER = "trigger";
    public static final String ROWNUM = "rownum";
    public static final String CHAR = "char";
    public static final String ONE_EQUAL_ONE = "1 = 1";
    public static final String DBA = "dba";
    public static final String GRANT = "grant ";
    public static final String HAVING = "having";

    /**
     * 审核规则等级
     */
    public static final String NORMAL = "normal";
    public static final String NOTICE = "notice";
    public static final String WARN = "warn";
    public static final String ERROR = "error";
    /**
     * 审核规则类型
     */
    public static final String RULE_TYPE_GLOBAL_CONFIG = "全局配置";
    public static final String RULE_TYPE_NAMING_CONVENTION = "命名规范";
    public static final String RULE_TYPE_INDEXING_CONVENTION = "索引规范";
    public static final String RULE_TYPE_DDL_CONVENTION = "DDL规范";
    public static final String RULE_TYPE_DML_CONVENTION = "DML规范";
    public static final String RULE_TYPE_DQL_CONVENTION = "DQL规范";
    public static final String RULE_TYPE_USAGE_SUGGESTION = "使用建议";
    public static final String RULE_TYPE_INDEX_OPTIMIZATION = "索引优化";
    public static final String RULE_TYPE_EXECUTE_PLAN = "执行计划";
    public static final String MERGE_JOIN_TABLES_WITHOUT_ANY_CONDITIONS = "CARTESIAN";
    public static final String MERGE_JOIN_TABLES_NEST_LOOP = "NESTED LOOPS";
    public static final String TABLE_ACCESS_OPERATION = "TABLE ACCESS";
    public static final String INTERNAL_FUNCTION = "INTERNAL_FUNCTION";
    public static final String FILTER_OPERATION = "FILTER";
    public static final String TABLE_ACCESS_FULL_OPTION = "FULL";
    public static final String INDEX_OPERATION = "INDEX";
    public static final String INDEX_SKIP_SCAN_OPTION = "SKIP SCAN";
    public static final String INDEX_FULL_SCAN_OPTION = "FULL SCAN";
    public static final String INDEX_FAST_FULL_SCAN_OPTION = "FAST FULL SCAN";
    public static final String TBSCAN = "TABLE SCAN";

    public static final DbType DB_TYPE = DbType.valueOf("db2");
    /**
     * 规则长度，目前为60
     */
    public static final int RULE_LENGTH = 60;
    /**
     * SQL语句类型
     */
    public static final String SQL_TYPE_DML = "dml";
    public static final String SQL_TYPE_DDL = "ddl";
    public static final String SQL_TYPE_DQL = "dql";
    /**
     * 英文;
     */
    public static final String SEMICOLON = ";";
    public static final char SINGLE_COMMA = ',';
    public static final String COMMA = ",";
    public static final String NEW_LINE_KEY = "\n";
    public static final String TAB_KEY = "\t";
    public static final String BLANK_SPACE = " ";
    public static final String BLANK = "";
    public static final String ASTERISK = "*";
    public static final String STRIKE_THROUGH = "-";
    public static final String UNDERLINE = "_";
    public static final String PRE_RULE = "com.actiontech.db2plugin.rulehandler.Rule";

    /**
     * 字符串常量
     */
    public static final String FIELD_ON = "on";
    public static final String FIELD_OR = "or";
    public static final String FIELD_TYPE = "type";
    public static final String FIELD_NUMBER = "number";
    public static final String CONSTANT_TABLE = "TABLE";
    public static final String CONSTANT_COLUMN = "COLUMN";
    public static final String CONSTANT_UNIQUE = "UNIQUE";
    public static final String CONSTANT_IDX = "idx_";
    public static final String CONSTANT_BITMAP = "BITMAP";
    public static final String CONSTANT_SQL_LENGTH = "sql_length";
    public static final String CONSTANT_INDEX_COUNT = "index_count";
    public static final String CONSTANT_TIMESTAMP = "timestamp";
    public static final String CONSTANT_SQL_IS_EMPTY = "sql为空";
    public static final String NOT_IN = "NOT IN";
    public static final String NOT_EQUAL = "!=";
    public static final String NOT = "NOT";
    public static final String NOT_LIKE = "NOT LIKE";
    public static final String NOT_EXISTS = "NOT EXISTS";
    public static final String IS_NOT_NULL = "IS NOT NULL";

    public static final String NULL = "NULL";
    public static final String NOT_BETWEEN = "NOT BETWEEN";
    public static final String SELECT = "SELECT";
    public static final String UPDATE = "UPDATE";
    public static final String INSERT = "INSERT";
    public static final String DELETE = "DELETE";
    public static final String VIEW = "VIEW";
    public static final String TABLE_NAME = "TABLE_NAME";
    public static final String SCHEMA = "sys";
    public static final String PK = "PK_";

    /**
     * 整型常量
     */
    public static final int CONST_1 = 1;
    public static final int CONST_2 = 2;
    public static final int CONST_3 = 3;
    public static final int DB2_DEFAULT_PORT = 50000;
    /**
     * 执行计划
     */
    public static final String OPERATION = "OPERATION";
    public static final String COST = "COST";
    public static final String CARDINALITY = "CARDINALITY";
    public static final String BYTES = "BYTES";
    public static final String OTHER = "OTHER";
    public static final String EXPLAIN_PLAN_FOR = "explain plan for ";
    /**
     * 规则校验语法不支持
     */
    public static final String NOT_SUPPORT_SQL = "不支持的SQL：语法错误或者解析器不支持，请人工确认SQL正确性";
    /**
     * Db2连接相关
     */
    public static final String PLUGIN_NAME = "DB2";
    public static final String DATABASE_NAME = "database_name";
    public static final String DATABASE_NAME_DEFAULT_VALUE = "";
    public static final String DATABASE_DESC = "数据库名";
    public static final String DATABASE_TYPE = "string";
    /**
     * ';'
     */
    public static final char SINGLE_SEMICOLON = ';';
    /**
     * jdbc处理sql使用的常量
     */
    public static final String ROW = "row";
    public static final String ROWS_AFFECTED = "rowsAffected";
    public static final String SELECT_ALL = "select*";
    public static final String EMPTY = "空";
    public static final String INDEX_COLUMN_COUNT = "index_column_count";
    public static final String LIMIT_ROW_COUNT = "limit_row_count";
    public static final String NAMING_REGULAREXPRESSION = "^[a-zA-Z][a-zA-Z0-9_]*$";
    public static final String PLAN_COST_FORMAT = "###,###,###,##0.000";
    public static final String GRPC_ERR_SQL_EMPTY = "sql is empty";
    public static final String GRPC_ERR_SQL_SUPPORTED = "SQL is not supported";
    public static final String GRPC_ERR_SQL_ERROR = "SQL syntax error";
    public static final String GRPC_ERR_DSN_EMPTY = "dsn is empty";
    public static final String HIDE_STRING = "VARGRAPHIC|VARCHAR|CLOB|LONG VARCHAR|LONG VARGRAPHIC";
    public static final String HIDE_TIME = "DATE|TIME|TIMESTAMP";
    public static final String HIDE_FLOAT = "DECFLOAT|DOUBLE|REAL|DECIMAL";
    public static final String HIDE_INTEGER = "INTEGER|SMALLINT";
    public static final String INDEX_TYPE_UNIQUE = "U";
    public static final String SCHEMA_NOT_EXIST = "schema:%s不存在";
    public static final String TABLENAME_NOT_EXIST = "表名:%s不存在";
    public static final String COLUMN_NOT_EXIST = "列:%s不存在";
}
