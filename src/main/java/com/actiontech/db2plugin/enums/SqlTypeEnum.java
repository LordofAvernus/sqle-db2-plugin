package com.actiontech.db2plugin.enums;

/**
 * SQL语句类型枚举
 *
 * @author zhsy
 * @Date 2023-04-23
 */
public enum SqlTypeEnum {
    DDL(1, "ddl"),
    DML(2, "dml"),
    DQL(3, "dql"),
    DCL(4, "dcl"),
    UNKNOWN(5, "未知类型");

    private final int code;
    private final String name;

    SqlTypeEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static String getName(Integer code) {
        for (SqlTypeEnum each : SqlTypeEnum.class.getEnumConstants()) {
            // 利用code进行循环比较，获取对应的枚举
            if (code.intValue() == each.code) {
                return each.name;
            }
        }
        return "";
    }
}
