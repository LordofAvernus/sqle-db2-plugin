package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.bean.Param;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLIndexDefinition;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.SQLCreateIndexStatement;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.ast.statement.SQLSelectOrderByItem;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 审核规则16
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule16 extends AbstractRuleHandler {

    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);

    String name = "Db2_016";
    String desc = "创建索引时字段过多";
    String annotation = "如果索引的字段过多，查询语句可能需要扫描更多的数据，从而降低查询性能。同时增加索引的维护成本";
    String category = RuleConstant.RULE_TYPE_INDEXING_CONVENTION;
    String level = RuleConstant.WARN;

    @Override
    public void maintenanceParams() {
        params = new ArrayList<>();
        Param param = new Param();
        param.setKey("index_count");
        param.setValue("3");
        param.setDesc("最大索引个数");
        param.setType(RuleConstant.PARAM_TYPE_INT);
        params.add(param);
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        List<SQLStatement> list = SQLUtils.parseStatements(sql,RuleConstant.DB_TYPE);
        for (SQLStatement sqlStatement : list) {
            if (sqlStatement instanceof SQLCreateTableStatement) {
                SQLCreateTableStatement sqlCreateTableStatement = (SQLCreateTableStatement) sqlStatement;
                long count = sqlCreateTableStatement.getTableElementList().stream()
                        .filter(x -> x.toString().toLowerCase().contains(" unique")).count();
                if (count > Long.parseLong(params.stream().filter(x -> RuleConstant.CONSTANT_INDEX_COUNT.equals(x.getKey()))
                        .collect(Collectors.toList()).get(0).getValue())) {
                    response.setLevel(level);
                    response.setMessage(desc);
                    return response;
                }
            }
            if (sqlStatement instanceof SQLCreateIndexStatement) {
                SQLCreateIndexStatement sqlCreateIndexStatement = (SQLCreateIndexStatement) sqlStatement;
                SQLIndexDefinition indexDefinition = sqlCreateIndexStatement.getIndexDefinition();
                if (indexDefinition == null) {
                    continue;
                }
                List<SQLSelectOrderByItem> columns = indexDefinition.getColumns();
                if(CollectionUtils.isNotEmpty(columns)){
                    if (columns.size() > Long.parseLong(params.stream().filter(x -> RuleConstant.CONSTANT_INDEX_COUNT.equals(x.getKey()))
                            .collect(Collectors.toList()).get(0).getValue())) {
                        response.setLevel(level);
                        response.setMessage(desc);
                        return response;
                    }
                }

            }
        }
        return response;
    }
}