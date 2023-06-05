package com.actiontech.db2plugin.context;

import com.actiontech.db2plugin.bean.ExplainRecord;
import com.actiontech.db2plugin.bean.context.*;
import com.actiontech.db2plugin.util.Db2Util;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;

import java.sql.Connection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 上下文类
 *
 * @author zhsy
 * @Date 2023-06-01
 */
@Data
public class Context {
    /**
     * 数据库连接
     */
    private AtomicReference<Connection> connection = new AtomicReference<>();

    /**
     * 当前schema
     */
    private AtomicReference<String> currentSchema = new AtomicReference<>("");

    /**
     * schema数组,key=schema,value=SchemaInfo
     */
    private Map<String, SchemaInfo> schemas = new ConcurrentHashMap<>(100);

    /**
     * schema是否装载，true:已装载；false:未装载；默认：false
     */
    private AtomicReference<Boolean> schemaHasLoad = new AtomicReference<>(Boolean.FALSE);

    /**
     * 执行计划,key=sql,value=执行计划列表
     */
    private Map<String, List<ExplainRecord>> explainPlans = new ConcurrentHashMap<>(100);

    /**
     * 禁止使用默认构造器创建context
     */
    private Context() {

    }

    /**
     * 初始化上下文数据
     *
     * @param connection 数据库连接
     * @return 上下文
     */
    public static synchronized Context init(Connection connection) throws Throwable {
        Context context = new Context();
        context.getConnection().set(connection);
        context.getCurrentSchema().set(connection.getSchema());
        fillContextData(context);
        return context;
    }

    /**
     * schema是否存在
     *
     * @param schema schema名
     * @return true:存在;false:不存在
     */
    public Boolean isExistSchema(String schema) {
        Boolean flag = Boolean.FALSE;
        try {
            if (schemas.isEmpty()) {
                fillContextData(this);
            }

            if (schemas.isEmpty()) {
                return Boolean.FALSE;
            }

            if (schemas.containsKey(schema.trim().toUpperCase())) {
                flag = Boolean.TRUE;
            }
        } catch (Throwable e) {
            return Boolean.FALSE;
        }
        return flag;
    }

    /**
     * table是否存在
     *
     * @param owner     属主
     * @param tableName 表名
     * @return true:存在;false:不存在
     */
    public Boolean isExistTable(String owner, String tableName) {
        Boolean flag = Boolean.FALSE;
        try {
            if (!isExistSchema(owner)) {
                return Boolean.FALSE;
            }

            List<TableInfo> tableInfoList = schemas.get(owner.trim().toUpperCase()).getTableInfoList();
            if (CollectionUtils.isEmpty(tableInfoList)) {
                return Boolean.FALSE;
            }

            boolean isTrue = tableInfoList.stream().anyMatch(q -> q.getTableName().equalsIgnoreCase(tableName));
            if (isTrue) {
                flag = Boolean.TRUE;
            }
        } catch (Throwable e) {
            return Boolean.FALSE;
        }
        return flag;
    }

    /**
     * 列是否存在
     *
     * @param owner      属主
     * @param tableName  表名
     * @param columnName 列名
     * @return true:存在;false:不存在
     */
    public Boolean isExistColumn(String owner, String tableName, String columnName) {
        Boolean flag = Boolean.FALSE;
        try {
            if (!isExistTable(owner, tableName)) {
                return Boolean.FALSE;
            }

            List<TableInfo> tableInfoList = schemas.get(owner.trim().toUpperCase()).getTableInfoList();
            if (CollectionUtils.isEmpty(tableInfoList)) {
                return Boolean.FALSE;
            }

            String realColumnName = columnName.trim().toUpperCase();
            boolean isTrue = tableInfoList.stream().anyMatch(q -> q.getTableName().equalsIgnoreCase(tableName)
                    && CollectionUtils.isNotEmpty(q.getColumnInfoList())
                    && q.getColumnInfoList().stream().anyMatch(qq -> qq.getColumnName().equals(realColumnName)));
            if (isTrue) {
                flag = Boolean.TRUE;
            }
        } catch (Throwable e) {
            return Boolean.FALSE;
        }
        return flag;
    }

