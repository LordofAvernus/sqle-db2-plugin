package com.actiontech.db2plugin.plan;

import java.util.ArrayList;
import java.util.Collection;

/**
 * @Author sunlaichao
 * @Date 2023/5/16 15:49
 */
public abstract class DB2PlanNode {
    private DB2PlanNode parent;
    private Collection<DB2PlanNode> listNestedNodes = new ArrayList<>(64);

    protected DB2PlanNode() {
    }

    protected DB2PlanNode(DB2PlanNode node) {
        this.parent = node.parent;
        this.listNestedNodes.addAll(node.listNestedNodes);
    }

    // --------------------
    // DB2PlanNode Contract
    // --------------------

    public abstract String getNodeName();

    public abstract String getEstimatedCardinality();

    public void setEstimatedCardinality(Double estimatedCardinality) {
        // Not supported by every kind of DB2PlanNode
    }

    public String getDetails() {
        return "";
    }

    public void setParent(DB2PlanNode parent) {
        this.parent = parent;
    }

    // ----------------------
    // Methods from Interface
    // ---------------------

    public DB2PlanNode getParent() {
        return parent;
    }


    public Collection<DB2PlanNode> getNested() {
        return listNestedNodes;
    }
}
