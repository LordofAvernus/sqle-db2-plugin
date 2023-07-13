package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseListener;
import com.actiontech.db2plugin.bean.Param;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.ParserTypeEnum;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import com.actiontech.db2plugin.util.CommonUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 审核规则47
 *
 * @author zhsy
 * @Date 2023-05-25
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule47 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);
    String name = "Db2_047";
    String desc = "表字段不建议使用某些数据类型";
    String annotation = "基于业务和性能等考虑，表字段不建议使用某些数据类型，具体类型见阈值配置。";
    String category = RuleConstant.RULE_TYPE_DDL_CONVENTION;
    String level = RuleConstant.WARN;

    @Override
    public void maintenanceParams() {
        params = new ArrayList<>();
        Param param = new Param();
        param.setKey(RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME);
        param.setValue(RuleConstant.EMPTY);
        param.setDesc("可配置阈值");
        param.setType(RuleConstant.PARAM_TYPE_STRING);
        params.add(param);
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        String value = CommonUtil.getRuleValue(params, RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME, RuleConstant.EMPTY);
        if (RuleConstant.EMPTY.equals(value)) {
            return response;
        }
        DB2Parser parser = null;
        try {
            parser = Db2PluginGrpcServer.pool.borrowParser(sql, 5, TimeUnit.SECONDS);
            ParseTreeWalker walker = new ParseTreeWalker();
            Rule47Listener listener = new Rule47Listener();
            walker.walk(listener, parser.sqlStatement());
            List<String> result = listener.result;
            if (StringUtils.isNotEmpty(value)) {
                String[] split = value.split(RuleConstant.COMMA);
                for (int i = 0; i < split.length; i++) {
                    if (CollectionUtils.isNotEmpty(result)) {
                        for (String type : result) {
                            if (type.equalsIgnoreCase(split[i])) {
                                response.setLevel(level);
                                response.setMessage(desc);
                                return response;
                            }
                        }
                    }
                }
            }
        } catch (Throwable e) {
            throw e;
        } finally {
            if (parser != null) {
                Db2PluginGrpcServer.pool.releaseParser(parser);
            }
        }
        return response;
    }

    @Data
    static class Rule47Listener extends DB2ParserBaseListener {

        private List<String> result = new ArrayList<>();

        @Override
        public void enterCreateTableStatement(DB2Parser.CreateTableStatementContext ctx) {
            List<DB2Parser.CreateTableColumnDefinitionContext> tableColumnDefinition
                    = ctx.createTableColumnDefinition();
            if (CollectionUtils.isNotEmpty(tableColumnDefinition)) {
                List<String> dateType = new ArrayList<>();
                tableColumnDefinition.forEach(s -> {
                    String type = s.dataType().getText().toLowerCase();
                    if (type.contains("(")) {
                        type = type.substring(0, type.indexOf("("));
                    }
                    dateType.add(type);
                });
                result = dateType;
            }
        }

        @Override
        public void enterAlterTableOptionList(DB2Parser.AlterTableOptionListContext ctx) {
            DB2Parser.ColumnAlterationContext columnAlterationContext = ctx.columnAlteration();
            if (columnAlterationContext != null) {
                List<DB2Parser.ColumnAlterationOptionListContext> list
                        = columnAlterationContext.columnAlterationOptionList();
                if (CollectionUtils.isNotEmpty(list)) {
                    List<String> dateType = new ArrayList<>();
                    list.forEach(s -> {
                        dateType.add(s.alteredDataType().getText().toLowerCase());
                    });
                    result = dateType;
                }
            }
            DB2Parser.AlterTableColumnDefinitionContext definitionContext = ctx.alterTableColumnDefinition();
            if (definitionContext != null) {
                DB2Parser.BuiltInTypeContext builtInTypeContext = definitionContext.builtInType();
                if (builtInTypeContext != null) {
                    result.add(builtInTypeContext.getText().toLowerCase());
                }
            }
        }
    }
}