    /**
     * index是否存在
     *
     * @param owner     属主
     * @param indexName 索引名
     * @return true:存在;false:不存在
     */
    public Boolean isExistIndex(String owner, String indexName) {
        Boolean flag = Boolean.FALSE;
        try {
            if (!isExistSchema(owner)) {
                return Boolean.FALSE;
            }

            List<IndexInfo> indexInfoList = schemas.get(owner.trim().toUpperCase()).getIndexInfoList();
            if (CollectionUtils.isEmpty(indexInfoList)) {
                return Boolean.FALSE;
            }

            boolean isTrue = indexInfoList.stream().anyMatch(q -> q.getIndexName().equalsIgnoreCase(indexName.trim()));
            if (isTrue) {
                flag = Boolean.TRUE;
            }
        } catch (Throwable e) {
            return Boolean.FALSE;
        }
        return flag;
    }

    /**
     * view是否存在
     *
     * @param owner    属主
     * @param viewName 视图名
     * @return true:存在;false:不存在
     */
    public Boolean isExistView(String owner, String viewName) {
        Boolean flag = Boolean.FALSE;
        try {
            if (!isExistSchema(owner)) {
                return Boolean.FALSE;
            }

            List<ViewInfo> viewInfoList = schemas.get(owner.trim().toUpperCase()).getViewInfoList();
            if (CollectionUtils.isEmpty(viewInfoList)) {
                return Boolean.FALSE;
            }

            boolean isTrue = viewInfoList.stream().anyMatch(q -> q.getViewName().equalsIgnoreCase(viewName.trim()));
            if (isTrue) {
                flag = Boolean.TRUE;
            }
        } catch (Throwable e) {
            return Boolean.FALSE;
        }
        return flag;
    }

    /**
     * trigger是否存在
     *
     * @param owner       属主
     * @param triggerName 触发器名
     * @return true:存在;false:不存在
     */
    public Boolean isExistTrigger(String owner, String triggerName) {
        Boolean flag = Boolean.FALSE;
        try {
            if (!isExistSchema(owner)) {
                return Boolean.FALSE;
            }

            List<TriggerInfo> triggerInfoList = schemas.get(owner.trim().toUpperCase()).getTriggerInfoList();
            if (CollectionUtils.isEmpty(triggerInfoList)) {
                return Boolean.FALSE;
            }

            boolean isTrue = triggerInfoList.stream()
                    .anyMatch(q -> q.getTriggerName().equalsIgnoreCase(triggerName.trim()));
            if (isTrue) {
                flag = Boolean.TRUE;
            }
        } catch (Throwable e) {
            return Boolean.FALSE;
        }
        return flag;
    }

    /**
     * procedure是否存在
     *
     * @param owner         属主
     * @param procedureName procedure名
     * @return true:存在;false:不存在
     */
    public Boolean isExistProcedure(String owner, String procedureName) {
        Boolean flag = Boolean.FALSE;
        try {
            if (!isExistSchema(owner)) {
                return Boolean.FALSE;
            }

            List<ProcedureInfo> procedureInfoList = schemas.get(owner.trim().toUpperCase()).getProcedureInfoList();
            if (CollectionUtils.isEmpty(procedureInfoList)) {
                return Boolean.FALSE;
            }

            boolean isTrue = procedureInfoList.stream()
                    .anyMatch(q -> q.getProcedureName().equalsIgnoreCase(procedureName.trim()));
            if (isTrue) {
                flag = Boolean.TRUE;
            }
        } catch (Throwable e) {
            return Boolean.FALSE;
        }
        return flag;
    }

    /**
     * function是否存在
     *
     * @param owner        属主
     * @param functionName function名
     * @return true:存在;false:不存在
     */
    public Boolean isExistFunction(String owner, String functionName) {
        Boolean flag = Boolean.FALSE;
        try {
            if (!isExistSchema(owner)) {
                return Boolean.FALSE;
            }

            List<FunctionInfo> functionInfoList = schemas.get(owner.trim().toUpperCase()).getFunctionInfoList();
            if (CollectionUtils.isEmpty(functionInfoList)) {
                return Boolean.FALSE;
            }

            boolean isTrue = functionInfoList.stream()
                    .anyMatch(q -> q.getFunctionName().equalsIgnoreCase(functionName.trim()));
            if (isTrue) {
                flag = Boolean.TRUE;
            }
        } catch (Throwable e) {
            return Boolean.FALSE;
        }
        return flag;
    }

