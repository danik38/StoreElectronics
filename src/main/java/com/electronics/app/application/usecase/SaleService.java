package com.electronics.app.application.usecase;

import com.electronics.app.application.dto.SaleDto;
import com.electronics.app.domain.entity.Employee;
import com.electronics.app.domain.entity.Sale;
import com.electronics.app.domain.entity.SaleItem;
import com.electronics.app.domain.entity.Stock;
import com.electronics.app.domain.entity.Store;
import com.electronics.app.domain.exception.AppException;
import com.electronics.app.domain.exception.ValidationException;
import com.electronics.app.domain.repository.EmployeeRepository;
import com.electronics.app.domain.repository.SaleRepository;
import com.electronics.app.domain.repository.StockRepository;
import com.electronics.app.domain.repository.StoreRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SaleService implements SaleUseCase {

    private final SaleRepository saleRepository;
    private final StoreRepository storeRepository;
    private final EmployeeRepository employeeRepository;
    private final StockRepository stockRepository;

    public SaleService(SaleRepository saleRepository, StoreRepository storeRepository,
                       EmployeeRepository employeeRepository, StockRepository stockRepository) {
        this.saleRepository = saleRepository;
        this.storeRepository = storeRepository;
        this.employeeRepository = employeeRepository;
        this.stockRepository = stockRepository;
    }

    @Override
    public List<SaleDto> getAll() throws AppException {
        List<SaleDto> result = new ArrayList<>();
        for (Sale sale : saleRepository.findAll()) {
            result.add(toDto(sale));
        }
        return result;
    }

    @Override
    public void create(int storeId, int employeeId, Map<Integer, Integer> quantities) throws AppException {
        if (quantities.isEmpty()) {
            throw new ValidationException("Добавьте в продажу хотя бы один товар");
        }

        Store store = storeRepository.findById(storeId);
        Employee seller = employeeRepository.findById(employeeId);
        if (!seller.worksIn(store)) {
            throw new ValidationException("Этот сотрудник работает в другом магазине");
        }

        // Остатки выбранного магазина: id товара -> остаток
        Map<Integer, Stock> stocks = new HashMap<>();
        for (Stock stock : stockRepository.findByStore(storeId)) {
            stocks.put(stock.getProduct().getId(), stock);
        }

        Sale sale = new Sale(LocalDate.now(), store, seller);
        for (int productId : quantities.keySet()) {
            Stock stock = stocks.get(productId);
            if (stock == null) {
                throw new ValidationException("Выбранного товара нет в этом магазине");
            }
            int quantity = quantities.get(productId);
            stock.checkEnough(quantity);
            sale.addItem(stock.getProduct(), quantity);
        }
        saleRepository.save(sale);
    }

    @Override
    public void cancel(int saleId) throws AppException {
        saleRepository.cancel(saleId);
    }

    private SaleDto toDto(Sale sale) {
        String products = "";
        for (SaleItem item : sale.getItems()) {
            if (!products.isEmpty()) {
                products += ", ";
            }
            products += item.getProduct().getName() + " x" + item.getQuantity();
        }
        return new SaleDto(sale.getId(), sale.getDate(), sale.getStore().getName(),
                sale.getSeller().getFullName(), products, sale.getTotal());
    }
}
