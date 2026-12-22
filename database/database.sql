-- База данных для проекта «Сеть магазинов электроники»
-- Внимание: скрипт удаляет старую базу electronics_store и создаёт её заново

DROP DATABASE IF EXISTS electronics_store;
CREATE DATABASE electronics_store CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE electronics_store;

CREATE TABLE stores (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    name    VARCHAR(100) NOT NULL,
    city    VARCHAR(100) NOT NULL,
    address VARCHAR(100) NOT NULL
);

CREATE TABLE products (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    category VARCHAR(100) NOT NULL,
    name     VARCHAR(100) NOT NULL,
    brand    VARCHAR(100) NOT NULL,
    price    BIGINT       NOT NULL
);

-- Один магазин - много сотрудников
CREATE TABLE employees (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    position  VARCHAR(100) NOT NULL,
    store_id  INT          NOT NULL,
    FOREIGN KEY (store_id) REFERENCES stores (id)
);

-- Связь многие ко многим: какой товар в каком магазине и сколько его
CREATE TABLE stocks (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    store_id   INT NOT NULL,
    product_id INT NOT NULL,
    quantity   INT NOT NULL,
    UNIQUE (store_id, product_id),
    FOREIGN KEY (store_id) REFERENCES stores (id),
    FOREIGN KEY (product_id) REFERENCES products (id)
);

CREATE TABLE sales (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    sale_date   DATE NOT NULL,
    store_id    INT  NOT NULL,
    employee_id INT  NOT NULL,
    FOREIGN KEY (store_id) REFERENCES stores (id),
    FOREIGN KEY (employee_id) REFERENCES employees (id)
);

-- Строки продажи. Удалили продажу - удалились и строки
CREATE TABLE sale_items (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    sale_id    INT    NOT NULL,
    product_id INT    NOT NULL,
    quantity   INT    NOT NULL,
    price      BIGINT NOT NULL, -- цена на момент продажи
    FOREIGN KEY (sale_id) REFERENCES sales (id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products (id)
);

-- Тестовые данные (все имена и адреса выдуманы)
INSERT INTO stores (name, city, address) VALUES
    ('Электроника на Абая', 'Алматы', 'пр. Абая, 52'),
    ('Электроника Центр', 'Астана', 'ул. Кенесары, 40'),
    ('Электроника Юг', 'Шымкент', 'ул. Байтурсынова, 18');

INSERT INTO products (category, name, brand, price) VALUES
    ('Смартфон', 'Galaxy S24', 'Samsung', 379990),
    ('Смартфон', 'iPhone 15', 'Apple', 429990),
    ('Ноутбук', 'IdeaPad 3', 'Lenovo', 259990),
    ('Ноутбук', 'MacBook Air 13', 'Apple', 549990),
    ('Телевизор', 'OLED C3 55', 'LG', 699990),
    ('Аксессуар', 'Наушники Tune 520', 'JBL', 24990),
    ('Аксессуар', 'Мышь M185', 'Logitech', 8990);

INSERT INTO employees (full_name, position, store_id) VALUES
    ('Сериков Арман', 'Продавец', 1),
    ('Ким Виктория', 'Старший продавец', 1),
    ('Омарова Дина', 'Продавец', 2),
    ('Петров Илья', 'Продавец', 3);

INSERT INTO stocks (store_id, product_id, quantity) VALUES
    (1, 1, 8), (1, 2, 5), (1, 3, 6), (1, 6, 20), (1, 7, 15),
    (2, 1, 4), (2, 4, 3), (2, 5, 2), (2, 6, 12),
    (3, 2, 3), (3, 3, 4), (3, 7, 10);

INSERT INTO sales (sale_date, store_id, employee_id) VALUES
    ('2026-12-18', 1, 1),
    ('2026-12-20', 2, 3);

INSERT INTO sale_items (sale_id, product_id, quantity, price) VALUES
    (1, 1, 1, 379990),
    (1, 6, 1, 24990),
    (2, 5, 1, 719990);
