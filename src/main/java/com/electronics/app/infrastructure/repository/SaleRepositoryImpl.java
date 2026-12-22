package com.electronics.app.infrastructure.repository;

import com.electronics.app.domain.entity.Employee;
import com.electronics.app.domain.entity.Sale;
import com.electronics.app.domain.entity.SaleItem;
import com.electronics.app.domain.exception.AppException;
import com.electronics.app.domain.exception.RepositoryException;
import com.electronics.app.domain.repository.SaleRepository;
import com.electronics.app.infrastructure.datasource.DatabaseConfig;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Продажи в MySQL. Продажа меняет сразу три таблицы (sales, sale_items, stocks),
 * поэтому всё идёт одной ТРАНЗАКЦИЕЙ: либо сохранится всё, либо ничего.
 */
public class SaleRepositoryImpl extends JdbcRepository implements SaleRepository {

    public SaleRepositoryImpl(DatabaseConfig databaseConfig) {
        super(databaseConfig);
    }

    @Override
    public List<Sale> findAll() throws AppException {
        String sql = "SELECT sa.id AS sale_id, sa.sale_date, i.quantity, i.price AS item_price, "
                + "s.id AS store_id, s.name AS store_name, s.city AS store_city, s.address AS store_address, "
                + "e.id AS employee_id, e.full_name, e.position, "
                + "es.id AS seller_store_id, es.name AS seller_store_name, "
                + "es.city AS seller_store_city, es.address AS seller_store_address, "
                + "p.id AS product_id, p.category, p.name AS product_name, p.brand, p.price "
                + "FROM sales sa "
                + "JOIN stores s ON s.id = sa.store_id "
                + "JOIN employees e ON e.id = sa.employee_id "
                + "JOIN stores es ON es.id = e.store_id "
                + "JOIN sale_items i ON i.sale_id = sa.id "
                + "JOIN products p ON p.id = i.product_id "
                + "ORDER BY sa.id DESC, i.id";
        List<Sale> sales = new ArrayList<>();
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            Sale current = null;
            while (rs.next()) {
                // Одна строка результата = один товар. Пока id продажи тот же,
                // добавляем товары в неё, сменился - начинаем новую продажу
                if (current == null || current.getId() != rs.getInt("sale_id")) {
                    current = readSale(rs);
                    sales.add(current);
                }
                current.addItem(readProduct(rs), rs.getInt("quantity"), rs.getLong("item_price"));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось загрузить продажи", e);
        }
        return sales;
    }

    @Override
    public void save(Sale sale) throws AppException {
        try (Connection connection = connect()) {
            connection.setAutoCommit(false); // начало транзакции
            try {
                int saleId = insertSale(connection, sale);
                for (SaleItem item : sale.getItems()) {
                    insertItem(connection, saleId, item);
                    decreaseStock(connection, sale.getStore().getId(), item);
                }
                connection.commit();
            } catch (SQLException | AppException e) {
                connection.rollback(); // что-то пошло не так, отменяем все изменения
                throw e;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось оформить продажу", e);
        }
    }

    @Override
    public void cancel(int saleId) throws AppException {
        try (Connection connection = connect()) {
            connection.setAutoCommit(false);
            try {
                returnToStock(connection, saleId);
                // Строки из sale_items удалятся сами (ON DELETE CASCADE)
                try (PreparedStatement statement = connection.prepareStatement("DELETE FROM sales WHERE id = ?")) {
                    statement.setInt(1, saleId);
                    checkUpdated(statement.executeUpdate());
                }
                connection.commit();
            } catch (SQLException | AppException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось отменить продажу", e);
        }
    }

    private int insertSale(Connection connection, Sale sale) throws SQLException {
        String sql = "INSERT INTO sales (sale_date, store_id, employee_id) VALUES (?, ?, ?)";
        // RETURN_GENERATED_KEYS: просим базу вернуть id новой продажи
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setDate(1, Date.valueOf(sale.getDate()));
            statement.setInt(2, sale.getStore().getId());
            statement.setInt(3, sale.getSeller().getId());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private void insertItem(Connection connection, int saleId, SaleItem item) throws SQLException {
        String sql = "INSERT INTO sale_items (sale_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, saleId);
            statement.setInt(2, item.getProduct().getId());
            statement.setInt(3, item.getQuantity());
            statement.setLong(4, item.getPrice());
            statement.executeUpdate();
        }
    }

    private void decreaseStock(Connection connection, int storeId, SaleItem item)
            throws SQLException, RepositoryException {
        // Условие quantity >= ? страхует, если два продавца одновременно продают последний товар:
        // у второго запрос не изменит ни одной строки
        String sql = "UPDATE stocks SET quantity = quantity - ? "
                + "WHERE store_id = ? AND product_id = ? AND quantity >= ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, item.getQuantity());
            statement.setInt(2, storeId);
            statement.setInt(3, item.getProduct().getId());
            statement.setInt(4, item.getQuantity());
            if (statement.executeUpdate() == 0) {
                throw new RepositoryException("Товар «" + item.getProduct().getName()
                        + "» только что продали. Проверьте остатки");
            }
        }
    }

    private void returnToStock(Connection connection, int saleId) throws SQLException {
        // Если строку остатка успели удалить, она создастся заново
        String sql = "INSERT INTO stocks (store_id, product_id, quantity) "
                + "SELECT sa.store_id, i.product_id, i.quantity "
                + "FROM sale_items i JOIN sales sa ON sa.id = i.sale_id WHERE sa.id = ? "
                + "ON DUPLICATE KEY UPDATE stocks.quantity = stocks.quantity + i.quantity";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, saleId);
            statement.executeUpdate();
        }
    }

    private Sale readSale(ResultSet rs) throws SQLException, AppException {
        Employee seller = readEmployee(rs, readStore(rs, "seller_store_"));
        return new Sale(rs.getInt("sale_id"), rs.getDate("sale_date").toLocalDate(),
                readStore(rs, "store_"), seller);
    }
}
