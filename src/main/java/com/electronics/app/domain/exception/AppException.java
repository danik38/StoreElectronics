package com.electronics.app.domain.exception;

/**
 * Общий предок наших исключений. Он checked (от Exception),
 * поэтому компилятор не даст забыть про обработку ошибки.
 */
public abstract class AppException extends Exception {

    protected AppException(String message) {
        super(message);
    }

    protected AppException(String message, Throwable cause) {
        super(message, cause);
    }
}
