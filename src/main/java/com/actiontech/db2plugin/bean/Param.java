package com.actiontech.db2plugin.bean;

import lombok.Data;

/**
 * 参数类
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
public class Param {
    private String key;
    private String value;
    private String desc;
    private String type;
}
