package dao;

import model.Task;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Запити до таблиці tasks
public class TaskDao {
    public static final int MAX_DESCRIPTION = 50;           // VARCHAR(50)
    private static final String FOREIGN_KEY_VIOLATION = "23503";

    private static final String SELECT = """
            SELECT t.task_id, t.description, t.emp_id, e.last_name, e.first_name
            FROM tasks t
            JOIN employees e ON e.emp_id = t.emp_id
            """;

    private final Connection connection;

    public TaskDao(Connection connection) {
        this.connection = connection;
    }

    // Список усіх завдань
    public List<Task> findAll() throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT + "ORDER BY t.task_id")) {
            return list(statement);
        }
    }

    // Завдання зазначеного співробітника
    public List<Task> findByEmployee(int employeeId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                SELECT + "WHERE t.emp_id = ? ORDER BY t.task_id")) {
            statement.setInt(1, employeeId);
            return list(statement);
        }
    }

    /**
     * Додає завдання співробітнику і повертає номер, згенерований базою даних.
     *
     * @throws IllegalArgumentException якщо опис порожній або довший за 50 символів,
     *                                  або співробітника з таким номером немає
     */
    public int add(int employeeId, String description) throws SQLException {
        String text = description == null ? "" : description.strip();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("Опис завдання не може бути порожнім");
        }
        if (text.length() > MAX_DESCRIPTION) {
            throw new IllegalArgumentException("Опис завдання довший за " + MAX_DESCRIPTION
                    + " символів (" + text.length() + ")");
        }
        String sql = "INSERT INTO tasks (description, emp_id) VALUES (?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, new String[]{"task_id"})) {
            statement.setString(1, text);
            statement.setInt(2, employeeId);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        } catch (SQLException e) {
            // Зовнішній ключ employees_tasks_fk: завдання можна додати лише наявному співробітнику
            if (FOREIGN_KEY_VIOLATION.equals(e.getSQLState())) {
                throw new IllegalArgumentException("Співробітника з номером " + employeeId + " не існує", e);
            }
            throw e;
        }
    }

    private static List<Task> list(PreparedStatement statement) throws SQLException {
        try (ResultSet rs = statement.executeQuery()) {
            List<Task> result = new ArrayList<>();
            while (rs.next()) {
                result.add(new Task(rs.getInt("task_id"), rs.getString("description"), rs.getInt("emp_id"),
                        rs.getString("last_name") + " " + rs.getString("first_name")));
            }
            return result;
        }
    }
}
