package com.actiontech.db2plugin.exception;

import org.apache.commons.lang.exception.ExceptionUtils;

/**
 * @author zhsy2
 * @Date 2023-06-09
 */
public class SqlNotSupportException extends Exception {
    public SqlNotSupportException(String message) {
        super(message);
    }

    public SqlNotSupportException(String message, Throwable throwable) {
        super(String.format("%s Not Support sql exception:%s", message, ExceptionUtils.getFullStackTrace(throwable)));
    }
}
