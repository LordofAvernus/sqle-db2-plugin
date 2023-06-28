package com.actiontech.db2plugin.explain;

import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.util.Db2Util;
import lombok.Data;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.text.DecimalFormat;

/**
 * @Author sunlaichao
 * @Date 2023/5/16 17:02
 */
@Data
public class ExplainObject extends ExplainNode {
    private String displayName;
    private String nodeName;
    private String objectSchema;
    private String objectName;
    private String objectType;
    private Timestamp createTime;
    private Timestamp statsTime;
    private Integer columnsCount;
    private Integer rowCount;
    private Integer width;
    private Long pages;
    private String distinct;
    private String tablespaceName;
    private Double overHead;
    private Double transferRate;
    private Integer prefetchSize;
    private Integer extentSize;
    private Double cluster;
    private Long nLeaf;
    private Integer nLevels;
    private Long fullKeyCard;
    private Long overFlow;
    private Long firstKeyCard;
    private Long first2KeyCard;
    private Long first3KeyCard;
    private Long first4KeyCard;
    private Long sequentialPages;
    private Integer density;
    private String statsSrc;
    private Double avgSequenceGap;
    private Double avgSequenceFetchGap;
    private Double avgSequencePages;
    private Double avgSequenceFetchPages;
    private Double avgRandomPages;
    private Double avgRandomFetchPages;
    private Long numRIDs;
    private Long numRIDsDeleted;
    private Long numEmptyLeafs;
    private Long activeBlocks;
    private Integer numDataParts;
    private String nullKeys;

    public ExplainObject() {

    }
    public ExplainObject(ResultSet dbResult) {
        this.objectSchema = Db2Util.safeGetStringTrimmed(dbResult, "OBJECT_SCHEMA");
        this.objectName = Db2Util.safeGetString(dbResult, "OBJECT_NAME");
        this.objectType = Db2Util.safeGetString(dbResult, "OBJECT_TYPE");
        this.createTime = Db2Util.safeGetTimestamp(dbResult, "CREATE_TIME");
        this.statsTime = Db2Util.safeGetTimestamp(dbResult, "STATISTICS_TIME");
        this.columnsCount = Db2Util.safeGetInteger(dbResult, "COLUMN_COUNT");
        this.rowCount = Db2Util.safeGetInteger(dbResult, "ROW_COUNT");
        this.width = Db2Util.safeGetInteger(dbResult, "WIDTH");
        this.pages = Db2Util.safeGetLong(dbResult, "PAGES");
        this.distinct = Db2Util.safeGetString(dbResult, "DISTINCT");
        this.tablespaceName = Db2Util.safeGetString(dbResult, "TABLESPACE_NAME");
        this.overHead = Db2Util.safeGetDouble(dbResult, "OVERHEAD");
        this.transferRate = Db2Util.safeGetDouble(dbResult, "TRANSFER_RATE");
        this.prefetchSize = Db2Util.safeGetInteger(dbResult, "PREFETCHSIZE");
        this.extentSize = Db2Util.safeGetInteger(dbResult, "EXTENTSIZE");
        this.cluster = Db2Util.safeGetDouble(dbResult, "CLUSTER");
        this.nLeaf = Db2Util.safeGetLong(dbResult, "NLEAF");
        this.nLevels = Db2Util.safeGetInteger(dbResult, "NLEVELS");
        this.fullKeyCard = Db2Util.safeGetLong(dbResult, "FULLKEYCARD");
        this.overFlow = Db2Util.safeGetLong(dbResult, "OVERFLOW");
        this.firstKeyCard = Db2Util.safeGetLong(dbResult, "FIRSTKEYCARD");
        this.first2KeyCard = Db2Util.safeGetLong(dbResult, "FIRST2KEYCARD");
        this.first3KeyCard = Db2Util.safeGetLong(dbResult, "FIRST3KEYCARD");
        this.first4KeyCard = Db2Util.safeGetLong(dbResult, "FIRST4KEYCARD");
        this.sequentialPages = Db2Util.safeGetLong(dbResult, "SEQUENTIAL_PAGES");
        this.density = Db2Util.safeGetInteger(dbResult, "DENSITY");
        this.statsSrc = Db2Util.safeGetString(dbResult, "STATS_SRC");
        this.avgSequenceGap = Db2Util.safeGetDouble(dbResult, "AVERAGE_SEQUENCE_GAP");
        this.avgSequenceFetchGap = Db2Util.safeGetDouble(dbResult, "AVERAGE_SEQUENCE_FETCH_GAP");
        this.avgSequencePages = Db2Util.safeGetDouble(dbResult, "AVERAGE_SEQUENCE_PAGES");
        this.avgSequenceFetchPages = Db2Util.safeGetDouble(dbResult, "AVERAGE_SEQUENCE_FETCH_PAGES");
        this.avgRandomFetchPages = Db2Util.safeGetDouble(dbResult, "AVERAGE_RANDOM_FETCH_PAGES");
        this.numRIDs = Db2Util.safeGetLong(dbResult, "NUMRIDS");
        this.numRIDsDeleted = Db2Util.safeGetLong(dbResult, "NUMRIDS_DELETED");
        this.numEmptyLeafs = Db2Util.safeGetLong(dbResult, "NUM_EMPTY_LEAFS");
        this.activeBlocks = Db2Util.safeGetLong(dbResult, "ACTIVE_BLOCKS");
        this.numDataParts = Db2Util.safeGetInteger(dbResult, "NUM_DATA_PARTS");
        this.nullKeys = Db2Util.safeGetString(dbResult, "NULLKEYS");
        this.nodeName = buildName(objectSchema, objectName);
        this.displayName = objectType + ": " + nodeName;
    }

