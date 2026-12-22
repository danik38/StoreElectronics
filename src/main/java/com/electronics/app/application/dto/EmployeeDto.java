package com.electronics.app.application.dto;

/** Данные сотрудника для экрана. */
public record EmployeeDto(int id, String fullName, String position, int storeId, String storeName) {

    @Override
    public String toString() {
        return fullName;
    }
}
