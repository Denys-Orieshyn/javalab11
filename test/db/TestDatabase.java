package db;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Тестова база company_test (параметри — у test-resources/db-test.properties).
 * Перед кожним тестом таблиці створюються і наповнюються заново тими самими скриптами,
 * що й робоча база, тому тести не залежать один від одного і не змінюють базу company.
 */
public final class TestDatabase {
    public static final ConnectionFactory FACTORY = ConnectionFactory.fromProperties("db-test.properties");
    private static final Path[] SCRIPTS = {Path.of("sql", "01_schema.sql"), Path.of("sql", "02_data.sql")};

    private static Boolean available;

    private TestDatabase() {
    }

    // Чи запущено сервер (якщо ні, тести з базою пропускаються, а не падають)
    public static synchronized boolean isAvailable() {
        if (available == null) {
            try (Connection connection = FACTORY.getConnection()) {
                available = connection.isValid(2);
            } catch (SQLException e) {
                System.err.println("Тестова база недоступна (docker compose up -d): " + e.getMessage());
                available = false;
            }
        }
        return available;
    }

    // Нове з'єднання з базою, приведеною до початкового стану
    public static Connection freshConnection() throws SQLException, IOException {
        Connection connection = FACTORY.getConnection();
        try (Statement statement = connection.createStatement()) {
            for (Path script : SCRIPTS) {
                for (String sql : splitStatements(Files.readString(script, StandardCharsets.UTF_8))) {
                    statement.execute(sql);
                }
            }
        }
        return connection;
    }

    // Розбиває SQL-скрипт на окремі команди: прибирає коментарі "--" і ділить за ";"
    static String[] splitStatements(String script) {
        String withoutComments = script.lines()
                .map(line -> line.replaceFirst("--.*$", ""))
                .reduce("", (a, b) -> a + b + "\n");
        return java.util.Arrays.stream(withoutComments.split(";"))
                .map(String::strip)
                .filter(s -> !s.isEmpty())
                .toArray(String[]::new);
    }
}
