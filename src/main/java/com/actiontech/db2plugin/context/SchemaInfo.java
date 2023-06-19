package com.actiontech.db2plugin.context;

import lombok.Data;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * schema信息类
 *
 * @author zhsy2
 * @Date 2023-06-03
 */
@Data
public class SchemaInfo {
    /**
     * schema名
     */
    private String schemaName;

    /**
     * 是否从数据库装载
     */
    private Boolean isLoadFromDb;
    /**
     * schema下所有的表名
     */
    private List<TableInfo> tableInfoList = new CopyOnWriteArrayList<>();
    /**
     * schema下所有的索引
     */
    private List<IndexInfo> indexInfoList = new CopyOnWriteArrayList<>();
}
