package com.actiontech.db2plugin.context;

import lombok.Data;

/**
 * 列信息类
 *
 * @author zhsy2
 * @Date 2023-06-03
 */
@Data
public class ColumnInfo {
    /**
     * 属主名
     */
    private String ownerName;

    /**
     * 表名
     */
    private String tableName;
    /**
     * 列名
     */
    private String columnName;
    /**
     * 列名注释
     */
    private String columnNameComment;
    /**
     * 列类型
     */
    private String columnType;
    /**
     * 列长度
     */
    private int columnLength;
    /**
     * 列精度
     */
    private int columnPrecision;
    /**
     * 是否空值
     */
    private Boolean isNullable;
    /**
     * 默认值
     */
    private String defaultValue;
    /**
     * 是否主键列，默认：false
     */
    private Boolean isPrimaryColumn = Boolean.FALSE;
    /**
     * 是否唯一约束，默认：false
     */
    private Boolean isUnique = Boolean.FALSE;
    /**
     * 列拥有的索引名
     */
    private String indexName;
    /**
     * 列拥有的约束名
     */
    private String constraintName;
    /**
     * 是否从数据库装载
     */
    private Boolean isLoadFromDb;
}
