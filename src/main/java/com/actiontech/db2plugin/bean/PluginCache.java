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
    private int maxRollbackRowNum;
}
