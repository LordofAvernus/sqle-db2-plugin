package com.actiontech.db2plugin.bean.context;

import lombok.Data;

/**
 * 视图信息类
 *
 * @author zhsy2
 * @Date 2023-06-03
 */
@Data
public class ViewInfo {
    /**
     * 视图名
     */
    private String viewName;

    /**
     * 属主名
     */
    private String ownerName;
}
