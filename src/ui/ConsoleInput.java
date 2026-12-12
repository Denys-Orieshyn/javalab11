package ui;

import java.util.Scanner;

// Введення даних з клавіатури з перевіркою коректності
public class ConsoleInput {
    private final Scanner scanner;

    public ConsoleInput() {
        this(new Scanner(System.in));
    }

    // Конструктор для тестів: можна передати Scanner, що читає з рядка
    public ConsoleInput(Scanner scanner) {
        this.scanner = scanner;
    }

    // Читає рядок. Якщо введення закінчилось (Ctrl+D / Ctrl+Z), кидає NoSuchElementException
    public String readLine(String prompt) {
        System.out.print(prompt + " ");
        return scanner.nextLine().trim();
    }

    // Читає непорожній рядок
    public String readNonEmpty(String prompt) {
        while (true) {
            String line = readLine(prompt);
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Значення не може бути порожнім, спробуйте ще раз.");
        }
    }

    // Читає ціле число; при некоректному введенні просить ввести ще раз
    public int readInt(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("\"" + line + "\" — не ціле число, спробуйте ще раз.");
            }
        }
    }

    public boolean hasNextLine() {
        try {
            return scanner.hasNextLine();
        } catch (IllegalStateException e) {
            return false;
        }
    }
}
