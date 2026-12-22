package com.electronics.app.application.usecase;

import com.electronics.app.application.dto.StockDto;
import com.electronics.app.domain.entity.Product;
import com.electronics.app.domain.entity.Stock;
import com.electronics.app.domain.entity.Store;
import com.electronics.app.domain.exception.AppException;
import com.electronics.app.domain.exception.ValidationException;
import com.electronics.app.domain.repository.ProductRepository;
import com.electronics.app.domain.repository.StockRepository;
import com.electronics.app.domain.repository.StoreRepository;

import java.util.ArrayList;
import java.util.List;

public class StockService implements StockUseCase {

    private final StockRepository stockRepository;
    private final StoreRepository storeRepository;
    private final ProductRepository productRepository;

    public StockService(StockRepository stockRepository, StoreRepository storeRepository,
                        ProductRepository productRepository) {
        this.stockRepository = stockRepository;
        this.storeRepository = storeRepository;
        this.productRepository = productRepository;
    }

    @Override
    public List<StockDto> getAll() throws AppException {
        List<StockDto> result = new ArrayList<>();
        for (Stock stock : stockRepository.findAll()) {
            result.add(toDto(stock));
        }
        return result;
    }

    @Override
    public void add(int storeId, int productId, int quantity) throws AppException {
        // Один товар в одном магазине записан один раз, иначе запутаемся в количестве
        for (Stock stock : stockRepository.findByStore(storeId)) {
            if (stock.getProduct().getId() == productId) {
                throw new ValidationException("Этот товар уже есть в магазине. Измените его количество");
            }
        }
        Store store = storeRepository.findById(storeId);
        Product product = productRepository.findById(productId);
        stockRepository.save(new Stock(store, product, quantity));
    }

    @Override
    public void changeQuantity(int id, int quantity) throws AppException {
        Stock stock = stockRepository.findById(id);
        stock.setQuantity(quantity);
        stockRepository.update(stock);
    }

    @Override
    public void delete(int id) throws AppException {
        stockRepository.delete(id);
    }

    private StockDto toDto(Stock stock) {
        Store store = stock.getStore();
        Product product = stock.getProduct();
        return new StockDto(stock.getId(), store.getId(), store.getName(), product.getId(),
                product.getBrand() + " " + product.getName(), product.getPrice(), stock.getQuantity());
    }
}
