package com.actiontech.db2plugin.bean;

import com.actiontech.db2plugin.constants.RuleConstant;
import lombok.Data;

/**
 * 响应类
 *
 * @author zhsy
 * @Date 2023-04-23
 */
@Data
public class Response {
    private String message = "";
    private String level = RuleConstant.NORMAL;

    public Response() {

    }

    public Response(String message) {
        this.message = message;
    }

    public Response(String level, String message) {
        this.level = level;
        this.message = message;
    }
}
