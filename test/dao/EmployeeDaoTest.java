package dao;

import model.Employee;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeDaoTest extends DatabaseTest {

    @Test
    @DisplayName("Усі співробітники за номером, з відділом; порожня посада = null")
    void findAll() throws SQLException {
        List<Employee> all = new EmployeeDao(connection).findAll();
        assertEquals(10, all.size());
        assertEquals(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10), all.stream().map(Employee::id).toList());
        Employee first = all.getFirst();
        assertEquals("Шевченко Олена", first.fullName());
        assertEquals("Відділ розробки", first.department().name());
        assertNull(all.get(3).position());
    }

    @Test
    @DisplayName("Співробітники відділу, впорядковані за прізвищем")
    void findByDepartment() throws SQLException {
        List<Employee> developers = new EmployeeDao(connection).findByDepartment(1);
        assertEquals(List.of("Бондаренко", "Коваленко", "Ткаченко", "Шевченко"),
                developers.stream().map(Employee::lastName).toList());
        assertTrue(developers.stream().allMatch(e -> e.department().id() == 1));
    }

    @Test
    @DisplayName("Неіснуючий відділ -> порожній список")
    void unknownDepartment() throws SQLException {
        assertTrue(new EmployeeDao(connection).findByDepartment(99).isEmpty());
    }

    @Test
    @DisplayName("Видалення співробітника разом з його завданнями")
    void deleteWithTasks() throws SQLException {
        EmployeeDao.DeletionResult result = new EmployeeDao(connection).delete(6);
        assertEquals(new EmployeeDao.DeletionResult(true, 2), result);
        assertEquals(0, count("SELECT count(*) FROM employees WHERE emp_id = 6"));
        assertEquals(0, count("SELECT count(*) FROM tasks WHERE emp_id = 6"));
        assertEquals(10, count("SELECT count(*) FROM tasks"));        // інші завдання на місці
        assertTrue(connection.getAutoCommit());                        // режим з'єднання відновлено
    }

    @Test
    @DisplayName("Видалення співробітника без завдань")
    void deleteWithoutTasks() throws SQLException {
        assertEquals(new EmployeeDao.DeletionResult(true, 0), new EmployeeDao(connection).delete(10));
        assertEquals(9, count("SELECT count(*) FROM employees"));
    }

    @Test
    @DisplayName("Неіснуючий співробітник -> нічого не видалено")
    void deleteUnknown() throws SQLException {
        assertEquals(new EmployeeDao.DeletionResult(false, 0), new EmployeeDao(connection).delete(99));
        assertEquals(10, count("SELECT count(*) FROM employees"));
        assertEquals(12, count("SELECT count(*) FROM tasks"));
    }

    @Test
    @DisplayName("Зовнішній ключ не дає видалити співробітника із завданнями напряму")
    void foreignKeyProtectsTasks() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            SQLException e = assertThrows(SQLException.class,
                    () -> statement.executeUpdate("DELETE FROM employees WHERE emp_id = 1"));
            assertEquals("23503", e.getSQLState());          // foreign_key_violation
        }
        assertEquals(10, count("SELECT count(*) FROM employees"));
    }
}
