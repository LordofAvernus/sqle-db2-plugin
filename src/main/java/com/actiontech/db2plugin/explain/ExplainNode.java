package com.actiontech.db2plugin.explain;

import java.util.ArrayList;
import java.util.Collection;

/**
 * @Author sunlaichao
 * @Date 2023/5/16 15:49
 */
public abstract class ExplainNode {
    private ExplainNode parent;
    private Collection<ExplainNode> listNestedNodes = new ArrayList<>(64);

    protected ExplainNode() {
    }

    protected ExplainNode(ExplainNode node) {
        this.parent = node.parent;
        this.listNestedNodes.addAll(node.listNestedNodes);
    }

    public abstract String getNodeName();

    public abstract String getEstimatedCardinality();

    public void setEstimatedCardinality(Double estimatedCardinality) {

    }

    public String getDetails() {
        return "";
    }

    public void setParent(ExplainNode parent) {
        this.parent = parent;
    }

    public ExplainNode getParent() {
        return parent;
    }

    public Collection<ExplainNode> getNested() {
        return listNestedNodes;
    }
}
