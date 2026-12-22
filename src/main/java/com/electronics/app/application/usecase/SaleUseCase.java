package com.electronics.app.application.usecase;

import com.electronics.app.application.dto.SaleDto;
import com.electronics.app.domain.exception.AppException;

import java.util.List;
import java.util.Map;

/** Что можно делать с продажами. */
public interface SaleUseCase {

    List<SaleDto> getAll() throws AppException;

    // quantities: ключ - id товара, значение - сколько штук продаём
    void create(int storeId, int employeeId, Map<Integer, Integer> quantities) throws AppException;

    void cancel(int saleId) throws AppException;
}
