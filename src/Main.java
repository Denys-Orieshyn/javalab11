import dao.DepartmentDao;
import dao.EmployeeDao;
import dao.TaskDao;
import db.ConnectionFactory;
import ui.CompanyMenu;
import ui.ConsoleInput;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

/**
 * Лабораторна робота 11: робота з реляційною базою даних через JDBC.
 * Перед запуском: docker compose up -d (сервер PostgreSQL з таблицями і даними).
 */
public class Main {
    public static void main(String[] args) {
        ConnectionFactory factory = ConnectionFactory.fromProperties(ConnectionFactory.DEFAULT_PROPERTIES);
        try (Connection connection = factory.getConnection()) {
            DatabaseMetaData meta = connection.getMetaData();
            System.out.println("З'єднання встановлено: " + meta.getDatabaseProductName() + " "
                    + meta.getDatabaseProductVersion());
            System.out.println("База даних: " + factory.getUrl() + ", користувач " + factory.getUser());

            CompanyMenu menu = new CompanyMenu(new DepartmentDao(connection), new EmployeeDao(connection),
                    new TaskDao(connection), new ConsoleInput(), System.out);
            menu.run();
            System.out.println("З'єднання з базою даних закрито.");
        } catch (SQLException e) {
            System.out.println("Не вдалося з'єднатися з базою даних " + factory.getUrl() + ":");
            System.out.println(e.getMessage());
            System.out.println("Запустіть сервер командою: docker compose up -d");
        }
    }
}
