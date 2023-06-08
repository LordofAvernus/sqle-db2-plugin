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

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 审核规则30
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule30 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);
    String name = "Db2_030";
    String desc = "创建表时没有指定表空间";
    String annotation = "创建表时不指定表空间，将放在用户默认表空间";
    String category = RuleConstant.RULE_TYPE_DDL_CONVENTION;
    String level = RuleConstant.NOTICE;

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
            TableSpaceSqlVisitor visitor = new TableSpaceSqlVisitor();
            visitor.visit(tree);
            if (visitor.hasTableSpace != null && !visitor.hasTableSpace) {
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
    @EqualsAndHashCode(callSuper = false)
    static class TableSpaceSqlVisitor extends DB2ParserBaseVisitor<String> {
        // 判断是否含有表空间
        Boolean hasTableSpace = false;
        @Override
        public String visitCreateTableStatement(DB2Parser.CreateTableStatementContext ctx) {
            for (DB2Parser.CreateTableOptionsContext createTableOptionsContext : ctx.createTableOptions()) {
                if (createTableOptionsContext.createTableInClause().tablespaceName() != null) {
                    hasTableSpace = true;
                    break;
                }
            }
            return super.visitCreateTableStatement(ctx);
        }

        @Override
        public String visitCreateSchemaStatement(DB2Parser.CreateSchemaStatementContext ctx) {
            hasTableSpace = null;
            return super.visitCreateSchemaStatement(ctx);
        }

        @Override
        public String visitDropSchemaClause(DB2Parser.DropSchemaClauseContext ctx) {
            hasTableSpace = null;
            return super.visitDropSchemaClause(ctx);
        }
    }
}
