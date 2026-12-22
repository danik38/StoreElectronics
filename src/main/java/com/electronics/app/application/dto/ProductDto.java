package com.electronics.app.application.dto;

/** Данные товара для экрана. */
public record ProductDto(int id, String category, String name, String brand, long price, int warrantyMonths) {

    @Override
    public String toString() {
        return brand + " " + name;
    }
}
