package com.electronics.app.application.dto;

import java.time.LocalDate;

/** Продажа для экрана. В products одной строкой записан состав продажи. */
public record SaleDto(int id, LocalDate date, String storeName, String sellerName, String products, long total) {
}
