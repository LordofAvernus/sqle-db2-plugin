package com.actiontech.db2plugin.util;

import com.actiontech.db2plugin.bean.Param;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 公共Util类
 *
 * @author zhsy
 * @Date 2023-04-23
 */
public class CommonUtil {
    /***
     * 是否Db2关键字
     */
    public static Boolean isDb2Keywords(String s) {
        Map<String, String> db2Keywords = Stream.of(new String[][]{
                {"ADD", ""},{"AFTER", ""},{"ALL", ""},{"ALLOCATE", ""},{"ALTER", ""},{"AND", ""},{"ANY", ""},{"ARE", ""},
                {"ARRAY", ""},{"AS", ""},{"ASC", ""},{"ASENSITIVE", ""},{"ASUTIME", ""},{"AT", ""},{"ATOMIC", ""},
                {"AUTHORIZATION", ""},{"AVG", ""},{"BEFORE", ""},{"BEGIN", ""},{"BETWEEN", ""},{"BIGINT", ""},{"BINARY", ""},
                {"BIT", ""},{"BLOB", ""},{"BOOL", ""},{"BOOLEAN", ""},{"BOTH", ""},{"BY", ""},{"CALL", ""},{"CALLED", ""},
                {"CARDINALITY", ""},{"CASCADE", ""},{"CASCADED", ""},{"CASE", ""},{"CAST", ""},{"CHAR", ""},{"CHARACTER", ""},
                {"CHECK", ""},{"CLOB", ""},{"CLOSE", ""},{"CLUSTER", ""},{"COALESCE", ""},{"COLLATE", ""},{"COLLATION", ""},
                {"COLLECTION", ""},{"COLUMN", ""},{"COMMIT", ""},{"CONDITION", ""},{"CONNECT", ""},{"CONNECTION", ""},
                {"CONSTRAINT", ""},{"CONSTRAINTS", ""},{"CONSTRUCTOR", ""},{"CONTAINS", ""},{"CONTINUE", ""},{"CONVERT", ""},
                {"CORR", ""},{"CORRESPONDING", ""},{"COUNT", ""},{"COVAR_POP", ""},{"COVAR_SAMP", ""},{"CREATE", ""},{"CROSS", ""},
                {"CUBE", ""},{"CURRENT", ""},{"CURRENT_DATE", ""},{"CURRENT_DEFAULT_TRANSFORM_GROUP", ""},{"CURRENT_PATH", ""},
                {"CURRENT_ROLE", ""},{"CURRENT_TIME", ""},{"CURRENT_TIMESTAMP", ""},{"CURRENT_TRANSFORM_GROUP_FOR_TYPE", ""},
                {"CURRENT_USER", ""},{"CURSOR", ""},{"CYCLE", ""},{"DATA", ""},{"DATABASE", ""},{"DATE", ""},{"DAY", ""},{"DBA", ""},
                {"DEC", ""},{"DECIMAL", ""},{"DECLARE", ""},{"DEFAULT", ""},{"DELETE", ""},{"DENSE_RANK", ""},{"DEREF", ""},
                {"DESC", ""},{"DESCRIBE", ""},{"DETAIL", ""},{"DETERMINISTIC", ""},{"DIAGNOSTICS", ""},{"DISALLOW", ""},
                {"DISCONNECT", ""},{"DISTINCT", ""},{"DO", ""},{"DOUBLE", ""},{"DROP", ""},{"DUMMY", ""},{"DUMP", ""},
                {"EACH", ""},{"ELEMENT", ""},{"ELSE", ""},{"ELSEIF", ""},{"ENCODING", ""},{"END", ""},{"END-EXEC", ""},
                {"EQUALS", ""},{"ERASE", ""},{"ESCAPE", ""},{"EVERY", ""},{"EXCEPT", ""},{"EXP", ""},{"EXEC", ""},{"EXECUTE", ""},
                {"EXISTS", ""},{"EXIT", ""},{"EXPLAIN", ""},{"EXTENDED", ""},{"EXTERNAL", ""},{"EXTRACT", ""},{"EXCEPTION", ""},
                {"FALSE", ""},{"FETCH", ""},{"FILTER", ""},{"FINAL", ""},{"FIRST", ""},{"FLOAT", ""},{"FLOOR", ""},{"FOR", ""},
                {"FOREIGN", ""},{"FOUND", ""},{"FREE", ""},{"FROM", ""},{"FULL", ""},{"FUNCTION", ""},{"G", ""},{"GENERAL", ""},
                {"GENERATED", ""},{"GET", ""},{"GLOBAL", ""},{"GO", ""},{"GOTO", ""},{"GRANT", ""},{"GROUP", ""},{"GROUPING", ""},
                {"HAVING", ""},{"HIDDEN", ""},{"HOLD", ""},{"HOUR", ""},{"IDENTITY", ""},{"IF", ""},{"IMMEDIATE", ""},{"IN", ""},
                {"INDICATOR", ""},{"INITIALLY", ""},{"INNER", ""},{"INOUT", ""},{"INSENSITIVE", ""},{"INSERT", ""},{"INT", ""},
                {"INTEGER", ""},{"INTERSECT", ""},{"INTO", ""},{"IS", ""},{"ITERATE", ""},{"J", ""},{"JOIN", ""},{"K", ""},
                {"KEEP", ""},{"KEY", ""},{"LAG", ""},{"LANGUAGE", ""},{"LARGE", ""},{"LAST", ""},{"LATERAL", ""},{"LEADING", ""},
                {"LEAVE", ""},{"LEFT", ""},{"LIKE", ""},{"LIKE_REGEX", ""},{"LIMIT", ""},{"LN", ""},{"LOCAL", ""},{"LOCALTIME", ""},
                {"LOCALTIMESTAMP", ""},{"LOCATOR", ""},{"LOG", ""},{"LOG10", ""},{"LONG", ""},{"LOOP", ""},{"LOWER", ""},{"M", ""},
                {"MAP", ""},{"MATCH", ""},{"MATCHES", ""},{"MAX", ""},{"MEMBER", ""},{"MERGE", ""},{"METHOD", ""},{"MIN", ""},
                {"MINUS", ""},{"MINUTE", ""},{"MOD", ""},{"MODIFIES", ""},{"MODULE", ""},{"MONTH", ""},{"MULTISET", ""},{"N", ""},
                {"NATIONAL", ""},{"NATURAL", ""},{"NCHAR", ""},{"NCLOB", ""},{"NEW", ""},{"NEXT", ""},{"NO", ""},{"NONE", ""},
                {"NOT", ""},{"NULL", ""},{"NULLIF", ""},{"NUMERIC", ""},{"OBJECT", ""},{"OCTET_LENGTH", ""},{"OF", ""},{"OLD", ""},
                {"ON", ""},{"ONLY", ""},{"OPEN", ""},{"OPTIMIZE", ""},{"OPTIMIZER_COSTS", ""},{"OPTION", ""},{"OR", ""},{"ORDER", ""},
                {"ORDINALITY", ""},{"OUT", ""},{"OUTER", ""},{"OUTPUT", ""},{"OVER", ""},{"OVERLAPS", ""},{"OVERLAY", ""},{"P", ""},
                {"PARAMETER", ""},{"PARTIAL", ""},{"PARTITION", ""},{"PATH", ""},{"PERCENT", ""},{"PERCENTILE_CONT", ""},{"PI", ""},
                {"PERCENTILE_DISC", ""},{"PERCENT_RANK", ""},{"PLACEHOLDER", ""},{"POSITION", ""},{"POWER", ""},{"PRECEDING", ""},
                {"PRECISION", ""},{"PROCEDURE", ""},{"RANGE", ""},{"RANK", ""},{"READ", ""},{"READS", ""},{"REAL", ""},
                {"RECURSIVE", ""},{"REF", ""},{"REFERENCES", ""},{"REFERENCING", ""},{"PRIMARY", ""},{"PREPARE", ""},{"PREV", ""},
                {"REGEXP_LIKE", ""},{"RELATIVE", ""},{"RELEASE", ""},{"REPEAT", ""},{"REPLACE", ""},{"RESET", ""},{"RESTART", ""},
                {"RESULT", ""},{"RETURN", ""},{"RETURNS", ""},{"REVOKE", ""},{"RIGHT", ""},{"ROLE", ""},{"ROLLBACK", ""},
                {"ROLLUP", ""},{"ROUND", ""},{"ROW", ""},{"ROW_NUMBER", ""},{"ROWS", ""},{"RPAD", ""},{"RULE", ""},{"S", ""},
                {"SAVEPOINT", ""},{"SCHEMA", ""},{"SCOPE", ""},{"SCROLL", ""},{"SEARCH", ""},{"SECOND", ""},{"SECTION", ""},
                {"SELECT", ""},{"SENSITIVE", ""},{"SEQUENCE", ""},{"SESSION_USER", ""},{"SET", ""},{"SPECIFICTYPE", ""},
                {"SIGNAL", ""},{"SIMILAR", ""},{"SMALLINT", ""},{"SOME", ""},{"SOURCE", ""},{"SPECIFIC", ""},{"SESSION", ""},
                {"SQL", ""},{"SQLEXCEPTION", ""},{"SQLSTATE", ""},{"SQLWARNING", ""},{"SQRT", ""},{"STANDARD_DEVIATION", ""},
                {"STACKED", ""},{"START", ""},{"STATEMENT", ""},{"STATIC", ""},{"STDDEV_POP", ""},{"STDDEV_SAMP", ""},
                {"SUBMULTISET", ""},{"SUBSTRING", ""},{"SUM", ""},{"SYMMETRIC", ""},{"SYSTEM", ""},{"SYSTEM_USER", ""},
                {"T", ""},{"TABLE", ""},{"TABLESAMPLE", ""},{"TEMPORARY", ""},{"THEN", ""},{"TIME", ""},{"TIMESTAMP", ""},
                {"TIMEZONE_HOUR", ""},{"TIMEZONE_MINUTE", ""},{"TO", ""},{"TOP_LEVEL_COUNT", ""},{"TRAILING", ""},{"TRANSACTION", ""},
                {"TRANSLATE", ""},{"TRANSLATE_REGEX", ""},{"TRANSLATION", ""},{"TREAT", ""},{"TRIGGER", ""},{"TRIM", ""},
                {"TRUNCATE", ""},{"U", ""},{"UESCAPE", ""},{"UNBOUNDED", ""},{"UNCOMMITTED", ""},{"UNDER", ""},{"UNION", ""},
                {"UNIQUE", ""},{"UNKNOWN", ""},{"UNNEST", ""},{"UPDATE", ""},{"UPPER", ""},{"USAGE", ""},{"USER", ""},{"USING", ""},
                {"VALUE", ""},{"VALUES", ""},{"VARCHAR", ""},{"VARIABLE", ""},{"VARIANT", ""},{"VARYING", ""},{"VAR_POP", ""},
                {"VAR_SAMP", ""},{"VIEW", ""},{"W", ""},{"WHEN", ""},{"WHENEVER", ""},{"WHERE", ""},{"WIDTH_BUCKET", ""},
                {"WINDOW", ""},{"WITH", ""},{"WITHIN", ""},{"WITHOUT", ""},{"WHILE", ""},{"X", ""},{"XML", ""},{"XMLAGG", ""},
                {"XMLATTRIBUTES", ""},{"XMLCAST", ""},{"XMLELEMENT", ""},{"XMLEXISTS", ""},{"XMLFOREST", ""},{"XMLNAMESPACES", ""},
                {"XMLPARSE", ""},{"XMLPI", ""},{"XMLQUERY", ""},{"XMLSCHEMA", ""},{"XMLSERIALIZE", ""},{"XOR", ""},{"YEAR", ""}
        }).collect(Collectors.collectingAndThen(Collectors.toMap(data -> data[0], data -> data[1]),
                Collections::<String, String>unmodifiableMap));
        return db2Keywords.get(s.toUpperCase().replace("\"", "")) != null;
    }

