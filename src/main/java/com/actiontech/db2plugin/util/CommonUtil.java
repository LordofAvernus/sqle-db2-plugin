package com.actiontech.db2plugin.util;

import com.actiontech.db2plugin.bean.Param;
import org.apache.commons.collections4.CollectionUtils;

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
     * 是否Oracle关键字
     * 参考网址：https://docs.oracle.com/en/database/oracle/oracle-database/12.2/sqlrf/Oracle-SQL-Reserved-Words.html#GUID-55C49D1E-BE08-4C50-A9DD-8593EB925612
     */
    public static Boolean isOracleKeywords(String s) {
        Map<String, String> oracleKeywords = Stream.of(new String[][]{
                {"ACCESS", ""}, {"ADD", ""}, {"ALL", ""}, {"ALTER", ""}, {"AND", ""}, {"ANY", ""}, {"AS", ""},
                {"ASC", ""}, {"AUDIT", ""}, {"BETWEEN", ""}, {"BY", ""}, {"CHAR", ""}, {"CHECK", ""}, {"CLUSTER", ""},
                {"COLUMN", ""}, {"COLUMN_VALUE", ""}, {"COMMENT", ""}, {"COMPRESS", ""}, {"CONNECT", ""}, {"CREATE", ""},
                {"CURRENT", ""}, {"DATE", ""}, {"DECIMAL", ""}, {"DEFAULT", ""}, {"DELETE", ""}, {"DESC", ""},
                {"DISTINCT", ""}, {"DROP", ""}, {"ELSE", ""}, {"EXCLUSIVE", ""}, {"EXISTS", ""}, {"FILE", ""},
                {"FLOAT", ""}, {"FOR", ""}, {"FROM", ""}, {"GRANT", ""}, {"GROUP", ""}, {"HAVING", ""},
                {"IDENTIFIED", ""}, {"IMMEDIATE", ""}, {"IN", ""}, {"INCREMENT", ""}, {"INDEX", ""}, {"INITIAL", ""},
                {"INSERT", ""}, {"INTEGER", ""}, {"INTERSECT", ""}, {"INTO", ""}, {"IS", ""}, {"LEVEL", ""},
                {"LIKE", ""}, {"LOCK", ""}, {"LONG", ""}, {"MAXEXTENTS", ""}, {"MINUS", ""}, {"MLSLABEL", ""},
                {"MODE", ""}, {"MODIFY", ""}, {"NESTED_TABLE_ID", ""}, {"NOAUDIT", ""}, {"NOCOMPRESS", ""},
                {"NOT", ""}, {"NOWAIT", ""}, {"NULL", ""}, {"NUMBER", ""}, {"OF", ""}, {"OFFLINE", ""}, {"ON", ""},
                {"ONLINE", ""}, {"OPTION", ""}, {"OR", ""}, {"ORDER", ""}, {"PCTFREE", ""}, {"PRIOR", ""},
                {"PUBLIC", ""}, {"RAW", ""}, {"RENAME", ""}, {"RESOURCE", ""}, {"REVOKE", ""}, {"ROW", ""},
                {"ROWID", ""}, {"ROWNUM", ""}, {"ROWS", ""}, {"SELECT", ""}, {"SESSION", ""}, {"SET", ""},
                {"SHARE", ""}, {"SIZE", ""}, {"SMALLINT", ""}, {"START", ""}, {"SUCCESSFUL", ""}, {"SYNONYM", ""},
                {"SYSDATE", ""}, {"TABLE", ""}, {"THEN", ""}, {"TO", ""}, {"TRIGGER", ""}, {"UID", ""},
                {"UNION", ""}, {"UNIQUE", ""}, {"UPDATE", ""}, {"USER", ""}, {"VALIDATE", ""}, {"VALUES", ""},
                {"VARCHAR", ""}, {"VARCHAR2", ""}, {"VIEW", ""}, {"WHENEVER", ""}, {"WHERE", ""}, {"WITH", ""}
        }).collect(Collectors.collectingAndThen(Collectors.toMap(data -> data[0], data -> data[1]),
                Collections::<String, String>unmodifiableMap));
        return oracleKeywords.get(s.toUpperCase().replace("\"", "")) != null;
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
}