    ExplainObject(ExplainObject copy) {
        // super(copy);
        this.displayName = copy.getDisplayName();
        this.nodeName = copy.getNodeName();
        this.objectSchema = copy.getObjectSchema();
        this.objectName = copy.getObjectName();
        this.objectType = copy.getObjectType();
        this.createTime = copy.getCreateTime();
        this.statsTime = copy.getStatsTime();
        this.columnsCount = copy.getColumnsCount();
        this.rowCount = copy.getRowCount();
        this.width = copy.getWidth();
        this.pages = copy.getPages();
        this.distinct = copy.getDistinct();
        this.tablespaceName = copy.getDisplayName();
        this.overHead = copy.getOverHead();
        this.transferRate = copy.getTransferRate();
        this.prefetchSize = copy.getPrefetchSize();
        this.extentSize = copy.getExtentSize();
        this.cluster = copy.getCluster();
        this.nLeaf = copy.getNLeaf();
        this.nLevels = copy.getNLevels();
        this.fullKeyCard = copy.getFullKeyCard();
        this.overFlow = copy.getOverFlow();
        this.firstKeyCard = copy.getFirstKeyCard();
        this.first2KeyCard = copy.getFirst2KeyCard();
        this.first3KeyCard = copy.getFirst3KeyCard();
        this.first4KeyCard = copy.getFirst4KeyCard();
        this.sequentialPages = copy.getSequentialPages();
        this.density = copy.getDensity();
        this.statsSrc = copy.getStatsSrc();
        this.avgSequenceGap = copy.getAvgSequenceGap();
        this.avgSequenceFetchGap = copy.getAvgSequenceFetchGap();
        this.avgSequencePages = copy.getAvgSequencePages();
        this.avgSequenceFetchPages = copy.getAvgSequenceFetchPages();
        this.avgRandomPages = copy.getAvgRandomPages();
        this.avgRandomFetchPages = copy.getAvgRandomFetchPages();
        this.numRIDs = copy.getNumRIDs();
        this.numRIDsDeleted = copy.getNumRIDsDeleted();
        this.numEmptyLeafs = copy.getNumEmptyLeafs();
        this.activeBlocks = copy.getActiveBlocks();
        this.numDataParts = copy.getNumDataParts();
        this.nullKeys = copy.getNullKeys();
    }

    public static String buildName(String objectSchema, String objectName) {
        return objectSchema + "." + objectName;
    }

    @Override
    public String getEstimatedCardinality() {
        DecimalFormat decimalFormat = new DecimalFormat(RuleConstant.PLAN_COST_FORMAT);
        return decimalFormat.format(rowCount);
    }
}
