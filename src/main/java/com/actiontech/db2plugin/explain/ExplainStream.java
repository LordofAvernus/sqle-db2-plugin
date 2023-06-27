package com.actiontech.db2plugin.explain;

import com.actiontech.db2plugin.enums.DB2PlanNodeType;
import com.actiontech.db2plugin.util.Db2Util;

import java.sql.ResultSet;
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

    public ExplainStream(ResultSet dbResult, ExplainStatement db2Statement) {
        this.db2Statement = db2Statement;
        this.streamId = Db2Util.safeGetInteger(dbResult, "STREAM_ID");
        this.sourceType = Stream.of(DB2PlanNodeType.values())
                .filter(e -> e.name().equals(Db2Util.safeGetString(dbResult, "SOURCE_TYPE")))
                .findFirst().orElse(null);
        this.sourceId = Db2Util.safeGetInteger(dbResult, "SOURCE_ID");
        this.targetType = Stream.of(DB2PlanNodeType.values())
                .filter(e -> e.name().equals(Db2Util.safeGetString(dbResult, "TARGET_TYPE")))
                .findFirst().orElse(null);
        this.targetId = Db2Util.safeGetInteger(dbResult, "TARGET_ID");
        this.objectSchema = Db2Util.safeGetStringTrimmed(dbResult, "OBJECT_SCHEMA");
        this.objectName = Db2Util.safeGetString(dbResult, "OBJECT_NAME");
        this.streamCount = Db2Util.safeGetDouble(dbResult, "STREAM_COUNT");
    }

    public String getSourceName() {
        if (sourceType.equals(DB2PlanNodeType.O)) {
            // Operator
            return ExplainOperator.buildName(sourceId);
        } else {
            // Data Object
            return ExplainObject.buildName(objectSchema, objectName);
        }
    }

    public String getTargetName() {
        if (targetType.equals(DB2PlanNodeType.O)) {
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