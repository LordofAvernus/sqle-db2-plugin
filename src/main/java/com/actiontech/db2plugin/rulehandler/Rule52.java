package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseListener;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.ParserTypeEnum;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import com.actiontech.db2plugin.util.Db2Util;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.apache.commons.collections4.CollectionUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 审核规则52
 *
 * @author zhsy
 * @Date 2023-05-25
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule52 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DML);
    String name = "Db2_052";
    String desc = "JOIN字段类型不一致";
    String annotation = "JOIN字段类型不一致会导致类型不匹配发生隐式准换，建议开启此规则，避免索引失效";
    String category = RuleConstant.RULE_TYPE_DML_CONVENTION;
    String level = RuleConstant.WARN;

    @Override
    public void maintenanceParams() {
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
            Map<String, Map<String, String>> map = listener.map;
            List<Map<String, String>> mapList = listener.mapList;
            boolean flag = Db2Util.getColumnType(connection, map, mapList);
            if (flag) {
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

        List<Map<String, String>> mapList = new ArrayList<>();

        Map<String, Map<String, String>> map = new HashMap<>();

        @Override
        public void enterSingleTableReference(DB2Parser.SingleTableReferenceContext ctx) {
            DB2Parser.TableNameContext tableNameContext = ctx.tableName();
            DB2Parser.CorrelationNameContext correlationNameContext = ctx.correlationName();
            String correlationName = "";
            if (tableNameContext != null) {
                Map<String, String> mapHashMap = new HashMap<>(64);
                if (tableNameContext.schemaName() != null) {
                    mapHashMap.put(tableNameContext.identifier().getText(), tableNameContext.schemaName().getText());
                } else {
                    mapHashMap.put(tableNameContext.identifier().getText(), "");
                }
                if (correlationNameContext == null) {
                    correlationName = tableNameContext.identifier().getText();
                } else {
                    correlationName = correlationNameContext.getText();
                }
                map.put(correlationName, mapHashMap);
            }
        }

        @Override
        public void enterJoinCondition(DB2Parser.JoinConditionContext ctx) {
            List<DB2Parser.PredicateContext> list = ctx.searchCondition().predicate();
            for (DB2Parser.PredicateContext predicate : list) {
                DB2Parser.BasicPredicateContext basicPredicateContext = predicate.basicPredicate();
                List<DB2Parser.ExpressionContext> expressionContexts = basicPredicateContext.expression();
                Map<String, String> columnMap = new HashMap<>(64);
                for (DB2Parser.ExpressionContext context : expressionContexts) {
                    DB2Parser.ColumnNameContext columnNameContext = context.columnName();
                    if (columnNameContext != null && columnNameContext.correlationName() != null
                            && columnNameContext.identifier1() != null) {
                        columnMap.put(columnNameContext.correlationName().getText(),
                                columnNameContext.identifier1().getText());
                    }
                    // 显示类型转换后的校验
                    DB2Parser.CastSpecificationContext specificationContext = context.castSpecification();
                    if (specificationContext != null) {
                        String identifierName = "";
                        String typeName = "";
                        DB2Parser.ExpressionContext expression = specificationContext.expression();
                        if (expression != null && expression.columnName() != null) {
                            DB2Parser.ColumnNameContext columnName = expression.columnName();
                            identifierName = columnName.identifier1().getText();
                        }
                        DB2Parser.CastDataTypeContext castDataType = specificationContext.castDataType();
                        if (castDataType != null) {
                            typeName = castDataType.castBuiltInType().getText();
                        }
                        columnMap.put(identifierName, typeName);
                    }
                    DB2Parser.FunctionInvocationContext functionInvocation = context.functionInvocation();
                    if (functionInvocation != null) {
                        String identifierName = "";
                        String typeName = "";
                        DB2Parser.ScalarFunctionInvocationContext scalarFunction =
                                functionInvocation.scalarFunctionInvocation();
                        if (scalarFunction != null) {
                            List<DB2Parser.ExpressionContext> expression = scalarFunction.expression();
                            if (CollectionUtils.isNotEmpty(expression)) {
                                for (DB2Parser.ExpressionContext name : expression) {
                                    DB2Parser.ColumnNameContext columnName = name.columnName();
                                    identifierName = columnName.identifier1().getText();
                                }
                            }
                            typeName = functionInvocation.scalarFunctionInvocation().scalarFunction().getText();
                        }
                        columnMap.put(identifierName, typeName);
                    }
                }
                mapList.add(columnMap);
            }
        }
    }
}
