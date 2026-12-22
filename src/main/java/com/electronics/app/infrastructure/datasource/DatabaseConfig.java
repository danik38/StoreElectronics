package com.electronics.app.infrastructure.datasource;

import com.electronics.app.domain.exception.RepositoryException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Читает настройки из db.properties и открывает соединения с MySQL. */
public class DatabaseConfig {

    private static final String FILE_NAME = "/db.properties";

    private final String url;
    private final String user;
    private final String password;

    public DatabaseConfig() throws RepositoryException {
        Properties properties = new Properties();
        // try-with-resources сам закроет файл
        try (InputStream input = DatabaseConfig.class.getResourceAsStream(FILE_NAME)) {
            if (input == null) {
                throw new RepositoryException("Не найден файл db.properties в папке resources");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new RepositoryException("Не удалось прочитать db.properties", e);
        }
        this.url = properties.getProperty("db.url");
        this.user = properties.getProperty("db.user");
        this.password = properties.getProperty("db.password");
    }

    // На каждую операцию своё соединение, поэтому потоки не мешают друг другу
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    // Проверка при запуске, чтобы сразу показать понятную ошибку
    public void checkConnection() throws RepositoryException {
        try (Connection connection = getConnection()) {
            if (!connection.isValid(3)) {
                throw new RepositoryException("База данных не отвечает");
            }
        } catch (SQLException e) {
            throw new RepositoryException("Нет подключения к базе данных. "
                    + "Проверьте, что MySQL запущен, а в db.properties верные логин и пароль.\n"
                    + "Причина: " + e.getMessage(), e);
        }
    }
}