    public static Boolean isDb2SqlPlKeywords(String s) {
        Map<String, String> db2Keywords = Stream.of(new String[][]{
                {"ABSOLUTE",""},{"ACQUIRE",""},{"ACTION",""},{"ADD",""},{"AFTER",""},{"ALL",""},{"ALLOCATE",""},
                {"ALTER",""},{"AND",""},{"ANY",""},{"ARE",""},{"ARRAY",""},{"AS",""},{"ASC",""},{"ASENSITIVE",""},
                {"ASSOCIATE",""},{"ASUTIME",""},{"ASYMMETRIC",""},{"AT",""},{"ATOMIC",""},{"ATTRIBUTE",""},
                {"AUTHORIZATION",""},{"AVG",""},{"BEFORE",""},{"BEGIN",""},{"BETWEEN",""},{"BIGINT",""},{"BINARY",""},
                {"BLOB",""},{"BOOLEAN",""},{"BOTH",""},{"BUFFERPOOL",""},{"BY",""},{"CACHE",""},{"CALL",""},
                {"CALLED",""},{"CARDINALITY",""},{"CASCADE",""},{"CASCADED",""},{"CASE",""},{"CAST",""},{"CCSID",""},
                {"CHAR",""},{"CHARACTER",""},{"CHECK",""},{"CLOSE",""},{"CLUSTER",""},{"COLLECTION",""},{"COLLID",""},
                {"COLUMN",""},{"COMMENT",""},{"COMMIT",""},{"COMMITTED",""},{"COMMUNICATION",""},{"COMPACTION",""},
                {"COMPARE",""},{"COMPRESS",""},{"CONCAT",""},{"CONDITION",""},{"CONNECT",""},{"CONSIDER",""},
                {"CONSTANT",""},{"CONSTRUCTOR",""},{"CONTAINS",""},{"CONTINUE",""},{"CORR",""},{"CORRESPONDING",""},
                {"COUNT",""},{"COVAR_POP",""},{"COVAR_SAMP",""},{"CREATE",""},{"CROSS",""},{"CURRENT",""},
                {"CURRENT_DATE",""},{"CURRENT_DEFAULT_TRANSFORM_GROUP",""},{"CURRENT_TRANSFORM_GROUP_FOR_TYPE",""},
                {"CURSOR",""},{"CYCLE",""},{"DATA",""},{"DATABASE",""},{"DAY",""},{"DAYS",""},{"DB2GENERAL",""},
                {"DB2GENRL",""},{"DB2SQL",""},{"DBINFO",""},{"DEALLOCATE",""},{"DEC",""},{"DECIMAL",""},{"DECLARE",""},
                {"DEFAULT",""},{"DELETE",""},{"DENSE_RANK",""},{"DENSELY",""},{"DEREF",""},{"DESC",""},{"DESCRIBE",""},
                {"DESCRIPTOR",""},{"DETERMINED",""},{"DETERMINISTIC",""},{"DIAGNOSTICS",""},{"DISABLE",""},
                {"DISALLOW",""},{"DISCONNECT",""},{"DISTINCT",""},{"DO",""},{"DROP",""},{"DYNAMIC",""},{"EACH",""},
                {"EDITPROC",""},{"ELEMENT",""},{"ELSE",""},{"ELSEIF",""},{"ENCODING",""},{"END",""},{"END-EXEC",""},
                {"ENDING",""},{"ERASE",""},{"ESCAPE",""},{"EVERY",""},{"EXCEPT",""},{"EXCEPTION",""},{"EXCLUDING",""},
                {"exclusive",""},{"EXEC",""},{"EXECUTE",""},{"EXISTS",""},{"EXIT",""},{"EXPLAIN",""},{"EXTENDED",""},
                {"EXTERNAL",""},{"EXTRACT",""},{"FALSE",""},{"FENCED",""},{"FETCH",""},{"FILE",""},{"FINAL",""},
                {"FIRST",""},{"FIXED",""},{"FLOAT",""},{"FLOOR",""},{"FOR",""},{"FOREIGN",""},{"FREE",""},{"FROM",""},
                {"FULL",""},{"FUNCTION",""},{"GENERAL",""},{"GENERATED",""},{"GET",""},{"GLOBAL",""},{"GO",""},
                {"GOTO",""},{"GRANT",""},{"GRAPHIC",""},{"GROUP",""},{"HANDLER",""},{"HAVING",""},{"HOLD",""},
                {"HOUR",""},{"HOURS",""},{"IDENTITY",""},{"IF",""},{"IMMEDIATE",""},{"IN",""},{"INCLUDING",""},
                {"INCREMENT",""},{"INDEX",""},{"INDICATOR",""},{"INHERIT",""},{"INLINE",""},{"INNER",""},{"INOUT",""},
                {"INPUT",""},{"INSENSITIVE",""},{"INSERT",""},{"INTEGRITY",""},{"INTEGER",""},{"INTERSECT",""},
                {"INTERSECTION",""},{"INTERVAL",""},{"INTO",""},{"IS",""},{"ISA",""},{"ISOBID",""},{"ITERATE",""},
                {"JAR",""},{"JOIN",""},{"KEY",""},{"KIND",""},{"LABEL",""},{"LANGUAGE",""},{"LARGE",""},{"LAST",""},
                {"LATERAL",""},{"LC_CTYPE",""},{"LEADING",""},{"LEAVE",""},{"LEFT",""},{"LIKE",""},{"LIMIT",""},
                {"LINKTYPE",""},{"LOCAL",""},{"LOCALDATE",""},{"LOCALE",""},{"LOCALTIME",""},{"LOCALTIMESTAMP",""},
                {"LOCATOR",""},{"LOCATORS",""},{"LOCK",""},{"LOCKMAX",""},{"LOCKSIZE",""},{"LONG",""},{"LOOP",""},
                {"LOWER",""},{"MAP",""},{"MATCHED",""},{"MAX",""},{"METHOD",""},{"MICROSECOND",""},
                {"MICROSECONDS",""},{"MIN",""},{"MINUTE",""},{"MINUTES",""},{"MINVALUE",""},{"MOD",""},{"MODE",""},
                {"MODIFIES",""},{"MONTH",""},{"MONTHS",""},{"NEW",""},{"NEW_TABLE",""},{"NEXTVAL",""},{"NICKNAME",""},
                {"NO",""},{"NOCACHE",""},{"NOCYCLE",""},{"NODENAME",""},{"NODENUMBER",""},{"NOMAXVALUE",""},
                {"NOMINVALUE",""},{"NONE",""},{"NOORDER",""},{"NOT",""},{"NULL",""},{"NULLS",""},{"NUMERIC",""},
                {"OBID",""},{"OCTET",""},{"OF",""},{"OFF",""},{"OLD",""},{"OLD_TABLE",""},{"ON",""},{"ONLY",""},
                {"OPEN",""},{"OPTIMIZATION",""},{"ORDER",""},{"OUT",""},{"OUTER",""},{"OVER",""},{"OVERRIDING",""},
                {"PACKAGE",""},{"PADDED",""},{"PARAMETER",""},{"PARTITION",""},{"PARTITIONED",""},{"PARTITIONING",""},
                {"PASSWORD",""},{"PATH",""},{"POSITION",""},{"PRECEDES",""},{"PRECISION",""},{"PREPARE",""},
                {"PREVVAL",""},{"PRIMARY",""},{"PRIOR",""},{"PRIVILEGES",""},{"PROCEDURE",""},{"PROGRAM",""},
                {"PSID",""},{"PUBLIC",""},{"RAISE",""},{"RANGE",""},{"RANK",""},{"READ",""},{"READS",""},{"REAL",""},
                {"RECURSIVE",""},{"REF",""},{"REFERENCES",""},{"REFERENCING",""},{"RELEASE",""},{"REPEAT",""},
                {"RESET",""},{"RESIGNAL",""},{"RESTART",""},{"RESTRICT",""},{"RESULT",""},{"RESULT_SET_LOCATOR",""},
                {"RETURN",""},{"RETURNS",""},{"REVOKE",""},{"RIGHT",""},{"ROLE",""},{"ROLLBACK",""},{"ROLLUP",""},
                {"ROUTINE",""},{"ROW",""},{"ROW_NUMBER",""},{"ROWNUMBER",""},{"ROWS",""},{"RRN",""},{"RUN",""},
                {"SAVEPOINT",""},{"SCHEMA",""},{"SCOPE",""},{"SCROLL",""},{"SEARCH",""},{"SECOND",""},{"SECONDS",""},
                {"SECQTY",""},{"SECURITY",""},{"SELECT",""},{"SENSITIVE",""},{"SEQUENCE",""},{"SESSION",""},
                {"SESSION_USER",""},{"SET",""},{"SIGNAL",""},{"SIMPLE",""},{"SMALLINT",""},{"SOME",""},{"SOURCE",""},
                {"SPECIFIC",""},{"SQL",""},{"SQLEXCEPTION",""},{"SQLID",""},{"SQLSTATE",""},{"SQLWARNING",""},
                {"START",""},{"STATEMENT",""},{"STATIC",""},{"SUBSTRING",""},{"SUM",""},{"SYMMETRIC",""},
                {"SYNONYM",""},{"SYSFUN",""},{"SYSIBM",""},{"SYSPROC",""},{"SYSTEM",""},{"SYSFUN",""},{"TABLE",""},
                {"TABLESPACE",""},{"THEN",""},{"TIME",""},{"TIMESTAMP",""},{"TIMEZONE",""},{"TINYINT",""},{"TO",""},
                {"TRAILING",""},{"TRANSACTION",""},{"TRIGGER",""},{"TRIM",""},{"TYPE",""},{"UNDO",""},{"UNDOCK",""},
                {"UNION",""},{"UNIQUE",""},{"UNTIL",""},{"UPDATE",""},{"UPDATES",""},{"UPPER",""},{"USAGE",""},
                {"USER",""},{"USING",""},{"VALUE",""},{"VALUES",""},{"VARCHAR",""},{"VARIABLE",""},{"VARIANT",""},
                {"VERSION",""},{"VIEW",""},{"VOLATILE",""},{"WHEN",""},{"WHENEVER",""},{"WHERE",""},{"WHILE",""},
                {"WITH",""},{"WITHIN",""},{"WITHOUT",""},{"WORK",""},{"WRITE",""},{"YEAR",""},{"YEARS",""},{"YES",""},
                {"ZONE",""}
        }).collect(Collectors.collectingAndThen(Collectors.toMap(data -> data[0], data -> data[1]),
                Collections::<String, String>unmodifiableMap));
        return db2Keywords.get(s.toUpperCase().replace("\"", "")) != null;
    }

