package com.actiontech.db2plugin.explain;

import com.actiontech.db2plugin.enums.DB2PlanNodeType;
import com.actiontech.db2plugin.enums.DB2PlanOperatorType;
import com.actiontech.db2plugin.util.Db2Util;
import lombok.Data;

import java.sql.*;
import java.util.*;

/**
 * @Author sunlaichao
 * @Date 2023/5/16 15:50
 */
@Data
public class ExplainStatement {

    private static final String SEL_BASE_SELECT;

    static {
        StringBuilder sb = new StringBuilder(1024);
        sb.append("SELECT *");
        sb.append("  FROM %s.%s");
        sb.append(" WHERE EXPLAIN_REQUESTER = ?");
        sb.append("   AND EXPLAIN_TIME = ?");
        sb.append("   AND SOURCE_NAME = ?");
        sb.append("   AND SOURCE_SCHEMA = ?");
        sb.append("   AND SOURCE_VERSION = ?");
        sb.append("   AND EXPLAIN_LEVEL = ?");
        sb.append("   AND STMTNO = ?");
        sb.append("   AND SECTNO = ?");
        sb.append(" ORDER BY %s");
        sb.append(" WITH UR");
        SEL_BASE_SELECT = sb.toString();
    }

    private Map<String, ExplainOperator> mapOperators;
    private Map<String, ExplainObject> mapDataObjects;
    private List<ExplainStream> listStreams;
    private ExplainNode rootNode;
    private String planTableSchema;
    private String statementType;
    private String explainRequester;
    private Timestamp explainTime;
    private String sourceName;
    private String sourceSchema;
    private String sourceVersion;
    private String explainLevel;
    private Integer stmtNo;
    private Integer sectNo;
    private Double totalCost;
    private String statementText;
    private Integer queryDegree;

    public ExplainStatement(Connection conn, ResultSet dbResult, String planTableSchema) throws SQLException {
        this.planTableSchema = planTableSchema;
        this.statementType = Db2Util.safeGetString(dbResult, "STATEMENT_TYPE");
        this.explainRequester = Db2Util.safeGetStringTrimmed(dbResult, "EXPLAIN_REQUESTER");
        this.explainTime = Db2Util.safeGetTimestamp(dbResult, "EXPLAIN_TIME");
        this.sourceName = Db2Util.safeGetStringTrimmed(dbResult, "SOURCE_NAME");
        this.sourceSchema = Db2Util.safeGetStringTrimmed(dbResult, "SOURCE_SCHEMA");
        this.sourceVersion = Db2Util.safeGetStringTrimmed(dbResult, "SOURCE_VERSION");
        this.explainLevel = Db2Util.safeGetStringTrimmed(dbResult, "EXPLAIN_LEVEL");
        this.stmtNo = Db2Util.safeGetInteger(dbResult, "STMTNO");
        this.sectNo = Db2Util.safeGetInteger(dbResult, "SECTNO");
        this.totalCost = Db2Util.safeGetDouble(dbResult, "TOTAL_COST");
        this.queryDegree = Db2Util.safeGetInteger(dbResult, "QUERY_DEGREE");

        this.statementText = Db2Util.safeGetString(dbResult, "STATEMENT_TEXT");

        loadChildren(conn);
    }

    private void loadChildren(Connection conn) throws SQLException {
        PreparedStatement ps = null;
        ResultSet rs = null;
        mapDataObjects = new HashMap<>(32);
        mapOperators = new HashMap<>(64);
        listStreams = new ArrayList<>();
        try {
            ps = conn.prepareStatement(String.format(SEL_BASE_SELECT, planTableSchema, "EXPLAIN_OBJECT",
                    "OBJECT_SCHEMA,OBJECT_NAME"));
            setQueryParameters(ps);
            rs = ps.executeQuery();
            ExplainObject db2PlanObject;
            while (rs.next()) {
                db2PlanObject = new ExplainObject(rs);
                mapDataObjects.put(db2PlanObject.getNodeName(), db2PlanObject);
            }

            ps = conn.prepareStatement(String.format(SEL_BASE_SELECT, planTableSchema, "EXPLAIN_OPERATOR",
                    "OPERATOR_ID"));
            setQueryParameters(ps);
            rs = ps.executeQuery();
            ExplainOperator db2PlanOperator;
            while (rs.next()) {
                db2PlanOperator = new ExplainOperator(conn, rs, this, planTableSchema);
                mapOperators.put(db2PlanOperator.getNodeName(), db2PlanOperator);
                if (db2PlanOperator.getOperatorType() == DB2PlanOperatorType.RETURN) {
                    rootNode = (ExplainNode) db2PlanOperator;
                }
            }

            ps = conn.prepareStatement(String.format(SEL_BASE_SELECT, planTableSchema, "EXPLAIN_STREAM",
                    "STREAM_ID DESC"));
            setQueryParameters(ps);
            rs = ps.executeQuery();
            while (rs.next()) {
                listStreams.add(new ExplainStream(rs, this));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            if (ps != null) {
                ps.close();
            }
            if (rs != null) {
                rs.close();
            }
        }
    }

    public List<ExplainNode> buildNodes() {

        ExplainNode sourceNode;
        ExplainNode targetNode;
        for (ExplainStream planStream : listStreams) {
            // Get Source Node
            if (planStream.getSourceType().equals(DB2PlanNodeType.D)) {
                sourceNode = mapDataObjects.get(planStream.getSourceName());
                sourceNode = new ExplainObject((ExplainObject) sourceNode);
            } else {
                sourceNode = mapOperators.get(planStream.getSourceName());
            }
            // Get Target Node
            if (planStream.getTargetType().equals(DB2PlanNodeType.D)) {
                targetNode = mapDataObjects.get(planStream.getTargetName());
                targetNode = new ExplainObject((ExplainObject) targetNode);

                // Inverse target <-> source
                sourceNode.getNested().add(targetNode);
                targetNode.setParent(sourceNode);
            } else {
                targetNode = mapOperators.get(planStream.getTargetName());

                targetNode.getNested().add(sourceNode);
                targetNode.setEstimatedCardinality(planStream.getStreamCount());
                sourceNode.setParent(targetNode);
            }

        }
        return Collections.singletonList(rootNode);
    }

    private void setQueryParameters(PreparedStatement sqlStmt) throws SQLException {
        sqlStmt.setString(1, explainRequester);
        sqlStmt.setTimestamp(2, explainTime);
        sqlStmt.setString(3, sourceName);
        sqlStmt.setString(4, sourceSchema);
        sqlStmt.setString(5, sourceVersion);
        sqlStmt.setString(6, explainLevel);
        sqlStmt.setInt(7, stmtNo);
        sqlStmt.setInt(8, sectNo);
    }

}
