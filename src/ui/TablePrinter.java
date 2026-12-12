package ui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Форматує результати запитів у текстову таблицю. Ширина стовпця — за найдовшим значенням,
 * числові стовпці вирівнюються праворуч, NULL з бази показується як "—".
 */
public final class TablePrinter {
    static final String NULL_VALUE = "—";

    private TablePrinter() {
    }

    public static String format(String title, List<String> headers, List<List<Object>> rows) {
        int columns = headers.size();
        List<String[]> cells = new ArrayList<>();
        for (List<Object> row : rows) {
            if (row.size() != columns) {
                throw new IllegalArgumentException("У рядку " + row.size() + " значень, а стовпців " + columns);
            }
            cells.add(row.stream().map(v -> v == null ? NULL_VALUE : String.valueOf(v)).toArray(String[]::new));
        }

        int[] widths = new int[columns];
        boolean[] numeric = new boolean[columns];
        Arrays.fill(numeric, !rows.isEmpty());
        for (int c = 0; c < columns; c++) {
            widths[c] = headers.get(c).length();
            for (int r = 0; r < rows.size(); r++) {
                widths[c] = Math.max(widths[c], cells.get(r)[c].length());
                numeric[c] &= rows.get(r).get(c) instanceof Number;
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=== ").append(title).append(" ===\n");
        String line = "-".repeat(Arrays.stream(widths).sum() + 3 * columns - 1) + "\n";
        sb.append(line);
        appendRow(sb, headers.toArray(String[]::new), widths, numeric);
        sb.append(line);
        for (String[] row : cells) {
            appendRow(sb, row, widths, numeric);
        }
        sb.append(line);
        return sb.toString();
    }

    private static void appendRow(StringBuilder sb, String[] values, int[] widths, boolean[] numeric) {
        StringBuilder row = new StringBuilder();
        for (int c = 0; c < values.length; c++) {
            String format = numeric[c] ? "%" + widths[c] + "s" : "%-" + widths[c] + "s";
            row.append(' ').append(String.format(format, values[c]));
            if (c < values.length - 1) {
                row.append(" |");
            }
        }
        sb.append(row.toString().stripTrailing()).append('\n');
    }
}
