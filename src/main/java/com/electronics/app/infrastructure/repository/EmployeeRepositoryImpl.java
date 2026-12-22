package com.electronics.app.infrastructure.repository;

import com.electronics.app.domain.entity.Employee;
import com.electronics.app.domain.exception.AppException;
import com.electronics.app.domain.exception.RepositoryException;
import com.electronics.app.domain.repository.EmployeeRepository;
import com.electronics.app.infrastructure.datasource.DatabaseConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Сотрудники в MySQL. */
public class EmployeeRepositoryImpl extends JdbcRepository implements EmployeeRepository {

    // JOIN сразу подтягивает магазин сотрудника
    private static final String SELECT =
            "SELECT e.id AS employee_id, e.full_name, e.position, "
                    + "s.id AS store_id, s.name AS store_name, s.city AS store_city, s.address AS store_address "
                    + "FROM employees e JOIN stores s ON s.id = e.store_id";

    public EmployeeRepositoryImpl(DatabaseConfig databaseConfig) {
        super(databaseConfig);
    }

    @Override
    public List<Employee> findAll() throws AppException {
        List<Employee> employees = new ArrayList<>();
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(SELECT + " ORDER BY e.id");
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                employees.add(readEmployee(rs, readStore(rs, "store_")));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось загрузить сотрудников", e);
        }
        return employees;
    }

    @Override
    public Employee findById(int id) throws AppException {
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE e.id = ?")) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return readEmployee(rs, readStore(rs, "store_"));
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось найти сотрудника", e);
        }
        throw new RepositoryException("Сотрудник не найден");
    }

    @Override
    public void save(Employee employee) throws AppException {
        String sql = "INSERT INTO employees (full_name, position, store_id) VALUES (?, ?, ?)";
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, employee.getFullName());
            statement.setString(2, employee.getPosition());
            statement.setInt(3, employee.getStore().getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось сохранить сотрудника", e);
        }
    }

    @Override
    public void update(Employee employee) throws AppException {
        String sql = "UPDATE employees SET full_name = ?, position = ?, store_id = ? WHERE id = ?";
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, employee.getFullName());
            statement.setString(2, employee.getPosition());
            statement.setInt(3, employee.getStore().getId());
            statement.setInt(4, employee.getId());
            checkUpdated(statement.executeUpdate());
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось изменить сотрудника", e);
        }
    }

    @Override
    public void delete(int id) throws AppException {
        deleteById("DELETE FROM employees WHERE id = ?", id);
    }
}
