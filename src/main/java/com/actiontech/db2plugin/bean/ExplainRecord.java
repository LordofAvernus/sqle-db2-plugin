package com.actiontech.db2plugin.bean;

/**
 * 解析的SQL explain记录
 *
 * @author zhsy
 * @Date 2023-04-23
 */
public class ExplainRecord {
    public String operation;
    public String option;
    public String objectName;
    public String accessPredicates;
    public String filterPredicates;
}
