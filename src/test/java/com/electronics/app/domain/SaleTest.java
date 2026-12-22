package com.electronics.app.domain;

import com.electronics.app.domain.entity.Employee;
import com.electronics.app.domain.entity.Product;
import com.electronics.app.domain.entity.Sale;
import com.electronics.app.domain.entity.Store;
import com.electronics.app.domain.exception.AppException;
import com.electronics.app.domain.exception.ValidationException;
import com.electronics.app.domain.factory.ProductFactory;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Проверка бизнес-правил. База здесь не нужна. */
class SaleTest {

    private final ProductFactory factory = new ProductFactory();

    @Test
    void totalIsSumOfAllItems() throws AppException {
        Store store = new Store(1, "Центр", "Алматы", "Абая, 1");
        Sale sale = new Sale(LocalDate.now(), store, new Employee(1, "Иванов", "Продавец", store));

        sale.addItem(factory.create(1, "Смартфон", "S24", "Samsung", 300_000), 2);
        sale.addItem(factory.create(2, "Аксессуар", "Мышь", "Logitech", 9_000), 1);

        assertEquals(609_000, sale.getTotal());
    }

    @Test
    void eachCategoryHasItsOwnWarranty() throws AppException {
        Product phone = factory.create(1, "Смартфон", "S24", "Samsung", 300_000);
        Product laptop = factory.create(2, "Ноутбук", "IdeaPad", "Lenovo", 250_000);

        assertEquals(12, phone.getWarrantyMonths());
        assertEquals(24, laptop.getWarrantyMonths());
    }

    @Test
    void wrongDataIsRejected() {
        assertThrows(ValidationException.class, () -> new Store("  ", "Алматы", "Абая, 1"));
        assertThrows(ValidationException.class, () -> factory.create(1, "Смартфон", "S24", "Samsung", -5));
        assertThrows(ValidationException.class, () -> factory.create(1, "Мебель", "Стол", "X", 100));
    }
}
