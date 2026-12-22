package com.electronics.app.domain.entity;

import com.electronics.app.domain.exception.NotEnoughStockException;
import com.electronics.app.domain.exception.ValidationException;

/** Остаток: сколько штук товара лежит в конкретном магазине. */
public class Stock extends BaseEntity {

    // АССОЦИАЦИЯ: остаток связывает магазин и товар
    private final Store store;
    private final Product product;
    private int quantity;

    public Stock(Store store, Product product, int quantity) throws ValidationException {
        this(0, store, product, quantity);
    }

    public Stock(int id, Store store, Product product, int quantity) throws ValidationException {
        super(id);
        if (store == null || product == null) {
            throw new ValidationException("Выберите магазин и товар");
        }
        this.store = store;
        this.product = product;
        setQuantity(quantity);
    }

    // Сеттер с проверкой: отрицательный остаток записать не получится
    public final void setQuantity(int quantity) throws ValidationException {
        if (quantity < 0) {
            throw new ValidationException("Количество не может быть отрицательным");
        }
        this.quantity = quantity;
    }

    // Главное правило продажи: нельзя продать больше, чем есть
    public void checkEnough(int needed) throws NotEnoughStockException {
        if (needed > quantity) {
            throw new NotEnoughStockException(product.getName(), quantity);
        }
    }

    public Store getStore() {
        return store;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }
}
