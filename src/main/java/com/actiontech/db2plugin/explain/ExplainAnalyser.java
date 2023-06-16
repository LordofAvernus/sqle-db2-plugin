package com.actiontech.db2plugin.explain;

import lombok.Data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @Author sunlaichao
 * @Date 2023/5/16 15:31
 */
@Data
public class ExplainAnalyser {

    private static String PT_DELETE;

    private static final String PT_EXPLAIN = "EXPLAIN PLAN SET QUERYNO = %d FOR %s";

    private static final String SEL_STMT = "SELECT * FROM %s.EXPLAIN_STATEMENT WHERE QUERYNO = ? " +
            "AND EXPLAIN_LEVEL = 'P' WITH UR";

    private static AtomicInteger STMT_NO_GEN = new AtomicInteger(Long.valueOf(System.currentTimeMillis() / 10000000L)
            .intValue());

    private String query;

    private String planTableSchema;

    private List<ExplainNode> listNodes;

    private ExplainStatement explainStatement;

    public ExplainAnalyser(String query, String planTableSchema) {
        this.query = query;
        this.planTableSchema = planTableSchema;
    }

    public String getPlanQueryString() {
        return String.format(PT_EXPLAIN, STMT_NO_GEN.get(), query);
    }

    public void explain(Connection conn) throws SQLException {
        Integer stmtNo = STMT_NO_GEN.incrementAndGet();
        String explainStmt = String.format(PT_EXPLAIN, stmtNo, query);
        PreparedStatement preparedStatement = null;
        ResultSet rs = null;
        try {
            cleanExplainTables(conn, stmtNo, planTableSchema);
            preparedStatement = conn.prepareStatement(explainStmt);
            preparedStatement.execute();
            preparedStatement = conn.prepareStatement(String.format(SEL_STMT, planTableSchema));
            preparedStatement.setInt(1, stmtNo);
            rs = preparedStatement.executeQuery();
            if (rs.next()) {
                explainStatement = new ExplainStatement(conn, rs, planTableSchema);
                listNodes = explainStatement.buildNodes();
                cleanExplainTables(conn, stmtNo, planTableSchema);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            if (preparedStatement != null) {
                preparedStatement.close();
            }
            if (rs != null) {
                rs.close();
            }
        }
    }

    private void cleanExplainTables(Connection conn, Integer stmtNo, String planTableSchema) throws SQLException {
        // Delete previous statement rows
        PreparedStatement dbStat = null;
        try {
            dbStat = conn.prepareStatement(String.format(PT_DELETE, planTableSchema, planTableSchema));
            dbStat.setInt(1, stmtNo);
            dbStat.execute();
        } catch (SQLException e) {
            throw e;
        } finally {
            if (dbStat != null) {
                dbStat.close();
            }
        }
    }

    static {
        StringBuilder sb = new StringBuilder(256);
        sb.append("DELETE");
        sb.append("  FROM %s.EXPLAIN_INSTANCE I");
        sb.append(" WHERE EXISTS (SELECT 1");
        sb.append("                 FROM %s.EXPLAIN_STATEMENT S");
        sb.append("                WHERE S.EXPLAIN_TIME = I.EXPLAIN_TIME");
        sb.append("                  AND S.SOURCE_NAME = I.SOURCE_NAME");
        sb.append("                  AND S.SOURCE_SCHEMA = I.SOURCE_SCHEMA");
        sb.append("                  AND S.SOURCE_VERSION = I.SOURCE_VERSION");
        sb.append("                  AND QUERYNO = ?)");
        PT_DELETE = sb.toString();
    }
}
