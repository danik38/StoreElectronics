package com.electronics.app.domain.entity;

import com.electronics.app.domain.exception.ValidationException;

import java.util.ArrayList;
import java.util.List;

/** Магазин сети. НАСЛЕДОВАНИЕ: id и проверка текста приходят из BaseEntity. */
public class Store extends BaseEntity {

    private final String name;
    private final String city;
    private final String address;

    // АГРЕГАЦИЯ: магазин собирает сотрудников, но они создаются отдельно
    // и могут перейти в другой магазин
    private final List<Employee> employees = new ArrayList<>();

    // Новый магазин: id ещё нет, его выдаст база
    public Store(String name, String city, String address) throws ValidationException {
        this(0, name, city, address);
    }

    // ПЕРЕГРУЗКА конструктора: этот вариант для магазина, который уже есть в базе
    public Store(int id, String name, String city, String address) throws ValidationException {
        super(id);
        this.name = checkText(name, "Название");
        this.city = checkText(city, "Город");
        this.address = checkText(address, "Адрес");
    }

    public void addEmployee(Employee employee) {
        employees.add(employee);
    }

    public int getEmployeeCount() {
        return employees.size();
    }

    public String getName() {
        return name;
    }

    public String getCity() {
        return city;
    }

    public String getAddress() {
        return address;
    }
}
