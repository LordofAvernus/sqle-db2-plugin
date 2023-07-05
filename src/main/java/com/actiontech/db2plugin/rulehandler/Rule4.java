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
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 审核规则4
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule4 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);

    String name = "Db2_004";
    String desc = "禁止除索引外的drop操作";
    String annotation = "存在误删除的风险；建议在执行DROP操作之前，对数据进行备份以及与业务进行操作确认，防止误操作";
    String category = RuleConstant.RULE_TYPE_USAGE_SUGGESTION;
    String level = RuleConstant.ERROR;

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
            ParseTree tree = parser.sqlStatement();
            ParseTreeWalker walker = new ParseTreeWalker();
            DropListener listener = new DropListener();
            walker.walk(listener, tree);
            if (listener.hasDropOperate) {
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
    static class DropListener extends DB2ParserBaseListener {
        private boolean hasDropOperate = false;

        @Override
        public void enterDropStatement(DB2Parser.DropStatementContext ctx) {
            if (ctx.dropIndexClause() != null) {
                return;
            }
            hasDropOperate = true;
        }

        @Override
        public void enterAlterTableStatement(DB2Parser.AlterTableStatementContext ctx) {
            List<DB2Parser.AlterTableOptionListContext> list = ctx.alterTableOptionList();
            if (CollectionUtils.isNotEmpty(list)) {
                for (DB2Parser.AlterTableOptionListContext alterTableOptionListContext : list) {
                    if (CollectionUtils.isNotEmpty(alterTableOptionListContext.DROP())) {
                        hasDropOperate = true;
                    }
                }
            }
        }
    }
}
