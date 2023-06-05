package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseListener;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.ParserTypeEnum;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.apache.commons.collections4.CollectionUtils;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 审核规则48
 *
 * @author zhsy
 * @Date 2023-05-25
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule48 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);
    String name = "Db2_048";
    String desc = "不建议修改列的数据类型";
    String annotation = "修改列的数据类型可能引发数据兼容性问题";
    String category = RuleConstant.RULE_TYPE_DDL_CONVENTION;
    String level = RuleConstant.WARN;

    @Override
    public void maintenanceParams() {
    }


    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        DB2Parser parser = null;
        try {
            parser = Db2PluginGrpcServer.pool.borrowParser(sql, 5, TimeUnit.SECONDS);
            ParseTreeWalker walker = new ParseTreeWalker();
            Rule48Listener listener = new Rule48Listener();
            walker.walk(listener, parser.sqlStatement());
            if (listener.result) {
                response.setLevel(level);
                response.setMessage(desc);
                return response;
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
    static class Rule48Listener extends DB2ParserBaseListener {

        boolean result = false;

        @Override
        public void enterAlterTableOptionList(DB2Parser.AlterTableOptionListContext ctx) {
            DB2Parser.ColumnAlterationContext columnAlterationContext = ctx.columnAlteration();
            if (columnAlterationContext != null) {
                List<DB2Parser.ColumnAlterationOptionListContext> list = columnAlterationContext.columnAlterationOptionList();
                if (CollectionUtils.isNotEmpty(list)) {
                    list.forEach(s ->{
                        DB2Parser.AlteredDataTypeContext alteredDataTypeContext = s.alteredDataType();
                        if (alteredDataTypeContext != null) {
                            result = true;
                        }
                    });
                }
            }
        }
    }
}
