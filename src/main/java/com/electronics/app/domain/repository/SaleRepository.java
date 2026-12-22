package com.electronics.app.domain.repository;

import com.electronics.app.domain.entity.Sale;
import com.electronics.app.domain.exception.AppException;

import java.util.List;

/** Контракт хранилища продаж. Метода update нет: проведённую продажу не меняют, а отменяют. */
public interface SaleRepository {

    List<Sale> findAll() throws AppException;

    // Сохраняет продажу и списывает товар с остатков
    void save(Sale sale) throws AppException;

    // Удаляет продажу и возвращает товар на остатки
    void cancel(int saleId) throws AppException;
}
