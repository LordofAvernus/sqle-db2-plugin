package com.actiontech.db2plugin.bean.context;

import lombok.Data;

/**
 * 表空间信息类
 *
 * @author zhsy2
 * @Date 2023-06-03
 */
@Data
public class TablespaceInfo {
    /**
     * 表空间名
     */
    private String tablespaceName;

    /**
     * 属主名
     */
    private String ownerName;
}
