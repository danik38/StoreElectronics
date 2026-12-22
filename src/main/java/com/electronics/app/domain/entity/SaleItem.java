package com.electronics.app.domain.entity;

import com.electronics.app.domain.exception.ValidationException;

/**
 * Одна строка в продаже: товар, количество и цена на момент продажи.
 * Конструктор без public: создать строку может только Sale (они в одном пакете).
 */
public class SaleItem {

    private final Product product;
    private final int quantity;
    private final long price;

    SaleItem(Product product, int quantity, long price) throws ValidationException {
        if (quantity <= 0) {
            throw new ValidationException("Количество должно быть больше нуля");
        }
        this.product = product;
        this.quantity = quantity;
        this.price = price;
    }

    public long getSum() {
        return price * quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public long getPrice() {
        return price;
    }
}
