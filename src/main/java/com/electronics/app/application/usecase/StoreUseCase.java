package com.electronics.app.application.usecase;

import com.electronics.app.application.dto.StoreDto;
import com.electronics.app.domain.exception.AppException;

import java.util.List;

/** Что можно делать с магазинами. Контроллер знает только этот интерфейс. */
public interface StoreUseCase {

    List<StoreDto> getAll() throws AppException;

    void add(String name, String city, String address) throws AppException;

    void update(int id, String name, String city, String address) throws AppException;

    void delete(int id) throws AppException;
}
