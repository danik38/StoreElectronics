package com.electronics.app.presentation.controller;

import com.electronics.app.application.dto.StockDto;
import com.electronics.app.application.usecase.StockUseCase;
import com.electronics.app.domain.exception.AppException;

import java.util.List;

/** Принимает действия с экрана остатков. */
public class StockController {

    private final StockUseCase stockUseCase;

    public StockController(StockUseCase stockUseCase) {
        this.stockUseCase = stockUseCase;
    }

    public List<StockDto> getAll() throws AppException {
        return stockUseCase.getAll();
    }

    public void add(int storeId, int productId, String quantity) throws AppException {
        stockUseCase.add(storeId, productId, NumberParser.parse(quantity, "Количество"));
    }

    public void changeQuantity(int id, String quantity) throws AppException {
        stockUseCase.changeQuantity(id, NumberParser.parse(quantity, "Количество"));
    }

    public void delete(int id) throws AppException {
        stockUseCase.delete(id);
    }
}
