package db;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Properties;

/**
 * Створює з'єднання з базою даних. Параметри (URL, користувач, пароль) беруться з файлу
 * властивостей у class path, тому для іншої бази чи сервера код змінювати не потрібно.
 *
 * Драйвер JDBC окремо не завантажується (Class.forName): з JDBC 4.0 DriverManager сам знаходить
 * драйвери в class path через ServiceLoader.
 */
public class ConnectionFactory {
    public static final String DEFAULT_PROPERTIES = "db.properties";

    private final String url;
    private final String user;
    private final String password;

    public ConnectionFactory(String url, String user, String password) {
        this.url = Objects.requireNonNull(url, "url");
        this.user = Objects.requireNonNull(user, "user");
        this.password = Objects.requireNonNull(password, "password");
    }

    // Читає параметри з файлу властивостей у class path (наприклад, resources/db.properties)
    public static ConnectionFactory fromProperties(String resource) {
        Properties properties = new Properties();
        try (InputStream in = ConnectionFactory.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("Не знайдено файл властивостей " + resource);
            }
            properties.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Не вдалося прочитати файл " + resource, e);
        }
        return new ConnectionFactory(
                required(properties, "db.url", resource),
                required(properties, "db.user", resource),
                properties.getProperty("db.password", "").trim());
    }

    private static String required(Properties properties, String key, String resource) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("У файлі " + resource + " не задано параметр " + key);
        }
        return value.trim();
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public String getUrl() {
        return url;
    }

    public String getUser() {
        return user;
    }
}
