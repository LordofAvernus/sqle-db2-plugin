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
import org.apache.commons.lang.StringUtils;
import java.sql.*;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;


/**
 * 审核规则35
 *
 * @author zhsy
 * @Date 2023-05-24
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule45 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);
    String name = "Db2_045";
    String desc = "表索引个数建议不超过阈值";
    String annotation = "在表上建立的每个索引都会增加存储开销，索引对于插入、删除、更新操作也会增加处理上的开销，太多与不充分、不正确的索引对性能都毫无益处；具体规则阈值可以根据业务需求调整，默认值：5";
    String category = RuleConstant.RULE_TYPE_INDEXING_CONVENTION;
    String level = RuleConstant.NOTICE;

    @Override
    public void maintenanceParams() {
        params = new ArrayList<>();
        Param param = new Param();
        param.setKey(RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME);
        param.setValue("5");
        param.setDesc("可配置阈值");
        param.setType(RuleConstant.PARAM_TYPE_INT);
        params.add(param);
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        Integer maxIndex = CommonUtil.getRuleValue(params, RuleConstant.DEFAULT_SINGLE_PARAM_KEY_NAME, 5);
        DB2Parser parser = null;
        try {
            parser = Db2PluginGrpcServer.pool.borrowParser(sql, 5, TimeUnit.SECONDS);
            ParseTreeWalker walker = new ParseTreeWalker();
            Rule45Listener listener = new Rule45Listener();
            listener.connection=connection;
            walker.walk(listener, parser.sqlStatement());
            if (listener.indexCount > maxIndex){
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
        Integer indexCount = 0;
        Connection connection;
        @Override
        public void enterCreateTableStatement(DB2Parser.CreateTableStatementContext ctx) {
            List<DB2Parser.UniqueConstraintContext> uniqueConstraintContexts = ctx.uniqueConstraint();
            if (CollectionUtils.isNotEmpty(uniqueConstraintContexts)) {
                uniqueConstraintContexts.forEach(s ->{
                    indexCount = s.columnName().size();
                });
            }
            List<DB2Parser.CreateTableColumnDefinitionContext> tableColumnDefinition = ctx.createTableColumnDefinition();
            if (CollectionUtils.isNotEmpty(tableColumnDefinition)) {
                tableColumnDefinition.forEach(s ->{
                    DB2Parser.CreateTableColumnConstraintContext tableColumnConstraint = s.createTableColumnConstraint();
                    if (tableColumnConstraint != null && tableColumnConstraint.UNIQUE() != null) {
                        if (s.columnName() != null) {
                            indexCount ++;
                        }
                    }
                });
            }

            List<DB2Parser.ReferentialConstraintContext> referentialConstraintContexts = ctx.referentialConstraint();
            if (CollectionUtils.isNotEmpty(referentialConstraintContexts)) {
                referentialConstraintContexts.forEach(s ->{
                    List<DB2Parser.ColumnNameContext> columnNameContexts = s.columnName();
                    if (CollectionUtils.isNotEmpty(columnNameContexts) && columnNameContexts.size() >1) {
                        indexCount = columnNameContexts.size();
                    }else {
                        indexCount ++;
                    }
                });
            }
        }

        @Override
        public void enterAlterTableStatement(DB2Parser.AlterTableStatementContext ctx) {
            String schemaName = "";
            String tableName = "";
            List<DB2Parser.AlterTableOptionListContext> contexts = ctx.alterTableOptionList();
            if (CollectionUtils.isNotEmpty(contexts)) {
                DB2Parser.AlterTableNameContext alterTableNameContext = ctx.alterTableName();
                tableName = alterTableNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
                if (alterTableNameContext.schemaName() != null) {
                    schemaName = alterTableNameContext.schemaName().getText();
                }
                Integer count = Rule45Util.getIndexCount(connection, schemaName, tableName);
                contexts.forEach(s ->{
                    DB2Parser.ReferentialConstraintContext referentialConstraintContext = s.referentialConstraint();
                    if (referentialConstraintContext != null) {
                        indexCount = referentialConstraintContext.columnName().size();
                    }
                    DB2Parser.UniqueConstraintContext uniqueConstraintContext = s.uniqueConstraint();
                    if (uniqueConstraintContext != null) {
                        indexCount = uniqueConstraintContext.columnName().size();
                    }
                });
                indexCount = count + indexCount;
            }
        }
    }

    static class Rule45Util {
        public static Integer getIndexCount(Connection connection, String schemaName, String tableName) {
            Statement st = null;
            ResultSet rs = null;
            String querySql = "";
            Integer indexCount = 0;
            try {
                if (StringUtils.isEmpty(schemaName)) {
                    schemaName = connection.getSchema();
                }
                //是否存在索引
                querySql = String.format("SELECT * from syscat.indexes WHERE TABSCHEMA  = '%s' AND TABNAME = '%s';", schemaName.toUpperCase(), tableName.toUpperCase());
                st = connection.createStatement();
                rs = st.executeQuery(querySql);
                while (rs.next()) {
                    indexCount ++;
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
            return indexCount;
        }
    }
}
