package com.electronics.app.domain.repository;

import com.electronics.app.domain.entity.Store;
import com.electronics.app.domain.exception.AppException;

import java.util.List;

/** Контракт хранилища магазинов. Domain не знает, что внутри MySQL. */
public interface StoreRepository {

    List<Store> findAll() throws AppException;

    Store findById(int id) throws AppException;

    void save(Store store) throws AppException;

    void update(Store store) throws AppException;

    void delete(int id) throws AppException;
}
