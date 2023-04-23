package com.actiontech.db2plugin.enums;

/**
 * 解析器类型枚举
 *
 * @author zhsy
 * @Date 2023-04-23
 */
public enum ParserTypeEnum {
    DRUID(1, "druid"),
    ANTLR(2, "antlr"),
    UNKNOWN(3, "unknown");

    private final int code;
    private final String name;

    ParserTypeEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static String getName(Integer code) {
        for (ParserTypeEnum each : ParserTypeEnum.class.getEnumConstants()) {
            // 利用code进行循环比较，获取对应的枚举
            if (code.intValue() == each.code) {
                return each.name;
            }
        }
        return "";
    }
}
