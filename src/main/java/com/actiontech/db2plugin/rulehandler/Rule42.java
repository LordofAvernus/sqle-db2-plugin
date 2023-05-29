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
import com.actiontech.db2plugin.util.Db2Util;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.tree.ParseTreeWalker;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 审核规则35
 *
 * @author zhsy
 * @Date 2023-04-29
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule42 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DML);
    String name = "Db2_042";
    String desc = "禁止对大表进行全表扫描";
    String annotation = "对大表进行全表扫描，会影响SQL性能。";
    String category = RuleConstant.RULE_TYPE_DML_CONVENTION;
    String level = RuleConstant.ERROR;

    @Override
    public void maintenanceParams() {
        params = new ArrayList<>();
        Param param = new Param();
        param.setKey(RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME);
        param.setValue("5");
        param.setDesc("表空间阈值默认值：5GB");
        param.setType(RuleConstant.PARAM_TYPE_STRING);
        params.add(param);
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        Float value = CommonUtil.getRuleFloatValue(params, RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME, 5);
        DB2Parser parser = null;
        try {
            parser = Db2PluginGrpcServer.pool.borrowParser(sql, 5, TimeUnit.SECONDS);
            ParseTreeWalker walker = new ParseTreeWalker();
            Rule42Listener listener = new Rule42Listener();
            listener.connection = connection;
            walker.walk(listener, parser.sqlStatement());
            Integer tableSpaceSize = Integer.valueOf(listener.tableSpaceSize);
            if (tableSpaceSize > 0) {
                float size = tableSpaceSize.floatValue() / 1024 / 1024;
                if (size > value) {
                    response.setLevel(level);
                    response.setMessage(desc);
                    return response;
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
    static class Rule42Listener extends DB2ParserBaseListener {
        String tableSpaceSize = "";
        Connection connection;

        @Override
        public void enterTableReference(DB2Parser.TableReferenceContext ctx) {
            String schemaName = "";
            String tableName = "";
            DB2Parser.TableNameContext tableNameContext = ctx.singleTableReference().tableName();
            tableName = tableNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            if (tableNameContext.schemaName() != null) {
                schemaName = tableNameContext.schemaName().getText();
            }
            // 判断该sql 是否符合全表扫描
            boolean executePlan = Db2Util.getExecutePlan(connection, schemaName, tableName);

        }
    }

}
