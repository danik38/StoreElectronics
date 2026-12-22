package com.electronics.app.presentation.controller;

import com.electronics.app.application.dto.StoreDto;
import com.electronics.app.application.usecase.StoreUseCase;
import com.electronics.app.domain.exception.AppException;

import java.util.List;

/** Принимает действия с экрана магазинов и передаёт их в слой application. */
public class StoreController {

    private final StoreUseCase storeUseCase;

    public StoreController(StoreUseCase storeUseCase) {
        this.storeUseCase = storeUseCase;
    }

    public List<StoreDto> getAll() throws AppException {
        return storeUseCase.getAll();
    }

    public void add(String name, String city, String address) throws AppException {
        storeUseCase.add(name, city, address);
    }

    public void update(int id, String name, String city, String address) throws AppException {
        storeUseCase.update(id, name, city, address);
    }

    public void delete(int id) throws AppException {
        storeUseCase.delete(id);
    }
}
