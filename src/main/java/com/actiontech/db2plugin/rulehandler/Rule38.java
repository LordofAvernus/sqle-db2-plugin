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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 审核规则38
 *
 * @author zhsy
 * @Date 2023-05-29
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule38 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);
    String name = "Db2_038";
    String desc = "普通索引必须使用固定前缀";
    String annotation = "通过配置该规则可以规范指定业务的索引命名规则，具体命名规范可以自定义设置，默认提示值：idx_";
    String category = RuleConstant.RULE_TYPE_NAMING_CONVENTION;
    String level = RuleConstant.ERROR;

    @Override
    public void maintenanceParams() {
        params = new ArrayList<>();
        Param param = new Param();
        param.setKey(RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME);
        param.setValue("idx_");
        param.setDesc("可配置索引前缀");
        param.setType(RuleConstant.PARAM_TYPE_STRING);
        params.add(param);
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        String idxValue = CommonUtil.getRuleValue(params, RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME, "idx_");
        DB2Parser parser = null;
        try {
            parser = Db2PluginGrpcServer.pool.borrowParser(sql, 5, TimeUnit.SECONDS);
            ParseTreeWalker walker = new ParseTreeWalker();
            RuleListener listener = new RuleListener();
            walker.walk(listener, parser.sqlStatement());
            List<String> list = listener.indexName;
            if (CollectionUtils.isNotEmpty(list)) {
                for (String name : list) {
                    // 去掉schema
                    name = CommonUtil.getNameWithoutSchema(name);
                    if (!name.startsWith(idxValue.toUpperCase())) {
                        response.setLevel(level);
                        response.setMessage(desc);
                        return response;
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
    static class RuleListener extends DB2ParserBaseListener {
        private List<String> indexName = new ArrayList<>();

        @Override
        public void enterCreateIndexStatement(DB2Parser.CreateIndexStatementContext ctx) {
            if (ctx.UNIQUE() == null) {
                if (ctx.indexName() != null) {
                    indexName.add(ctx.indexName().getText().toLowerCase());
                }
            }
            if (CollectionUtils.isNotEmpty(ctx.createIndexOptionList())) {
                if (ctx.indexName() != null) {
                    indexName.add(ctx.indexName().getText().toLowerCase());
                }
            }
        }

        @Override
        public void enterAlterTableOptionList(DB2Parser.AlterTableOptionListContext ctx) {
            if (ctx.ADD() != null) {
                DB2Parser.UniqueConstraintContext uniqueConstraint = ctx.uniqueConstraint();
                if (uniqueConstraint == null) {
                    return;
                }
                if (uniqueConstraint.UNIQUE() == null) {
                    indexName.add(uniqueConstraint.constraintName().getText().toLowerCase());
                }
                if (uniqueConstraint.PRIMARY() == null) {
                    indexName.add(uniqueConstraint.constraintName().getText().toLowerCase());
                }
                if (ctx.alterTableColumnDefinition() != null) {
                    indexName.add(ctx.alterTableColumnDefinition().distinctTypeName().getText().toLowerCase());
                }
            }
        }

        @Override
        public void enterCreateTableStatement(DB2Parser.CreateTableStatementContext ctx) {
            if (ctx.uniqueConstraint() != null) {
                List<DB2Parser.UniqueConstraintContext> list = ctx.uniqueConstraint();
                for (DB2Parser.UniqueConstraintContext constraintContext : list) {
                    if (constraintContext.UNIQUE() == null) {
                        indexName.add(constraintContext.constraintName().getText().toLowerCase());
                    }
                    if (constraintContext.PRIMARY() == null) {
                        indexName.add(constraintContext.constraintName().getText().toLowerCase());
                    }
                }
            }
        }

        @Override
        public void enterRenameStatement(DB2Parser.RenameStatementContext ctx) {
            List<DB2Parser.IndexNameContext> indexNameContexts = ctx.indexName();
            if (CollectionUtils.isNotEmpty(indexNameContexts)) {
                List<String> strings = new ArrayList<>();
                indexNameContexts.stream().forEach(x -> {
                    strings.add(x.getText());
                });
                indexName.addAll(strings);
            }
        }
    }

}
