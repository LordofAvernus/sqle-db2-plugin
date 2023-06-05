package com.actiontech.db2plugin.enums;

/**
 * JDBC sql类型枚举
 *
 * @author zhsy
 * @Date 2023-05-09
 */
public enum JdbcSqlTypeEnum {
    SELECT(1, "select"),
    CALLSTOREDPROCEDURE(2, "callStoredProcedure"),
    OTHER(3, "other");

    private final int code;
    private final String name;

    JdbcSqlTypeEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static String getName(Integer code) {
        for (JdbcSqlTypeEnum each : JdbcSqlTypeEnum.class.getEnumConstants()) {
            // 利用code进行循环比较，获取对应的枚举
            if (code.intValue() == each.code) {
                return each.name;
            }
        }
        return "";
    }
}
