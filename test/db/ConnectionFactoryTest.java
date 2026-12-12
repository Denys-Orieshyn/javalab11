package db;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class ConnectionFactoryTest {

    @Test
    @DisplayName("Параметри з'єднання читаються з файлу властивостей")
    void readsProperties() {
        ConnectionFactory factory = ConnectionFactory.fromProperties("db-test.properties");
        assertEquals("jdbc:postgresql://localhost:5433/company_test", factory.getUrl());
        assertEquals("lab11", factory.getUser());
    }

    @Test
    @DisplayName("Відсутній файл властивостей -> IllegalStateException")
    void missingFile() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> ConnectionFactory.fromProperties("no-such.properties"));
        assertTrue(e.getMessage().contains("no-such.properties"));
    }

    @Test
    @DisplayName("Не задано db.url -> повідомлення з назвою параметра")
    void missingUrl() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> ConnectionFactory.fromProperties("db-broken.properties"));
        assertTrue(e.getMessage().contains("db.url"));
    }

    @Test
    @DisplayName("З'єднання з сервером PostgreSQL встановлюється")
    void connects() throws SQLException {
        assumeTrue(TestDatabase.isAvailable(), "сервер бази даних не запущено");
        try (Connection connection = TestDatabase.FACTORY.getConnection()) {
            DatabaseMetaData meta = connection.getMetaData();
            assertEquals("PostgreSQL", meta.getDatabaseProductName());
            assertTrue(connection.isValid(2));
        }
    }

    @Test
    @DisplayName("Неправильний пароль -> SQLException, а не зависання")
    void wrongPassword() {
        assumeTrue(TestDatabase.isAvailable(), "сервер бази даних не запущено");
        ConnectionFactory factory = new ConnectionFactory(TestDatabase.FACTORY.getUrl(), "lab11", "wrong");
        assertThrows(SQLException.class, factory::getConnection);
    }
}
