package com.electronics.app.application.usecase;

import com.electronics.app.application.dto.ProductDto;
import com.electronics.app.domain.exception.AppException;

import java.util.List;

/** Что можно делать с товарами. */
public interface ProductUseCase {

    List<ProductDto> getAll() throws AppException;

    List<String> getCategories();

    void add(String category, String name, String brand, long price) throws AppException;

    void update(int id, String category, String name, String brand, long price) throws AppException;

    void delete(int id) throws AppException;
}
