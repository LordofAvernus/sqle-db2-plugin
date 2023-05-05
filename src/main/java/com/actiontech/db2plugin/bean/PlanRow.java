package com.actiontech.db2plugin.bean;

import lombok.Data;

/**
 * PlanRow类
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
public class PlanRow {
    private String id;
    private String operation;
    private String name;
    private String rows;
    private String bytes;
    private String cost;
    private String time;
}
