package com.electronics.app.domain.entity;

import com.electronics.app.domain.exception.ValidationException;

/** НАСЛЕДОВАНИЕ: Laptop -> Product -> BaseEntity. */
public class Laptop extends Product {

    public static final String CATEGORY = "Ноутбук";

    public Laptop(int id, String name, String brand, long price) throws ValidationException {
        super(id, name, brand, price);
    }

    @Override
    public String getCategory() {
        return CATEGORY;
    }

    @Override
    public int getWarrantyMonths() {
        return 24;
    }
}
