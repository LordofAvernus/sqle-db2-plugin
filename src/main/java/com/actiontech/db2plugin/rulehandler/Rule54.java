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
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 审核规则54
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule54 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);
    String name = "Db2_054";
    String desc = "复合索引的列数量不建议超过阀值";
    String annotation = "复合索引会根据索引列数创建对应组合的索引，列数越多，创建的索引越多，每个索引都会增加磁盘空间的开销，同时增加索引维护的开销；具体规则阈值可以根据业务需求调整，最大索引列数量默认值：3";
    String category = RuleConstant.RULE_TYPE_INDEXING_CONVENTION;
    String level = RuleConstant.WARN;

    @Override
    public void maintenanceParams() {
        params = new ArrayList<>();
        Param param = new Param();
        param.setKey(RuleConstant.INDEX_COLUMN_COUNT);
        param.setValue("3");
        param.setDesc("可配置最大索引列数量，默认3");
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
            int indexColumnCount = CommonUtil.getRuleValue(params, RuleConstant.INDEX_COLUMN_COUNT, 3);
            listener.setIndexColumnCount(indexColumnCount);
            walker.walk(listener, parser.sqlStatement());
            boolean indexColumnBol = listener.indexColumnBol;
            if (indexColumnBol) {
                return new Response(level, annotation);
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

        boolean indexColumnBol = false;

        int indexColumnCount;

        List<String> stringList = new ArrayList<>();

        @Override

        public void enterUniqueConstraint(DB2Parser.UniqueConstraintContext ctx) {
            List<ParseTree> list = ctx.children;
            for (ParseTree tree : list) {
                if (tree instanceof DB2Parser.ColumnNameContext) {
                    DB2Parser.ColumnNameContext nameContext = (DB2Parser.ColumnNameContext) tree;
                    stringList.add(nameContext.getText());
                }
            }
            if (stringList.size() > indexColumnCount) {
                indexColumnBol = true;
            }
        }

        @Override
        public void enterCreateIndexStatement(DB2Parser.CreateIndexStatementContext ctx) {
            List<ParseTree> list = ctx.children;
            for (ParseTree tree : list) {
                if (tree instanceof DB2Parser.ColumnNameContext) {
                    DB2Parser.ColumnNameContext nameContext = (DB2Parser.ColumnNameContext) tree;
                    stringList.add(nameContext.getText());
                }
            }
            if (stringList.size() > indexColumnCount) {
                indexColumnBol = true;
            }
        }


    }
}
