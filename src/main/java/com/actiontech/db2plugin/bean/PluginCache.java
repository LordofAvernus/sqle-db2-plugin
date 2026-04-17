package com.actiontech.db2plugin.bean;

import com.actiontech.db2plugin.context.Context;
import com.actiontech.db2plugin.grpc.DSN;
import com.actiontech.db2plugin.rulehandler.AbstractRuleHandler;
import lombok.Data;

import java.sql.Connection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 插件缓存类
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
public class PluginCache {
    private DSN dsn;
    private Connection conn;
    private List<AbstractRuleHandler> rules;
    private Map<String, List<ExplainRecord>> explainMap;
    private AtomicReference<Context> context = new AtomicReference<>();
    /**
     * 用户schema
     */
    private String userSchema = "";
    /**
     * 当前schema
     */
    private String currentSchema = "";
    /**
     * 回滚最大行号
     */
    private int maxRollbackRowNum = 1000;
    /**
     * 当前连接的 DB2 application handle，在 init 时查询并缓存，
     * 供 killProcess 使用（避免在连接被阻塞时再查询）
     */
    private long applicationHandle = -1;
    /**
     * Map<schema,Map<tableName,columnList>
     */
    private Map<String, Map<String, List<String>>> schemaTableColumnMap;
    /**
     * Map<schema,Map<tableName,List>
     */
    private Map<String, Map<String, List<String>>> schemaTablePkIdxMap;
    /**
     * Map<schema,Map<tableName,ddl String>
     */
    private Map<String, Map<String, String>> schemaTableDDLMap;
    /**
     * Map<schema,Map<indexName,index ddl String>
     */
    private Map<String, Map<String, String>> schemaIndexDDLMap;
}