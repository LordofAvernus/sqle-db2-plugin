package com.actiontech.db2plugin.context;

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
     * 表名注释
     */
    private String tableNameComment;

    /**
     * 表大小
     */
    private float tableSize;

    /**
     * 是否从数据库装载
     */
    private Boolean isLoadFromDb;

    /**
     * table对应的column信息列表
     */
    private List<ColumnInfo> columnInfoList = new CopyOnWriteArrayList<>();

    /**
     * table对应的约束列表
     */
    private List<String> constraintNameList = new CopyOnWriteArrayList<>();
}
