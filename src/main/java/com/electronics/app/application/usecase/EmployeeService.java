package com.electronics.app.application.usecase;

import com.electronics.app.application.dto.EmployeeDto;
import com.electronics.app.domain.entity.Employee;
import com.electronics.app.domain.entity.Store;
import com.electronics.app.domain.exception.AppException;
import com.electronics.app.domain.repository.EmployeeRepository;
import com.electronics.app.domain.repository.StoreRepository;

import java.util.ArrayList;
import java.util.List;

public class EmployeeService implements EmployeeUseCase {

    private final EmployeeRepository employeeRepository;
    private final StoreRepository storeRepository;

    public EmployeeService(EmployeeRepository employeeRepository, StoreRepository storeRepository) {
        this.employeeRepository = employeeRepository;
        this.storeRepository = storeRepository;
    }

    @Override
    public List<EmployeeDto> getAll() throws AppException {
        List<EmployeeDto> result = new ArrayList<>();
        for (Employee employee : employeeRepository.findAll()) {
            result.add(toDto(employee));
        }
        return result;
    }

    @Override
    public void add(String fullName, String position, int storeId) throws AppException {
        Store store = storeRepository.findById(storeId);
        employeeRepository.save(new Employee(fullName, position, store));
    }

    @Override
    public void update(int id, String fullName, String position, int storeId) throws AppException {
        Store store = storeRepository.findById(storeId);
        employeeRepository.update(new Employee(id, fullName, position, store));
    }

    @Override
    public void delete(int id) throws AppException {
        employeeRepository.delete(id);
    }

    private EmployeeDto toDto(Employee employee) {
        return new EmployeeDto(employee.getId(), employee.getFullName(), employee.getPosition(),
                employee.getStore().getId(), employee.getStore().getName());
    }
}
