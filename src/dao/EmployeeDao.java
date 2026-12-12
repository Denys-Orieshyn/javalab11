package dao;

import model.Department;
import model.Employee;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Запити до таблиці employees (разом з даними відділу через JOIN)
public class EmployeeDao {
    private static final String SELECT = """
            SELECT e.emp_id, e.last_name, e.first_name, e.position,
                   d.dept_id, d.name, d.phone
            FROM employees e
            JOIN departments d ON d.dept_id = e.dept_id
            """;

    // Результат видалення: чи знайдено співробітника і скільки його завдань видалено разом з ним
    public record DeletionResult(boolean deleted, int deletedTasks) {
    }

    private final Connection connection;

    public EmployeeDao(Connection connection) {
        this.connection = connection;
    }

    // Список усіх співробітників
    public List<Employee> findAll() throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT + "ORDER BY e.emp_id")) {
            return list(statement);
        }
    }

    // Співробітники зазначеного відділу
    public List<Employee> findByDepartment(int departmentId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                SELECT + "WHERE e.dept_id = ? ORDER BY e.last_name, e.first_name")) {
            statement.setInt(1, departmentId);
            return list(statement);
        }
    }

    public Optional<Employee> findById(int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT + "WHERE e.emp_id = ?")) {
            statement.setInt(1, id);
            List<Employee> found = list(statement);
            return found.isEmpty() ? Optional.empty() : Optional.of(found.getFirst());
        }
    }

    /**
     * Видаляє співробітника. Зовнішній ключ tasks.emp_id не дозволяє видалити співробітника,
     * поки в нього є завдання, тому спочатку видаляються завдання, потім сам співробітник.
     * Обидва запити виконуються в одній транзакції: або видаляється все, або нічого.
     */
    public DeletionResult delete(int id) throws SQLException {
        boolean autoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try (PreparedStatement deleteTasks = connection.prepareStatement("DELETE FROM tasks WHERE emp_id = ?");
             PreparedStatement deleteEmployee = connection.prepareStatement("DELETE FROM employees WHERE emp_id = ?")) {
            deleteTasks.setInt(1, id);
            int tasks = deleteTasks.executeUpdate();
            deleteEmployee.setInt(1, id);
            int employees = deleteEmployee.executeUpdate();
            if (employees == 0) {
                connection.rollback();          // співробітника немає — нічого не змінюємо
                return new DeletionResult(false, 0);
            }
            connection.commit();
            return new DeletionResult(true, tasks);
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(autoCommit);
        }
    }

    private static List<Employee> list(PreparedStatement statement) throws SQLException {
        try (ResultSet rs = statement.executeQuery()) {
            List<Employee> result = new ArrayList<>();
            while (rs.next()) {
                Department department = DepartmentDao.map(rs);
                result.add(new Employee(rs.getInt("emp_id"), rs.getString("last_name"),
                        rs.getString("first_name"), rs.getString("position"), department));
            }
            return result;
        }
    }
}
