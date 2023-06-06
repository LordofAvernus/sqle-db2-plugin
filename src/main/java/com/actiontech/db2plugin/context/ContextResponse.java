package com.actiontech.db2plugin.context;

import lombok.Data;

/**
 * 上下文响应类
 *
 * @author zhsy
 * @Date 2023-06-06
 */
@Data
public class ContextResponse {
    private int code;
    private String message;

    public ContextResponse() {

    }

    public ContextResponse(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
