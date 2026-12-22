package com.electronics.app.domain.entity;

import com.electronics.app.domain.exception.ValidationException;

/** НАСЛЕДОВАНИЕ: Television -> Product -> BaseEntity. */
public class Television extends Product {

    public static final String CATEGORY = "Телевизор";

    public Television(int id, String name, String brand, long price) throws ValidationException {
        super(id, name, brand, price);
    }

    @Override
    public String getCategory() {
        return CATEGORY;
    }

    @Override
    public int getWarrantyMonths() {
        return 36;
    }
}
