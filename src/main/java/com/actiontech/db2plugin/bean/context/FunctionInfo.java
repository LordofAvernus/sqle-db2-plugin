package com.actiontech.db2plugin.bean.context;

import lombok.Data;

/**
 * 函数信息类
 *
 * @author zhsy2
 * @Date 2023-06-03
 */
@Data
public class FunctionInfo {
    /**
     * 函数名
     */
    private String functionName;

    /**
     * 属主名
     */
    private String ownerName;
}
