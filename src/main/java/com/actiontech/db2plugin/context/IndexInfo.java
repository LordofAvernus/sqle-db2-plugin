package com.actiontech.db2plugin.context;

import lombok.Data;

/**
 * 索性信息类
 *
 * @author zhsy2
 * @Date 2023-06-03
 */
@Data
public class IndexInfo {
    /**
     * 索引名
     */
    private String indexName;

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
     * 索引类型
     */
    private String indexType;

    /**
     * 是否从数据库装载
     */
    private Boolean isLoadFromDb;
}
