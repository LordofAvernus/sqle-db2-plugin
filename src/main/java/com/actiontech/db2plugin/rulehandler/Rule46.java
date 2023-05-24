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
 * 审核规则35
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule46 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);
    String name = "Db2_046";
    String desc = "表中没有索引";
    String annotation = "规划和设计表时，索引应根据业务需求和数据分布合理创建，无索引通常是不合理的情况";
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
            Rule45Listener listener = new Rule45Listener();
            walker.walk(listener, parser.sqlStatement());
            if (!listener.result){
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
    static class Rule45Listener extends DB2ParserBaseListener {
        boolean result = false;

        @Override
        public void enterCreateTableStatement(DB2Parser.CreateTableStatementContext ctx) {
            List<DB2Parser.UniqueConstraintContext> uniqueConstraintContexts = ctx.uniqueConstraint();
            if (CollectionUtils.isNotEmpty(uniqueConstraintContexts)) {
                result = true;
            }
            List<DB2Parser.CreateTableColumnDefinitionContext> tableColumnDefinition = ctx.createTableColumnDefinition();
            if (CollectionUtils.isNotEmpty(tableColumnDefinition)) {
                tableColumnDefinition.forEach(s ->{
                    DB2Parser.CreateTableColumnConstraintContext tableColumnConstraint = s.createTableColumnConstraint();
                    if (tableColumnConstraint != null ) {
                        if (tableColumnConstraint.UNIQUE() != null) {
                            result = true;
                        }
                        if (tableColumnConstraint.PRIMARY() != null) {
                            result = true;
                        }
                    }
                });
            }
            List<DB2Parser.ReferentialConstraintContext> referentialConstraintContexts = ctx.referentialConstraint();
            if (CollectionUtils.isNotEmpty(referentialConstraintContexts)) {
                referentialConstraintContexts.forEach(s ->{
                    List<DB2Parser.ColumnNameContext> columnNameContexts = s.columnName();
                    if (CollectionUtils.isNotEmpty(columnNameContexts) ) {
                        result = true;
                    }
                });
            }
        }

        @Override
        public void enterAlterTableStatement(DB2Parser.AlterTableStatementContext ctx) {
            List<DB2Parser.AlterTableOptionListContext> contexts = ctx.alterTableOptionList();
            if (CollectionUtils.isNotEmpty(contexts)) {
                contexts.forEach(s ->{
                    DB2Parser.ReferentialConstraintContext referentialConstraintContext = s.referentialConstraint();
                    if (referentialConstraintContext != null) {
                        result = true;
                    }
                    DB2Parser.UniqueConstraintContext uniqueConstraintContext = s.uniqueConstraint();
                    if (uniqueConstraintContext != null) {
                        result = true;
                    }
                });
            }
        }
    }

}
