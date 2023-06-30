package com.actiontech.db2plugin.rule.bean;

import javax.xml.bind.annotation.*;

@XmlRootElement(name = "sql")
@XmlAccessorType(XmlAccessType.FIELD)
public class Sql {
    @XmlValue
    public String value;
    @XmlAttribute(name = "desc")
    private String desc;
    @XmlAttribute(name = "isMatchRule")
    private String isMatchRule;
    @XmlAttribute(name = "isOnlineAudit")
    private String isOnlineAudit;

    @XmlAttribute(name = "level")
    private String level;

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public String isMatchRule() {
        return isMatchRule;
    }

    public void setMatchRule(String matchRule) {
        isMatchRule = matchRule;
    }

    public String isOnlineAudit() {
        return isOnlineAudit;
    }

    public void setOnlineAudit(String onlineAudit) {
        isOnlineAudit = onlineAudit;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getIsMatchRule() {
        return isMatchRule;
    }

    public void setIsMatchRule(String isMatchRule) {
        this.isMatchRule = isMatchRule;
    }

    public String getIsOnlineAudit() {
        return isOnlineAudit;
    }

    public void setIsOnlineAudit(String isOnlineAudit) {
        this.isOnlineAudit = isOnlineAudit;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }
}

