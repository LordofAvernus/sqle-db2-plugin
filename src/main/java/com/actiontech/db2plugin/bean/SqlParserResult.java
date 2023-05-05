package com.actiontech.db2plugin.bean;

import com.actiontech.db2plugin.enums.ParserTypeEnum;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import lombok.Data;

/**
 * SQL解析结果类
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
public class SqlParserResult {
    /***
     * 解析器类型枚举
     */
    private ParserTypeEnum parserTypeEnum;
    /***
     * SQL类型枚举
     */
    private SqlTypeEnum sqlTypeEnum;

    public SqlParserResult(ParserTypeEnum parserTypeEnum, SqlTypeEnum sqlTypeEnum) {
        this.parserTypeEnum = parserTypeEnum;
        this.sqlTypeEnum = sqlTypeEnum;
    }
}
