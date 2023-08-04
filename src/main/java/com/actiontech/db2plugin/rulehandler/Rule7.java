package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseVisitor;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.ParserTypeEnum;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.tree.ParseTree;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 审核规则7
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule7 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);
    String name = "Db2_007";
    String desc = "表建议使用主键";
    String annotation = "主键有利于后期数据维护，且可提高SQL的执行效率";
    String category = RuleConstant.RULE_TYPE_DDL_CONVENTION;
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
            // 解析SQL为语法树
            ParseTree tree = parser.sqlStatement();
            PrimaryKeySqlVisitor visitor = new PrimaryKeySqlVisitor(response, level);
            visitor.visit(tree);
            return visitor.response;
        } catch (Throwable e) {
            throw e;
        } finally {
            if (parser != null) {
                Db2PluginGrpcServer.pool.releaseParser(parser);
            }
        }
    }

    @Data
    @EqualsAndHashCode(callSuper = false)
    static class PrimaryKeySqlVisitor extends DB2ParserBaseVisitor<String> {
        private Response response;
        private String level;
        public PrimaryKeySqlVisitor(Response response, String level) {
            this.response = response;
            this.level = level;
        }
        @Override
        public String visitCreateTableStatement(DB2Parser.CreateTableStatementContext ctx) {
            boolean hasPrimaryKey = false;
            for (DB2Parser.CreateTableColumnDefinitionContext context : ctx.createTableColumnDefinition()) {
                if (context.PRIMARY() != null) {
                    hasPrimaryKey = true;
                    break;
                }
            }
            // 主键定义在约束里的情况
            if (!CollectionUtils.isEmpty(ctx.uniqueConstraint())
                    && ctx.uniqueConstraint().stream().anyMatch(q->q.PRIMARY() != null)) {
                hasPrimaryKey = true;
            }
            if (!hasPrimaryKey) {
                this.response.setLevel(this.level);
            }
            return super.visitCreateTableStatement(ctx);
        }
    }
}
