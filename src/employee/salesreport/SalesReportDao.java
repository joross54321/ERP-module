package employee.salesreport;

import com.zaxxer.hikari.HikariDataSource;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Read-only queries for the Sales Reports screen. A "sale" is a non-Void invoice dated in the
 * period; collections are Posted payments dated in the period.
 */
public class SalesReportDao {
    private final HikariDataSource dataSource;

    public SalesReportDao(HikariDataSource dataSource) {
        this.dataSource = dataSource;
    }

    // Settled on an invoice: the customer's advance deducted + payments (not counting their excess)
    private static final String PAID =
            "(i.advance_applied + COALESCE((SELECT SUM(p.amount - p.excess_amount) FROM tblsales_payment p "
          + "WHERE p.invoice_id = i.id AND p.status = 'Posted'), 0))";
    private static final String IN_PERIOD = "i.status <> 'Void' AND i.invoice_date BETWEEN ? AND ? ";

    /** Date, invoices, subtotal, VAT, total sales - one row per day. */
    public List<Object[]> dailySales(LocalDate from, LocalDate to) {
        return rows("SELECT i.invoice_date, COUNT(*), SUM(i.subtotal), SUM(i.vat_amount), SUM(i.total_amount) "
                + "FROM tblsales_invoice i WHERE " + IN_PERIOD + "GROUP BY i.invoice_date ORDER BY i.invoice_date", 5, from, to);
    }

    /** Month (yyyy-MM), invoices, subtotal, VAT, total sales - one row per month. */
    public List<Object[]> monthlySales(LocalDate from, LocalDate to) {
        return rows("SELECT DATE_FORMAT(i.invoice_date, '%Y-%m') AS month, COUNT(*), SUM(i.subtotal), SUM(i.vat_amount), "
                + "SUM(i.total_amount) FROM tblsales_invoice i WHERE " + IN_PERIOD + "GROUP BY month ORDER BY month", 5, from, to);
    }

    /** Customer code, name, invoices, total sales, paid, balance. */
    public List<Object[]> salesByCustomer(LocalDate from, LocalDate to) {
        return rows("SELECT c.customer_code, c.customer_name, COUNT(*), SUM(i.total_amount), SUM(" + PAID + "), "
                + "SUM(i.total_amount - " + PAID + ") FROM tblsales_invoice i "
                + "JOIN tblsales_order o ON o.id = i.order_id JOIN tblcustomer c ON c.customer_code = o.customer_code "
                + "WHERE " + IN_PERIOD + "GROUP BY c.customer_code, c.customer_name ORDER BY SUM(i.total_amount) DESC", 6, from, to);
    }

    /** Product code, name, unit, quantity sold, sales (VAT-exclusive line totals). */
    public List<Object[]> salesByProduct(LocalDate from, LocalDate to) {
        return rows("SELECT p.product_code, p.product_name, p.unit, SUM(oi.quantity), SUM(oi.line_total) "
                + "FROM tblsales_invoice i JOIN tblsales_order_item oi ON oi.order_id = i.order_id "
                + "JOIN tblproduct p ON p.product_code = oi.product_code "
                + "WHERE " + IN_PERIOD + "GROUP BY p.product_code, p.product_name, p.unit ORDER BY SUM(oi.line_total) DESC", 5, from, to);
    }

    /** Mode of payment, number of payments, amount collected (Posted payments in the period). */
    public List<Object[]> collectionsByMode(LocalDate from, LocalDate to) {
        return rows("SELECT payment_mode, COUNT(*), SUM(amount) FROM tblsales_payment "
                + "WHERE status = 'Posted' AND payment_date BETWEEN ? AND ? GROUP BY payment_mode ORDER BY SUM(amount) DESC", 3, from, to);
    }

    /** {total sales, invoice count, collected, unpaid balance} for the period. */
    public Object[] summary(LocalDate from, LocalDate to) {
        List<Object[]> s = rows("SELECT COALESCE(SUM(i.total_amount), 0), COUNT(*), COALESCE(SUM(i.total_amount - " + PAID + "), 0) "
                + "FROM tblsales_invoice i WHERE " + IN_PERIOD, 3, from, to);
        List<Object[]> c = rows("SELECT COALESCE(SUM(amount), 0) FROM tblsales_payment "
                + "WHERE status = 'Posted' AND payment_date BETWEEN ? AND ?", 1, from, to);
        if (s.isEmpty() || c.isEmpty()) return new Object[]{BigDecimal.ZERO, 0, BigDecimal.ZERO, BigDecimal.ZERO};
        return new Object[]{s.get(0)[0], ((Number) s.get(0)[1]).intValue(), c.get(0)[0], s.get(0)[2]};
    }

    private List<Object[]> rows(String sql, int columns, LocalDate from, LocalDate to) {
        List<Object[]> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(from));
            stmt.setDate(2, Date.valueOf(to));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Object[] r = new Object[columns];
                    for (int i = 0; i < columns; i++) r[i] = rs.getObject(i + 1);
                    list.add(r);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading sales report: " + e.getMessage());
        }
        return list;
    }
}
