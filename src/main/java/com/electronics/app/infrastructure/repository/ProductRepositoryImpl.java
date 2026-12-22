package com.electronics.app.infrastructure.repository;

import com.electronics.app.domain.entity.Product;
import com.electronics.app.domain.exception.AppException;
import com.electronics.app.domain.exception.RepositoryException;
import com.electronics.app.domain.repository.ProductRepository;
import com.electronics.app.infrastructure.datasource.DatabaseConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Товары в MySQL. */
public class ProductRepositoryImpl extends JdbcRepository implements ProductRepository {

    private static final String SELECT =
            "SELECT id AS product_id, category, name AS product_name, brand, price FROM products";

    public ProductRepositoryImpl(DatabaseConfig databaseConfig) {
        super(databaseConfig);
    }

    @Override
    public List<Product> findAll() throws AppException {
        List<Product> products = new ArrayList<>();
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(SELECT + " ORDER BY id");
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                products.add(readProduct(rs));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось загрузить товары", e);
        }
        return products;
    }

    @Override
    public Product findById(int id) throws AppException {
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE id = ?")) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return readProduct(rs);
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось найти товар", e);
        }
        throw new RepositoryException("Товар не найден");
    }

    @Override
    public void save(Product product) throws AppException {
        String sql = "INSERT INTO products (category, name, brand, price) VALUES (?, ?, ?, ?)";
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, product.getCategory());
            statement.setString(2, product.getName());
            statement.setString(3, product.getBrand());
            statement.setLong(4, product.getPrice());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось сохранить товар", e);
        }
    }

    @Override
    public void update(Product product) throws AppException {
        String sql = "UPDATE products SET category = ?, name = ?, brand = ?, price = ? WHERE id = ?";
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, product.getCategory());
            statement.setString(2, product.getName());
            statement.setString(3, product.getBrand());
            statement.setLong(4, product.getPrice());
            statement.setInt(5, product.getId());
            checkUpdated(statement.executeUpdate());
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось изменить товар", e);
        }
    }

    @Override
    public void delete(int id) throws AppException {
        deleteById("DELETE FROM products WHERE id = ?", id);
    }
}
