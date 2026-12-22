package com.electronics.app.domain.exception;

/** Ошибка хранения данных. Исходную причину (SQLException) сохраняем в cause. */
public class RepositoryException extends AppException {

    public RepositoryException(String message) {
        super(message);
    }

    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
