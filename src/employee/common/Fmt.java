package employee.common;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public final class Fmt {

    private Fmt() { }

    public static String money(BigDecimal value) {
        return new DecimalFormat("#,##0.00").format(value == null ? BigDecimal.ZERO : value);
    }

    public static String date(LocalDate d) {
        return d == null ? "" : d.toString();
    }

    public static LocalDate parseDate(String text, String fieldName) {
        String t = text == null ? "" : text.trim();
        if (t.isEmpty()) throw new IllegalArgumentException(fieldName + " is required (yyyy-MM-dd).");
        try {
            return LocalDate.parse(t);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(fieldName + " must be a valid date in yyyy-MM-dd format (e.g. 2026-12-04).");
        }
    }
}
