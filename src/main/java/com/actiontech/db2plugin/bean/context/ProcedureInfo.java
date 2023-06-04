package com.actiontech.db2plugin.bean.context;

import lombok.Data;

/**
 * 存储过程信息类
 *
 * @author zhsy2
 * @Date 2023-06-03
 */
@Data
public class ProcedureInfo {
    /**
     * 存储过程名
     */
    private String procedureName;

    /**
     * 属主名
     */
    private String ownerName;

}
