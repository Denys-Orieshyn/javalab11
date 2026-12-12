package model;

// Співробітник. position може бути null — посада необов'язкова
public record Employee(int id, String lastName, String firstName, String position, Department department) {

    public String fullName() {
        return lastName + " " + firstName;
    }
}
