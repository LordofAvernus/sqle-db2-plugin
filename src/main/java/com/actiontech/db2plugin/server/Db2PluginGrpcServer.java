package com.actiontech.db2plugin.server;

import ch.qos.logback.classic.Level;
import com.actiontech.db2plugin.bean.ExplainRecord;
import com.actiontech.db2plugin.bean.Response;
import com.actiontech.db2plugin.bean.PluginCache;
import com.actiontech.db2plugin.bean.SqlParserResult;
import com.actiontech.db2plugin.constants.RuleConstant;
import com.actiontech.db2plugin.context.Context;
import com.actiontech.db2plugin.context.ContextResponse;
import com.actiontech.db2plugin.enums.JdbcSqlTypeEnum;
import com.actiontech.db2plugin.enums.ParserTypeEnum;
import com.actiontech.db2plugin.enums.SqlTypeEnum;
import com.actiontech.db2plugin.exception.SqlNotSupportException;
import com.actiontech.db2plugin.grpc.*;
import com.actiontech.db2plugin.interceptor.EnterpriseCheckGrpcInterceptor;
import com.actiontech.db2plugin.rulehandler.AbstractRuleHandler;
import com.actiontech.db2plugin.util.*;
import com.alibaba.druid.sql.parser.ParserException;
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

