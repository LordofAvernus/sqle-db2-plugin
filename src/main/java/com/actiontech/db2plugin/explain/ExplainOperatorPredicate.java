package com.actiontech.db2plugin.explain;

import com.actiontech.db2plugin.util.Db2Util;

import java.sql.ResultSet;

/**
 * @Author sunlaichao
 * @Date 2023/5/16 17:34
 */
public class ExplainOperatorPredicate {

    private ExplainOperator db2Operator;

    private Integer predicateId;
    private String howApplied;
    private String whenEvaluated;
    private String predicateText;

    private String displayName;

    public ExplainOperatorPredicate(ResultSet dbResult, ExplainOperator db2Operator) {
        this.db2Operator = db2Operator;
        this.predicateId = Db2Util.safeGetInteger(dbResult, "PREDICATE_ID");
        this.howApplied = Db2Util.safeGetString(dbResult, "HOW_APPLIED");
        this.whenEvaluated = Db2Util.safeGetString(dbResult, "WHEN_EVALUATED");
        this.predicateText = Db2Util.safeGetString(dbResult, "PREDICATE_TEXT");
        StringBuilder sb = new StringBuilder(32);
        sb.append(predicateId);
        if (whenEvaluated != null) {
            sb.append(" - ");
            sb.append(whenEvaluated);
        }
        sb.append(" ");
        sb.append(howApplied);
        displayName = sb.toString();
    }

    public String getName() {
        return displayName;
    }

    public Object getObjectValue() {
        return predicateText;
    }

    @Override
    public String toString() {
        return predicateText;
    }

    public Integer getPredicateId() {
        return predicateId;
    }

    public String getHowApplied() {
        return howApplied;
    }

    public String getWhenEvaluated() {
        return whenEvaluated;
    }

    public String getPredicateText() {
        return predicateText;
    }

    public ExplainOperator getDb2Operator() {
        return db2Operator;
    }

}