    /**
     * 获取名称（去掉schema)
     * @param name 名称
     * @return 实际名称
     */
    public static String getNameWithoutSchema(String name) {
        if (StringUtils.isEmpty(name)) {
            return name;
        }
        name = name.trim().toUpperCase();
        if (name.lastIndexOf(".") != -1) {
            return name.substring(name.lastIndexOf(".") + 1);
        }
        return name;
    }

    public static Boolean hasPrefixNotCaseSensitive(String s, String prefix) {
        return s.toLowerCase().startsWith(prefix.toLowerCase());
    }

    /***
     * 获取规则的默认值
     * @return 规则默认值
     */
    public static int getRuleValue(List<Param> params, String key, int defaultValue) {
        int ruleValue = defaultValue;
        // 获取params信息
        if (CollectionUtils.isNotEmpty(params)) {
            Optional<String> value = params.stream().filter(q -> key.equals(q.getKey()))
                    .map(Param::getValue).findFirst();
            if (value.isPresent()) {
                ruleValue = Integer.valueOf(value.get());
            }
        }
        return ruleValue;
    }

    /***
     * 获取规则的默认值float
     * @return 规则默认值
     */
    public static Float getRuleFloatValue(List<Param> params, String key, int defaultValue) {
        Float ruleValue = Float.valueOf(defaultValue);
        // 获取params信息
        if (CollectionUtils.isNotEmpty(params)) {
            Optional<String> value = params.stream().filter(q -> key.equals(q.getKey()))
                    .map(Param::getValue).findFirst();
            if (value.isPresent()) {
                ruleValue = Float.valueOf(value.get());
            }
        }
        return ruleValue;
    }

