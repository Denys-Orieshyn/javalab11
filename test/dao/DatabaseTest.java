package dao;

import db.TestDatabase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

// Спільна підготовка для тестів, яким потрібна база: свіжі дані перед кожним тестом
abstract class DatabaseTest {
    protected Connection connection;

    @BeforeEach
    void openDatabase() throws Exception {
        assumeTrue(TestDatabase.isAvailable(), "сервер бази даних не запущено");
        connection = TestDatabase.freshConnection();
    }

    @AfterEach
    void closeDatabase() throws SQLException {
        if (connection != null) {
            connection.close();
        }
    }

    protected int count(String sql) throws SQLException {
        try (Statement statement = connection.createStatement(); ResultSet rs = statement.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
