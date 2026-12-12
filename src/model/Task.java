package model;

// Завдання. assignee — прізвище та ім'я виконавця (з'єднання таблиць tasks і employees)
public record Task(int id, String description, int employeeId, String assignee) {
}
