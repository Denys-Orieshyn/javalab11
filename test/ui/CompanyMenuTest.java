package ui;

import dao.DepartmentDao;
import dao.EmployeeDao;
import dao.TaskDao;
import db.TestDatabase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

// Сценарії меню з введенням з рядка і перевіркою виведеного тексту
class CompanyMenuTest {
    private Connection connection;
    private final PrintStream originalOut = System.out;

    @BeforeEach
    void setUp() throws Exception {
        assumeTrue(TestDatabase.isAvailable(), "сервер бази даних не запущено");
        connection = TestDatabase.freshConnection();
    }

    @AfterEach
    void tearDown() throws SQLException {
        System.setOut(originalOut);
        if (connection != null) {
            connection.close();
        }
    }

    private String run(String keyboard) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        System.setOut(out);                     // ConsoleInput друкує підказки в System.out
        new CompanyMenu(new DepartmentDao(connection), new EmployeeDao(connection), new TaskDao(connection),
                new ConsoleInput(new Scanner(keyboard)), out).run();
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("Пункт 4: завдання додається і показується в списку співробітника")
    void addTask() {
        String output = run("4\n4\nНове завдання\n0\n");
        assertTrue(output.contains("Додано завдання № 13 для співробітника Ткаченко Максим."));
        assertTrue(output.contains(" 13 | Нове завдання"));
    }

    @Test
    @DisplayName("Пункт 6: відповідь «ні» скасовує видалення")
    void cancelDelete() throws SQLException {
        String output = run("6\n1\nні\n0\n");
        assertTrue(output.contains("Видалення скасовано."));
        assertTrue(new EmployeeDao(connection).findById(1).isPresent());
    }

    @Test
    @DisplayName("Пункт 3: неіснуючий відділ і некоректний пункт меню")
    void invalidInput() {
        String output = run("3\nабв\n7\n9\n0\n");
        assertTrue(output.contains("\"абв\" — не ціле число"));
        assertTrue(output.contains("Відділу з номером 7 немає."));
        assertTrue(output.contains("Некоректний вибір. Введіть цифру від 0 до 6."));
    }
}
