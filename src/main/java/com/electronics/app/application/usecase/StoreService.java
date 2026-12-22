package com.electronics.app.application.usecase;

import com.electronics.app.application.dto.StoreDto;
import com.electronics.app.domain.entity.Employee;
import com.electronics.app.domain.entity.Store;
import com.electronics.app.domain.exception.AppException;
import com.electronics.app.domain.repository.EmployeeRepository;
import com.electronics.app.domain.repository.StoreRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StoreService implements StoreUseCase {

    // Зависим от интерфейсов, а не от MySQL (буква D в SOLID).
    // Готовые объекты приходят через конструктор из класса Main
    private final StoreRepository storeRepository;
    private final EmployeeRepository employeeRepository;

    public StoreService(StoreRepository storeRepository, EmployeeRepository employeeRepository) {
        this.storeRepository = storeRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    public List<StoreDto> getAll() throws AppException {
        List<Store> stores = storeRepository.findAll();

        // КОЛЛЕКЦИИ: по Map магазин находится сразу по id, без перебора всего списка
        Map<Integer, Store> storesById = new HashMap<>();
        for (Store store : stores) {
            storesById.put(store.getId(), store);
        }
        for (Employee employee : employeeRepository.findAll()) {
            Store store = storesById.get(employee.getStore().getId());
            if (store != null) {
                store.addEmployee(employee);
            }
        }

        List<StoreDto> result = new ArrayList<>();
        for (Store store : stores) {
            result.add(toDto(store));
        }
        return result;
    }

    @Override
    public void add(String name, String city, String address) throws AppException {
        storeRepository.save(new Store(name, city, address));
    }

    @Override
    public void update(int id, String name, String city, String address) throws AppException {
        storeRepository.update(new Store(id, name, city, address));
    }

    @Override
    public void delete(int id) throws AppException {
        storeRepository.delete(id);
    }

    private StoreDto toDto(Store store) {
        return new StoreDto(store.getId(), store.getName(), store.getCity(),
                store.getAddress(), store.getEmployeeCount());
    }
}
