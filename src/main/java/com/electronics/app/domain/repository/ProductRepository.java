package com.electronics.app.domain.repository;

import com.electronics.app.domain.entity.Product;
import com.electronics.app.domain.exception.AppException;

import java.util.List;

/** Контракт хранилища товаров. */
public interface ProductRepository {

    List<Product> findAll() throws AppException;

    Product findById(int id) throws AppException;

    void save(Product product) throws AppException;

    void update(Product product) throws AppException;

    void delete(int id) throws AppException;
}
