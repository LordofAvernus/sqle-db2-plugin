package com.actiontech.db2plugin.bean;

import com.actiontech.db2plugin.grpc.DSN;
import com.actiontech.db2plugin.rulehandler.AbstractRuleHandler;
import lombok.Data;

import java.sql.Connection;
import java.util.List;

/**
 * 规则缓存类
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
public class RuleCache {
    private DSN dsn;
    private Connection conn;
    private List<AbstractRuleHandler> rules;
}
