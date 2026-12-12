package dao;

import model.Department;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DepartmentDaoTest extends DatabaseTest {

    @Test
    @DisplayName("Усі відділи; пробіли CHAR(n) прибрано, порожній телефон = null")
    void findAll() throws SQLException {
        List<Department> all = new DepartmentDao(connection).findAll();
        assertEquals(4, all.size());
        assertEquals(new Department(1, "Відділ розробки", "+380442001001"), all.getFirst());
        assertEquals(new Department(4, "Відділ кадрів", null), all.get(3));
    }

    @Test
    @DisplayName("Пошук відділу за номером")
    void findById() throws SQLException {
        DepartmentDao dao = new DepartmentDao(connection);
        assertEquals("Бухгалтерія", dao.findById(3).orElseThrow().name());
        assertTrue(dao.findById(99).isEmpty());
    }
}
