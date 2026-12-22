package com.electronics.app.domain.repository;

import com.electronics.app.domain.entity.Employee;
import com.electronics.app.domain.exception.AppException;

import java.util.List;

/** Контракт хранилища сотрудников. */
public interface EmployeeRepository {

    List<Employee> findAll() throws AppException;

    Employee findById(int id) throws AppException;

    void save(Employee employee) throws AppException;

    void update(Employee employee) throws AppException;

    void delete(int id) throws AppException;
}
