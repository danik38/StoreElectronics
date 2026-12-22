package com.electronics.app.presentation.controller;

import com.electronics.app.domain.exception.ValidationException;

/** Превращает текст из поля ввода в число. */
final class NumberParser {

    private NumberParser() {
    }

    static int parse(String text, String fieldName) throws ValidationException {
        try {
            // Пробелы убираем, чтобы можно было написать 250 000
            return Integer.parseInt(text.replaceAll("\\s", ""));
        } catch (NumberFormatException e) {
            throw new ValidationException("В поле «" + fieldName + "» нужно целое число");
        }
    }
}
