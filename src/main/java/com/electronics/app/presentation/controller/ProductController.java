package com.electronics.app.presentation.controller;

import com.electronics.app.application.dto.ProductDto;
import com.electronics.app.application.usecase.ProductUseCase;
import com.electronics.app.domain.exception.AppException;

import java.util.List;

/** Принимает действия с экрана товаров. Цена приходит текстом, здесь она становится числом. */
public class ProductController {

    private final ProductUseCase productUseCase;

    public ProductController(ProductUseCase productUseCase) {
        this.productUseCase = productUseCase;
    }

    public List<ProductDto> getAll() throws AppException {
        return productUseCase.getAll();
    }

    public List<String> getCategories() {
        return productUseCase.getCategories();
    }

    public void add(String category, String name, String brand, String price) throws AppException {
        productUseCase.add(category, name, brand, NumberParser.parse(price, "Цена"));
    }

    public void update(int id, String category, String name, String brand, String price) throws AppException {
        productUseCase.update(id, category, name, brand, NumberParser.parse(price, "Цена"));
    }

    public void delete(int id) throws AppException {
        productUseCase.delete(id);
    }
}
