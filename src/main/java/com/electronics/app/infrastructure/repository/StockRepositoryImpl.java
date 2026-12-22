package com.electronics.app.infrastructure.repository;

import com.electronics.app.domain.entity.Stock;
import com.electronics.app.domain.exception.AppException;
import com.electronics.app.domain.exception.RepositoryException;
import com.electronics.app.domain.repository.StockRepository;
import com.electronics.app.infrastructure.datasource.DatabaseConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Остатки в MySQL. */
public class StockRepositoryImpl extends JdbcRepository implements StockRepository {

    private static final String SELECT =
            "SELECT k.id AS stock_id, k.quantity, "
                    + "s.id AS store_id, s.name AS store_name, s.city AS store_city, s.address AS store_address, "
                    + "p.id AS product_id, p.category, p.name AS product_name, p.brand, p.price "
                    + "FROM stocks k "
                    + "JOIN stores s ON s.id = k.store_id "
                    + "JOIN products p ON p.id = k.product_id";

    public StockRepositoryImpl(DatabaseConfig databaseConfig) {
        super(databaseConfig);
    }

    @Override
    public List<Stock> findAll() throws AppException {
        List<Stock> stocks = new ArrayList<>();
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(SELECT + " ORDER BY s.id, p.id");
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                stocks.add(readStock(rs));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось загрузить остатки", e);
        }
        return stocks;
    }

    @Override
    public List<Stock> findByStore(int storeId) throws AppException {
        List<Stock> stocks = new ArrayList<>();
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE s.id = ?")) {
            statement.setInt(1, storeId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    stocks.add(readStock(rs));
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось загрузить остатки магазина", e);
        }
        return stocks;
    }

    @Override
    public Stock findById(int id) throws AppException {
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE k.id = ?")) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return readStock(rs);
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось найти остаток", e);
        }
        throw new RepositoryException("Остаток не найден");
    }

    @Override
    public void save(Stock stock) throws AppException {
        String sql = "INSERT INTO stocks (store_id, product_id, quantity) VALUES (?, ?, ?)";
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, stock.getStore().getId());
            statement.setInt(2, stock.getProduct().getId());
            statement.setInt(3, stock.getQuantity());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось сохранить остаток", e);
        }
    }

    @Override
    public void update(Stock stock) throws AppException {
        String sql = "UPDATE stocks SET quantity = ? WHERE id = ?";
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, stock.getQuantity());
            statement.setInt(2, stock.getId());
            checkUpdated(statement.executeUpdate());
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось изменить остаток", e);
        }
    }

    @Override
    public void delete(int id) throws AppException {
        deleteById("DELETE FROM stocks WHERE id = ?", id);
    }

    private Stock readStock(ResultSet rs) throws SQLException, AppException {
        return new Stock(rs.getInt("stock_id"), readStore(rs, "store_"), readProduct(rs), rs.getInt("quantity"));
    }
}
