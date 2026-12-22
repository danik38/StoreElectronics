package com.electronics.app.domain.repository;

import com.electronics.app.domain.entity.Stock;
import com.electronics.app.domain.exception.AppException;

import java.util.List;

/** Контракт хранилища остатков. */
public interface StockRepository {

    List<Stock> findAll() throws AppException;

    Stock findById(int id) throws AppException;

    void save(Stock stock) throws AppException;

    void update(Stock stock) throws AppException;

    void delete(int id) throws AppException;

    List<Stock> findByStore(int storeId) throws AppException;
}