import java.io.*;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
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
    public static Map<String, PluginCache> sessionMap = new ConcurrentHashMap<>(100);
    /**
     * grpc sever
     */
    public static Server server;
    /**
     * 规则map
     */
    public static Map<String, AbstractRuleHandler> ruleNameHandler = null;
    /**
     * db2 parser pool,从池中获取antlr的parser
     */
    public static Db2ParserPool pool = Db2ParserPool.getInstance(20);

    private static EpollEventLoopGroup group = null;

    public static void main(String[] args) {
        if (args.length > 0 && "--version".equals(args[0])) {
            Properties properties = new Properties();
            try {
                // 从 classpath 加载 version-template.properties 文件，以读取插件的版本号
                InputStream input = Db2PluginGrpcServer.class.getClassLoader()
                        .getResourceAsStream("version-template.properties");
                if (null == input) {
                    System.err.println("找不到 version-template.properties 文件！");
                    System.exit(1);
                }
                properties.load(input);
            } catch (IOException e) {
                e.printStackTrace();
                System.exit(1);
            }

            String version = properties.getProperty("appVersion", "unknown");
            System.out.println(version);
            return;
        }

        try {
            start();

            // 在需要关闭server时调用Server.shutdown()方法
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                server.shutdown();
                log.info("Server is down.");
            }));

            server.awaitTermination();
        } catch (Throwable e) {
            System.err.println("start db2 plugin exception:" + ExceptionUtils.getFullStackTrace(e));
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
            log.info("start db2 plugin grpc sever successfully");
        } else if (OsTypeUtil.isLinux() || OsTypeUtil.isMacOs()) {
            // 禁用 Netty 日志输出，防止SQLE接收日志后无法初始化该插件
            InternalLoggerFactory.setDefaultFactory(Slf4JLoggerFactory.INSTANCE);
            ch.qos.logback.classic.Logger rootLog = (ch.qos.logback.classic.Logger) LoggerFactory
                    .getLogger(ch.qos.logback.classic.Logger.ROOT_LOGGER_NAME);
            rootLog.setLevel(Level.OFF);

            // 删除socket文件
            socketPath = "/tmp/sqle-db2-plugin.socket";
            File file = new File(socketPath);
            if (file.exists()) {
                file.delete();
            }
            group = new EpollEventLoopGroup();
            server = NettyServerBuilder.forAddress(new DomainSocketAddress(socketPath))
                    .channelType(EpollServerDomainSocketChannel.class)
                    .workerEventLoopGroup(group)
                    .bossEventLoopGroup(group)
                    .intercept(new EnterpriseCheckGrpcInterceptor())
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
        List<AbstractRuleHandler> ruleList = Collections.synchronizedList(new ArrayList<>());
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
                System.err.println("The grpc Server Db2PluginGrpcServer stop exception:"
                        + ExceptionUtils.getFullStackTrace(e));
            }
            log.info("The grpc Server Db2PluginGrpcServer has been stopped.");
        }
        if (group != null) {
            group.shutdownGracefully();
        }
    }

    /***
     * Driver实现类
     */
    public static class DriverImpl extends DriverGrpc.DriverImplBase {
        /***
         * 从缓存中获取数据库连接
         * @param sessionId 会话id
         * @return 数据库连接
         */
        private static Connection getConnection(String sessionId) {
            Connection connection = null;
            PluginCache ruleCache = sessionMap.get(sessionId);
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
                additionalParam.setKey(RuleConstant.DATABASE_NAME);
                additionalParam.setValue(RuleConstant.DATABASE_NAME_DEFAULT_VALUE);
                additionalParam.setDesc(RuleConstant.DATABASE_DESC);
                additionalParam.setType(RuleConstant.DATABASE_TYPE);
                resp.setLogo(ByteString.copyFrom(Logo.logo));

                // 定义插件已实现的可行功能，显式的告知SQLE
                resp.addAllEnabledOptionalModule(Arrays.asList(
                        OptionalModule.GenRollbackSQL,
                        OptionalModule.Query,
                        OptionalModule.Explain,
                        OptionalModule.GetTableMeta,
                        OptionalModule.ExtractTableFromSQL,
                        OptionalModule.EstimateSQLAffectRows,
                        OptionalModule.KillProcess
                ));
                // 数据库的特殊参数，例如Db2需要database name，则可使用该参数定义
                resp.addDatabaseAdditionalParams(additionalParam.build());
                // 规则列表
                List<Rule> ruleList = Collections.synchronizedList(new ArrayList<>());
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
                    ruleList.add(ruleBuilder.build());
                }
                resp.addAllRules(ruleList);
            } catch (Throwable e) {
                System.err.println("metas method error:" + ExceptionUtils.getFullStackTrace(e));
                responseObserver.onError(Status.INTERNAL.withDescription(ExceptionUtils.getFullStackTrace(e))
                        .asException());
                return;
            }
            responseObserver.onNext(resp.build());
            responseObserver.onCompleted();
        }

        @Override
        public void init(InitRequest request, StreamObserver<InitResponse> responseObserver) {
            InitResponse.Builder resp = InitResponse.newBuilder();
            DSN dsn = request.getDsn();
            String userSchema = "";
            String currentSchema = "";
            Connection conn = null;
            if (!Db2Util.isEmpty(dsn)) {
                PreparedStatement preparedStatement = null;
                try {
                    conn = Db2Util.newConn(dsn);
                    userSchema = dsn.getUser().trim().toUpperCase();
                    currentSchema = dsn.getDatabase().trim().toUpperCase();
                    // 切换数据库
                    if (StringUtils.isNotBlank(dsn.getDatabase().trim())) {
                        String sql = "SET CURRENT SCHEMA = " + dsn.getDatabase().trim().toUpperCase();
                        preparedStatement = conn.prepareStatement(sql);
                        preparedStatement.executeUpdate();
                    }
                } catch (Throwable e) {
                    System.err.println("init method dsn error:" + ExceptionUtils.getFullStackTrace(e));
                    responseObserver.onError(Status.INTERNAL.withDescription(ExceptionUtils.getFullStackTrace(e))
                            .asException());
                } finally {
                    if (preparedStatement != null) {
                        try {
                            preparedStatement.close();
                        } catch (SQLException ex) {
                            responseObserver.onError(Status.INTERNAL
                                    .withDescription(ExceptionUtils.getFullStackTrace(ex)).asException());
                        }
                    }
                }
            }
            try {
                // 使用uuid作为sessionId
                String sessionId = UUID.randomUUID().toString()
                        .replaceAll(RuleConstant.STRIKE_THROUGH, RuleConstant.BLANK);
                resp.setSession(Session.newBuilder().setId(sessionId).build());
                PluginCache pluginCache = new PluginCache();
                pluginCache.setDsn(dsn);
                pluginCache.setConn(conn);
                // 规则list增加安全控制
                List<AbstractRuleHandler> ruleList = new CopyOnWriteArrayList<>();
                ruleList.addAll(addRequestRules(request, conn));
                pluginCache.setRules(ruleList);
                pluginCache.setExplainMap(new ConcurrentHashMap<>(20));
                // 用户schema
                pluginCache.setUserSchema(userSchema);
                pluginCache.setCurrentSchema(currentSchema);
                pluginCache.setSchemaTableColumnMap(new ConcurrentHashMap<>());
                pluginCache.setSchemaTablePkIdxMap(new ConcurrentHashMap<>());
                pluginCache.setSchemaTableDDLMap(new ConcurrentHashMap<>());
                pluginCache.setSchemaIndexDDLMap(new ConcurrentHashMap<>());
                // 查询并缓存当前连接的 application handle，供 killProcess 使用
                if (conn != null) {
                    cacheApplicationHandle(pluginCache, conn, "init");
                } else {
                    System.err.println("[DB2-PLUGIN] init: conn is null, skipping application handle caching"
                        + " (DSN empty=" + Db2Util.isEmpty(dsn) + ")");
                }
                // 初始化context数据
                pluginCache.setContext(new AtomicReference<>(Context.init(conn)));
                sessionMap.putIfAbsent(sessionId, pluginCache);
            } catch (Throwable e) {
                System.err.println("init method error:" + ExceptionUtils.getFullStackTrace(e));
                if (conn != null) {
                    try {
                        conn.close();
                    } catch (SQLException ex) {
                        System.err.println("init method connection close error:" + ExceptionUtils.getFullStackTrace(e));
                        responseObserver.onError(Status.INTERNAL.withDescription(ExceptionUtils.getFullStackTrace(ex))
                                .asException());
                        return;
                    }
                }
                responseObserver.onError(Status.INTERNAL.withDescription(ExceptionUtils.getFullStackTrace(e))
                        .asException());
                return;
            }
            responseObserver.onNext(resp.build());
            responseObserver.onCompleted();
        }

        private static List<AbstractRuleHandler> addRequestRules(InitRequest request, Connection conn) throws Throwable {
            List<AbstractRuleHandler> ruleList = new ArrayList<>();
            for (Rule rule : request.getRulesList()) {
                int ruleNo = Integer.parseInt(rule.getName().split(RuleConstant.UNDERLINE)[RuleConstant.CONST_1]);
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
                ruleList.add(pluginRule);
            }
            return ruleList;
        }

        @Override
        public void close(CloseRequest request, StreamObserver<Empty> responseObserver) {
            String sessionId = request.getSession().getId();
            try {
                PluginCache ruleCache = sessionMap.get(sessionId);
                if (ruleCache != null && ruleCache.getConn() != null) {
                    ruleCache.getConn().close();
                }
                sessionMap.remove(sessionId);
            } catch (Throwable e) {
                System.err.println("close method error:" + ExceptionUtils.getFullStackTrace(e));
                responseObserver.onError(Status.INTERNAL.withDescription(ExceptionUtils.getFullStackTrace(e))
                        .asException());
                return;
            }
            responseObserver.onNext(Empty.newBuilder().build());
            responseObserver.onCompleted();
        }

        @Override
        public void parse(ParseRequest request, StreamObserver<ParseResponse> responseObserver) {
            ParseResponse.Builder resp = ParseResponse.newBuilder();
            ArrayList<Node> nodes = new ArrayList<>();
            String sql = request.getSql().getQuery().trim();
            try {
                List<String> sqlList = SqlParserUtil.splitStatementToPieces(sql);
                for (String sqlStr : sqlList) {
                    if (StringUtils.isEmpty(sqlStr)) {
                        continue;
                    }
                    Node.Builder node = Node.newBuilder();
                    node.setText(sqlStr);
                    node.setType(SqlParserUtil.classifySql(sql));
                    // 自己实现参数值替换为?
                    node.setFingerprint(SqlParserUtil.parameterizeDb2Sql(node.getText()));
                    nodes.add(node.build());
                }
                resp.addAllNodes(nodes);
            } catch (Throwable e) {
                System.err.println("parse method error:" + ExceptionUtils.getFullStackTrace(e));
                responseObserver.onError(Status.INTERNAL.withDescription(ExceptionUtils.getFullStackTrace(e))
                        .asException());
                return;
            }
            responseObserver.onNext(resp.build());
            responseObserver.onCompleted();
        }

        @Override
        public void audit(AuditRequest request, StreamObserver<AuditResponse> responseObserver) {
            String sessionId = request.getSession().getId();
            Connection connection = null;
            List<AbstractRuleHandler> rules = new CopyOnWriteArrayList<>();
            AuditResponse.Builder auditResponse = AuditResponse.newBuilder();
            try {
                PluginCache ruleCache = sessionMap.get(sessionId);
                if (ruleCache != null && ruleCache.getConn() != null) {
                    connection = ruleCache.getConn();
                }
                if (ruleCache != null && CollectionUtils.isNotEmpty(ruleCache.getRules())) {
                    rules.addAll(ruleCache.getRules());
                }
                if (CollectionUtils.isEmpty(rules)) {
                    for (int i = 0; i < request.getSqlsList().size(); i++) {
                        auditResponse.addAuditResults(AuditResults.newBuilder().build());
                    }
                    responseObserver.onNext(auditResponse.build());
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
                // 转换sql语句
                List<String> sqls = sqlList.stream().map(AuditSQL::getQuery).collect(Collectors.toList());
                AuditResults.Builder auditResults;
                AuditResult.Builder builder;
                for (String sql : sqls) {
                    sql = sql.trim();
                    auditResults = AuditResults.newBuilder();
                    // antlr sql语法校验
                    boolean db2Sql = SqlParserUtil.isDb2Sql(sql);
                    if (!db2Sql) {
                        AuditResult auditResult;
                        builder = AuditResult.newBuilder();
                        auditResult = builder.setLevel(RuleConstant.WARN).setMessage(RuleConstant.NOT_SUPPORT_SQL)
                                .build();
                        auditResults.addResults(auditResult);
                        auditResponse.addAuditResults(auditResults);
                        continue;
                    }
                    // 解析sql获取sql的解析类型及sql类型，不能解析的提示：不支持的SQL
                    SqlParserResult sqlParserResult = getSqlParserResult(auditResponse, auditResults, sql);
                    if (sqlParserResult == null) {
                        continue;
                    }

                    // 校验基础对象(schema、table、索引)
                    ContextResponse contextResponse = ValidateBasicObject.validateBasicObject(sessionId, sql);
                    if (contextResponse.getCode() == 0 && StringUtils.isNotEmpty(contextResponse.getMessage())) {
                        AuditResult auditResult = AuditResult.newBuilder().setLevel(RuleConstant.WARN)
                                .setMessage(contextResponse.getMessage()).build();
                        auditResults.addResults(auditResult);
                    }

                    // 遍历匹配所有规则
                    for (AbstractRuleHandler rule : rules) {
                        log.info(String.format("Audit规则：[%s][%s]开始;", rule.getName(), rule.getDesc()));
                        rule.setConnection(connection);
                        rule.setSessionId(sessionId);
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
                        handleRule(sqls, auditResults, sql, rule);
                    }
                    auditResponse.addAuditResults(auditResults);
                    // 处理上下文
                    SqlContext.handleSqlContext(sessionId, sql);
                }
            } catch (Throwable e) {
                System.err.println("audit method error:" + ExceptionUtils.getFullStackTrace(e));
                responseObserver.onError(Status.INTERNAL.withDescription(ExceptionUtils.getFullStackTrace(e))
                        .asException());
                return;
            }
            responseObserver.onNext(auditResponse.build());
            responseObserver.onCompleted();
        }

        @Override
        public void genRollbackSQL(GenRollbackSQLRequest request, StreamObserver<GenRollbackSQLResponse> response) {
            String sessionId = request.getSession().getId();
            GenRollbackSQLResponse.Builder resp = GenRollbackSQLResponse.newBuilder();
            RollbackSQL.Builder rollbackSqlBuilder = RollbackSQL.newBuilder();
            try {
                Connection connection = getConnection(sessionId);
                String sql = StringUtils.trim(request.getSql().getQuery());
                resp.setSql(RollbackSQL.newBuilder()
                        .setQuery(new GenRollbackSql(connection,sessionId).getRollbackSql(sql)));
                // 处理上下文
                SqlContext.handleSqlContext(sessionId, sql);
            } catch (SqlNotSupportException e) {
                System.err.println("genRollbackSql method SqlNotSupportException:"
                        + ExceptionUtils.getFullStackTrace(e));
                rollbackSqlBuilder.setMessage(e.getMessage());
                resp.setSql(rollbackSqlBuilder);
            } catch (Throwable e) {
                System.err.println("genRollbackSql method error:" + ExceptionUtils.getFullStackTrace(e));
                if (e instanceof ParserException) {
                    rollbackSqlBuilder.setMessage(RuleConstant.NOT_SUPPORT_SQL);
                } else {
                    rollbackSqlBuilder.setMessage("");
                }
                resp.setSql(rollbackSqlBuilder);
            }
            response.onNext(resp.build());
            response.onCompleted();
        }

        /***
         * 获取当前sql解析结果
         * @param auditResponse 校验响应
         * @param auditResults 校验结果
         * @param sql sql语句
         * @return 校验结果
         */
        private static SqlParserResult getSqlParserResult(AuditResponse.Builder auditResponse,
                                                          AuditResults.Builder auditResults, String sql) {
            AuditResult.Builder builder;
            AuditResult auditResult;
            SqlParserResult sqlParserResult = SqlParserUtil.parserSqlResult(sql, null);
            if (sqlParserResult == null || sqlParserResult.getParserTypeEnum().compareTo(ParserTypeEnum.UNKNOWN) == 0
                    || sqlParserResult.getSqlTypeEnum().compareTo(SqlTypeEnum.UNKNOWN) == 0) {
                builder = AuditResult.newBuilder();
                auditResult = builder.setLevel(RuleConstant.WARN).setMessage(RuleConstant.NOT_SUPPORT_SQL).build();
                auditResults.addResults(auditResult);
                auditResponse.addAuditResults(auditResults);
                return null;
            }
            return sqlParserResult;
        }

        /***
         * 有解析器解析成功类型处理
         * @param sql sql语句
         * @param sqlParserResult sql解析结果
         * @param rule 规则
         * @return 是否有解析类型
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
                    return !isMatch;
                }
            }
            return false;
        }

        /***
         * 处理规则
         * @param sqls sql列表
         * @param auditResults 校验结果
         * @param sql sql语句
         * @param rule 规则
         * @return true:已经写到响应中;false:未写到响应中
         */
        private static void handleRule(List<String> sqls, AuditResults.Builder auditResults,
                                       String sql, AbstractRuleHandler rule) {
            // 遍历匹配所有规则
            AuditResult auditResult;
            try {
                // 规则校验
                Response response = rule.handle(sql, sqls);
                if (StringUtils.isNotEmpty(response.getLevel())) {
                    auditResult = AuditResult.newBuilder().setLevel(response.getLevel())
                            .setMessage(response.getMessage()).setRuleName(rule.getName()).build();
                    auditResults.addResults(auditResult);
                }
            } catch (Throwable e) {
                String errMsg = String.format("Audit规则异常：[%s][%s]执行错误;%s",
                        rule.getName(),
                        rule.getDesc(),
                        ExceptionUtils.getFullStackTrace(e));
                System.err.println(errMsg);
                auditResult = AuditResult.newBuilder().setLevel(rule.getLevel())
                        .setMessage(rule.getDesc())
                        .setRuleName(rule.getName())
                        .setExecutionFailed(true)
                        .setErrorInfo(errMsg).build();
                auditResults.addResults(auditResult);

            }
            log.info(String.format("Audit规则：[%s][%s]结束;", rule.getName(), rule.getDesc()));
        }

        @Override
        public void ping(PingRequest request, StreamObserver<Empty> responseObserver) {
            String sessionId = request.getSession().getId();
            if (StringUtils.isEmpty(sessionId)) {
                responseObserver.onError(Status.INTERNAL.withDescription("sessionId is null").asException());
                responseObserver.onCompleted();
                return;
            }
            try {
                PluginCache ruleCache = sessionMap.get(sessionId);
                if (ruleCache == null) {
                    throw new RuntimeException("ruleCache is null");
                }
                if (ruleCache.getDsn() == null) {
                    throw new RuntimeException("dsn is null");
                }
                if (ruleCache.getConn() == null) {
                    throw new RuntimeException("connection is null");
                }
                boolean isConnClosed = ruleCache.getConn().isClosed();
                if (isConnClosed) {
                    throw new RuntimeException("failed to ping");
                }
            } catch (Throwable e) {
                System.err.println("ping method exception:" + ExceptionUtils.getFullStackTrace(e));
                responseObserver.onError(Status.INTERNAL.withDescription(ExceptionUtils.getFullStackTrace(e))
                        .asException());
                return;
            }
            responseObserver.onNext(Empty.newBuilder().build());
            responseObserver.onCompleted();
        }

        @Override
        public void exec(ExecRequest request, StreamObserver<ExecResponse> responseObserver) {
            CallableStatement callableStatement = null;
            PreparedStatement preparedStatement = null;
            ResultSet resultSet = null;
            ExecResponse.Builder resp = ExecResponse.newBuilder();
            String sessionId = request.getSession().getId();
            try {
                ExecResult.Builder execResult = ExecResult.newBuilder();
                Connection connection = getConnection(sessionId);
                // 兜底：如果 init 阶段未成功缓存 application handle，在 exec 执行前再次尝试
                PluginCache pluginCache = sessionMap.get(sessionId);
                if (pluginCache != null && connection != null
                        && pluginCache.getApplicationHandle() <= 0) {
                    System.err.println("[DB2-PLUGIN] exec: application handle not cached during init,"
                        + " attempting fallback caching before SQL execution");
                    cacheApplicationHandle(pluginCache, connection, "exec-fallback");
                }
                String sql = request.getSql().getQuery().trim();
                // sql末尾分号要去掉，否则connection.prepareStatement()方法报错
                if (sql.charAt(sql.length() - 1) == RuleConstant.SINGLE_SEMICOLON) {
                    sql = sql.substring(0, sql.length() - 1);
                }
                Map<String, Integer> resultMap = null;
                // 调用jdbc方法解析
                resultMap = jdbcHandleSql(sql, connection, callableStatement, preparedStatement, resultSet);
                execResult.setLastInsertId(resultMap.get(RuleConstant.ROW));
                execResult.setRowsAffected(resultMap.get(RuleConstant.ROWS_AFFECTED));
                resp.setResult(execResult);
            } catch (Throwable e) {
                System.err.println("exec method exception:" + ExceptionUtils.getFullStackTrace(e));
                responseObserver.onError(Status.INTERNAL.withDescription(ExceptionUtils.getFullStackTrace(e))
                        .asException());
                return;
            } finally {
                closeResultSet(resultSet);
                closeStatement(preparedStatement);
                closeStatement(callableStatement);
            }
            responseObserver.onNext(resp.build());
            responseObserver.onCompleted();
        }

        @Override
        public void tx(TxRequest request, StreamObserver<TxResponse> responseObserver) {
            TxResponse.Builder txResp = TxResponse.newBuilder();
            String sessionId = request.getSession().getId();
            Connection connection = null;
            CallableStatement callableStatement = null;
            PreparedStatement preparedStatement = null;
            ResultSet resultSet = null;
            try {
                connection = getConnection(sessionId);
                connection.setAutoCommit(false);
                String sql;
                Map<String, Integer> resultMap = null;
                for (ExecSQL execSql : request.getSqlsList()) {
                    try {
                        ExecResult.Builder execResult = ExecResult.newBuilder();
                        sql = execSql.getQuery().trim();
                        // remove ';' at the end of the sql
                        if (sql.charAt(sql.length() - 1) == RuleConstant.SINGLE_SEMICOLON) {
                            sql = sql.substring(0, sql.length() - 1);
                        }
                        // 调用jdbc方法解析
                        resultMap = jdbcHandleSql(sql, connection, callableStatement, preparedStatement, resultSet);
                        execResult.setLastInsertId(resultMap.get(RuleConstant.ROW));
                        execResult.setRowsAffected(resultMap.get(RuleConstant.ROWS_AFFECTED));
                        txResp.addResults(execResult);
                    } finally {
                        closeResultSet(resultSet);
                        closeStatement(preparedStatement);
                        closeStatement(callableStatement);
                    }
                }
                connection.commit();
            } catch (Throwable e) {
                System.err.println("tx method exception:" + ExceptionUtils.getFullStackTrace(e));
                try {
                    if (connection != null) {
                        connection.rollback();
                    }
                } catch (SQLException ex) {
                    System.err.println("tx method rollback exception:" + ExceptionUtils.getFullStackTrace(e));
                    responseObserver.onError(Status.INTERNAL.withDescription(ExceptionUtils.getFullStackTrace(ex))
                            .asException());
                    return;
                }
                responseObserver.onError(Status.INTERNAL.withDescription(ExceptionUtils.getFullStackTrace(e))
                        .asException());
                return;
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
                String sql = querySql.getQuery().trim();
                // remove ';' at the end of the sql
                if (sql.charAt(sql.length() - 1) == RuleConstant.SINGLE_SEMICOLON) {
                    sql = sql.substring(0, sql.length() - 1);
                }
                statement = connection.prepareStatement(sql);
                // 查看超时时间，单位：秒
                statement.setQueryTimeout(conf.getTimeoutSecond());
                resultSet = statement.executeQuery();
                QueryResultRow.Builder queryResultRow;
                // 获取列定义及描述信息
                List<Param> paramList = new ArrayList<>();
                ResultSetMetaData metaData = resultSet.getMetaData();
                int columnCount = metaData.getColumnCount();
                for (int i = 1; i <= columnCount; i++) {
                    String columnName = metaData.getColumnName(i);
                    String columnLabel = metaData.getColumnLabel(i);
                    String columnType = metaData.getColumnTypeName(i);
                    Param.Builder param = Param.newBuilder();
                    param.setKey(columnName);
                    param.setDesc(columnLabel);
                    param.setType(columnType);
                    if (paramList.stream().noneMatch(q -> q.getKey().equals(columnName))) {
                        paramList.add(param.build());
                    }
                }
                // 获取列数据
                while (resultSet.next()) {
                    List<QueryResultValue> list = new ArrayList<>();
                    queryResultRow = QueryResultRow.newBuilder();
                    Object[] row = new Object[resultSet.getMetaData().getColumnCount()];
                    for (int i = 0; i < row.length; i++) {
                        String columnTypeName = resultSet.getMetaData().getColumnTypeName(i + 1).toUpperCase();
                        switch (columnTypeName) {
                            case "CLOB":
                            case "DBCLOB":
                                String clobValue = getClobValue(resultSet, i);
                                list.add(QueryResultValue.newBuilder().setValue(clobValue).build());
                                break;
                            case "BLOB":
                                list.add(QueryResultValue.newBuilder()
                                        .setValue(getBlobValue(resultSet, i)).build());
                                break;
                            case "BOOLEAN":
                                row[i] = resultSet.getBoolean(i + 1);
                                list.add(QueryResultValue.newBuilder()
                                        .setValue(row[i] != null ? row[i].toString() : "false").build());
                                break;
                            default:
                                row[i] = resultSet.getObject(i + 1);
                                list.add(QueryResultValue.newBuilder()
                                        .setValue(row[i] != null ? row[i].toString() : "").build());
                                break;
                        }
                    }
                    queryResultRow.addAllValues(list);
                    response.addRows(queryResultRow.build());
                }
                response.addAllColumn(paramList);
                responseObserver.onNext(response.build());
                responseObserver.onCompleted();
            } catch (Throwable e) {
                System.err.println("query method exception:" + ExceptionUtils.getFullStackTrace(e));
                responseObserver.onError(Status.INTERNAL.withDescription(ExceptionUtils.getFullStackTrace(e))
                        .asException());
                return;
            } finally {
                closeResultSet(resultSet);
                closeStatement(statement);
            }
        }

        /**
         * jdbc处理sql
         *
         * @param sql               sql语句
         * @param connection        数据库连接
         * @param callableStatement 存储过程statement
         * @param preparedStatement 预编译的statement
         * @param resultSet         结果集
         * @return Map，key为：row和rowsAffected；value为：对应的值
         * @throws Throwable
         */
        private static Map<String, Integer> jdbcHandleSql(String sql, Connection connection,
                                                          CallableStatement callableStatement,
                                                          PreparedStatement preparedStatement,
                                                          ResultSet resultSet) throws Throwable {
            Map<String, Integer> resultMap = new HashMap<>(2);
            int row = 0;
            int rowsAffected = 0;
            JdbcSqlTypeEnum jdbcSqlTypeEnum = null;
            // druid解析异常，就执行jdbc的executeUpdate()方法
            try {
                jdbcSqlTypeEnum = SqlParserUtil.getJdbcSqlType(sql);
            } catch (ParserException e) {
                try {
                    preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                    preparedStatement.executeUpdate();
                    ResultSet rs = preparedStatement.getGeneratedKeys();
                    if (rs.next()) {
                        row = rs.getInt(1);
                    }
                    rowsAffected = preparedStatement.getUpdateCount();
                    resultMap.put(RuleConstant.ROW, row);
                    resultMap.put(RuleConstant.ROWS_AFFECTED, rowsAffected);
                    return resultMap;
                } catch (Throwable ex) {
                    throw ex;
                }
            }
            // druid解析正常，就分类进行解析
            switch (jdbcSqlTypeEnum) {
                case SELECT:
                    try {
                        preparedStatement = connection.prepareStatement(sql,
                                ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_READ_ONLY);
                        resultSet = preparedStatement.executeQuery();
                        if (resultSet.next()) {
                            row = resultSet.getRow();
                            rowsAffected = resultSet.last() ? resultSet.getRow() : 0;
                        }
                    } catch (SQLException e) {
                        preparedStatement = connection.prepareStatement(sql);
                        preparedStatement.executeQuery();
                    }
                    resultMap.put(RuleConstant.ROW, row);
                    resultMap.put(RuleConstant.ROWS_AFFECTED, rowsAffected);
                    break;
                case CALLSTOREDPROCEDURE:
                    callableStatement = connection.prepareCall(sql);
                    callableStatement.execute();
                    rowsAffected = callableStatement.getUpdateCount();
                    resultMap.put(RuleConstant.ROW, row);
                    resultMap.put(RuleConstant.ROWS_AFFECTED, rowsAffected);
                    break;
                default:
                    preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                    preparedStatement.executeUpdate();
                    ResultSet rs = preparedStatement.getGeneratedKeys();
                    if (rs.next()) {
                        row = rs.getInt(1);
                    }
                    rowsAffected = preparedStatement.getUpdateCount();
                    resultMap.put(RuleConstant.ROW, row);
                    resultMap.put(RuleConstant.ROWS_AFFECTED, rowsAffected);
                    break;
            }
            return resultMap;
        }

        private static String getBlobValue(ResultSet resultSet, int i) throws SQLException, IOException {
            String result;
            InputStream is = null;
            ByteArrayOutputStream byteArrayOutputStream = null;
            try {
                Blob blob = resultSet.getBlob(i + 1);
                is = blob.getBinaryStream();
                byteArrayOutputStream = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                int len;
                while ((len = is.read(buffer)) != -1) {
                    byteArrayOutputStream.write(buffer, 0, len);
                }
                result = byteArrayOutputStream.toString("UTF-8");
                result = StringUtils.isNotEmpty(result) ? result : "";
            } finally {
                if (byteArrayOutputStream != null) {
                    byteArrayOutputStream.close();
                }
                if (is != null) {
                    is.close();
                }
            }
            return result;
        }

        private static String getClobValue(ResultSet resultSet, int i) throws SQLException, IOException {
            // 获取Clob对象
            Clob clob = resultSet.getClob(i + 1);
            // 从Clob对象获取字符流并转换为字符串
            BufferedReader reader = new BufferedReader(clob.getCharacterStream());
            StringBuilder clobValue = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                clobValue.append(line).append(RuleConstant.NEW_LINE_KEY);
            }
            return clobValue.toString();
        }

        @Override
        public void getDatabases(GetDatabasesRequest request, StreamObserver<GetDatabasesResponse> responseObserver) {
            ArrayList<Database> databases = new ArrayList<>();
            String sessionId = request.getSession().getId();
            Statement statement = null;
            ResultSet resultSet = null;
            try {
                Connection connection = getConnection(sessionId);
                statement = connection.createStatement();
                resultSet = statement.executeQuery("SELECT NAME FROM SYSIBM.SYSSCHEMATA " +
                        "WHERE NAME NOT LIKE 'SYS%' AND NAME NOT LIKE 'SYSC%' " +
                        "AND NAME NOT IN('NULLID','SQLJ')");
                Database.Builder database;
                while (resultSet.next()) {
                    String schemaName = resultSet.getString("NAME");
                    database = Database.newBuilder();
                    database.setName(schemaName.trim());
                    databases.add(database.build());
                }
            } catch (Throwable e) {
                System.err.println("getDatabases method exception:" + ExceptionUtils.getFullStackTrace(e));
                responseObserver.onError(Status.INTERNAL.withDescription(ExceptionUtils.getFullStackTrace(e))
                        .asException());
                return;
            } finally {
                closeResultSet(resultSet);
                closeStatement(statement);
            }
            GetDatabasesResponse.Builder resp = GetDatabasesResponse.newBuilder();
            resp.addAllDatabases(databases);
            responseObserver.onNext(resp.build());
            responseObserver.onCompleted();
        }

        /***
         * 获取SQL的执行计划，用于SQLE的SQL分析功能
         * @param request 请求
         * @param responseObserver 响应
         */
        @Override
        public void explain(ExplainRequest request, StreamObserver<ExplainResponse> responseObserver) {
            ExplainResponse.Builder response = ExplainResponse.newBuilder();
            try {
                // 从请求中获取Session信息和SQL语句
                Session session = request.getSession();
                Connection connection = getConnection(session.getId());
                String sql = request.getSql().getQuery().trim();
                if (StringUtils.isEmpty(sql)) {
                    responseObserver.onError(Status.INVALID_ARGUMENT.withDescription(RuleConstant.GRPC_ERR_SQL_EMPTY)
                            .asException());
                    return;
                }
                // TODO: Java gRPC 库无法定义返回的 status code. 导致无法实现SQLE侧自定义的错误码.
                //  因此，这里临时的处理方式是返回空值.
                SqlParserResult ps = SqlParserUtil.parserSqlResult(sql, ParserTypeEnum.ANTLR);
                if (ps == null || ps.getSqlTypeEnum().compareTo(SqlTypeEnum.DML) != 0) {
                    // return empty.
                    response.setClassicResult(ExplainClassicResult.newBuilder().setData(TabularData.newBuilder()));
                    responseObserver.onNext(response.build());
                    responseObserver.onCompleted();
                    return;
                }
                // remove ';' at the end of the sqlStr
                sql = StringUtils.removeEnd(sql, RuleConstant.SEMICOLON);

                List<ExplainRecord> records = Db2Util.getExplainRecords(session.getId(), sql);
                String operator = "operator";
                String name = "name";
                String id = "id";
                String estCardinality = "est_cardinality";
                String totalCost = "total_cost";

                TabularData.Builder tabularData = TabularData.newBuilder();
                // build head
                tabularData.addColumns(TabularDataHead.newBuilder().setName(operator).setDesc("Operator"));
                tabularData.addColumns(TabularDataHead.newBuilder().setName(name).setDesc("Name"));
                tabularData.addColumns(TabularDataHead.newBuilder().setName(id).setDesc("Id"));
                tabularData.addColumns(TabularDataHead.newBuilder().setName(estCardinality).setDesc("Est. Cardinality"));
                tabularData.addColumns(TabularDataHead.newBuilder().setName(totalCost).setDesc("Total Cost"));

                for (ExplainRecord r : records) {
                    TabularDataRows.Builder rows = TabularDataRows.newBuilder();
                    rows.addItems(r.operator != null ? r.operator : "");
                    rows.addItems(r.name != null ? r.name : "");
                    rows.addItems(r.id != null ? r.id : "");
                    rows.addItems(r.estCardinality != null ? r.estCardinality : "");
                    rows.addItems(r.totalCost != null ? r.totalCost : "");
                    tabularData.addRows(rows);
                }

                response.setClassicResult(ExplainClassicResult.newBuilder().setData(tabularData));
                responseObserver.onNext(response.build());
                responseObserver.onCompleted();
            } catch (Throwable e) {
                System.err.println("explain method exception:" + ExceptionUtils.getFullStackTrace(e));
                responseObserver.onError(Status.INTERNAL.withDescription(RuleConstant.GRPC_ERR_SQL_ERROR).asException());
                return;
            }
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
                ColumnsInfo columnInfo = Db2Util.getColumnInfo(connection, table.getSchema(), table.getName());
                tableMeta.setColumnsInfo(columnInfo);

                // 获取表的所有索引信息
                IndexesInfo indexesInfo = Db2Util.getIndexesInfo(connection, table.getSchema(), table.getName());
                tableMeta.setIndexesInfo(indexesInfo);

                // 获取建表语句
                String tableDdl = Db2Util.getSqlDdl(connection, table.getSchema(), table.getName());
                tableMeta.setCreateTableSQL(tableDdl);

                response.setTableMeta(tableMeta.build());
                responseObserver.onNext(response.build());
                responseObserver.onCompleted();
            } catch (Throwable e) {
                System.err.println("getTableMeta method exception:" + ExceptionUtils.getFullStackTrace(e));
                responseObserver.onError(Status.INTERNAL.withDescription(RuleConstant.GRPC_ERR_SQL_ERROR).asException());
                return;
            }
        }

        /***
         * 提取SQL操作的表，用于SQLE的SQL分析功能
         * @param request 请求
         * @param responseObserver 响应
         */
        @Override
        public void extractTableFromSQL(ExtractTableFromSQLRequest request,
                                        StreamObserver<ExtractTableFromSQLResponse> responseObserver) {
            ExtractTableFromSQLResponse.Builder response = ExtractTableFromSQLResponse.newBuilder();
            String sql = request.getSql().getQuery().trim();
            if (StringUtils.isEmpty(sql)) {
                responseObserver.onError(Status.INVALID_ARGUMENT.withDescription(RuleConstant.GRPC_ERR_SQL_EMPTY)
                        .asException());
                return;
            }
            try {
                Session session = request.getSession();
                Connection connection = getConnection(session.getId());
                if (connection == null) {
                    responseObserver.onError(Status.INVALID_ARGUMENT.withDescription(RuleConstant.GRPC_ERR_DSN_EMPTY)
                            .asException());
                    return;
                }

                String currentSchema = "";
                PluginCache pluginCache = sessionMap.get(request.getSession().getId());
                if (pluginCache != null) {
                    currentSchema = pluginCache.getCurrentSchema();
                }
                List<Table> tables = Db2Util.extractTableFromSQL(sql, currentSchema);
                response.addAllTables(tables);
                responseObserver.onNext(response.build());
                responseObserver.onCompleted();
            } catch (Throwable e) {
                System.err.println("extractTableFromSQL method exception:" + ExceptionUtils.getFullStackTrace(e));
                responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asException());
                return;
            }
        }

        /***
         *  预测SQL影响行数，用于SQLE的SQL分析功能
         * @param request 请求
         * @param responseObserver 响应
         */
        @Override
        public void estimateSQLAffectRows(EstimateSQLAffectRowsRequest request,
                                          StreamObserver<EstimateSQLAffectRowsResponse> responseObserver) {
            EstimateSQLAffectRowsResponse.Builder response = EstimateSQLAffectRowsResponse.newBuilder();
            String sql = request.getSql().getQuery().trim();
            if (StringUtils.isEmpty(sql)) {
                responseObserver.onError(Status.INVALID_ARGUMENT.withDescription(RuleConstant.GRPC_ERR_SQL_EMPTY)
                        .asException());
                return;
            }
            try {
                Session session = request.getSession();
                Connection connection = getConnection(session.getId());
                if (connection == null) {
                    responseObserver.onError(Status.INVALID_ARGUMENT.withDescription(RuleConstant.GRPC_ERR_DSN_EMPTY)
                            .asException());
                    return;
                }
                Integer num = Db2Util.estimateSqlAffectRows(connection, sql);
                response.setCount(num);
                responseObserver.onNext(response.build());
                responseObserver.onCompleted();
            } catch (SqlNotSupportException e) {
                System.err.println("estimateSQLAffectRows method SqlNotSupportException:"
                        + ExceptionUtils.getFullStackTrace(e));
                response.setErrMessage(e.getMessage());
                responseObserver.onNext(response.build());
                responseObserver.onCompleted();
                return;
            } catch (Throwable e) {
                System.err.println("estimateSQLAffectRows method exception:" + ExceptionUtils.getFullStackTrace(e));
                responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asException());
                return;
            }
        }

        /**
         * 查询并缓存当前连接的 APPLICATION_HANDLE，供 killProcess 使用。
         * 优先使用 MON_GET_APPLICATION_HANDLE()（DB2 9.7+），
         * 回退到 APPLICATION_HANDLE()（DB2 11.5 FP5+）。
         * 使用列索引 getLong(1) 避免 DB2 JDBC 驱动列别名大小写问题。
         *
         * @param pluginCache 要写入 handle 的缓存对象
         * @param conn        当前活跃的 JDBC 连接
         * @param caller      调用来源标识（"init" 或 "exec"），用于日志区分
         */
        private static void cacheApplicationHandle(PluginCache pluginCache, Connection conn, String caller) {
            // 按兼容性从高到低尝试两种获取方式
            String[] queries = {
                "VALUES MON_GET_APPLICATION_HANDLE()",
                "SELECT APPLICATION_HANDLE() FROM SYSIBM.SYSDUMMY1"
            };
            for (String query : queries) {
                PreparedStatement handleStmt = null;
                ResultSet handleRs = null;
                try {
                    handleStmt = conn.prepareStatement(query);
                    handleRs = handleStmt.executeQuery();
                    if (handleRs.next()) {
                        long handle = handleRs.getLong(1);
                        pluginCache.setApplicationHandle(handle);
                        System.err.println("[DB2-PLUGIN] " + caller
                            + ": cached application handle = " + handle
                            + " (via: " + query + ")");
                        return; // 成功，直接返回
                    } else {
                        System.err.println("[DB2-PLUGIN] " + caller
                            + ": query returned no rows: " + query);
                    }
                } catch (Throwable e) {
                    System.err.println("[DB2-PLUGIN] " + caller
                        + ": query failed (" + query + "): " + e.getMessage());
                } finally {
                    if (handleRs != null) { try { handleRs.close(); } catch (SQLException ignored) {} }
                    if (handleStmt != null) { try { handleStmt.close(); } catch (SQLException ignored) {} }
                }
            }
            System.err.println("[DB2-PLUGIN] " + caller
                + ": all methods to get application handle failed");
        }

        @Override
        public void killProcess(KillProcessRequest request, StreamObserver<KillProcessResponse> responseObserver) {
            KillProcessResponse.Builder resp = KillProcessResponse.newBuilder();
            String sessionId = request.getSession().getId();
            Connection killConn = null;
            PreparedStatement killStmt = null;

            try {
                PluginCache pluginCache = sessionMap.get(sessionId);
                if (pluginCache == null || pluginCache.getDsn() == null) {
                    responseObserver.onError(Status.INTERNAL
                        .withDescription("session not found or DSN is null").asException());
                    return;
                }

                // 1. 使用 init/exec 阶段缓存的 application handle（避免查询被阻塞的连接）
                long appHandle = pluginCache.getApplicationHandle();
                if (appHandle <= 0) {
                    System.err.println("[DB2-PLUGIN] killProcess: handle not cached (value="
                        + appHandle + "), session=" + sessionId
                        + ", sessionMap keys=" + sessionMap.keySet());
                    responseObserver.onError(Status.INTERNAL
                        .withDescription("application handle not available (value="
                            + appHandle + "). Check plugin stderr logs for caching diagnostics.")
                        .asException());
                    return;
                }

                System.err.println("[DB2-PLUGIN] killProcess: forcing application handle " + appHandle
                    + " for session " + sessionId);

                // 2. 创建新的独立连接执行 FORCE APPLICATION
                killConn = Db2Util.newConn(pluginCache.getDsn());
                killStmt = killConn.prepareStatement(
                    "CALL SYSPROC.ADMIN_CMD('FORCE APPLICATION (" + appHandle + ")')");
                killStmt.execute();

                System.err.println("[DB2-PLUGIN] killProcess: FORCE APPLICATION completed successfully"
                    + " for handle " + appHandle);

            } catch (Throwable e) {
                System.err.println("[DB2-PLUGIN] killProcess method exception:" + ExceptionUtils.getFullStackTrace(e));
                responseObserver.onError(Status.UNAVAILABLE.withDescription(e.getMessage()).asException());
                return;
            } finally {
                closeStatement(killStmt);
                if (killConn != null) {
                    try { killConn.close(); } catch (SQLException ignored) {}
                }
            }
            responseObserver.onNext(resp.build());
            responseObserver.onCompleted();
        }

        static class Dsn {
            String host;
            String port;
            String user;
            String password;
            // DatabaseName is the default database to connect.
            String databaseName;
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
        public void streamStdio(com.google.protobuf.Empty request,
                                StreamObserver<plugin.GrpcStdio.StdioData> responseObserver) {
            GrpcStdio.StdioData.Builder stdioData = GrpcStdio.StdioData.newBuilder();
            stdioData.setChannel(GrpcStdio.StdioData.Channel.STDOUT);
            stdioData.setData(ByteString.copyFrom("streamStdio return successfully".getBytes(StandardCharsets.UTF_8)));
            responseObserver.onNext(stdioData.build());
            responseObserver.onCompleted();
        }
    }
}
