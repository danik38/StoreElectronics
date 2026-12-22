package com.electronics.app.domain.entity;

import com.electronics.app.domain.exception.ValidationException;

/** НАСЛЕДОВАНИЕ: Accessory -> Product -> BaseEntity. */
public class Accessory extends Product {

    public static final String CATEGORY = "Аксессуар";

    public Accessory(int id, String name, String brand, long price) throws ValidationException {
        super(id, name, brand, price);
    }

    @Override
    public String getCategory() {
        return CATEGORY;
    }

    @Override
    public int getWarrantyMonths() {
        return 6;
    }
}
