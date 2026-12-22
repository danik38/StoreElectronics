package com.electronics.app.application.usecase;

import com.electronics.app.application.dto.ProductDto;
import com.electronics.app.domain.entity.Product;
import com.electronics.app.domain.exception.AppException;
import com.electronics.app.domain.factory.ProductFactory;
import com.electronics.app.domain.repository.ProductRepository;

import java.util.ArrayList;
import java.util.List;

public class ProductService implements ProductUseCase {

    private final ProductRepository productRepository;
    private final ProductFactory productFactory;

    public ProductService(ProductRepository productRepository, ProductFactory productFactory) {
        this.productRepository = productRepository;
        this.productFactory = productFactory;
    }

    @Override
    public List<ProductDto> getAll() throws AppException {
        List<ProductDto> result = new ArrayList<>();
        for (Product product : productRepository.findAll()) {
            result.add(toDto(product));
        }
        return result;
    }

    @Override
    public List<String> getCategories() {
        return ProductFactory.CATEGORIES;
    }

    @Override
    public void add(String category, String name, String brand, long price) throws AppException {
        productRepository.save(productFactory.create(0, category, name, brand, price));
    }

    @Override
    public void update(int id, String category, String name, String brand, long price) throws AppException {
        productRepository.update(productFactory.create(id, category, name, brand, price));
    }

    @Override
    public void delete(int id) throws AppException {
        productRepository.delete(id);
    }

    // ПОЛИМОРФИЗМ: переменная типа Product, а категория и гарантия берутся
    // у настоящего класса объекта (Laptop, Smartphone и т.д.)
    private ProductDto toDto(Product product) {
        return new ProductDto(product.getId(), product.getCategory(), product.getName(),
                product.getBrand(), product.getPrice(), product.getWarrantyMonths());
    }
}
