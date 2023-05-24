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

import java.sql.*;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 审核规则60
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule60 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);
    String name = "Db2_060";
    String desc = "对象名称已被占用";
    String annotation = "创建对象时，使用已存在的对象名称会使创建失败";
    String category = RuleConstant.RULE_TYPE_DDL_CONVENTION;
    String level = RuleConstant.ERROR;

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
            listener.connection = connection;
            walker.walk(listener, parser.sqlStatement());
            boolean falg = listener.flag;
            if (falg) {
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

        boolean flag = false;

        Connection connection;


        @Override
        public void enterCreateTableStatement(DB2Parser.CreateTableStatementContext ctx) {
            List<DB2Parser.TableNameContext> list = ctx.tableName();
            for (DB2Parser.TableNameContext tabName : list) {
                String schemaName = "";
                String tableName = "";
                if (tabName.schemaName() != null) {
                    schemaName = tabName.schemaName().getText();
                }
                tableName = tabName.identifier().sqlidentifier().SQLIDENTIFIER().getText();
                flag = RuleUtil.getFlag(connection, schemaName, tableName, 1);
            }
        }

        @Override
        public void enterCreateViewStatement(DB2Parser.CreateViewStatementContext ctx) {
            DB2Parser.ViewNameContext viewNameContext = ctx.viewName();
            String schemaName = "";
            String tableName = "";
            if (viewNameContext.schemaName() != null) {
                schemaName = viewNameContext.schemaName().getText();
            }
            tableName = viewNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            flag = RuleUtil.getFlag(connection, schemaName, tableName, 2);
        }

        @Override
        public void enterCreateIndexStatement(DB2Parser.CreateIndexStatementContext ctx) {
            DB2Parser.TableNameContext tableNameContext = ctx.tableName();
            DB2Parser.IndexNameContext indexNameContext = ctx.indexName();
            String schemaName = "";
            String tableName = "";
            if (tableNameContext.schemaName() != null) {
                schemaName = tableNameContext.schemaName().getText();
            }
            tableName = indexNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            flag = RuleUtil.getFlag(connection, schemaName, tableName, 3);
        }

        @Override
        public void enterCreateSequenceStatement(DB2Parser.CreateSequenceStatementContext ctx) {
            DB2Parser.SequenceNameContext sequenceNameContext = ctx.sequenceName();
            String schemaName = "";
            String tableName = "";
            if (sequenceNameContext.schemaName() != null) {
                schemaName = sequenceNameContext.schemaName().getText();
            }
            tableName = sequenceNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            flag = RuleUtil.getFlag(connection, schemaName, tableName, 4);
        }

        @Override
        public void enterCreateTriggerStatement(DB2Parser.CreateTriggerStatementContext ctx) {
            DB2Parser.TriggerNameContext triggerNameContext = ctx.triggerName();
            String schemaName = "";
            String tableName = "";
            tableName = triggerNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            flag = RuleUtil.getFlag(connection, schemaName, tableName, 5);
        }

        @Override
        public void enterCreateFunctionStatement(DB2Parser.CreateFunctionStatementContext ctx) {
            String schemaName = "";
            String tableName = "";
            if (ctx.createFunctionStatementSqlTable() != null) {
                if (ctx.createFunctionStatementSqlTable().functionName().schemaName() != null) {
                    schemaName = ctx.createFunctionStatementSqlTable().functionName().schemaName().getText();
                }
                tableName = ctx.createFunctionStatementSqlTable().functionName().identifier().sqlidentifier().SQLIDENTIFIER().getText();
            }
            if (ctx.createFunctionStatementSourced() != null) {
                if (ctx.createFunctionStatementSourced().functionName().schemaName() != null) {
                    schemaName = ctx.createFunctionStatementSourced().functionName().schemaName().getText();
                }
                tableName = ctx.createFunctionStatementSourced().functionName().identifier().sqlidentifier().SQLIDENTIFIER().getText();
            }
            if (ctx.createFunctionStatementExternalScalar() != null) {
                if (ctx.createFunctionStatementExternalScalar().functionName().schemaName() != null) {
                    schemaName = ctx.createFunctionStatementExternalScalar().functionName().schemaName().getText();
                }
                tableName = ctx.createFunctionStatementExternalScalar().functionName().identifier().sqlidentifier().SQLIDENTIFIER().getText();
            }
            if (ctx.createFunctionStatementExternalTable() != null) {
                if (ctx.createFunctionStatementExternalTable().functionName().schemaName() != null) {
                    schemaName = ctx.createFunctionStatementExternalTable().functionName().schemaName().getText();
                }
                tableName = ctx.createFunctionStatementExternalTable().functionName().identifier().sqlidentifier().SQLIDENTIFIER().getText();
            }
            if (ctx.createFunctionStatementInlineSqlScalar() != null) {
                if (ctx.createFunctionStatementInlineSqlScalar().functionName().schemaName() != null) {
                    schemaName = ctx.createFunctionStatementInlineSqlScalar().functionName().schemaName().getText();
                }
                tableName = ctx.createFunctionStatementInlineSqlScalar().functionName().identifier().sqlidentifier().SQLIDENTIFIER().getText();
            }
            if (ctx.createFunctionStatementCompiledSqlScalar() != null) {
                if (ctx.createFunctionStatementCompiledSqlScalar().functionName().schemaName() != null) {
                    schemaName = ctx.createFunctionStatementCompiledSqlScalar().functionName().schemaName().getText();
                }
                tableName = ctx.createFunctionStatementCompiledSqlScalar().functionName().identifier().sqlidentifier().SQLIDENTIFIER().getText();
            }
            flag = RuleUtil.getFlag(connection, schemaName, tableName, 6);
        }

        @Override
        public void enterCreateDatabaseStatement(DB2Parser.CreateDatabaseStatementContext ctx) {
            DB2Parser.DatabaseNameContext databaseNameContext = ctx.databaseName();
            String schemaName = "";
            String tableName = "";
            tableName = databaseNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            flag = RuleUtil.getFlag(connection, schemaName, tableName, 7);
        }

        @Override
        public void enterCreateProcedureSQLPLStatement(DB2Parser.CreateProcedureSQLPLStatementContext ctx) {
            String schemaName = "";
            String tableName = "";
            DB2Parser.ProcedureNameContext procedureNameContext = ctx.procedureName();
            if (procedureNameContext.schemaName() != null) {
                schemaName = procedureNameContext.schemaName().getText();
            }
            tableName = procedureNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            flag = RuleUtil.getFlag(connection, schemaName, tableName, 8);
        }

        @Override
        public void enterCreateTablespaceStatement(DB2Parser.CreateTablespaceStatementContext ctx) {
            String schemaName = "";
            String tableName = "";
            DB2Parser.TablespaceNameContext tablespaceNameContext = ctx.tablespaceName();
            tableName = tablespaceNameContext.identifier().sqlidentifier().SQLIDENTIFIER().getText();
            flag = RuleUtil.getFlag(connection, schemaName, tableName, 9);
        }
    }

    static class RuleUtil {

        public static boolean getFlag(Connection connection, String schemaName, String tableName, int type) {
            boolean flag = false;
            Statement st = null;
            ResultSet rs = null;
            String querySql = "";
            try {
                DatabaseMetaData metaData = connection.getMetaData();
                if (StringUtils.isEmpty(schemaName)) {
                    schemaName = connection.getSchema();
                }
                switch (type) {
                    case 1:
                        //是否存在表
                        rs = metaData.getTables(null, schemaName.toUpperCase(), tableName.toUpperCase(), new String[]{"TABLE"});
                        while (rs.next()) {
                            //System.out.println(rs.getString("TABLE_SCHEM") + " | " + rs.getString("TABLE_NAME"));
                            flag = true;
                        }
                        break;
                    case 2:
                        //是否存在视图
                        rs = metaData.getTables(null, schemaName.toUpperCase(), tableName.toUpperCase(), new String[]{"VIEW"});
                        while (rs.next()) {
                            flag = true;
                        }
                        break;
                    case 3:
                        //是否存在索引
                        querySql = String.format("SELECT * from syscat.indexes WHERE TABSCHEMA  = '%s' AND INDNAME = '%s';", schemaName.toUpperCase(), tableName.toUpperCase());
                        st = connection.createStatement();
                        rs = st.executeQuery(querySql);
                        while (rs.next()) {
                            flag = true;
                        }
                        break;
                    case 4:
                        //是否存在序列
                        querySql = String.format("SELECT * FROM SYSCAT.SEQUENCES WHERE SEQSCHEMA ='%s' AND SEQNAME ='%s';", schemaName.toUpperCase(), tableName.toUpperCase());
                        st = connection.createStatement();
                        rs = st.executeQuery(querySql);
                        while (rs.next()) {
                            flag = true;
                        }
                        break;
                    case 5:
                        //是否存在触发器
                        querySql = String.format("SELECT * FROM SYSCAT.TRIGGERS WHERE TRIGSCHEMA = '%s' AND TRIGNAME = '%s';", schemaName.toUpperCase(), tableName.toUpperCase());
                        st = connection.createStatement();
                        rs = st.executeQuery(querySql);
                        while (rs.next()) {
                            flag = true;
                        }
                        break;
                    case 6:
                        //是否存在函数
                        querySql = String.format("SELECT * FROM SYSCAT.FUNCTIONS WHERE FUNCSCHEMA = '%s' AND FUNCNAME = '%s';", schemaName.toUpperCase(), tableName.toUpperCase());
                        st = connection.createStatement();
                        rs = st.executeQuery(querySql);
                        while (rs.next()) {
                            flag = true;
                        }
                        break;
                    case 7:
                        //是否存在数据库
                        querySql = String.format("SELECT DISTINCT DB_NAME FROM TABLE(MON_GET_MEMORY_SET('DATABASE', NULL, -2)) WHERE DB_NAME = '%s';", tableName.toUpperCase());
                        st = connection.createStatement();
                        rs = st.executeQuery(querySql);
                        while (rs.next()) {
                            flag = true;
                        }
                        break;
                    case 8:
                        //是否存在存储过程
                        querySql = String.format("SELECT * from syscat.procedures WHERE procschema = '%s' and procname = '%s';", schemaName.toUpperCase(), tableName.toUpperCase());
                        st = connection.createStatement();
                        rs = st.executeQuery(querySql);
                        while (rs.next()) {
                            flag = true;
                        }
                        break;
                    case 9:
                        //是否存在表空间
                        querySql = String.format("SELECT * FROM  SYSIBMADM.TBSP_UTILIZATION WHERE tbsp_name = '%s';", tableName.toUpperCase());
                        st = connection.createStatement();
                        rs = st.executeQuery(querySql);
                        while (rs.next()) {
                            flag = true;
                        }
                        break;
                    default:
                        break;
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
