package com.electronics.app.presentation.controller;

import com.electronics.app.application.dto.EmployeeDto;
import com.electronics.app.application.usecase.EmployeeUseCase;
import com.electronics.app.domain.exception.AppException;

import java.util.List;

/** Принимает действия с экрана сотрудников. */
public class EmployeeController {

    private final EmployeeUseCase employeeUseCase;

    public EmployeeController(EmployeeUseCase employeeUseCase) {
        this.employeeUseCase = employeeUseCase;
    }

    public List<EmployeeDto> getAll() throws AppException {
        return employeeUseCase.getAll();
    }

    public void add(String fullName, String position, int storeId) throws AppException {
        employeeUseCase.add(fullName, position, storeId);
    }

    public void update(int id, String fullName, String position, int storeId) throws AppException {
        employeeUseCase.update(id, fullName, position, storeId);
    }

    public void delete(int id) throws AppException {
        employeeUseCase.delete(id);
    }
}
