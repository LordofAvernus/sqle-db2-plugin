package com.actiontech.db2plugin.bean.context;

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
     * schema下所有的表名
     */
    private List<TableInfo> TableInfoList = new CopyOnWriteArrayList<>();
    /**
     * schema下所有的索引
     */
    private List<IndexInfo> indexInfoList = new CopyOnWriteArrayList<>();
    /**
     * schema下所有的表空间
     */
    private List<TablespaceInfo> tablespaceInfoList = new CopyOnWriteArrayList<>();
    /**
     * schema下所有的触发器
     */
    private List<TriggerInfo> triggerInfoList = new CopyOnWriteArrayList<>();
    /**
     * schema下所有的视图
     */
    private List<ViewInfo> viewInfoList = new CopyOnWriteArrayList<>();
    /**
     * schema下所有的存储过程
     */
    private List<ProcedureInfo> procedureInfoList = new CopyOnWriteArrayList<>();
    /**
     * schema下所有的自定义函数
     */
    private List<FunctionInfo> functionInfoList = new CopyOnWriteArrayList<>();
}
