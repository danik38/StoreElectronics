package com.electronics.app.application.dto;

/** Данные магазина для экрана. record неизменяемый, его безопасно передавать между потоками. */
public record StoreDto(int id, String name, String city, String address, int employeeCount) {

    // Этот текст показывает выпадающий список
    @Override
    public String toString() {
        return name + " (" + city + ")";
    }
}
