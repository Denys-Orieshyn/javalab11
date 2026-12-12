package dao;

import model.Department;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Запити до таблиці departments
public class DepartmentDao {
    private static final String SELECT = "SELECT dept_id, name, phone FROM departments";

    private final Connection connection;

    public DepartmentDao(Connection connection) {
        this.connection = connection;
    }

    public List<Department> findAll() throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " ORDER BY dept_id");
             ResultSet rs = statement.executeQuery()) {
            List<Department> result = new ArrayList<>();
            while (rs.next()) {
                result.add(map(rs));
            }
            return result;
        }
    }

    public Optional<Department> findById(int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE dept_id = ?")) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    static Department map(ResultSet rs) throws SQLException {
        return new Department(rs.getInt("dept_id"), trim(rs.getString("name")), trim(rs.getString("phone")));
    }

    // Стовпці CHAR(n) мають фіксовану довжину: СУБД доповнює значення пробілами до n символів
    static String trim(String value) {
        return value == null ? null : value.stripTrailing();
    }
}
