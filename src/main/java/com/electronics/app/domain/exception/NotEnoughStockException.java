package com.electronics.app.domain.exception;

/** В магазине не хватает товара для продажи. */
public class NotEnoughStockException extends AppException {

    public NotEnoughStockException(String productName, int available) {
        super("Не хватает товара «" + productName + "». В наличии: " + available + " шт.");
    }
}
