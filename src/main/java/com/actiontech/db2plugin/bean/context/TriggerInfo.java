package com.actiontech.db2plugin.bean.context;

import lombok.Data;

/**
 * 触发器信息类
 *
 * @author zhsy2
 * @Date 2023-06-03
 */
@Data
public class TriggerInfo {
    /**
     * 触发器名
     */
    private String triggerName;

    /**
     * 属主名
     */
    private String ownerName;
}
