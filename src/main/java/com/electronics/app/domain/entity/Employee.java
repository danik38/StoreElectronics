package com.electronics.app.domain.entity;

import com.electronics.app.domain.exception.ValidationException;

/** Сотрудник магазина. */
public class Employee extends BaseEntity {

    private final String fullName;
    private final String position;

    // АССОЦИАЦИЯ: сотрудник хранит ссылку на магазин, в котором работает
    private final Store store;

    public Employee(String fullName, String position, Store store) throws ValidationException {
        this(0, fullName, position, store);
    }

    public Employee(int id, String fullName, String position, Store store) throws ValidationException {
        super(id);
        this.fullName = checkText(fullName, "ФИО");
        this.position = checkText(position, "Должность");
        if (store == null) {
            throw new ValidationException("Выберите магазин");
        }
        this.store = store;
    }

    public boolean worksIn(Store other) {
        return store.getId() == other.getId();
    }

    public String getFullName() {
        return fullName;
    }

    public String getPosition() {
        return position;
    }

    public Store getStore() {
        return store;
    }
}
