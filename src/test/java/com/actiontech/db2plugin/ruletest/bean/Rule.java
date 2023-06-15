package com.actiontech.db2plugin.ruletest.bean;

import javax.xml.bind.annotation.*;
import java.util.List;

@XmlRootElement(name = "rule")
@XmlAccessorType(XmlAccessType.FIELD)
public class Rule {
    @XmlElement(name = "ruleName")
    private String ruleName;
    @XmlElementWrapper(name = "cases")
    @XmlElement(name = "case")
    private List<Case> cases;

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }

    public List<Case> getCases() {
        return cases;
    }

    public void setCases(List<Case> cases) {
        this.cases = cases;
    }
}
