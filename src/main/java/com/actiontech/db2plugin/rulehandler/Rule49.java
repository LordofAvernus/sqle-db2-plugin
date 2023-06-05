package com.actiontech.db2plugin.rulehandler;

import com.actiontech.db2plugin.antlr4.DB2Parser;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.ParserTypeEnum;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.actiontech.db2plugin.server.Db2PluginGrpcServer;
import com.actiontech.db2plugin.util.SqlParserUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.tree.ParseTreeWalker;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 审核规则49
 *
 * @author zhsy
 * @Date 2023-05-31
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = false)
public class Rule49 extends AbstractRuleHandler {
    /**
     * 支持的解析器类型列表
     */
    public List<ParserTypeEnum> parserTypeEnumList = Arrays.asList(ParserTypeEnum.ANTLR);
    /**
     * 支持的SQL类型列表
     */
    public List<SqlTypeEnum> sqlTypeEnumList = Arrays.asList(SqlTypeEnum.DDL);
    String name = "Db2_049";
    String desc = "对象命名只能使用英文、下划线或数字，首字母必须是英文";
    String annotation = "通过配置该规则可以规范指定业务的数据对象命名规则";
    String category = RuleConstant.RULE_TYPE_NAMING_CONVENTION;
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
            SqlParserUtil.ObjectNameParserListener listener = new SqlParserUtil.ObjectNameParserListener();
            walker.walk(listener, parser.sqlStatement());
            List<String> list = listener.getList();
            boolean flag = false;
            for (String name : list) {
                if (!name.matches(RuleConstant.NAMING_REGULAREXPRESSION)) {
                    flag = true;
                }
            }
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
}
