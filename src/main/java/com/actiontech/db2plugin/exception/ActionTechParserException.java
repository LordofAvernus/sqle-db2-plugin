package com.actiontech.db2plugin.exception;

import org.apache.commons.lang.exception.ExceptionUtils;

/**
 * 自定义爱可生解析异常
 *
 * @author zhsy
 * @date 2023-04-23
 */
public class ActionTechParserException extends Exception {
    public ActionTechParserException(String message) {
        super(String.format("action tech parser sql exception:%s", message));
    }

    public ActionTechParserException(String message, Throwable throwable) {
        super(String.format("action tech parser sql exception:%s", ExceptionUtils.getFullStackTrace(throwable)));
    }
}
