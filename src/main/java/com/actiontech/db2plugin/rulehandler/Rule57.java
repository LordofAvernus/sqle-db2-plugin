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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 审核规则57
 *
 * @author zhsy
 * @Date 2023-05-24
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule57 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DML);
    String name = "Db2_057";
    String desc = "select语句需要限制最大查询行数";
    String annotation = "如果查询的扫描行数很大，可能会导致优化器选择错误的索引甚至不走索引；最大查询行数可以根据业务需求调整，默认值：1000";
    String category = RuleConstant.RULE_TYPE_DML_CONVENTION;
    String level = RuleConstant.ERROR;

    @Override
    public void maintenanceParams() {
        params = new ArrayList<>();
        Param param = new Param();
        param.setKey(RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME);
        param.setValue("1000");
        param.setDesc("最大查询行数可以根据业务需求调整");
        param.setType(RuleConstant.PARAM_TYPE_INT);
        params.add(param);
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        DB2Parser parser = null;
        try {
            parser = Db2PluginGrpcServer.pool.borrowParser(sql, 5, TimeUnit.SECONDS);
            ParseTreeWalker walker = new ParseTreeWalker();
            RuleListener listener = new RuleListener();
            walker.walk(listener, parser.sqlStatement());
            int limitRowCount = listener.limitRowCount;
            boolean flag = listener.flag;
            int rows = CommonUtil.getRuleValue(params, RuleConstant.LIMIT_ROW_COUNT, 1000);
            if (flag) {
                return new Response(level, desc);
            }
            if (limitRowCount > rows) {
                return new Response(level, desc);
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
    static class RuleListener extends DB2ParserBaseListener {

        int limitRowCount;
        boolean flag = false;

        @Override
        public void enterSubSelect(DB2Parser.SubSelectContext ctx) {
            if (ctx.limitClause() == null) {
                flag = true;
            } else {
                limitRowCount = Integer.parseInt(ctx.limitClause().limitRowCount().getText());
            }
        }

        @Override
        public void enterFetchClause(DB2Parser.FetchClauseContext ctx) {
            flag = false;
            if (ctx.INTEGERLITERAL() != null) {
                String text = ctx.INTEGERLITERAL().getText();
                limitRowCount = Integer.parseInt(text);
            }
        }
    }
}
