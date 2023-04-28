package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.bean.Param;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.ParserTypeEnum;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import lombok.Data;
import java.sql.Connection;
import java.util.*;

/**
 * 规则处理抽象类
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
public abstract class AbstractRuleHandler {
    /**
     * 所有规则
     */
    public static List<AbstractRuleHandler> rules = new ArrayList<>(RuleConstant.RULE_LENGTH);

    /**
     * 数据库连接
     */
    public Connection connection;
    /**
     * 规则名
     */
    public String name;
    /**
     * 规则描述
     */
    public String desc;
    /**
     * 规则注释
     */
    public String annotation;
    /**
     * 审核规则类型
     */
    public String category;
    /**
     * 审核规则等级
     */
    public String level;
    /**
     * 规则参数列表
     */
    public List<Param> params = new ArrayList<>();
    /**
     * 是否需要连接数据库,true:需要;false:不需要
     */
    public Boolean isNeedConnectDb = Boolean.FALSE;

    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.DRUID);

    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DML);
    /**
     * 当前规则的sessionId
     */
    public String sessionId;

    /***
     * 添加所有规则
     * @param ruleList 规则列表
     */
    public static void addAllRules(List<AbstractRuleHandler> ruleList) {
        rules.clear();
        rules.addAll(ruleList);
    }

    /***
     * 将规则写入map
     * @return 规则map
     */
    public static Map<String, AbstractRuleHandler> createMap() {
        Map<String, AbstractRuleHandler> result = new HashMap<>(RuleConstant.RULE_LENGTH);
        for (AbstractRuleHandler rule : rules) {
            result.put(rule.getName(), rule);
        }
        return Collections.unmodifiableMap(result);
    }

    /***
     * 维护参数
     */
    public abstract void maintenanceParams();

    /***
     * 处理审核规则
     * @param sql sql语句
     * @param sqlList 接卸sql列表
     * @return 校验结果
     * @throws Throwable
     */
    public abstract Response handle(String sql, List<String> sqlList) throws Throwable;
}
