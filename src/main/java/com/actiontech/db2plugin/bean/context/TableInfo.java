package com.actiontech.db2plugin.bean.context;

import lombok.Data;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * table信息类
 *
 * @author zhsy2
 * @Date 2023-06-03
 */
@Data
public class TableInfo {
    /**
     * 表名
     */
    private String tableName;

    /**
     * 属主名
     */
    private String ownerName;

    /**
     * table对应的column信息列表
     */
    private List<ColumnInfo> columnInfoList = new CopyOnWriteArrayList<>();
}
