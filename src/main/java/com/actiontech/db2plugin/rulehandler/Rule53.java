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
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 审核规则53
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule53 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);
    String name = "Db2_053";
    String desc = "unique索引必须使用固定前缀";
    String annotation = "通过配置该规则可以规范指定业务的unique索引命名规则，具体命名规范可以自定义设置，默认提示值: uniq_";
    String category = RuleConstant.RULE_TYPE_NAMING_CONVENTION;
    String level = RuleConstant.ERROR;

    @Override
    public void maintenanceParams() {
        params = new ArrayList<>();
        Param param = new Param();
        param.setKey(RuleConstant.CONSTANT_UNIQUE);
        param.setValue("uniq_");
        param.setDesc("可配置索引前缀，默认uniq_");
        param.setType(RuleConstant.PARAM_TYPE_STRING);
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
            String uniqueName = listener.uniqueName;
            String uniqueValue = CommonUtil.getRuleValue(params, RuleConstant.CONSTANT_UNIQUE, "uniq_");
            if (StringUtils.isNotEmpty(uniqueName)) {
                if (!uniqueName.toLowerCase().startsWith(uniqueValue)) {
                    return new Response(level, annotation);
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
    static class RuleListener extends DB2ParserBaseListener {

        String uniqueName = "";

        @Override
        public void enterCreateIndexStatement(DB2Parser.CreateIndexStatementContext ctx) {
            if (ctx.UNIQUE() != null) {
                if (ctx.indexName().identifier().sqlidentifier().SQLIDENTIFIER() != null) {
                    uniqueName = ctx.indexName().identifier().sqlidentifier().SQLIDENTIFIER().getText();
                }
            }
        }

        @Override
        public void enterAlterTableOptionList(DB2Parser.AlterTableOptionListContext ctx) {
            if (ctx.ADD() != null) {
                DB2Parser.UniqueConstraintContext uniqueConstraint = ctx.uniqueConstraint();
                if (uniqueConstraint.UNIQUE() != null) {
                    if (uniqueConstraint.UNIQUE().getText().toUpperCase().equals(RuleConstant.CONSTANT_UNIQUE)) {
                        uniqueName = uniqueConstraint.constraintName().identifier().sqlidentifier().SQLIDENTIFIER().getText();
                    }
                }
            }
        }

        @Override
        public void enterCreateTableStatement(DB2Parser.CreateTableStatementContext ctx) {
            if (ctx.uniqueConstraint() != null) {
                List<DB2Parser.UniqueConstraintContext> list = ctx.uniqueConstraint();
                for (DB2Parser.UniqueConstraintContext constraintContext : list) {
                    if (constraintContext.UNIQUE() != null) {
                        if (constraintContext.UNIQUE().getText().toUpperCase().equals(RuleConstant.CONSTANT_UNIQUE)) {
                            if (constraintContext.CONSTRAINT() == null) {
                                uniqueName = RuleConstant.EMPTY;
                            } else {
                                uniqueName = constraintContext.constraintName().identifier().sqlidentifier().SQLIDENTIFIER().getText();
                            }
                        }
                    }
                }
            }
        }

    }
}
