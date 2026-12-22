package com.electronics.app.domain.entity;

import com.electronics.app.domain.exception.ValidationException;

/**
 * Общий родитель всех сущностей. У каждой записи в базе есть id,
 * поэтому он вынесен сюда, чтобы не повторять его в каждом классе.
 *
 * АБСТРАКЦИЯ: создать просто "сущность" через new нельзя, только конкретный класс.
 */
public abstract class BaseEntity {

    private static final int MAX_TEXT_LENGTH = 100;

    // ИНКАПСУЛЯЦИЯ: поле закрыто, снаружи id можно только прочитать
    private final int id;

    protected BaseEntity(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    // Проверка текста нужна почти всем наследникам, поэтому лежит в родителе
    protected static String checkText(String value, String fieldName) throws ValidationException {
        if (value == null || value.isBlank()) {
            throw new ValidationException("Заполните поле «" + fieldName + "»");
        }
        String text = value.trim();
        if (text.length() > MAX_TEXT_LENGTH) {
            throw new ValidationException("Поле «" + fieldName + "» длиннее " + MAX_TEXT_LENGTH + " символов");
        }
        return text;
    }
}
