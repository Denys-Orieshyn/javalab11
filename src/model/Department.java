package model;

// Відділ. phone може бути null — телефон необов'язковий
public record Department(int id, String name, String phone) {
}
