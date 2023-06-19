package com.actiontech.db2plugin.context;

import lombok.Data;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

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
     * 列名列表
     */
    private List<String> columnList = new CopyOnWriteArrayList<>();

    /**
     * 索引类型
     */
    private String indexType;

    /**
     * 是否从数据库装载
     */
    private Boolean isLoadFromDb;
}
