package com.actiontech.db2plugin.bean;

/**
 * 解析的SQL explain记录
 *
 * @author zhsy
 * @Date 2023-04-23
 */
public class ExplainRecord {
    public String operator;
    public String name;
    public String id;
    public String estCardinality;
    public String totalCost;
}
