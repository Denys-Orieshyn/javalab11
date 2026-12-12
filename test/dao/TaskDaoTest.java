package dao;

import model.Task;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskDaoTest extends DatabaseTest {

    @Test
    @DisplayName("Усі завдання з іменами виконавців")
    void findAll() throws SQLException {
        List<Task> all = new TaskDao(connection).findAll();
        assertEquals(12, all.size());
        assertEquals(new Task(1, "Спроєктувати схему бази даних", 1, "Шевченко Олена"), all.getFirst());
        assertEquals("Руденко Оксана", all.getLast().assignee());
    }

    @Test
    @DisplayName("Завдання зазначеного співробітника")
    void findByEmployee() throws SQLException {
        TaskDao dao = new TaskDao(connection);
        assertEquals(List.of(3, 5), dao.findByEmployee(2).stream().map(Task::id).toList());
        assertTrue(dao.findByEmployee(10).isEmpty());
    }

    @Test
    @DisplayName("Додавання завдання: номер генерує база, завдання видно в списку")
    void add() throws SQLException {
        TaskDao dao = new TaskDao(connection);
        int id = dao.add(10, "  Налаштувати з'єднання з PostgreSQL  ");
        assertEquals(13, id);
        assertEquals(List.of(new Task(13, "Налаштувати з'єднання з PostgreSQL", 10, "Мороз Віктор")),
                dao.findByEmployee(10));
    }

    @Test
    @DisplayName("Опис довжиною рівно 50 символів додається")
    void addMaxLength() throws SQLException {
        TaskDao dao = new TaskDao(connection);
        dao.add(1, "я".repeat(TaskDao.MAX_DESCRIPTION));
        assertEquals(13, count("SELECT count(*) FROM tasks"));
    }

    @Test
    @DisplayName("Опис довший за 50 символів або порожній -> IllegalArgumentException")
    void invalidDescription() throws SQLException {
        TaskDao dao = new TaskDao(connection);
        assertThrows(IllegalArgumentException.class, () -> dao.add(1, "я".repeat(51)));
        assertThrows(IllegalArgumentException.class, () -> dao.add(1, "   "));
        assertThrows(IllegalArgumentException.class, () -> dao.add(1, null));
        assertEquals(12, count("SELECT count(*) FROM tasks"));
    }

    @Test
    @DisplayName("Завдання для неіснуючого співробітника -> помилка зовнішнього ключа")
    void addForUnknownEmployee() throws SQLException {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new TaskDao(connection).add(99, "Завдання"));
        assertTrue(e.getMessage().contains("99"));
        assertEquals("23503", ((SQLException) e.getCause()).getSQLState());
        assertEquals(12, count("SELECT count(*) FROM tasks"));
    }
}
