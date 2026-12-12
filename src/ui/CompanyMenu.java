package ui;

import dao.DepartmentDao;
import dao.EmployeeDao;
import dao.TaskDao;
import model.Department;
import model.Employee;
import model.Task;

import java.io.PrintStream;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

// Консольне меню: кожен пункт виконує запит до бази даних і виводить результат
public class CompanyMenu {
    private final DepartmentDao departments;
    private final EmployeeDao employees;
    private final TaskDao tasks;
    private final ConsoleInput input;
    private final PrintStream out;

    public CompanyMenu(DepartmentDao departments, EmployeeDao employees, TaskDao tasks,
                       ConsoleInput input, PrintStream out) {
        this.departments = departments;
        this.employees = employees;
        this.tasks = tasks;
        this.input = input;
        this.out = out;
    }

    public void run() {
        while (true) {
            printMenu();
            if (!input.hasNextLine()) {
                return;
            }
            String choice = input.readLine("Оберіть пункт меню:");
            try {
                switch (choice) {
                    case "1" -> showAllEmployees();
                    case "2" -> showAllTasks();
                    case "3" -> showDepartmentEmployees();
                    case "4" -> addTask();
                    case "5" -> showEmployeeTasks();
                    case "6" -> deleteEmployee();
                    case "0" -> {
                        return;
                    }
                    default -> out.println("Некоректний вибір. Введіть цифру від 0 до 6.");
                }
            } catch (SQLException e) {
                // Помилка бази не завершує програму: повідомляємо і повертаємось у меню
                out.println("Помилка бази даних [" + e.getSQLState() + "]: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        out.println();
        out.println("================ МЕНЮ: КОМПАНІЯ ================");
        out.println("1. Усі співробітники");
        out.println("2. Усі завдання");
        out.println("3. Співробітники відділу");
        out.println("4. Додати завдання співробітнику");
        out.println("5. Завдання співробітника");
        out.println("6. Видалити співробітника");
        out.println("0. Вихід");
    }

    private void showAllEmployees() throws SQLException {
        List<Employee> list = employees.findAll();
        List<List<Object>> rows = new ArrayList<>();
        for (Employee e : list) {
            rows.add(Arrays.asList(e.id(), e.lastName(), e.firstName(), e.position(),
                    e.department().name()));
        }
        out.print(TablePrinter.format("Усі співробітники (" + list.size() + ")",
                List.of("№", "Прізвище", "Ім'я", "Посада", "Відділ"), rows));
    }

    private void showAllTasks() throws SQLException {
        List<Task> list = tasks.findAll();
        out.print(TablePrinter.format("Усі завдання (" + list.size() + ")",
                List.of("№", "Опис завдання", "№ співр.", "Виконавець"),
                list.stream().map(t -> List.<Object>of(t.id(), t.description(), t.employeeId(), t.assignee()))
                        .toList()));
    }

    private void showDepartmentEmployees() throws SQLException {
        List<List<Object>> rows = new ArrayList<>();
        for (Department d : departments.findAll()) {
            rows.add(Arrays.asList(d.id(), d.name(), d.phone()));
        }
        out.print(TablePrinter.format("Відділи", List.of("№", "Назва", "Телефон"), rows));

        int id = input.readInt("Номер відділу:");
        Optional<Department> department = departments.findById(id);
        if (department.isEmpty()) {
            out.println("Відділу з номером " + id + " немає.");
            return;
        }
        List<Employee> list = employees.findByDepartment(id);
        String title = "Співробітники відділу \"" + department.get().name() + "\" (" + list.size() + ")";
        if (list.isEmpty()) {
            out.println(title + ": співробітників немає.");
            return;
        }
        out.print(TablePrinter.format(title, List.of("№", "Прізвище", "Ім'я", "Посада"),
                list.stream().map(e -> Arrays.<Object>asList(e.id(), e.lastName(), e.firstName(),
                        e.position())).toList()));
    }

    private void addTask() throws SQLException {
        Optional<Employee> employee = askEmployee();
        if (employee.isEmpty()) {
            return;
        }
        String description = input.readNonEmpty("Опис завдання (до " + TaskDao.MAX_DESCRIPTION + " символів):");
        try {
            int id = tasks.add(employee.get().id(), description);
            out.println("Додано завдання № " + id + " для співробітника " + employee.get().fullName() + ".");
            printTasks(employee.get());
        } catch (IllegalArgumentException e) {
            out.println("Завдання не додано: " + e.getMessage() + ".");
        }
    }

    private void showEmployeeTasks() throws SQLException {
        Optional<Employee> employee = askEmployee();
        if (employee.isPresent()) {
            printTasks(employee.get());
        }
    }

    private void deleteEmployee() throws SQLException {
        Optional<Employee> employee = askEmployee();
        if (employee.isEmpty()) {
            return;
        }
        Employee e = employee.get();
        int taskCount = tasks.findByEmployee(e.id()).size();
        String answer = input.readLine("Видалити співробітника " + e.fullName() + " (№ " + e.id()
                + ")? Завдань, які теж буде видалено: " + taskCount + ". Підтвердіть (так/ні):");
        if (!answer.equalsIgnoreCase("так")) {
            out.println("Видалення скасовано.");
            return;
        }
        EmployeeDao.DeletionResult result = employees.delete(e.id());
        if (result.deleted()) {
            out.println("Співробітника № " + e.id() + " видалено. Видалено завдань: " + result.deletedTasks() + ".");
        } else {
            out.println("Співробітника № " + e.id() + " вже немає в базі.");
        }
    }

    private Optional<Employee> askEmployee() throws SQLException {
        int id = input.readInt("Номер співробітника:");
        Optional<Employee> employee = employees.findById(id);
        if (employee.isEmpty()) {
            out.println("Співробітника з номером " + id + " немає.");
        }
        return employee;
    }

    private void printTasks(Employee employee) throws SQLException {
        List<Task> list = tasks.findByEmployee(employee.id());
        String title = "Завдання співробітника " + employee.fullName() + " (№ " + employee.id() + ")";
        if (list.isEmpty()) {
            out.println(title + ": завдань немає.");
            return;
        }
        out.print(TablePrinter.format(title, List.of("№", "Опис завдання"),
                list.stream().map(t -> List.<Object>of(t.id(), t.description())).toList()));
    }
}
