package com.electronics.app.domain.exception;

/** Пользователь ввёл неправильные данные. */
public class ValidationException extends AppException {

    public ValidationException(String message) {
        super(message);
    }
}
