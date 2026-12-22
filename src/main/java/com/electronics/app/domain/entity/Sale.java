package com.electronics.app.domain.entity;

import com.electronics.app.domain.exception.ValidationException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Продажа: где, кто, когда и какие товары продал. */
public class Sale extends BaseEntity {

    private final LocalDate date;
    private final Store store;
    private final Employee seller;

    // КОМПОЗИЦИЯ: строки создаются внутри продажи и без неё не существуют.
    // В базе то же самое: ON DELETE CASCADE у таблицы sale_items
    private final List<SaleItem> items = new ArrayList<>();

    public Sale(LocalDate date, Store store, Employee seller) {
        this(0, date, store, seller);
    }

    public Sale(int id, LocalDate date, Store store, Employee seller) {
        super(id);
        this.date = date;
        this.store = store;
        this.seller = seller;
    }

    // Новая продажа: берём текущую цену товара
    public void addItem(Product product, int quantity) throws ValidationException {
        addItem(product, quantity, product.getPrice());
    }

    // ПЕРЕГРУЗКА метода: при чтении из базы нужна старая цена, по которой продали
    public void addItem(Product product, int quantity, long price) throws ValidationException {
        items.add(new SaleItem(product, quantity, price));
    }

    public long getTotal() {
        long total = 0;
        for (SaleItem item : items) {
            total += item.getSum();
        }
        return total;
    }

    // Отдаём копию списка, чтобы снаружи нельзя было поменять состав продажи
    public List<SaleItem> getItems() {
        return new ArrayList<>(items);
    }

    public LocalDate getDate() {
        return date;
    }

    public Store getStore() {
        return store;
    }

    public Employee getSeller() {
        return seller;
    }
}
