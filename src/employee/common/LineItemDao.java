package employee.common;

import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads/writes the child line items of sales orders.
 * itemTable/parentColumn are fixed names from the DAOs (never user input).
 */
public class LineItemDao {
    private final HikariDataSource dataSource;

    public LineItemDao(HikariDataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<LineItemModel> getItems(String itemTable, String parentColumn, int parentId) {
        List<LineItemModel> list = new ArrayList<>();
        String sql = "SELECT i.product_code, p.product_name, p.unit, i.quantity, i.unit_price, i.discount_pct "
                   + "FROM " + itemTable + " i JOIN tblproduct p ON p.product_code = i.product_code "
                   + "WHERE i." + parentColumn + " = ? ORDER BY i.id";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, parentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new LineItemModel(rs.getString("product_code"), rs.getString("product_name"),
                            rs.getString("unit"), rs.getInt("quantity"),
                            rs.getBigDecimal("unit_price"), rs.getBigDecimal("discount_pct")));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading items from " + itemTable + ": " + e.getMessage());
        }
        return list;
    }

    /** Inserts the items inside the caller's transaction. */
    public static void insertItems(Connection conn, String itemTable, String parentColumn, int parentId,
                                   List<LineItemModel> items) throws SQLException {
        String sql = "INSERT INTO " + itemTable + " (" + parentColumn
                   + ", product_code, quantity, unit_price, discount_pct, line_total) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (LineItemModel item : items) {
                stmt.setInt(1, parentId);
                stmt.setString(2, item.getProductCode());
                stmt.setInt(3, item.getQuantity());
                stmt.setBigDecimal(4, item.getUnitPrice());
                stmt.setBigDecimal(5, item.getDiscountPct());
                stmt.setBigDecimal(6, item.getLineTotal());
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }
}
