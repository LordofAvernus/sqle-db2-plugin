package com.actiontech.db2plugin.plan;

import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.DB2PlanOperatorType;
import com.actiontech.db2plugin.util.CommonUtils;
import lombok.Data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author sunlaichao
 * @Date 2023/5/16 17:02
 */
@Data
public class DB2PlanOperator extends DB2PlanNode {
    private static final String SEL_BASE_SELECT;

    static {
        StringBuilder sb = new StringBuilder(1024);
        sb.append("SELECT *");
        sb.append(" FROM %s.%s");
        sb.append(" WHERE EXPLAIN_REQUESTER = ?"); // 1
        sb.append("   AND EXPLAIN_TIME = ?"); // 2
        sb.append("   AND SOURCE_NAME = ?");// 3
        sb.append("   AND SOURCE_SCHEMA = ?");// 4
        sb.append("   AND SOURCE_VERSION = ?");// 5
        sb.append("   AND EXPLAIN_LEVEL = ?");// 6
        sb.append("   AND STMTNO = ?");// 7
        sb.append("   AND SECTNO = ?");// 8
        sb.append("   AND OPERATOR_ID = ?");// 9
        sb.append(" ORDER BY %s");// 9
        sb.append(" WITH UR");
        SEL_BASE_SELECT = sb.toString();
    }

    private DB2PlanStatement db2Statement;
    private String planTableSchema;

    private List<DB2PlanOperatorArgument> listArguments;
    private List<DB2PlanOperatorPredicate> listPredicates;

    private String displayName;
    private String nodename;

    private Integer operatorId;
    private DB2PlanOperatorType operatorType;
    private Double totalCost;

    private Double estimatedCardinality = -1d;

    public DB2PlanOperator(Connection conn, ResultSet dbResult, DB2PlanStatement db2Statement, String planTableSchema) throws SQLException {

        this.db2Statement = db2Statement;
        this.planTableSchema = planTableSchema;

        this.operatorId = JDBCUtils.safeGetInteger(dbResult, "OPERATOR_ID");
        this.operatorType = CommonUtils.valueOf(DB2PlanOperatorType.class, JDBCUtils.safeGetString(dbResult, "OPERATOR_TYPE"));
        this.totalCost = JDBCUtils.safeGetDouble(dbResult, "TOTAL_COST");

        this.nodename = buildName(operatorId);
        this.displayName = nodename + " - " + operatorType;

        loadChildren(conn);
    }

    public static String buildName(Integer operatorId) {
        return String.valueOf(operatorId);
    }

    private void loadChildren(Connection conn) throws SQLException {
        listArguments = new ArrayList<>();
        listPredicates = new ArrayList<>();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {

            ps = conn.prepareStatement(String.format(SEL_BASE_SELECT, planTableSchema, "EXPLAIN_ARGUMENT", "ARGUMENT_TYPE"));
            setQueryParameters(ps);
            rs = ps.executeQuery();
            while (rs.next()) {
                listArguments.add(new DB2PlanOperatorArgument(rs));
            }
            ps = conn.prepareStatement(String.format(SEL_BASE_SELECT, planTableSchema, "EXPLAIN_PREDICATE", "PREDICATE_ID"));
            ;
            setQueryParameters(ps);
            rs = ps.executeQuery();
            while (rs.next()) {
                listPredicates.add(new DB2PlanOperatorPredicate(rs, this));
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

    private void setQueryParameters(PreparedStatement sqlStmt) throws SQLException {
        sqlStmt.setString(1, db2Statement.getExplainRequester());
        sqlStmt.setTimestamp(2, db2Statement.getExplainTime());
        sqlStmt.setString(3, db2Statement.getSourceName());
        sqlStmt.setString(4, db2Statement.getSourceSchema());
        sqlStmt.setString(5, db2Statement.getSourceVersion());
        sqlStmt.setString(6, db2Statement.getExplainLevel());
        sqlStmt.setInt(7, db2Statement.getStmtNo());
        sqlStmt.setInt(8, db2Statement.getSectNo());
        sqlStmt.setInt(9, operatorId);
    }

    @Override
    public String getNodeName() {
        return nodename;
    }

    @Override
    public String toString() {
        return displayName;
    }

    @Override
    public void setEstimatedCardinality(Double estimatedCardinality) {
        // DF: not sure if this rule is correct. Seems to be OK
        this.estimatedCardinality = Math.max(this.estimatedCardinality, estimatedCardinality);
    }

    @Override
    public String getEstimatedCardinality() {
        DecimalFormat decimalFormat = new DecimalFormat(RuleConstant.PLAN_COST_FORMAT);
        return decimalFormat.format(estimatedCardinality);
    }


    public String getTotalCost() {
        DecimalFormat decimalFormat = new DecimalFormat(RuleConstant.PLAN_COST_FORMAT);
        return decimalFormat.format(totalCost);
    }

}
