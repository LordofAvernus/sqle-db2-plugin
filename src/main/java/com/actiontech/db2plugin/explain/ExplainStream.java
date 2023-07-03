package com.actiontech.db2plugin.explain;

import com.actiontech.db2plugin.enums.DB2PlanNodeType;
import org.apache.commons.lang.StringUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.stream.Stream;

/**
 * @Author sunlaichao
 * @Date 2023/5/16 17:02
 */
public class ExplainStream {

    private ExplainStatement db2Statement;

    private Integer streamId;

    private DB2PlanNodeType sourceType;
    private Integer sourceId;

    private DB2PlanNodeType targetType;
    private Integer targetId;

    private String objectSchema;
    private String objectName;

    private Double streamCount;

    public ExplainStream(ResultSet dbResult, ExplainStatement db2Statement) throws SQLException {
        this.db2Statement = db2Statement;
        this.streamId = dbResult.getInt("STREAM_ID");
        String sourceType = dbResult.getString("SOURCE_TYPE");
        this.sourceType = Stream.of(DB2PlanNodeType.values())
                .filter(e -> e.name().equals(sourceType)).findFirst().orElse(null);
        this.sourceId = dbResult.getInt("SOURCE_ID");
        String targetType = dbResult.getString("TARGET_TYPE");
        this.targetType = Stream.of(DB2PlanNodeType.values())
                .filter(e -> e.name().equals(targetType)).findFirst().orElse(null);
        this.targetId = dbResult.getInt("TARGET_ID");
        this.objectSchema = dbResult.getString("OBJECT_SCHEMA");
        this.objectSchema = StringUtils.isNotEmpty(this.objectSchema) ? this.objectSchema.trim() : this.objectSchema;
        this.objectName = dbResult.getString("OBJECT_NAME");
        this.streamCount = dbResult.getDouble("STREAM_COUNT");
    }

    public String getSourceName() {
        if (DB2PlanNodeType.O.equals(sourceType)) {
            // Operator
            return ExplainOperator.buildName(sourceId);
        } else {
            // Data Object
            return ExplainObject.buildName(objectSchema, objectName);
        }
    }

    public String getTargetName() {
        if (DB2PlanNodeType.O.equals(targetType)) {
            // Operator
            return ExplainOperator.buildName(targetId);
        } else {
            // D: Data Object
            return ExplainObject.buildName(objectSchema, objectName);
        }
    }
    
    public Integer getStreamId() {
        return streamId;
    }

    public DB2PlanNodeType getSourceType() {
        return sourceType;
    }

    public Integer getSourceId() {
        return sourceId;
    }

    public DB2PlanNodeType getTargetType() {
        return targetType;
    }

    public Integer getTargetId() {
        return targetId;
    }

    public String getObjectSchema() {
        return objectSchema;
    }

    public String getObjectName() {
        return objectName;
    }

    public ExplainStatement getDb2Statement() {
        return db2Statement;
    }

    public Double getStreamCount() {
        return streamCount;
    }

}