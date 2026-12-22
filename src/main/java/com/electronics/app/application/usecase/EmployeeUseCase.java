package com.electronics.app.application.usecase;

import com.electronics.app.application.dto.EmployeeDto;
import com.electronics.app.domain.exception.AppException;

import java.util.List;

/** Что можно делать с сотрудниками. */
public interface EmployeeUseCase {

    List<EmployeeDto> getAll() throws AppException;

    void add(String fullName, String position, int storeId) throws AppException;

    void update(int id, String fullName, String position, int storeId) throws AppException;

    void delete(int id) throws AppException;
}
