package com.electronics.app.infrastructure.repository;

import com.electronics.app.domain.entity.Employee;
import com.electronics.app.domain.entity.Product;
import com.electronics.app.domain.entity.Store;
import com.electronics.app.domain.exception.AppException;
import com.electronics.app.domain.exception.RepositoryException;
import com.electronics.app.domain.factory.ProductFactory;
import com.electronics.app.infrastructure.datasource.DatabaseConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

/**
 * Общая часть всех JDBC-репозиториев: соединение, удаление по id
 * и превращение строки таблицы в объект.
 */
public abstract class JdbcRepository {

    private final DatabaseConfig databaseConfig;
    private final ProductFactory productFactory = new ProductFactory();

    protected JdbcRepository(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    protected Connection connect() throws SQLException {
        return databaseConfig.getConnection();
    }

    protected void deleteById(String sql, int id) throws AppException {
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            checkUpdated(statement.executeUpdate());
        } catch (SQLIntegrityConstraintViolationException e) {
            // Сработал внешний ключ: на запись ссылаются другие таблицы
            throw new RepositoryException("Удалить нельзя: запись используется в других разделах", e);
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось удалить запись", e);
        }
    }

    // executeUpdate возвращает число изменённых строк. Ноль значит, что запись уже удалили
    protected void checkUpdated(int rows) throws RepositoryException {
        if (rows == 0) {
            throw new RepositoryException("Запись не найдена. Обновите список");
        }
    }

    // prefix нужен, потому что в запросе продаж магазин встречается дважды:
    // магазин продажи (store_) и магазин продавца (seller_store_)
    protected Store readStore(ResultSet rs, String prefix) throws SQLException, AppException {
        return new Store(rs.getInt(prefix + "id"), rs.getString(prefix + "name"),
                rs.getString(prefix + "city"), rs.getString(prefix + "address"));
    }

    protected Product readProduct(ResultSet rs) throws SQLException, AppException {
        return productFactory.create(rs.getInt("product_id"), rs.getString("category"),
                rs.getString("product_name"), rs.getString("brand"), rs.getLong("price"));
    }

    protected Employee readEmployee(ResultSet rs, Store store) throws SQLException, AppException {
        return new Employee(rs.getInt("employee_id"), rs.getString("full_name"),
                rs.getString("position"), store);
    }
}
