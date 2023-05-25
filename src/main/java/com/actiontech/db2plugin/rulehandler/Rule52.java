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
import org.apache.commons.lang.StringUtils;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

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
            boolean flag = RuleUtil.getColumnType(connection, map, mapList);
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
            if (tableNameContext != null && correlationNameContext != null) {
                Map<String, String> mapHashMap = new HashMap<>(64);
                if (tableNameContext.schemaName() != null) {
                    mapHashMap.put(tableNameContext.identifier().getText(), tableNameContext.schemaName().getText());
                } else {
                    mapHashMap.put(tableNameContext.identifier().getText(), "");
                }
                map.put(correlationNameContext.getText(), mapHashMap);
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
                    if (columnNameContext.correlationName() != null && columnNameContext.identifier1() != null) {
                        columnMap.put(columnNameContext.correlationName().getText(), columnNameContext.identifier1().getText());
                    }
                }
                mapList.add(columnMap);
            }
        }
    }

    static class RuleUtil {
        public static boolean getColumnType(Connection connection, Map<String, Map<String, String>> map, List<Map<String, String>> mapList) {
            boolean flag = false;
            Statement st = null;
            ResultSet rs = null;
            String querySql = "";
            try {
                st = connection.createStatement();
                for (Map<String, String> stringMap : mapList) {
                    List<String> stringList = new ArrayList<>();
                    for (String key : stringMap.keySet()) {
                        String columnName = stringMap.get(key);
                        Map<String, String> newMap = map.get(key);
                        for (String mapKey : newMap.keySet()) {
                            String tabName = mapKey;
                            String schName = newMap.get(mapKey);
                            if (StringUtils.isEmpty(schName)) {
                                schName = connection.getSchema();
                            }
                            querySql = String.format("SELECT * FROM syscat.columns WHERE tabschema = '%s' and tabname = '%s' AND colname = '%s';", schName.toUpperCase(), tabName.toUpperCase(), columnName.toUpperCase());
                            rs = st.executeQuery(querySql);
                            while (rs.next()) {
                                //System.out.println(rs.getString("TYPENAME"));
                                stringList.add(rs.getString("TYPENAME"));
                            }
                        }
                    }
                    List<String> stringList1 = stringList.stream().distinct().collect(Collectors.toList());
                    if (stringList.size() == stringList1.size()) {
                        flag = true;
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                if (rs != null) {
                    try {
                        rs.close();
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
                if (st != null) {
                    try {
                        st.close();
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
            }
            return flag;
        }
    }
}
