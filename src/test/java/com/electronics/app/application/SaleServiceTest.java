package com.electronics.app.application;

import com.electronics.app.application.usecase.SaleService;
import com.electronics.app.domain.entity.Employee;
import com.electronics.app.domain.entity.Sale;
import com.electronics.app.domain.entity.Stock;
import com.electronics.app.domain.entity.Store;
import com.electronics.app.domain.exception.AppException;
import com.electronics.app.domain.exception.NotEnoughStockException;
import com.electronics.app.domain.exception.ValidationException;
import com.electronics.app.domain.factory.ProductFactory;
import com.electronics.app.domain.repository.EmployeeRepository;
import com.electronics.app.domain.repository.SaleRepository;
import com.electronics.app.domain.repository.StockRepository;
import com.electronics.app.domain.repository.StoreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Сервис проверяем без MySQL: вместо настоящих репозиториев подставляем Fake-объекты.
 * Это возможно, потому что сервис зависит от интерфейсов.
 */
class SaleServiceTest {

    private static final int PHONE_ID = 10;

    private final FakeSaleRepository sales = new FakeSaleRepository();
    private SaleService service;

    @BeforeEach
    void setUp() throws AppException {
        Store store = new Store(1, "Центр", "Алматы", "Абая, 1");
        Store otherStore = new Store(2, "Юг", "Шымкент", "Мира, 2");
        Stock stock = new Stock(store,
                new ProductFactory().create(PHONE_ID, "Смартфон", "S24", "Samsung", 300_000), 5);

        service = new SaleService(sales, new FakeStoreRepository(store),
                new FakeEmployeeRepository(new Employee(1, "Иванов", "Продавец", store),
                        new Employee(2, "Петров", "Продавец", otherStore)),
                new FakeStockRepository(stock));
    }

    @Test
    void saleIsSaved() throws AppException {
        service.create(1, 1, order(PHONE_ID, 2));
        assertEquals(600_000, sales.saved.getTotal());
    }

    @Test
    void cannotSellMoreThanInStock() {
        assertThrows(NotEnoughStockException.class, () -> service.create(1, 1, order(PHONE_ID, 6)));
        assertNull(sales.saved);
    }

    @Test
    void cannotSellZeroOrNothing() {
        assertThrows(ValidationException.class, () -> service.create(1, 1, order(PHONE_ID, 0)));
        assertThrows(ValidationException.class, () -> service.create(1, 1, new HashMap<>()));
    }

    @Test
    void sellerFromAnotherStoreIsRejected() {
        assertThrows(ValidationException.class, () -> service.create(1, 2, order(PHONE_ID, 1)));
    }

    private Map<Integer, Integer> order(int productId, int quantity) {
        Map<Integer, Integer> quantities = new HashMap<>();
        quantities.put(productId, quantity);
        return quantities;
    }

    // Простые заменители репозиториев: данные лежат в памяти

    private static class FakeSaleRepository implements SaleRepository {
        private Sale saved;

        @Override
        public List<Sale> findAll() {
            return List.of(saved);
        }

        @Override
        public void save(Sale sale) {
            saved = sale;
        }

        @Override
        public void cancel(int saleId) {
            saved = null;
        }
    }

    private static class FakeStoreRepository implements StoreRepository {
        private final Store store;

        FakeStoreRepository(Store store) {
            this.store = store;
        }

        @Override
        public List<Store> findAll() {
            return List.of(store);
        }

        @Override
        public Store findById(int id) {
            return store;
        }

        @Override
        public void save(Store store) {
        }

        @Override
        public void update(Store store) {
        }

        @Override
        public void delete(int id) {
        }
    }

    private static class FakeEmployeeRepository implements EmployeeRepository {
        private final Map<Integer, Employee> employees = new HashMap<>();

        FakeEmployeeRepository(Employee first, Employee second) {
            employees.put(first.getId(), first);
            employees.put(second.getId(), second);
        }

        @Override
        public List<Employee> findAll() {
            return List.copyOf(employees.values());
        }

        @Override
        public Employee findById(int id) {
            return employees.get(id);
        }

        @Override
        public void save(Employee employee) {
        }

        @Override
        public void update(Employee employee) {
        }

        @Override
        public void delete(int id) {
        }
    }

    private static class FakeStockRepository implements StockRepository {
        private final Stock stock;

        FakeStockRepository(Stock stock) {
            this.stock = stock;
        }

        @Override
        public List<Stock> findAll() {
            return List.of(stock);
        }

        @Override
        public List<Stock> findByStore(int storeId) {
            return List.of(stock);
        }

        @Override
        public Stock findById(int id) {
            return stock;
        }

        @Override
        public void save(Stock stock) {
        }

        @Override
        public void update(Stock stock) {
        }

        @Override
        public void delete(int id) {
        }
    }
}
