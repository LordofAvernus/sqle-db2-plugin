package com.actiontech.db2plugin.server;

import ch.qos.logback.classic.Level;
import com.actiontech.db2plugin.bean.PlanRow;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.bean.RuleCache;
import com.actiontech.db2plugin.bean.SqlParserResult;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.enums.ParserTypeEnum;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.actiontech.db2plugin.grpc.*;
import com.actiontech.db2plugin.rulehandler.AbstractRuleHandler;
import com.actiontech.db2plugin.util.Db2Util;
import com.actiontech.db2plugin.util.OsTypeUtil;
import com.actiontech.db2plugin.util.SqlParserUtil;
import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.ast.statement.SQLTableSource;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleOutputVisitor;
import com.alibaba.druid.sql.parser.ParserException;
import com.alibaba.druid.sql.visitor.ParameterizedOutputVisitorUtils;
import com.alibaba.druid.sql.visitor.SQLASTVisitorAdapter;
import com.google.protobuf.ByteString;
import io.grpc.Server;
import io.grpc.Status;
import io.grpc.health.v1.HealthCheckRequest;
import io.grpc.health.v1.HealthCheckResponse;
import io.grpc.health.v1.HealthGrpc;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;
import io.grpc.netty.shaded.io.netty.channel.epoll.EpollEventLoopGroup;
import io.grpc.netty.shaded.io.netty.channel.epoll.EpollServerDomainSocketChannel;
import io.grpc.netty.shaded.io.netty.channel.unix.DomainSocketAddress;
import io.grpc.netty.shaded.io.netty.util.internal.logging.InternalLoggerFactory;
import io.grpc.netty.shaded.io.netty.util.internal.logging.Slf4JLoggerFactory;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.slf4j.LoggerFactory;
import plugin.GRPCControllerGrpc;
import plugin.GRPCStdioGrpc;
import plugin.GrpcController;
import plugin.GrpcStdio;

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static io.grpc.health.v1.HealthCheckResponse.ServingStatus.SERVING;

/**
 * Db2Plugin GRPC服务处理类
 *
 * @author zhsy @Date 2023-04-23
 */
@Slf4j
public class Db2PluginGrpcServer {
    /***
     * 会话map，存储会话对应的数据库连接
     */
    public static Map<String, RuleCache> sessionMap = new ConcurrentHashMap<>(100);
    /**
     * grpc sever
     */
    public static Server server;
    /**
     * 规则map
     */
    public static Map<String, AbstractRuleHandler> ruleNameHandler = null;

