package com.electronics.app.domain.factory;

import com.electronics.app.domain.entity.Accessory;
import com.electronics.app.domain.entity.Laptop;
import com.electronics.app.domain.entity.Product;
import com.electronics.app.domain.entity.Smartphone;
import com.electronics.app.domain.entity.Television;
import com.electronics.app.domain.exception.ValidationException;

import java.util.List;

/**
 * ПАТТЕРН «Фабрика»: по названию категории создаёт нужный класс товара.
 * Новая категория = новый класс + строка здесь, остальной код не меняется.
 */
public class ProductFactory {

    public static final List<String> CATEGORIES = List.of(
            Smartphone.CATEGORY, Laptop.CATEGORY, Television.CATEGORY, Accessory.CATEGORY);

    public Product create(int id, String category, String name, String brand, long price)
            throws ValidationException {
        return switch (category) {
            case Smartphone.CATEGORY -> new Smartphone(id, name, brand, price);
            case Laptop.CATEGORY -> new Laptop(id, name, brand, price);
            case Television.CATEGORY -> new Television(id, name, brand, price);
            case Accessory.CATEGORY -> new Accessory(id, name, brand, price);
            default -> throw new ValidationException("Неизвестная категория: " + category);
        };
    }
}
