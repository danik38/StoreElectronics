package com.electronics.app.application.usecase;

import com.electronics.app.application.dto.StockDto;
import com.electronics.app.domain.exception.AppException;

import java.util.List;

/** Что можно делать с остатками. */
public interface StockUseCase {

    List<StockDto> getAll() throws AppException;

    void add(int storeId, int productId, int quantity) throws AppException;

    void changeQuantity(int id, int quantity) throws AppException;

    void delete(int id) throws AppException;
}