    public static void main(String[] args) {
        try {
            start();

            // 在需要关闭server时调用Server.shutdown()方法
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                server.shutdown();
                log.info("Server is down.");
            }));

            server.awaitTermination();
        } catch (Throwable e) {
            log.error("start oracle plugin exception:{}", ExceptionUtils.getFullStackTrace(e));
        }
    }

    public static void start() throws Throwable {
        String socketPath;
        if (OsTypeUtil.isWindows()) {
            // 端口号为0，生成随机端口号
            server = NettyServerBuilder.forPort(9012)
                    //.intercept(new EnterpriseCheckGrpcInterceptor())
                    .addService(new DriverImpl())
                    .addService(new HealthCheckImpl())
                    .addService(new GrpcControllerImpl())
                    .addService(new GrpcStdioImpl())
                    // 修改服务端默认入参最大大小，默认值为4M ，这里修改为20M   20*1024*1024
                    .maxInboundMessageSize(20971520)
                    .build()
                    .start();
            log.info("start oracle plugin grpc sever successfully");
        } else if (OsTypeUtil.isLinux() || OsTypeUtil.isMacOs()) {
            // 禁用 Netty 日志输出，防止SQLE接收日志后无法初始化该插件
            InternalLoggerFactory.setDefaultFactory(Slf4JLoggerFactory.INSTANCE);
            ch.qos.logback.classic.Logger rootLog = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(ch.qos.logback.classic.Logger.ROOT_LOGGER_NAME);
            rootLog.setLevel(Level.OFF);

            socketPath = "/tmp/sqle-db2-plugin.socket";
            EpollEventLoopGroup group = new EpollEventLoopGroup();
            server = NettyServerBuilder.forAddress(new DomainSocketAddress(socketPath))
                    .channelType(EpollServerDomainSocketChannel.class)
                    .workerEventLoopGroup(group)
                    .bossEventLoopGroup(group)
                    //.intercept(new EnterpriseCheckGrpcInterceptor())
                    .addService(new DriverImpl())
                    .addService(new HealthCheckImpl())
                    .addService(new GrpcControllerImpl())
                    .addService(new GrpcStdioImpl())
                    // 修改服务端默认入参最大大小，默认值为4M ，这里修改为20M   20*1024*1024
                    .maxInboundMessageSize(20971520)
                    .build()
                    .start();
            // 不要在这里之前调用标准输出，可能会导致 go-plugin 读取错误的连接信息
            System.out.println("1|2|unix|" + socketPath + "|grpc");
        }

        List<AbstractRuleHandler> ruleList = new ArrayList<>();
        for (int i = 1; i <= RuleConstant.RULE_LENGTH; i++) {
            Class<?> aClass = Class.forName(RuleConstant.PRE_RULE + i);
            AbstractRuleHandler ruleHandler = (AbstractRuleHandler) aClass.newInstance();
            // 执行方法maintenanceParams，设置参数
            Method method = aClass.getDeclaredMethod("maintenanceParams", (Class<?>[]) null);
            method.setAccessible(true);
            method.invoke(ruleHandler, (Object[]) null);
            ruleList.add(ruleHandler);
        }
        AbstractRuleHandler.addAllRules(ruleList);

        // 创建所有规则Map，key=规则名，value=规则对象
        ruleNameHandler = AbstractRuleHandler.createMap();
    }

    public static void stop() {
        if (server != null) {
            try {
                server.shutdown().awaitTermination(30, TimeUnit.SECONDS);
            } catch (Throwable e) {
                log.error("The grpc Server OraclePluginGrpcServer stop exception:{}", ExceptionUtils.getFullStackTrace(e));
            }
            log.info("The grpc Server OraclePluginGrpcServer has been stopped.");
        }
    }

    /***
     * Driver实现类
     */
    public static class DriverImpl extends DriverGrpc.DriverImplBase {
        public static DSN dsn = new DSN();
        public static List<AbstractRuleHandler> rules = new ArrayList<>();
        private static Connection conn = null;

        /***
         * 从缓存中获取数据库连接
         * @param sessionId 会话id
         * @return 数据库连接
         */
        private static Connection getConnection(String sessionId) {
            Connection connection = null;
            RuleCache ruleCache = sessionMap.get(sessionId);
            if (ruleCache != null && ruleCache.getConn() != null) {
                connection = ruleCache.getConn();
            }
            return connection;
        }

        private static void closeResultSet(ResultSet rs) throws RuntimeException {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        }

        private static void closeStatement(Statement statement) throws RuntimeException {
            if (statement != null) {
                try {
                    statement.close();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        }

        @Override
        public void metas(Empty request, StreamObserver<MetasResponse> responseObserver) {
            MetasResponse.Builder resp = MetasResponse.newBuilder();
            try {
                // 插件名称，全局使用
                resp.setPluginName(RuleConstant.PLUGIN_NAME);
                // 数据库默认端口，用于创建数据源时填充端口选项【预留字段，暂时未生效】
                resp.setDatabaseDefaultPort(RuleConstant.DB2_DEFAULT_PORT);
                Param.Builder additionalParam = Param.newBuilder();
                additionalParam.setKey(RuleConstant.SERVICE_NAME);
                additionalParam.setValue(RuleConstant.SERVICE_NAME_DEFAULT_VALUE);
                additionalParam.setDesc(RuleConstant.SERVICE_DESC);
                additionalParam.setType(RuleConstant.SERVICE_TYPE);
                // 数据库的特殊参数，例如Oracle 需要 service name，则可使用该参数定义
                resp.addDatabaseAdditionalParams(additionalParam.build());
                // 定义插件已实现的可行功能，显式的告知SQLE
                resp.addAllEnabledOptionalModule(Arrays.asList(
                        OptionalModule.GenRollbackSQL,
                        OptionalModule.Query,
                        OptionalModule.Explain,
                        OptionalModule.GetTableMeta,
                        OptionalModule.ExtractTableFromSQL,
                        OptionalModule.EstimateSQLAffectRows));
                // 规则列表
                ArrayList<Rule> rules = new ArrayList<>();
                for (AbstractRuleHandler rule : AbstractRuleHandler.rules) {
                    Rule.Builder ruleBuilder = Rule.newBuilder();
                    ruleBuilder.setName(rule.getName());
                    ruleBuilder.setDesc(rule.getDesc());
                    ruleBuilder.setAnnotation(rule.getAnnotation());
                    ruleBuilder.setCategory(rule.getCategory());
                    ruleBuilder.setLevel(rule.getLevel());
                    if (CollectionUtils.isNotEmpty(rule.params)) {
                        // 设置参数
                        for (com.actiontech.db2plugin.bean.Param param : rule.params) {
                            Param.Builder builder = Param.newBuilder();
                            builder.setKey(param.getKey());
                            builder.setValue(param.getValue());
                            builder.setDesc(param.getDesc());
                            builder.setType(param.getType());
                            ruleBuilder.addParams(builder.build());
                        }
                    }
                    rules.add(ruleBuilder.build());
                }
                resp.addAllRules(rules);
            } catch (Exception e) {
                responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asException());
            }
            responseObserver.onNext(resp.build());
            responseObserver.onCompleted();
        }

        @Override
        public void init(InitRequest request, StreamObserver<InitResponse> responseObserver) {
            InitResponse.Builder resp = InitResponse.newBuilder();
            com.actiontech.db2plugin.grpc.DSN dsn = request.getDsn();

            if (!Db2Util.isEmpty(dsn)) {
                PreparedStatement preparedStatement = null;
                try {
                    DriverImpl.dsn.host = dsn.getHost();
                    DriverImpl.dsn.port = dsn.getPort();
                    DriverImpl.dsn.user = dsn.getUser();
                    DriverImpl.dsn.password = dsn.getPassword();
                    DriverImpl.dsn.databaseName = dsn.getDatabase();
                    conn = Db2Util.newConn(dsn);
                    // 切换数据库
                    if (StringUtils.isNotBlank(dsn.getDatabase())) {
                        preparedStatement = conn.prepareStatement("SET CURRENT SCHEMA = " + dsn.getDatabase());
                        preparedStatement.executeUpdate();
                    }
                } catch (Throwable e) {
                    responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asException());
                } finally {
                    if (preparedStatement != null) {
                        try {
                            preparedStatement.close();
                        } catch (SQLException ex) {
                            responseObserver.onError(Status.INTERNAL.withDescription(ex.getMessage()).asException());
                        }
                    }
                }
            }
            DriverImpl.rules.clear();
            try {
                // 添加请求中的规则到规则集合DriverImpl.rules中
                addRequestRules(request);
                // 使用uuid作为sessionId
                String sessionId = UUID.randomUUID().toString().replaceAll(RuleConstant.STRIKE_THROUGH, RuleConstant.BLANK);
                resp.setSession(Session.newBuilder().setId(sessionId).build());
                RuleCache ruleCache = new RuleCache();
                ruleCache.setDsn(dsn);
                ruleCache.setConn(conn);
                ruleCache.setRules(rules);
                ruleCache.setExplainMap(new ConcurrentHashMap<>(20));
                if (sessionMap.containsKey(sessionId)) {
                    throw new RuntimeException("sessionId already exists");
                }
                sessionMap.put(sessionId, ruleCache);
            } catch (Throwable e) {
                if (conn != null) {
                    try {
                        conn.close();
                    } catch (SQLException ex) {
                        log.error("conn close异常:{}", ExceptionUtils.getFullStackTrace(ex));
                        responseObserver.onError(Status.INTERNAL.withDescription(ex.getMessage()).asException());
                    }
                }
                responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asException());
            }
            responseObserver.onNext(resp.build());
            responseObserver.onCompleted();
        }

        private static void addRequestRules(InitRequest request) throws ClassNotFoundException, InstantiationException, IllegalAccessException {
            for (Rule rule : request.getRulesList()) {
                int ruleNo = Integer.valueOf(rule.getName().split(RuleConstant.UNDERLINE)[RuleConstant.CONST_1]);
                Class<?> aClass = Class.forName(String.format("%s%d", RuleConstant.PRE_RULE, ruleNo));
                AbstractRuleHandler pluginRule = (AbstractRuleHandler) aClass.newInstance();
                pluginRule.setConnection(conn);
                pluginRule.setName(rule.getName());
                pluginRule.setDesc(rule.getDesc());
                pluginRule.setAnnotation(rule.getAnnotation());
                pluginRule.setLevel(rule.getLevel());
                pluginRule.setCategory(rule.getCategory());
                List<Param> paramsList = rule.getParamsList();
                if (CollectionUtils.isNotEmpty(paramsList)) {
                    if (CollectionUtils.isNotEmpty(pluginRule.params)) {
                        pluginRule.params.clear();
                    }
                    // 设置参数
                    for (Param param : paramsList) {
                        com.actiontech.db2plugin.bean.Param beanParam = new com.actiontech.db2plugin.bean.Param();
                        beanParam.setKey(param.getKey());
                        beanParam.setValue(param.getValue());
                        beanParam.setDesc(param.getDesc());
                        beanParam.setType(param.getType());
                        pluginRule.params.add(beanParam);
                    }
                }
                rules.add(pluginRule);
            }
        }

        @Override
        public void close(CloseRequest request, StreamObserver<Empty> responseObserver) {
            String sessionId = request.getSession().getId();
            try {
                RuleCache ruleCache = sessionMap.get(sessionId);
                if (ruleCache != null && ruleCache.getConn() != null) {
                    ruleCache.getConn().close();
                }
                sessionMap.remove(sessionId);
            } catch (Throwable e) {
                log.error("invoke close exception:" + ExceptionUtils.getFullStackTrace(e));
                responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asException());
            }
            responseObserver.onNext(Empty.newBuilder().build());
            responseObserver.onCompleted();
        }

        @Override
        public void parse(ParseRequest request, StreamObserver<ParseResponse> responseObserver) {
            ParseResponse.Builder resp = ParseResponse.newBuilder();
            ArrayList<Node> nodes = new ArrayList<>();
            String sql = request.getSql().getQuery();
            try {
                List<SQLStatement> stmtList = SQLUtils.parseStatements(sql, DbType.oracle);
                for (SQLStatement stmt : stmtList) {
                    StringBuilder out = new StringBuilder();
                    OracleOutputVisitor visitor = new OracleOutputVisitor(out);
                    stmt.accept(visitor);
                    Node.Builder node = Node.newBuilder();
                    node.setText(out.toString());
                    node.setType(SqlParserUtil.classifySQL(sql));
                    // SQL finger print
                    node.setFingerprint(ParameterizedOutputVisitorUtils.parameterize(node.getText(), DbType.oracle));
                    nodes.add(node.build());
                }
                resp.addAllNodes(nodes);
                throw new ParserException();
            } catch (ParserException ex) {
                try {
                    List<String> sqlList = SqlParserUtil.splitStatementToPieces(sql);
                    for (String sqlStr : sqlList) {
                        Node.Builder node = Node.newBuilder();
                        node.setText(sqlStr);
                        node.setType(SqlParserUtil.classifySQL(sql));
                        // 自己实现参数值替换为?
                        node.setFingerprint(SqlParserUtil.parameterizeDb2Sql(node.getText()));
                        nodes.add(node.build());
                    }
                    resp.addAllNodes(nodes);
                } catch (Throwable e) {
                    log.error("druid parse method exception:{}", ExceptionUtils.getFullStackTrace(e));
                    responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asException());
                }
            } catch (Throwable e) {
                log.error("parse method exception:{}", ExceptionUtils.getFullStackTrace(e));
                responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asException());
            }
            responseObserver.onNext(resp.build());
            responseObserver.onCompleted();
        }

        @Override
        public void audit(AuditRequest request, StreamObserver<AuditResponse> responseObserver) {
            long start = System.currentTimeMillis();
            String sessionId = request.getSession().getId();
            Connection connection = null;
            List<AbstractRuleHandler> rules = null;
            AuditResponse.Builder auditResponse = AuditResponse.newBuilder();
            try {
                RuleCache ruleCache = sessionMap.get(sessionId);
                if (ruleCache != null && ruleCache.getConn() != null) {
                    connection = ruleCache.getConn();
                }
                if (ruleCache != null && CollectionUtils.isNotEmpty(ruleCache.getRules())) {
                    rules = ruleCache.getRules();
                }
                if (CollectionUtils.isEmpty(rules)) {
                    responseObserver.onError(Status.INTERNAL.withDescription("rules can not be empty").asException());
                    responseObserver.onCompleted();
                    return;
                }
                // 获取校验sql列表
                List<AuditSQL> sqlList = request.getSqlsList();
                if (CollectionUtils.isEmpty(rules)) {
                    responseObserver.onError(Status.INTERNAL.withDescription("sqls can not be empty").asException());
                    responseObserver.onCompleted();
                    return;
                }
                List<String> sqls = new ArrayList<>();
                // 转换sql语句
                sqls.addAll(sqlList.stream().map(AuditSQL::getQuery).collect(Collectors.toList()));
                AuditResults.Builder auditResults;
                AuditResult.Builder builder;
                AuditResult auditResult = null;
                // 要显示的规则等级列表
                List<String> levelList = Arrays.asList(RuleConstant.NOTICE, RuleConstant.WARN, RuleConstant.ERROR);
                for (String sql : sqls) {
                    auditResults = AuditResults.newBuilder();
                    // 解析sql获取sql的解析类型及sql类型，不能解析的提示：不支持的SQL
                    SqlParserResult sqlParserResult = getSqlParserResult(auditResponse, auditResults, sql);
                    if (sqlParserResult == null) {
                        continue;
                    }

                    // 遍历匹配所有规则
                    for (AbstractRuleHandler rule : rules) {
                        log.info(String.format("Audit规则：[%s][%s]开始;", rule.getName(), rule.getDesc()));
                        rule.setConnection(connection);
                        rule.setSessionId(sessionId);
                        builder = AuditResult.newBuilder();
                        if (rule.isNeedConnectDb && connection == null) {
                            continue;
                        }

                        // 如果当前sql类型当前规则中不支持，跳过
                        if (rule.getSqlTypeEnumList().stream()
                                .noneMatch(q -> q.compareTo(sqlParserResult.getSqlTypeEnum()) == 0)) {
                            log.info(String.format("Audit规则：[%s][%s]不支持当前SQL类型的解析;",
                                    rule.getName(), rule.getDesc()));
                            continue;
                        }

                        // 规则有解析器解析
                        if (hasParserTypeHandle(sql, sqlParserResult, rule)) {
                            continue;
                        }

                        // 处理规则
                        handleRule(sqls, auditResults, builder, levelList, sql, rule);
                    }
                    auditResponse.addAuditResults(auditResults);
                }
            } catch (Throwable e) {
                log.error("audit method exception:{}", ExceptionUtils.getFullStackTrace(e));
                responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asException());
            }
            responseObserver.onNext(auditResponse.build());
            responseObserver.onCompleted();
            long end = System.currentTimeMillis();
            log.info("audit耗时：{}毫秒", (end - start));
        }

        /***
         * 获取当前sql解析结果
         * @param auditResponse
         * @param auditResults
         * @param sql
         * @return
         */
        private static SqlParserResult getSqlParserResult(AuditResponse.Builder auditResponse,
                                                          AuditResults.Builder auditResults, String sql) {
            AuditResult.Builder builder;
            AuditResult auditResult;
            SqlParserResult sqlParserResult = SqlParserUtil.parserSqlResult(sql, null);
            if (sqlParserResult == null || sqlParserResult.getParserTypeEnum() == ParserTypeEnum.UNKNOWN
                    || sqlParserResult.getSqlTypeEnum() == SqlTypeEnum.UNKNOWN) {
                builder = AuditResult.newBuilder();
                auditResult = builder.setLevel(RuleConstant.WARN)
                        .setMessage(RuleConstant.NOT_SUPPORT_SQL).build();
                auditResults.addResults(auditResult);
                auditResponse.addAuditResults(auditResults);
                return null;
            }
            return sqlParserResult;
        }

        /***
         * 有解析器解析成功类型处理
         * @param sql
         * @param sqlParserResult
         * @param rule
         * @return
         */
        private static boolean hasParserTypeHandle(String sql, SqlParserResult sqlParserResult,
                                                   AbstractRuleHandler rule) {
            if (CollectionUtils.isNotEmpty(rule.getParserTypeEnumList())) {
                // 如何当前sql的解析器类型和规则的解析器类型不匹配，那么使用规则的解析器去获取解析器类型和sql类型，
                // 如果解析器类型为unknown,跳过该规则；
                // 否则，判断sql类型规则sql类型是否支持，不支持跳过该规则，支持执行该规则解析
                if (rule.getParserTypeEnumList().stream()
                        .noneMatch(q -> q.compareTo(sqlParserResult.getParserTypeEnum()) == 0)) {
                    boolean isMatch = false;
                    for (ParserTypeEnum parserTypeEnum : rule.getParserTypeEnumList()) {
                        SqlParserResult sqlParserRes = SqlParserUtil.parserSqlResult(sql, parserTypeEnum);
                        if (sqlParserRes.getParserTypeEnum().compareTo(ParserTypeEnum.UNKNOWN) == 0) {
                            log.info(String.format("Audit规则：[%s][%s]%s解析失败;",
                                    rule.getName(), rule.getDesc(), parserTypeEnum.name()));
                            continue;
                        }
                        if (rule.getSqlTypeEnumList().stream()
                                .noneMatch(q -> q.compareTo(sqlParserRes.getSqlTypeEnum()) == 0)) {
                            log.info(String.format("Audit规则：[%s][%s]%s不支持当前SQL类型的解析;",
                                    rule.getName(), rule.getDesc(), parserTypeEnum.name()));
                        } else {
                            isMatch = true;
                            break;
                        }
                    }
                    if (!isMatch) {
                        return true;
                    }
                }
            }
            return false;
        }

        /***
         * 处理规则
         * @param sqls
         * @param auditResults
         * @param builder
         * @param levelList
         * @param sql
         * @param rule
         */
        private static void handleRule(List<String> sqls, AuditResults.Builder auditResults,
                                       AuditResult.Builder builder, List<String> levelList, String sql,
                                       AbstractRuleHandler rule) {
            AuditResult auditResult;
            try {
                Response response = rule.handle(sql, sqls);
                if (levelList.stream().anyMatch(q -> q.equals(response.getLevel()))) {
                    auditResult = builder.setLevel(response.getLevel())
                            .setMessage(response.getMessage()).setRuleName(rule.getName()).build();
                    auditResults.addResults(auditResult);
                }
            } catch (Throwable e) {
                String errMsg = String.format("Audit规则异常：[%s][%s]解析错误;%s",
                        rule.getName(),
                        rule.getDesc(),
                        ExceptionUtils.getFullStackTrace(e));
                log.error(errMsg);
            }
            log.info(String.format("Audit规则：[%s][%s]结束;", rule.getName(), rule.getDesc()));
        }

        @Override
        public void genRollbackSQL(GenRollbackSQLRequest request, StreamObserver<GenRollbackSQLResponse> responseObserver) {
            // 本版本中不实现生成回滚sql
            GenRollbackSQLResponse.Builder resp = GenRollbackSQLResponse.newBuilder();
            RollbackSQL.Builder rollbackSql = RollbackSQL.newBuilder();
            rollbackSql.setQuery("");
            rollbackSql.setMessage("");
            resp.setSql(rollbackSql);
            responseObserver.onNext(resp.build());
            responseObserver.onCompleted();
        }

        @Override
        public void ping(PingRequest request, StreamObserver<Empty> responseObserver) {
            String sessionId = request.getSession().getId();
            if (StringUtils.isEmpty(sessionId)) {
                responseObserver.onError(Status.INTERNAL.withDescription("sessionId is null").asException());
                responseObserver.onCompleted();
                return;
            }
            if (DriverImpl.dsn == null) {
                responseObserver.onError(Status.INTERNAL.withDescription("dsn is null").asException());
                responseObserver.onCompleted();
                return;
            }
            try {
                RuleCache ruleCache = sessionMap.get(sessionId);
                if (ruleCache == null || ruleCache.getConn() == null) {
                    throw new RuntimeException("failed to ping");
                }
                boolean isConnClosed = ruleCache.getConn().isClosed();
                if (isConnClosed) {
                    throw new RuntimeException("failed to ping");
                }
            } catch (Throwable e) {
                log.error("ping method exception:{}", ExceptionUtils.getFullStackTrace(e));
                responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asException());
            }
            responseObserver.onNext(Empty.newBuilder().build());
            responseObserver.onCompleted();
        }

        @Override
        public void exec(ExecRequest request, StreamObserver<ExecResponse> responseObserver) {
            PreparedStatement statement = null;
            ResultSet resultSet = null;
            ExecResponse.Builder resp = ExecResponse.newBuilder();
            String sessionId = request.getSession().getId();
            try {
                Connection connection = getConnection(sessionId);
                String sql = request.getSql().getQuery();
                statement = connection.prepareStatement(sql);
                resultSet = statement.executeQuery();
                int row = resultSet.getRow();
                ExecResult.Builder execResult = ExecResult.newBuilder();
                execResult.setLastInsertId(row);
                execResult.setRowsAffected(statement.getUpdateCount());
                resp.setResult(execResult);
            } catch (Throwable e) {
                log.error("exec method exception:{}", ExceptionUtils.getFullStackTrace(e));
                responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asException());
            } finally {
                closeResultSet(resultSet);
                closeStatement(statement);
            }
            responseObserver.onNext(resp.build());
            responseObserver.onCompleted();
        }

        @Override
        public void tx(TxRequest request, StreamObserver<TxResponse> responseObserver) {
            TxResponse.Builder txResp = TxResponse.newBuilder();
            String sessionId = request.getSession().getId();
            Connection connection = null;
            try {
                PreparedStatement statement = null;
                ResultSet resultSet = null;
                connection = getConnection(sessionId);
                connection.setAutoCommit(false);
                String sql;
                for (ExecSQL execSql : request.getSqlsList()) {
                    try {
                        ExecResult.Builder execResult = ExecResult.newBuilder();
                        sql = execSql.getQuery();
                        // remove ';' at the end of the sql
                        if (sql.charAt(sql.length() - 1) == RuleConstant.SINGLE_SEMICOLON) {
                            sql = sql.substring(0, sql.length() - 1);
                        }
                        statement = connection.prepareStatement(sql);
                        resultSet = statement.executeQuery();
                        execResult.setRowsAffected(statement.getUpdateCount());
                        txResp.addResults(execResult);
                    } catch (SQLException e) {
                        throw e;
                    } finally {
                        closeResultSet(resultSet);
                        closeStatement(statement);
                    }
                }
                connection.commit();
            } catch (Throwable e) {
                log.error("tx method exception:{}", ExceptionUtils.getFullStackTrace(e));
                try {
                    if (connection != null) {
                        connection.rollback();
                    }
                } catch (SQLException ex) {
                    responseObserver.onError(Status.INTERNAL.withDescription(ex.getMessage()).asException());
                }
                responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asException());
            }
            responseObserver.onNext(txResp.build());
            responseObserver.onCompleted();
        }

        /***
         * SQL查询
         * @param request 请求
         * @param responseObserver 响应
         */
        @Override
        public void query(QueryRequest request, StreamObserver<QueryResponse> responseObserver) {
            QueryResponse.Builder response = QueryResponse.newBuilder();
            Session session = request.getSession();
            Connection connection = getConnection(session.getId());
            QuerySQL querySql = request.getSql();
            QueryConf conf = request.getConf();
            PreparedStatement statement = null;
            ResultSet resultSet = null;
            try {
                String sql = querySql.getQuery();
                // remove ';' at the end of the sql
                if (sql.charAt(sql.length() - 1) == RuleConstant.SINGLE_SEMICOLON) {
                    sql = sql.substring(0, sql.length() - 1);
                }
                statement = connection.prepareStatement(sql);
                // 查看超时时间，单位：秒
                statement.setQueryTimeout(conf.getTimeoutSecond());
                resultSet = statement.executeQuery();
                QueryResultRow.Builder queryResultRow;
                List<Param> paramList = new ArrayList<>();
                while (resultSet.next()) {
                    Object[] row = new Object[resultSet.getMetaData().getColumnCount()];
                    for (int i = 0; i < row.length; i++) {
                        row[i] = resultSet.getObject(i + 1);
                        String columnName = resultSet.getMetaData().getColumnName(i + 1);
                        Param.Builder param = Param.newBuilder();
                        param.setKey(columnName);
                        param.setDesc(resultSet.getMetaData().getColumnLabel(i + 1));
                        param.setType(resultSet.getMetaData().getColumnTypeName(i + 1));
                        if (paramList.stream().noneMatch(q -> q.getKey().equals(columnName))) {
                            paramList.add(param.build());
                        }
                    }
                    queryResultRow = QueryResultRow.newBuilder();
                    queryResultRow.addAllValues(Arrays.stream(row)
                            .map(val -> QueryResultValue.newBuilder().setValue(val.toString()).build())
                            .collect(Collectors.toList()));
                    response.addRows(queryResultRow.build());
                }
                response.addAllColumn(paramList);
                responseObserver.onNext(response.build());
                responseObserver.onCompleted();
            } catch (Throwable e) {
                log.error("query method exception:{}", ExceptionUtils.getFullStackTrace(e));
                responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asException());
            } finally {
                closeResultSet(resultSet);
                closeStatement(statement);
            }
        }

        /***
         * 获取SQL的执行计划，用于SQLE的SQL分析功能
         * @param request 请求
         * @param responseObserver 响应
         */
        @Override
        public void explain(ExplainRequest request, StreamObserver<ExplainResponse> responseObserver) {
            ExplainResponse.Builder response = ExplainResponse.newBuilder();
            //  PlanRow list
            List<PlanRow> planList = new ArrayList<>();
            Statement statement = null;
            ResultSet rs = null;
            try {
                // 从请求中获取Session信息和SQL语句
                Session session = request.getSession();
                Connection connection = getConnection(session.getId());
                ExplainSQL sql = request.getSql();
                String sqlStr = sql.getQuery();
                // remove ';' at the end of the sqlStr
                if (sqlStr.charAt(sqlStr.length() - 1) == RuleConstant.SINGLE_SEMICOLON) {
                    sqlStr = sqlStr.substring(0, sqlStr.length() - 1);
                }
                statement = connection.createStatement();
                // 使用查询语句解析器执行查询语句，获取查询结果集合
                statement.execute(RuleConstant.EXPLAIN_PLAN_FOR + sqlStr);
                rs = statement.executeQuery("select PLAN_TABLE_OUTPUT from table(dbms_xplan.display())");
                while (rs.next()) {
                    String plan = rs.getString(1);
                    if (StringUtils.isEmpty(plan)) {
                        continue;
                    }
                    String[] rows = plan.split("\\n");
                    for (String s : rows) {
                        String[] values = s.split("\\|");
                        if (values.length == 8) {
                            PlanRow row = new PlanRow();
                            row.setId(values[1].trim());
                            row.setOperation(values[2].trim());
                            row.setName(values[3].trim());
                            row.setRows(values[4].trim());
                            row.setBytes(values[5].trim());
                            row.setCost(values[6].trim());
                            row.setTime(values[7].trim());
                            planList.add(row);
                        }
                    }
                }
                // 将集合转化成TabularData对象
                TabularData.Builder tabularData = convertExplainToTabularData(planList);
                response.setClassicResult(ExplainClassicResult.newBuilder().setData(tabularData));
                responseObserver.onNext(response.build());
                responseObserver.onCompleted();
            } catch (SQLException e) {
                log.error("explain method exception:{}", ExceptionUtils.getFullStackTrace(e));
                responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asException());
            } finally {
                closeResultSet(rs);
                closeStatement(statement);
            }
        }

        /***
         * 根据执行计划数据，创建TabularData
         * @param plans 执行计划列表
         * @return TabularData
         */
        private TabularData.Builder convertExplainToTabularData(List<PlanRow> plans) {
            TabularData.Builder tabularData = TabularData.newBuilder();
            for (PlanRow plan : plans) {
                TabularDataRows.Builder row = TabularDataRows.newBuilder();
                row.addItems(plan.getId());
                row.addItems(plan.getOperation());
                row.addItems(plan.getName());
                row.addItems(plan.getRows());
                row.addItems(plan.getBytes());
                row.addItems(plan.getCost());
                row.addItems(plan.getTime());
                tabularData.addRows(row.build());
            }
            // 第一行是标题，需要去除掉.
            tabularData.removeRows(0);
            String[] columns = new String[]{"Id", "Operation", "Name", "Rows", "Bytes", "Cost", "Time"};
            for (String column : columns) {
                TabularDataHead.Builder head = TabularDataHead.newBuilder();
                switch (column) {
                    case "Id":
                        head.setName(plans.get(0).getId());
                        break;
                    case "Operation":
                        head.setName(plans.get(0).getOperation());
                        break;
                    case "Name":
                        head.setName(plans.get(0).getName());
                        break;
                    case "Rows":
                        head.setName(plans.get(0).getRows());
                        break;
                    case "Bytes":
                        head.setName(plans.get(0).getBytes());
                        break;
                    case "Cost":
                        head.setName(plans.get(0).getCost());
                        break;
                    case "Time":
                        head.setName(plans.get(0).getTime());
                        break;
                    default:
                        break;
                }
                head.setDesc(column);
                tabularData.addColumns(head.build());
            }
            return tabularData;
        }

        @Override
        public void getDatabases(GetDatabasesRequest request, StreamObserver<GetDatabasesResponse> responseObserver) {
            ArrayList<Database> databases = new ArrayList<>();
            String sessionId = request.getSession().getId();
            try (Connection connection = getConnection(sessionId);
                 Statement statement = connection.createStatement();
                 ResultSet resultSet = statement.executeQuery("SELECT NAME FROM SYSIBM.SYSSCHEMATA " +
                         "WHERE NAME NOT LIKE 'SYS%' AND NAME NOT LIKE 'SYSC%' " +
                         "AND NAME NOT IN('NULLID','SQLJ')"
                 )) {
                Database.Builder database;
                while (resultSet.next()) {
                    String schemaName = resultSet.getString("NAME");
                    database = Database.newBuilder();
                    database.setName(schemaName);
                    databases.add(database.build());
                }
            } catch (Throwable e) {
                log.error("getDatabases method exception:{}", ExceptionUtils.getFullStackTrace(e));
                responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asException());
            }
            GetDatabasesResponse.Builder resp = GetDatabasesResponse.newBuilder();
            resp.addAllDatabases(databases);
            responseObserver.onNext(resp.build());
            responseObserver.onCompleted();
        }

        public static ColumnsInfo getColumnInfo(Connection conn, String schema, String table) throws SQLException {
            DatabaseMetaData metaData = conn.getMetaData();
            TabularData.Builder tabularData = TabularData.newBuilder();
            ResultSet rs = null;

            String columnName = "COLUMN_NAME";
            String typeName = "TYPE_NAME";
            String columnSize = "COLUMN_SIZE";
            String decimalDigits = "DECIMAL_DIGITS";
            String nullable = "NULLABLE";
            String columnDef = "COLUMN_DEF";
            String remarks = "REMARKS"; // must set OracleConnection RemarksReporting true first.

            // build head
            tabularData.addColumns(TabularDataHead.newBuilder().setName(columnName).setDesc("列名"));
            tabularData.addColumns(TabularDataHead.newBuilder().setName(typeName).setDesc("类型"));
            tabularData.addColumns(TabularDataHead.newBuilder().setName(columnSize).setDesc("长度"));
            tabularData.addColumns(TabularDataHead.newBuilder().setName(decimalDigits).setDesc("精度"));
            tabularData.addColumns(TabularDataHead.newBuilder().setName(nullable).setDesc("非空"));
            tabularData.addColumns(TabularDataHead.newBuilder().setName(columnDef).setDesc("默认值"));
            tabularData.addColumns(TabularDataHead.newBuilder().setName(remarks).setDesc("注释"));
            try {
                // get columns from db
                rs = metaData.getColumns(null, schema, table, null);
                while (rs.next()) {
                    TabularDataRows.Builder rows = TabularDataRows.newBuilder();
                    // column name
                    String vColumnName = rs.getString(columnName);
                    rows.addItems(vColumnName !=null? vColumnName:"-");
                    // column type
                    String vColumnType = rs.getString(typeName);
                    rows.addItems(vColumnType != null ? vColumnType: "?");
                    // columnSize
                    rows.addItems(String.valueOf(rs.getInt(columnSize)));
                    // decimal digits
                    rows.addItems(String.valueOf(rs.getInt(decimalDigits)));
                    // nullable
                    rows.addItems(String.valueOf(rs.getBoolean(nullable)));
                    // column default
                    String vColumnDef = rs.getString(columnDef);
                    rows.addItems(vColumnDef !=null? vColumnDef:"");
                    // remarks
                    String vRemarks = rs.getString(remarks);
                    rows.addItems(vRemarks !=null? vRemarks:"");

                    tabularData.addRows(rows);
                }
            } finally {
                closeResultSet(rs);
            }
            return ColumnsInfo.newBuilder().setData(tabularData).build();
        }

        public static IndexesInfo getIndexesInfo(Connection conn, String schema, String table) throws SQLException {
            if (table == null || table.length() == 0) {
                throw new SQLException("input table is empty");
            }

            TabularData.Builder tabularData = TabularData.newBuilder();
            String indexName = "INDEX_NAME";
            String columnName = "COLUMN_NAME";
            String indexType = "INDEX_TYPE";
            String uniqueness = "UNIQUENESS";

            // build head
            tabularData.addColumns(TabularDataHead.newBuilder().setName(indexName).setDesc("索引名"));
            tabularData.addColumns(TabularDataHead.newBuilder().setName(columnName).setDesc("字段名"));
            tabularData.addColumns(TabularDataHead.newBuilder().setName(indexType).setDesc("类型"));
            tabularData.addColumns(TabularDataHead.newBuilder().setName(uniqueness).setDesc("是否唯一"));

            Statement statement = null;
            ResultSet rs = null;
            try {
                String query = "SELECT i.index_name AS index_name, i.index_type AS index_type, c.column_name AS column_name , i.uniqueness AS uniqueness\n"+
                        "FROM all_indexes i JOIN all_ind_columns c\n"+
                        "ON i.index_name = c.index_name AND i.table_owner = c.table_owner AND i.table_name = c.table_name AND i.owner = c.index_owner\n"+
                        "WHERE i.table_name = '" + table + "' ";

                if (schema != null && schema.length() > 0) {
                    query = query + "AND i.table_owner = '" + schema + "'";
                }

                statement = conn.createStatement();
                rs = statement.executeQuery(query);
                while (rs.next()) {
                    TabularDataRows.Builder rows = TabularDataRows.newBuilder();
                    // index name
                    String vIndexName = rs.getString(indexName);
                    if (vIndexName == null) {
                        continue; // todo: why is empty?
                    }
                    rows.addItems(vIndexName);
                    // column name
                    String vColumnName = rs.getString(columnName);
                    rows.addItems(vColumnName != null? vColumnName:"-");
                    // index type
                    String vIndexType = rs.getString(indexType);
                    rows.addItems(vIndexType != null? vIndexType:"?");
                    // uniqueness
                    String vUniqueness = rs.getString(uniqueness);
                    rows.addItems("UNIQUE".equals(vUniqueness) ? "true" : "false");

                    tabularData.addRows(rows);
                }

            } finally {
                closeResultSet(rs);
                closeStatement(statement);
            }
            return IndexesInfo.newBuilder().setData(tabularData).build();
        }

        /***
         * 获取表元信息，字段，索引，建表语句等，用于SQLE的SQL分析功能
         * @param request 请求
         * @param responseObserver 响应
         */
        @Override
        public void getTableMeta(GetTableMetaRequest request, StreamObserver<GetTableMetaResponse> responseObserver) {
            GetTableMetaResponse.Builder response = GetTableMetaResponse.newBuilder();
            Session session = request.getSession();
            Connection connection = getConnection(session.getId());
            Table table = request.getTable();
            TableMeta.Builder tableMeta = TableMeta.newBuilder();
            try {
                // 获取列信息
                ColumnsInfo columnInfo = getColumnInfo(connection, table.getSchema(), table.getName());
                tableMeta.setColumnsInfo(columnInfo);

                // 获取表的所有索引信息
                IndexesInfo indexesInfo = getIndexesInfo(connection, table.getSchema(), table.getName());
                tableMeta.setIndexesInfo(indexesInfo);

                // TODO: 获取建表语句

                response.setTableMeta(tableMeta.build());
                responseObserver.onNext(response.build());
                responseObserver.onCompleted();
            } catch (SQLException e) {
                log.error("getTableMeta method exception:{}", ExceptionUtils.getFullStackTrace(e));
                responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asException());
            }
        }

        // 获取表头信息
        private TabularDataHead.Builder getHead(String name, String desc) {
            return TabularDataHead.newBuilder().setName(name).setDesc(desc);
        }

        // 获取行信息
        private TabularDataRows.Builder getRowValues(String... cols) {
            TabularDataRows.Builder rows = TabularDataRows.newBuilder();
            for (String col : cols) {
                rows.addItems(col);
            }
            return rows;
        }

        /***
         * 提取SQL操作的表，用于SQLE的SQL分析功能
         * @param request 请求
         * @param responseObserver 响应
         */
        @Override
        public void extractTableFromSQL(ExtractTableFromSQLRequest request, StreamObserver<ExtractTableFromSQLResponse> responseObserver) {
            ExtractTableFromSQLResponse.Builder response = ExtractTableFromSQLResponse.newBuilder();
            String sql = request.getSql().getQuery();
            if ("".equals(sql)) {
                responseObserver.onError(Status.INVALID_ARGUMENT.withDescription("sql is empty").asException());
                responseObserver.onCompleted();
                return;
            }
            try {
                Session session = request.getSession();
                Connection connection = getConnection(session.getId());
                if (connection == null) {
                    responseObserver.onError(Status.INVALID_ARGUMENT.withDescription("dsn is empty").asException());
                    responseObserver.onCompleted();
                    return;
                }

                String currentSchema = "";
                RuleCache ruleCache = sessionMap.get(request.getSession().getId());
                if (ruleCache != null && ruleCache.getDsn() != null) {
                    currentSchema = ruleCache.getDsn().getDatabase();
                }
                List<Table> tables = SqlParserUtil.extractTableFromSQL(sql, currentSchema);
                response.addAllTables(tables);
                responseObserver.onNext(response.build());
                responseObserver.onCompleted();

            } catch (Exception e) {
                log.error("extractTableFromSQL method exception:{}", ExceptionUtils.getFullStackTrace(e));
                responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asException());
            }
        }

        /***
         *  预测SQL影响行数，用于SQLE的SQL分析功能
         * @param request 请求
         * @param responseObserver 响应
         */
        @Override
        public void estimateSQLAffectRows(EstimateSQLAffectRowsRequest request, StreamObserver<EstimateSQLAffectRowsResponse> responseObserver) {
            EstimateSQLAffectRowsResponse.Builder response = EstimateSQLAffectRowsResponse.newBuilder();
            String sql = request.getSql().getQuery();
            if ("".equals(sql)) {
                responseObserver.onError(Status.INVALID_ARGUMENT.withDescription("sql is empty").asException());
                responseObserver.onCompleted();
                return;
            }
            try {
                Session session = request.getSession();
                Connection connection = getConnection(session.getId());
                if (connection == null) {
                    responseObserver.onError(Status.INVALID_ARGUMENT.withDescription("dsn is empty").asException());
                    responseObserver.onCompleted();
                    return;
                }
                Integer num = Db2Util.estimateSqlAffectRows(connection, sql);
                response.setCount(num);
                responseObserver.onNext(response.build());
                responseObserver.onCompleted();

            } catch (Db2Util.SqlNotSupportException e) {
                response.setErrMessage(e.getMessage());
                responseObserver.onNext(response.build());
                responseObserver.onCompleted();
            } catch (Exception e) {
                log.error("estimateSQLAffectRows method exception:{}", ExceptionUtils.getFullStackTrace(e));
                responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asException());
                responseObserver.onCompleted();
            }
        }

        static class DSN {
            String host;
            String port;
            String user;
            String password;
            // DatabaseName is the default database to connect.
            String databaseName;
            String serviceName;
        }

        public static class TableVisitor extends SQLASTVisitorAdapter {
            private final List<SQLTableSource> tables = new ArrayList<>();

            @Override
            public boolean visit(SQLExprTableSource x) {
                tables.add(x);
                return super.visit(x);
            }

            public List<SQLTableSource> getTables() {
                return tables;
            }
        }
    }

    public static class HealthCheckImpl extends HealthGrpc.HealthImplBase {
        @Override
        public void check(HealthCheckRequest request, StreamObserver<HealthCheckResponse> responseObserver) {
            HealthCheckResponse response = HealthCheckResponse.newBuilder().setStatus(SERVING).build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        }

        @Override
        public void watch(HealthCheckRequest request, StreamObserver<HealthCheckResponse> responseObserver) {
            HealthCheckResponse response = HealthCheckResponse.newBuilder().setStatus(SERVING).build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        }
    }

    public static class GrpcControllerImpl extends GRPCControllerGrpc.GRPCControllerImplBase {
        @Override
        public void shutdown(GrpcController.Empty request, StreamObserver<GrpcController.Empty> responseObserver) {
            if (server != null) {
                server.shutdownNow();
            }
            responseObserver.onNext(GrpcController.Empty.newBuilder().build());
            responseObserver.onCompleted();
        }
    }

    public static class GrpcStdioImpl extends GRPCStdioGrpc.GRPCStdioImplBase {
        @Override
        public void streamStdio(com.google.protobuf.Empty request, StreamObserver<plugin.GrpcStdio.StdioData> responseObserver) {
            GrpcStdio.StdioData.Builder stdioData = GrpcStdio.StdioData.newBuilder();
            stdioData.setChannel(GrpcStdio.StdioData.Channel.STDOUT);
            stdioData.setData(ByteString.copyFrom("streamStdio return successfully".getBytes(StandardCharsets.UTF_8)));
            responseObserver.onNext(stdioData.build());
            responseObserver.onCompleted();
        }
    }
}
