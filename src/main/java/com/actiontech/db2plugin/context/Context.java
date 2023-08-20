package com.actiontech.db2plugin.context;

import com.actiontech.db2plugin.util.Db2Util;
import java.sql.Connection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.exception.ExceptionUtils;

/**
 * 上下文类
 *
 * @author zhsy
 * @Date 2023-06-01
 */
@Data
@Slf4j
public class Context {
    /**
     * 数据库连接
     */
    private AtomicReference<Connection> connection;

    /**
     * 当前schema
     */
    private AtomicReference<String> currentSchema;

    /**
     * schema数组,key=schema,value=SchemaInfo
     */
    private Map<String, SchemaInfo> schemas;

    /**
     * schema是否装载，true:已装载；false:未装载；默认：false
     */
    private AtomicReference<Boolean> schemaHasLoad;

    /**
     * 禁止使用默认构造器创建context
     */
    private Context() {
        connection = new AtomicReference<>();
        currentSchema = new AtomicReference<>("");
        schemas = new ConcurrentHashMap<>(100);
        schemaHasLoad = new AtomicReference<>(Boolean.FALSE);
    }

    /**
     * 初始化上下文数据
     *
     * @param connection 数据库连接
     * @return 上下文
     */
    public static synchronized Context init(Connection connection) {
        Context context = new Context();
        try {
            if (connection == null) {
                return context;
            }
            context.getConnection().set(connection);
            if (StringUtils.isEmpty(connection.getSchema()) || StringUtils.isEmpty(connection.getSchema().trim())) {
                return context;
            }
            context.getCurrentSchema().set(connection.getSchema().trim().toUpperCase());
            fillContextData(context,null);
        } catch (Throwable e) {
            System.err.println("context init failed:" + ExceptionUtils.getFullStackTrace(e));
        }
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
                fillContextData(this, schema);
            }

            if (schemas.isEmpty()) {
                return Boolean.FALSE;
            }

            if (schemas.containsKey(schema.trim().toUpperCase())) {
                return Boolean.TRUE;
            }
            // 如果context中没有，那么去查询数据库
            fillContextData(this, schema);

            if (MapUtils.isNotEmpty(schemas) && schemas.containsKey(schema.trim().toUpperCase())) {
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
            owner = owner.trim().toUpperCase();
            String finalTableName = tableName.trim().toUpperCase();
            if (Boolean.FALSE.equals(isExistSchema(owner))) {
                return Boolean.FALSE;
            }

            List<TableInfo> tableInfoList = schemas.get(owner.trim().toUpperCase()).getTableInfoList();
            if (CollectionUtils.isEmpty(tableInfoList)) {
                List<String> tableNames = Db2Util.getTableNames(connection.get(), owner);
                TableInfo tableInfo;
                for (String tableNameTemp : tableNames) {
                    tableInfo = new TableInfo();
                    tableInfo.setTableName(tableNameTemp);
                    tableInfo.setOwnerName(owner);
                    tableInfo.setIsLoadFromDb(true);
                    tableInfoList.add(tableInfo);
                }
                schemas.get(owner).getTableInfoList().addAll(tableInfoList);
            }

            if (CollectionUtils.isEmpty(tableInfoList)) {
                return Boolean.FALSE;
            }

            List<TableInfo> currentTableList = tableInfoList.stream()
                    .filter(q -> q.getTableName().equalsIgnoreCase(finalTableName)).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(currentTableList)) {
                return Boolean.FALSE;
            }

            for (TableInfo tableInfo : currentTableList) {
                if (CollectionUtils.isEmpty(tableInfo.getColumnInfoList())) {
                    List<ColumnInfo> columnsByTableName
                            = Db2Util.getColumnsByTableName(connection.get(), owner, tableInfo.getTableName());
                    tableInfo.setColumnInfoList(columnsByTableName);
                    tableInfoList.stream()
                            .filter(q -> q.getTableName().equalsIgnoreCase(finalTableName))
                            .findFirst()
                            .ifPresent(tableInfoList::remove);
                    tableInfoList.add(tableInfo);
                }
            }
            schemas.get(owner).setTableInfoList(tableInfoList);

            boolean isTrue = tableInfoList.stream().anyMatch(q -> q.getTableName().equalsIgnoreCase(finalTableName));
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
            owner = owner.trim().toUpperCase();
            String finalTableName = tableName.trim().toUpperCase();
            String finalColumnName = columnName.trim().toUpperCase();
            if (!isExistTable(owner, finalTableName)) {
                return Boolean.FALSE;
            }

