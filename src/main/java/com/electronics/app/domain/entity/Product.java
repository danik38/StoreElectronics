package com.electronics.app.domain.entity;

import com.electronics.app.domain.exception.ValidationException;

/**
 * Товар. Класс абстрактный: в магазине нет "просто товара",
 * есть смартфон, ноутбук, телевизор или аксессуар.
 */
public abstract class Product extends BaseEntity {

    private static final long MAX_PRICE = 100_000_000;

    private final String name;
    private final String brand;
    private final long price; // в тенге, без копеек

    protected Product(int id, String name, String brand, long price) throws ValidationException {
        super(id);
        this.name = checkText(name, "Название");
        this.brand = checkText(brand, "Бренд");
        if (price <= 0 || price > MAX_PRICE) {
            throw new ValidationException("Цена должна быть от 1 до 100 000 000 тенге");
        }
        this.price = price;
    }

    // Абстрактные методы: каждый наследник отвечает по-своему (ПОЛИМОРФИЗМ)
    public abstract String getCategory();

    public abstract int getWarrantyMonths();

    public String getName() {
        return name;
    }

    public String getBrand() {
        return brand;
    }

    public long getPrice() {
        return price;
    }
}
