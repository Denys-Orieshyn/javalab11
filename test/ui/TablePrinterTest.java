package ui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TablePrinterTest {

    @Test
    @DisplayName("Ширина стовпців за найдовшим значенням, числа праворуч")
    void layout() {
        String table = TablePrinter.format("Тест", List.of("№", "Назва"),
                List.of(List.of(1, "Один"), List.of(10, "Десять")));
        assertEquals("""
                === Тест ===
                -------------
                  № | Назва
                -------------
                  1 | Один
                 10 | Десять
                -------------
                """, table);
    }

    @Test
    @DisplayName("NULL з бази показується як «—»")
    void nullValue() {
        String table = TablePrinter.format("Т", List.of("Посада"), List.of(Arrays.asList((Object) null)));
        assertTrue(table.contains(" " + TablePrinter.NULL_VALUE + "\n"));
    }

    @Test
    @DisplayName("Кількість значень не збігається з кількістю стовпців -> IllegalArgumentException")
    void wrongRowSize() {
        assertThrows(IllegalArgumentException.class,
                () -> TablePrinter.format("Т", List.of("A", "B"), List.of(List.of(1))));
    }
}