    /**
     * tablespace是否存在
     *
     * @param owner          属主
     * @param tablespaceName tablespace名
     * @return true:存在;false:不存在
     */
    public Boolean isExistTablespace(String owner, String tablespaceName) {
        Boolean flag = Boolean.FALSE;
        try {
            if (!isExistSchema(owner)) {
                return Boolean.FALSE;
            }

            List<TablespaceInfo> tablespaceInfoList = schemas.get(owner.trim().toUpperCase()).getTablespaceInfoList();
            if (CollectionUtils.isEmpty(tablespaceInfoList)) {
                return Boolean.FALSE;
            }

            boolean isTrue = tablespaceInfoList.stream()
                    .anyMatch(q -> q.getTablespaceName().equalsIgnoreCase(tablespaceName.trim()));
            if (isTrue) {
                flag = Boolean.TRUE;
            }
        } catch (Throwable e) {
            return Boolean.FALSE;
        }
        return flag;
    }

    /**
     * 填充上下文数据
     *
     * @throws Throwable 异常
     */
    private static void fillContextData(Context context) throws Throwable {
        Connection connection = context.getConnection().get();
        List<String> schemaList = Db2Util.getSchemas(connection);
        if (CollectionUtils.isEmpty(schemaList)) {
            throw new RuntimeException("schema is empty");
        }
        SchemaInfo schemaInfo;
        for (String schema : schemaList) {
            schemaInfo = new SchemaInfo();
            schemaInfo.setSchemaName(schema);

            // 设置表信息
            List<String> tables = Db2Util.getTableNames(connection, schema);
            List<TableInfo> tableInfoList = new CopyOnWriteArrayList<>();
            TableInfo tableInfo;
            for (String tableName : tables) {
                tableInfo = new TableInfo();
                tableInfo.setTableName(tableName);
                tableInfo.setOwnerName(schema);
                tableInfo.setTableSize(100);
                tableInfo.setIsLoadFromDb(Boolean.TRUE);
                List<ColumnInfo> columnList = Db2Util.getColumnsByTableName(connection, schema, tableName);
                tableInfo.getColumnInfoList().addAll(columnList);
                tableInfoList.add(tableInfo);
            }

            // 设置索引
            List<IndexInfo> indexList = Db2Util.getIndexes(connection, schema);
            // 设置视图
            List<ViewInfo> viewList = Db2Util.getViews(connection, schema);
            // 设置触发器
            List<TriggerInfo> triggerList = Db2Util.getTriggers(connection, schema);
            // 设置存储过程
            List<ProcedureInfo> procedureList = Db2Util.getProcedures(connection, schema);
            // 设置函数
            List<FunctionInfo> functionList = Db2Util.getFunctions(connection, schema);
            // 设置表空间
            List<TablespaceInfo> tablespaceList = Db2Util.getTablespaces(connection, schema);

            schemaInfo.getTableInfoList().addAll(tableInfoList);
            schemaInfo.getIndexInfoList().addAll(indexList);
            schemaInfo.getViewInfoList().addAll(viewList);
            schemaInfo.getTriggerInfoList().addAll(triggerList);
            schemaInfo.getProcedureInfoList().addAll(procedureList);
            schemaInfo.getFunctionInfoList().addAll(functionList);
            schemaInfo.getTablespaceInfoList().addAll(tablespaceList);

            context.schemas.put(schema, schemaInfo);
            context.schemaHasLoad.set(Boolean.TRUE);
        }
    }

    /**
     * 获取执行计划
     * @param sql sql语句
     * @return 执行计划列表
     */
    public List<ExplainRecord> getExplainPlan(String sql) {
        return explainPlans.get(sql);
    }

}
