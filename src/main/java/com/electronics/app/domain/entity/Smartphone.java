package com.electronics.app.domain.entity;

import com.electronics.app.domain.exception.ValidationException;

/** НАСЛЕДОВАНИЕ: Smartphone -> Product -> BaseEntity. */
public class Smartphone extends Product {

    public static final String CATEGORY = "Смартфон";

    public Smartphone(int id, String name, String brand, long price) throws ValidationException {
        super(id, name, brand, price);
    }

    @Override
    public String getCategory() {
        return CATEGORY;
    }

    @Override
    public int getWarrantyMonths() {
        return 12;
    }
}
