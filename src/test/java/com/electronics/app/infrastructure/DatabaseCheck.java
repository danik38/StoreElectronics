package com.electronics.app.infrastructure;

import com.electronics.app.domain.entity.Employee;
import com.electronics.app.domain.entity.Product;
import com.electronics.app.domain.entity.Sale;
import com.electronics.app.domain.entity.Stock;
import com.electronics.app.domain.entity.Store;
import com.electronics.app.domain.exception.AppException;
import com.electronics.app.domain.exception.RepositoryException;
import com.electronics.app.domain.factory.ProductFactory;
import com.electronics.app.infrastructure.datasource.DatabaseConfig;
import com.electronics.app.infrastructure.repository.EmployeeRepositoryImpl;
import com.electronics.app.infrastructure.repository.ProductRepositoryImpl;
import com.electronics.app.infrastructure.repository.SaleRepositoryImpl;
import com.electronics.app.infrastructure.repository.StockRepositoryImpl;
import com.electronics.app.infrastructure.repository.StoreRepositoryImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Проверка CRUD и продаж на настоящей MySQL. Нужна созданная база и заполненный db.properties.
 * В имени нет слова Test, поэтому обычный mvn test этот класс пропускает.
 * Запуск: зелёная стрелка в IDEA. Все созданные записи тест за собой удаляет.
 */
class DatabaseCheck {

    private StoreRepositoryImpl stores;
    private ProductRepositoryImpl products;
    private EmployeeRepositoryImpl employees;
    private StockRepositoryImpl stocks;
    private SaleRepositoryImpl sales;

    @BeforeEach
    void connect() throws AppException {
        DatabaseConfig config = new DatabaseConfig();
        config.checkConnection();
        stores = new StoreRepositoryImpl(config);
        products = new ProductRepositoryImpl(config);
        employees = new EmployeeRepositoryImpl(config);
        stocks = new StockRepositoryImpl(config);
        sales = new SaleRepositoryImpl(config);
    }

    @Test
    void storeCrud() throws AppException {
        int before = stores.findAll().size();

        stores.save(new Store("Проверка", "Алматы", "Абая, 1"));          // Create
        Store saved = lastStore();                                         // Read
        assertEquals("Проверка", saved.getName());

        stores.update(new Store(saved.getId(), "Новое имя", "Астана", "Мира, 2")); // Update
        assertEquals("Новое имя", stores.findById(saved.getId()).getName());

        stores.delete(saved.getId());                                      // Delete
        assertEquals(before, stores.findAll().size());
        assertThrows(RepositoryException.class, () -> stores.findById(saved.getId()));
    }

    @Test
    void saleChangesStockAndCancelReturnsIt() throws AppException {
        Stock stock = createStock(5);
        Employee seller = lastEmployee();

        Sale sale = new Sale(LocalDate.now(), stock.getStore(), seller);
        sale.addItem(stock.getProduct(), 2);
        sales.save(sale);
        assertEquals(3, stocks.findById(stock.getId()).getQuantity());

        // Пока есть продажа, товар удалить нельзя
        assertThrows(RepositoryException.class, () -> products.delete(stock.getProduct().getId()));

        sales.cancel(sales.findAll().get(0).getId());
        assertEquals(5, stocks.findById(stock.getId()).getQuantity());
        deleteAll(stock, seller);
    }

    @Test
    void lastItemIsSoldOnlyOnce() throws Exception {
        Stock stock = createStock(1);
        Employee seller = lastEmployee();
        AtomicInteger sold = new AtomicInteger();

        // Два потока одновременно продают последнюю штуку
        ExecutorService pool = Executors.newFixedThreadPool(2);
        for (int i = 0; i < 2; i++) {
            pool.submit(() -> {
                try {
                    Sale sale = new Sale(LocalDate.now(), stock.getStore(), seller);
                    sale.addItem(stock.getProduct(), 1);
                    sales.save(sale);
                    sold.incrementAndGet();
                } catch (AppException e) {
                    System.out.println("Вторая продажа отклонена: " + e.getMessage());
                }
            });
        }
        pool.shutdown();
        pool.awaitTermination(10, TimeUnit.SECONDS);

        assertEquals(1, sold.get());
        assertEquals(0, stocks.findById(stock.getId()).getQuantity());
        sales.cancel(sales.findAll().get(0).getId());
        deleteAll(stock, seller);
    }

    // Отдельный магазин с продавцом и товаром, чтобы не трогать обычные данные
    private Stock createStock(int quantity) throws AppException {
        stores.save(new Store("Проверка", "Алматы", "Абая, 1"));
        Store store = lastStore();
        employees.save(new Employee("Тестов Тест", "Продавец", store));
        products.save(new ProductFactory().create(0, "Ноутбук", "Проверка", "Тест", 1000));
        List<Product> allProducts = products.findAll();
        Product product = allProducts.get(allProducts.size() - 1);
        stocks.save(new Stock(store, product, quantity));
        return stocks.findByStore(store.getId()).get(0);
    }

    private void deleteAll(Stock stock, Employee seller) throws AppException {
        stocks.delete(stock.getId());
        products.delete(stock.getProduct().getId());
        employees.delete(seller.getId());
        stores.delete(stock.getStore().getId());
    }

    private Store lastStore() throws AppException {
        List<Store> all = stores.findAll();
        return all.get(all.size() - 1);
    }

    private Employee lastEmployee() throws AppException {
        List<Employee> all = employees.findAll();
        return all.get(all.size() - 1);
    }
}
