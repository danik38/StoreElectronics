package com.electronics.app.infrastructure.repository;

import com.electronics.app.domain.entity.Store;
import com.electronics.app.domain.exception.AppException;
import com.electronics.app.domain.exception.RepositoryException;
import com.electronics.app.domain.repository.StoreRepository;
import com.electronics.app.infrastructure.datasource.DatabaseConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Магазины в MySQL. Реализует интерфейс из domain. */
public class StoreRepositoryImpl extends JdbcRepository implements StoreRepository {

    private static final String SELECT =
            "SELECT id AS store_id, name AS store_name, city AS store_city, address AS store_address FROM stores";

    public StoreRepositoryImpl(DatabaseConfig databaseConfig) {
        super(databaseConfig);
    }

    @Override
    public List<Store> findAll() throws AppException {
        List<Store> stores = new ArrayList<>();
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(SELECT + " ORDER BY id");
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                stores.add(readStore(rs, "store_"));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось загрузить магазины", e);
        }
        return stores;
    }

    @Override
    public Store findById(int id) throws AppException {
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE id = ?")) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return readStore(rs, "store_");
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось найти магазин", e);
        }
        throw new RepositoryException("Магазин не найден");
    }

    @Override
    public void save(Store store) throws AppException {
        String sql = "INSERT INTO stores (name, city, address) VALUES (?, ?, ?)";
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            // Знаки ? и PreparedStatement защищают от SQL-инъекций
            statement.setString(1, store.getName());
            statement.setString(2, store.getCity());
            statement.setString(3, store.getAddress());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось сохранить магазин", e);
        }
    }

    @Override
    public void update(Store store) throws AppException {
        String sql = "UPDATE stores SET name = ?, city = ?, address = ? WHERE id = ?";
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, store.getName());
            statement.setString(2, store.getCity());
            statement.setString(3, store.getAddress());
            statement.setInt(4, store.getId());
            checkUpdated(statement.executeUpdate());
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось изменить магазин", e);
        }
    }

    @Override
    public void delete(int id) throws AppException {
        deleteById("DELETE FROM stores WHERE id = ?", id);
    }
}
