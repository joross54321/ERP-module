package employee.common;

import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Generates document numbers like SQ-0001, SO-0001, DR-0001, SI-0001 (highest existing + 1). */
public final class DocNumbers {

    private DocNumbers() { }

    /** Returns the next number for the prefix, or null on a database error. */
    public static String next(HikariDataSource ds, String table, String column, String prefix) {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(" + column + ", " + (prefix.length() + 2) + ") AS UNSIGNED)), 0) + 1 "
                   + "FROM " + table + " WHERE " + column + " REGEXP '^" + prefix + "-[0-9]+$'";
        try (Connection conn = ds.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return String.format("%s-%04d", prefix, rs.getInt(1));
        } catch (SQLException e) {
            System.err.println("Error generating " + prefix + " number: " + e.getMessage());
        }
        return null;
    }
}