    /***
     * 获取规则的默认值
     * @return 规则默认值
     */
    public static String getRuleValue(List<Param> params, String key, String defaultValue) {
        String ruleValue = defaultValue;
        // 获取params信息
        if (CollectionUtils.isNotEmpty(params)) {
            Optional<String> value = params.stream().filter(q -> key.equals(q.getKey()))
                    .map(Param::getValue).findFirst();
            if (value.isPresent()) {
                ruleValue = value.get();
            }
        }
        return ruleValue;
    }

    public String generateRandStr() {
        String str = new String();
        str += randStr("", "abcdefghijklmnopqrstuvwxyz", 3);
        str += randStr("", "ABCDEFGHIJKLMNOPQRSTUVWXYZ", 3);
        str += randStr("", "123456789", 1);
        str += randStr("", "@#$%^*+-=_", 1);
        return str;
    }

    private String randStr(String prefix, String srcLetter, Integer n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            int index = (int) (Math.random() * srcLetter.length());
            sb.append(srcLetter.charAt(index));
        }
        return sb.insert(0, prefix).toString();
    }

    public static <T extends Enum<T>> T valueOf(Class<T> type, String name) {
        return valueOf(type, name, null, false);
    }

    public static <T extends Enum<T>> T valueOf(Class<T> type, String name, T defValue, boolean underscoreSpaces) {
        if (name == null) {
            return defValue;
        }
        name = name.trim();
        if (name.length() == 0) {
            return defValue;
        }
        if (underscoreSpaces) {
            name = name.replace(' ', '_');
        }
        try {
            return Enum.valueOf(type, name);
        } catch (Exception e) {
            e.printStackTrace();
            return defValue;
        }
    }

    public static <T extends Enum<T>> T valueOf(Class<T> enumType, String str, T defValue) {
        if (StringUtils.isEmpty(str)) {
            return defValue;
        }
        try {
            return Enum.valueOf(enumType, str);
        } catch (Exception e) {
            e.printStackTrace();
            return defValue;
        }
    }
}
