package com.electronics.app.presentation.controller;

import com.electronics.app.application.dto.SaleDto;
import com.electronics.app.application.usecase.SaleUseCase;
import com.electronics.app.domain.exception.AppException;
import com.electronics.app.domain.exception.ValidationException;

import java.util.List;
import java.util.Map;

/** Принимает действия с экрана продаж. */
public class SaleController {

    private final SaleUseCase saleUseCase;

    public SaleController(SaleUseCase saleUseCase) {
        this.saleUseCase = saleUseCase;
    }

    public List<SaleDto> getAll() throws AppException {
        return saleUseCase.getAll();
    }

    public int parseQuantity(String text) throws AppException {
        int quantity = NumberParser.parse(text, "Количество");
        if (quantity <= 0) {
            throw new ValidationException("Количество должно быть больше нуля");
        }
        return quantity;
    }

    public void create(int storeId, int employeeId, Map<Integer, Integer> quantities) throws AppException {
        saleUseCase.create(storeId, employeeId, quantities);
    }

    public void cancel(int saleId) throws AppException {
        saleUseCase.cancel(saleId);
    }
}
