package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.antlr4.DB2Lexer;
import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.antlr4.DB2ParserBaseVisitor;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.ParserTypeEnum;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.actiontech.db2plugin.util.CommonUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.apache.commons.collections4.CollectionUtils;

import java.util.*;

/**
 * 审核规则15
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule15 extends AbstractRuleHandler {

    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);

    String name = "Db2_015";
    String desc = "对象命名禁止使用保留关键字";
    String annotation = "通过配置该规则可以规范指定业务的数据对象命名规则，避免发生冲突，以及混淆";
    String category = RuleConstant.RULE_TYPE_NAMING_CONVENTION;
    String level = RuleConstant.WARN;

    @Override
    public void maintenanceParams() {
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        DB2Lexer lexer = new DB2Lexer(CharStreams.fromString(sql));
        DB2Parser parser = new DB2Parser(new CommonTokenStream(lexer));
        ParseTree tree = parser.sqlStatement();
        ObjectNameVisitor visitor = new ObjectNameVisitor();
        visitor.visit(tree);
        // 获取数据库对象
        Set<String> objectNames = visitor.getObjectNames();
        List<String> list = visitor.getList();
        if (CollectionUtils.isNotEmpty(list)) {
            for (String name : list) {
                objectNames.remove(name);
            }
        }
        if (CollectionUtils.isNotEmpty(objectNames)) {
            for (String objectName : objectNames) {
                if (CommonUtil.isDb2Keywords(objectName)) {
                    return new Response(level, desc);
                }
            }
        }
        return response;
    }

    static class ObjectNameVisitor extends DB2ParserBaseVisitor {
        private final Set<String> objectNames = new HashSet<>();

        private List<String> list = new ArrayList<>();

        public Set<String> getObjectNames() {
            return objectNames;
        }

        public List<String> getList() {
            return list;
        }

        @Override
        public Object visitIdentifier(DB2Parser.IdentifierContext ctx) {
            String name = ctx.getText();
            objectNames.add(name);
            return super.visitIdentifier(ctx);
        }

        @Override
        public Object visitIdentifier1(DB2Parser.Identifier1Context ctx) {
            String name = ctx.getText();
            objectNames.add(name);
            return super.visitIdentifier1(ctx);
        }

        @Override
        public Object visitSqlidentifier(DB2Parser.SqlidentifierContext ctx) {
            String name = ctx.getText();
            objectNames.add(name);
            return super.visitSqlidentifier(ctx);
        }

        @Override
        public Object visitSqlKeyword(DB2Parser.SqlKeywordContext ctx) {
            String name = ctx.getText();
            objectNames.add(name);
            return super.visitSqlKeyword(ctx);
        }


        @Override
        public Object visitSqlRoutineBody(DB2Parser.SqlRoutineBodyContext ctx) {
            String text = ctx.getText();
            List<DB2Parser.ProbablySQLPLContext> probablySQLPL = ctx.probablySQLPL();
            if (CollectionUtils.isNotEmpty(probablySQLPL)) {
                for (DB2Parser.ProbablySQLPLContext probably : probablySQLPL) {
                    if (probably.identifier() != null) {
                        String name = probably.identifier().getText();
                        list.add(name);
                    }
                }
            }
            return super.visitSqlRoutineBody(ctx);
        }

        @Override
        public Object visitTableName(DB2Parser.TableNameContext ctx) {
            String name = ctx.getText();
            objectNames.add(name);
            return super.visitTableName(ctx);
        }

        @Override
        public Object visitColumnName(DB2Parser.ColumnNameContext ctx) {
            String name = ctx.getText();
            objectNames.add(name);
            return super.visitColumnName(ctx);
        }

        @Override
        public Object visitColumnConstraint(DB2Parser.ColumnConstraintContext ctx) {
            String name = ctx.getText();
            objectNames.add(name);
            return super.visitColumnConstraint(ctx);
        }

        @Override
        public Object visitViewName(DB2Parser.ViewNameContext ctx) {
            String name = ctx.getText();
            objectNames.add(name);
            return super.visitViewName(ctx);
        }

        @Override
        public Object visitStatementName(DB2Parser.StatementNameContext ctx) {
            String name = ctx.getText();
            objectNames.add(name);
            return super.visitStatementName(ctx);
        }

        @Override
        public Object visitIndexName(DB2Parser.IndexNameContext ctx) {
            String name = ctx.getText();
            objectNames.add(name);
            return super.visitIndexName(ctx);
        }

        @Override
        public Object visitProcedureName(DB2Parser.ProcedureNameContext ctx) {
            String name = ctx.getText();
            objectNames.add(name);
            return super.visitProcedureName(ctx);
        }

        @Override
        public Object visitSequenceName(DB2Parser.SequenceNameContext ctx) {
            String name = ctx.getText();
            objectNames.add(name);
            return super.visitSequenceName(ctx);
        }

        @Override
        public Object visitDatabaseName(DB2Parser.DatabaseNameContext ctx) {
            String name = ctx.getText();
            objectNames.add(name);
            return super.visitDatabaseName(ctx);
        }

        @Override
        public Object visitTablespaceName(DB2Parser.TablespaceNameContext ctx) {
            String name = ctx.getText();
            objectNames.add(name);
            return super.visitTablespaceName(ctx);
        }

        @Override
        public Object visitTriggerName(DB2Parser.TriggerNameContext ctx) {
            String name = ctx.getText();
            objectNames.add(name);
            return super.visitTriggerName(ctx);
        }

        @Override
        public Object visitRoleName(DB2Parser.RoleNameContext ctx) {
            String name = ctx.getText();
            objectNames.add(name);
            return super.visitRoleName(ctx);
        }

        @Override
        public Object visitJobnameValue(DB2Parser.JobnameValueContext ctx) {
            String name = ctx.getText();
            objectNames.add(name);
            return super.visitJobnameValue(ctx);
        }

        @Override
        public Object visitFunctionName(DB2Parser.FunctionNameContext ctx) {
            String name = ctx.getText();
            objectNames.add(name);
            return super.visitFunctionName(ctx);
        }

    }
}
