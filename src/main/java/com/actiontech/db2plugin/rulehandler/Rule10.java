package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.bean.Param;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.alibaba.druid.sql.parser.Lexer;
import com.alibaba.druid.sql.parser.SQLParser;
import com.alibaba.druid.sql.parser.SQLParserFeature;
import com.alibaba.druid.sql.parser.Token;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;


/**
 * 审核规则10
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule10 extends AbstractRuleHandler {
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL, SqlTypeEnum.DML, SqlTypeEnum.DCL);
    String name = "Db2_010";
    String desc = "单条SQL不建议过长";
    String annotation = "过长的sql可读性较差，难以维护，且容易引发性能问题，默认长度：1024";
    String category = RuleConstant.RULE_TYPE_USAGE_SUGGESTION;
    String level = RuleConstant.WARN;

    @Override
    public void maintenanceParams() {
        params = new ArrayList<>();
        Param param = new Param();
        param.setKey(RuleConstant.CONSTANT_SQL_LENGTH);
        param.setValue("1024");
        param.setDesc("SQL长度");
        param.setType(RuleConstant.PARAM_TYPE_INT);
        params.add(param);
    }

    @Override
    public Response handle(String sql, List<String> sqlList) throws Throwable {
        Response response = new Response();
        response.setMessage(desc);
        int targetLength = Integer.parseInt(params.stream()
                .filter(x -> RuleConstant.CONSTANT_SQL_LENGTH.equals(x.getKey()))
                .collect(Collectors.toList()).get(0).getValue());
        int sqlLength = getSqlLength(sql);
        if (sqlLength > targetLength) {
            return new Response(level, desc);
        }
        return response;
    }

    public static void main(String[] args) {
        System.out.println(getSqlLength("--aa SELECT id from /**/ (select id from test);--aa/**/\naaa"));
    }

    /***
     * 获取sql长度
     * @param sql 待解析的sql
     * @return 字符串长度
     */
    public static int getSqlLength(String sql) {
        StringBuilder stringBuilder = new StringBuilder(sql.length());
        SQLParser sqlParser = new SQLParser(sql, RuleConstant.DB_TYPE, SQLParserFeature.SkipComments);
        Lexer lexer = sqlParser.getLexer();
//        if (!lexer.hasComment()) {
//
//        }
        Token token = lexer.token();
        int start = 0;
        int pos;
        while (token != Token.EOF) {
            switch (token) {
                case LINE_COMMENT:
                case MULTI_LINE_COMMENT:
                    pos = lexer.pos();
                    stringBuilder.append(sql.substring(start, pos-token.name.length()));
                    start = pos;
                    break;
                default:
                    pos = lexer.pos();
                    break;
            }
            lexer.nextToken();
            token = lexer.token();
        }
        stringBuilder.append(sql.substring(start));
        return stringBuilder.toString().length();
    }
}