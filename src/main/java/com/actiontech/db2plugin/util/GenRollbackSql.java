package com.actiontech.db2plugin.util;

import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseListener;
import com.actiontech.db2plugin.bean.RuleCache;
import com.actiontech.db2plugin.context.Context;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import lombok.Data;
import org.antlr.v4.runtime.tree.ParseTreeWalker;

import java.sql.Connection;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 生成回滚sql类
 * @author zhsy2
 * @Date 2023-06-09
 */
@Data
public class GenRollbackSql {
    private String sessionId;

    public GenRollbackSql(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getRollbackSql(String sql) throws Throwable {
        DB2Parser parser = null;
        try {
            RuleCache ruleCache = Db2PluginGrpcServer.sessionMap.get(this.sessionId);
            if (ruleCache == null) {
                throw new RuntimeException("会话对应的缓存不存在");
            }
            Connection conn = ruleCache.getConn();
            Optional<Connection> optionalConnection = Optional.ofNullable(conn);
            if (!optionalConnection.isPresent()) {
                throw new RuntimeException("connection is null");
            }
            AtomicReference<Context> context = ruleCache.getContext();
            Optional<AtomicReference<Context>> optionalContext = Optional.ofNullable(context);
            if (!optionalContext.isPresent()) {
                throw new RuntimeException("context is null");
            }

            parser = Db2PluginGrpcServer.pool.borrowParser(sql, 5, TimeUnit.SECONDS);
            ParseTreeWalker walker = new ParseTreeWalker();
            RollbackSqlListener listener = new RollbackSqlListener(optionalContext.get().get());
            walker.walk(listener, parser.sqlStatement());
            StringBuilder stringBuilder = listener.rollbackSqlBuilder;
            if (stringBuilder == null || stringBuilder.length() == 0) {
                throw new Db2Util.SQLNotSupportException("目前还不支持生成该类型的回滚语句");
            }
            return listener.rollbackSqlBuilder.toString();
        } catch (Throwable e) {
            throw e;
        } finally {
            if (parser != null) {
                Db2PluginGrpcServer.pool.releaseParser(parser);
            }
        }
    }

    /**
     * antlr生成回滚语句
     */
    private static class RollbackSqlListener extends DB2ParserBaseListener {
        private StringBuilder rollbackSqlBuilder = new StringBuilder(200);

        private Context context;

        public RollbackSqlListener(Context context) {
            this.context = context;
        }

        @Override
        public void enterCreateTableStatement(DB2Parser.CreateTableStatementContext ctx) {
            String schema = context.getCurrentSchema().get();
            String tableName = ctx.getText();
            rollbackSqlBuilder.append(String.format("DROP TABLE %s.%s;", schema, tableName));
        }

        @Override
        public void enterCreateIndexStatement(DB2Parser.CreateIndexStatementContext ctx) {
            String schema = context.getCurrentSchema().get();
            String indexName = ctx.getText();
            rollbackSqlBuilder.append(String.format("DROP INDEX %s.%s;", schema, indexName));
        }

        @Override
        public void enterCreateSchemaStatement(DB2Parser.CreateSchemaStatementContext ctx) {
            String schemaName = ctx.getText();
            rollbackSqlBuilder.append(String.format("DROP SCHEMA %s;", schemaName));
        }

        @Override
        public void enterAlterTableStatement(DB2Parser.AlterTableStatementContext ctx) {

        }

        @Override
        public void enterAlterIndexStatement(DB2Parser.AlterIndexStatementContext ctx) {

        }

        @Override
        public void enterRenameStatement(DB2Parser.RenameStatementContext ctx) {

        }

        @Override
        public void enterAlterTableOptionList(DB2Parser.AlterTableOptionListContext ctx) {

        }

        @Override
        public void enterDropTableClause(DB2Parser.DropTableClauseContext ctx) {

        }

        @Override
        public void enterDropIndexClause(DB2Parser.DropIndexClauseContext ctx) {

        }

        @Override
        public void enterDropSchemaClause(DB2Parser.DropSchemaClauseContext ctx) {
            String schemaName = ctx.getText();
            rollbackSqlBuilder.append(String.format("CREATE SCHEMA %s;", schemaName));
        }

        @Override
        public void enterInsertStatement(DB2Parser.InsertStatementContext ctx) {
            rollbackSqlBuilder.append("drop ");
        }

        @Override
        public void enterUpdateStatement(DB2Parser.UpdateStatementContext ctx) {

        }

        @Override
        public void enterDeleteStatement(DB2Parser.DeleteStatementContext ctx) {

        }
    }
}

