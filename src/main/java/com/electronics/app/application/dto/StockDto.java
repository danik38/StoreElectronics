package com.electronics.app.application.dto;

/** Остаток товара для экрана. */
public record StockDto(int id, int storeId, String storeName, int productId, String productName,
                       long price, int quantity) {

    @Override
    public String toString() {
        return productName + " (в наличии " + quantity + ")";
    }
}