            List<TableInfo> tableInfoList = schemas.get(owner).getTableInfoList();
            if (CollectionUtils.isEmpty(tableInfoList)) {
                return Boolean.FALSE;
            }

            boolean isTrue = tableInfoList.stream().anyMatch(q -> q.getTableName().equalsIgnoreCase(finalTableName)
                    && CollectionUtils.isNotEmpty(q.getColumnInfoList())
                    && q.getColumnInfoList().stream().anyMatch(qq -> qq.getColumnName().equals(finalColumnName)));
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
    public Boolean isExistIndex(String owner, String tableName, String indexName) {
        Boolean flag = Boolean.FALSE;
        try {
            if (StringUtils.isEmpty(tableName.trim())) {
                // 先从缓存获取表名
                List<IndexInfo> indexInfoList = schemas.get(owner).getIndexInfoList();
                if (CollectionUtils.isNotEmpty(indexInfoList)) {
                    List<IndexInfo> indexList = indexInfoList.stream()
                            .filter(q -> q.getIndexName().equalsIgnoreCase(indexName)).collect(Collectors.toList());
                    if (CollectionUtils.isNotEmpty(indexList)) {
                        tableName = indexList.get(0).getTableName();
                    }
                }
                if (StringUtils.isEmpty(tableName.trim())) {
                    tableName = Db2Util.getTableNameByIndexName(connection.get(), owner, indexName);
                }
            }

            if (StringUtils.isEmpty(tableName.trim()) || !isExistTable(owner, tableName.trim().toUpperCase())) {
                return Boolean.FALSE;
            }
            tableName = tableName.trim().toUpperCase();

            List<IndexInfo> indexInfoList = schemas.get(owner.trim().toUpperCase()).getIndexInfoList();
            if (CollectionUtils.isEmpty(indexInfoList)) {
                // 查询数据库并将结果写入context
                indexInfoList = Db2Util.getIndexes(connection.get(), owner, tableName);
                schemas.get(owner).getIndexInfoList().addAll(indexInfoList);
            }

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
     * 添加schema
     *
     * @param schema     schema名
     * @param schemaInfo schemaInfo对象
     * @return true:添加成功;false:添加失败
     */
    public ContextResponse addSchema(String schema, SchemaInfo schemaInfo) {
        ContextResponse contextResponse = new ContextResponse(1, "The schema add successfully");
        if (isExistSchema(schema)) {
            contextResponse.setCode(0);
            contextResponse.setMessage("The schema already exists");
            return contextResponse;
        }
        schemaInfo.setIsLoadFromDb(false);
        schemas.put(schema, schemaInfo);
        return contextResponse;
    }

    /**
     * 删除schema
     *
     * @param schema schema名
     * @return true:删除成功;false:删除失败
     */
    public ContextResponse deleteSchema(String schema) {
        ContextResponse contextResponse = new ContextResponse(1, "The schema delete successfully");
        if (!isExistSchema(schema)) {
            contextResponse.setCode(0);
            contextResponse.setMessage("The schema does not exist");
            return contextResponse;
        }
        schemas.remove(schema);
        return contextResponse;
    }

    /**
     * 添加table
     *
     * @param schema    schema名
     * @param tableInfo 表对象
     * @return true:添加成功;false:添加失败
     */
    public ContextResponse addTable(String schema, TableInfo tableInfo) {
        ContextResponse contextResponse = new ContextResponse(1, "The table add successfully");
        if (isExistTable(schema, tableInfo.getTableName())) {
            contextResponse.setCode(0);
            contextResponse.setMessage("The table already exists");
            return contextResponse;
        }
        tableInfo.setIsLoadFromDb(false);
        schemas.get(schema).getTableInfoList().add(tableInfo);
        return contextResponse;
    }

    /**
     * 删除表
     *
     * @param schema    schema名
     * @param tableName 表名
     * @return true:删除成功;false:删除失败
     */
    public ContextResponse deleteTable(String schema, String tableName) {
        ContextResponse contextResponse = new ContextResponse(1, "The table delete successfully");
        if (!isExistTable(schema, tableName)) {
            contextResponse.setCode(0);
            contextResponse.setMessage("The table does not exist");
            return contextResponse;
        }
        List<TableInfo> tableInfoList = schemas.get(schema).getTableInfoList();
        tableInfoList.stream()
                .filter(tableInfo -> tableInfo.getTableName().equalsIgnoreCase(tableName))
                .findFirst()
                .ifPresent(tableInfoList::remove);
        schemas.get(schema).setTableInfoList(tableInfoList);
        return contextResponse;
    }

    /**
     * 添加索引
     *
     * @param schema    schema名
     * @param indexInfo 索引对象
     * @return true:添加成功;false:添加失败
     */
    public ContextResponse addIndex(String schema, IndexInfo indexInfo) {
        ContextResponse contextResponse = new ContextResponse(1, "The index add successfully");
        if (isExistIndex(schema, indexInfo.getTableName(), indexInfo.getIndexName())) {
            contextResponse.setCode(0);
            contextResponse.setMessage("The index already exists");
            return contextResponse;
        }
        indexInfo.setIsLoadFromDb(false);
        schemas.get(schema).getIndexInfoList().add(indexInfo);
        return contextResponse;
    }

    /**
     * 删除索引
     *
     * @param schema    schema名
     * @param indexName 索引名
     * @return true:删除成功;false:删除失败
     */
    public ContextResponse deleteIndex(String schema, String tableName, String indexName) {
        ContextResponse contextResponse = new ContextResponse(1, "The index delete successfully");
        if (!isExistIndex(schema, tableName, indexName)) {
            contextResponse.setCode(0);
            contextResponse.setMessage("The index does not exist");
            return contextResponse;
        }
        List<IndexInfo> indexInfoList = schemas.get(schema).getIndexInfoList();
        indexInfoList.stream()
                .filter(indexInfo -> indexInfo.getIndexName().equalsIgnoreCase(indexName))
                .findFirst()
                .ifPresent(indexInfoList::remove);
        schemas.get(schema).setIndexInfoList(indexInfoList);
        return contextResponse;
    }

    /**
     * 填充上下文数据
     *
     * @throws Throwable 异常
     */
    private static void fillContextData(Context context, String schema) throws Throwable {
        if (context.getConnection() == null || context.getConnection().get() == null) {
            if (StringUtils.isEmpty(schema)) {
                schema = context.getCurrentSchema().get();
            }
            if (StringUtils.isEmpty(schema)) {
                return;
            }
            schema = schema.replaceAll("\"", "").trim().toUpperCase();
            SchemaInfo schemaInfo;
            schemaInfo = new SchemaInfo();
            schemaInfo.setSchemaName(schema);
            schemaInfo.setIsLoadFromDb(true);
            context.getSchemas().putIfAbsent(schema, schemaInfo);
            return;
        }
        // 当前数据库连接
        Connection connection = context.getConnection().get();
        Set<String> schemaSet = Db2Util.getSchemas(connection);
        if (CollectionUtils.isEmpty(schemaSet)) {
            return;
        }
        // schema为空，就使用当前的schema，获取数据库的数据
        if (StringUtils.isEmpty(schema)) {
            schema = context.getCurrentSchema().get();
        }
        if (StringUtils.isEmpty(schema)) {
            return;
        }
        String finalSchema = schema.replaceAll("\"", "").trim().toUpperCase();
        if (schemaSet.stream().noneMatch(q->q.equalsIgnoreCase(finalSchema))) {
            return;
        }

        SchemaInfo schemaInfo;
        schemaInfo = new SchemaInfo();
        schemaInfo.setSchemaName(finalSchema);
        schemaInfo.setIsLoadFromDb(true);

        // 设置表信息
        List<String> tables = Db2Util.getTableNames(connection, finalSchema);
        if (CollectionUtils.isEmpty(tables)) {
            context.getSchemas().putIfAbsent(finalSchema, schemaInfo);
            return;
        }
        List<TableInfo> tableInfoList = new CopyOnWriteArrayList<>();
        TableInfo tableInfo;
        for (String tableName : tables) {
            tableInfo = new TableInfo();
            tableInfo.setTableName(tableName);
            tableInfo.setOwnerName(finalSchema);
            tableInfo.setIsLoadFromDb(Boolean.TRUE);
            tableInfoList.add(tableInfo);
        }
        // 添加表到schema中
        schemaInfo.getTableInfoList().addAll(tableInfoList);
        context.schemas.put(finalSchema, schemaInfo);
        context.schemaHasLoad.set(Boolean.TRUE);
    }
}
