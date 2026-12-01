package employee.salesinvoice;

import employee.common.DocNumbers;
import employee.common.LineItemModel;

import com.zaxxer.hikari.HikariDataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SalesInvoiceDao {
    private final HikariDataSource dataSource;

    public SalesInvoiceDao(HikariDataSource dataSource) {
        this.dataSource = dataSource;
    }

    // Payments received on an invoice, not counting the part that was excess (kept as the customer's advance)
    static final String PAYMENTS =
            "COALESCE((SELECT SUM(p.amount - p.excess_amount) FROM tblsales_payment p "
          + "WHERE p.invoice_id = i.id AND p.status = 'Posted'), 0)";

    private static final String SELECT =
            "SELECT i.*, o.order_no, o.customer_code, o.payment_mode, c.customer_name, " + PAYMENTS + " AS amount_paid "
          + "FROM tblsales_invoice i "
          + "JOIN tblsales_order o ON o.id = i.order_id "
          + "JOIN tblcustomer c ON c.customer_code = o.customer_code ";

    /** Empty keyword = all invoices; otherwise matches invoice no, order no, customer, mode or status. */
    public List<SalesInvoiceModel> getInvoices(String keyword) {
        String like = "%" + keyword + "%";
        return query(SELECT + "WHERE ? = '' OR i.invoice_no LIKE ? OR o.order_no LIKE ? "
                + "OR c.customer_name LIKE ? OR o.payment_mode LIKE ? OR i.status LIKE ? ORDER BY i.id DESC",
                keyword, like, like, like, like, keyword + "%");
    }

    /** Invoices that can still receive payments (for the Payments screen). */
    public List<SalesInvoiceModel> getOpenInvoices() {
        return query(SELECT + "WHERE i.status IN ('Unpaid', 'Partially Paid') ORDER BY i.due_date, i.id");
    }

    public SalesInvoiceModel getInvoice(int id) {
        List<SalesInvoiceModel> list = query(SELECT + "WHERE i.id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    public String generateNextNo() {
        return DocNumbers.next(dataSource, "tblsales_invoice", "invoice_no", "SI");
    }

    /**
     * In ONE transaction: marks the order Invoiced (only if still Confirmed), takes the sold quantities
     * out of stock, uses up the customer's advance that is deducted, and saves the invoice.
     * Returns the id, or 0 if anything fails (nothing is saved then).
     */
    public int addInvoice(SalesInvoiceModel inv, List<LineItemModel> items) {
        String invoiced = "UPDATE tblsales_order SET status = 'Invoiced' WHERE id = ? AND status = 'Confirmed'";
        String deduct = "UPDATE tblproduct SET stock_qty = stock_qty - ? WHERE product_code = ? AND stock_qty >= ?";
        String useAdvance = "UPDATE tblcustomer SET advance_balance = advance_balance - ? "
                          + "WHERE customer_code = ? AND advance_balance >= ?";
        String insert = "INSERT INTO tblsales_invoice (invoice_no, order_id, invoice_date, terms_days, due_date, "
                      + "subtotal, vat_amount, total_amount, advance_applied, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement o = conn.prepareStatement(invoiced);
                 PreparedStatement d = conn.prepareStatement(deduct);
                 PreparedStatement a = conn.prepareStatement(useAdvance);
                 PreparedStatement ins = conn.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
                o.setInt(1, inv.getOrderId());
                if (o.executeUpdate() == 0) { // already invoiced or cancelled by someone else
                    conn.rollback();
                    return 0;
                }
                for (LineItemModel i : items) {
                    d.setInt(1, i.getQuantity());
                    d.setString(2, i.getProductCode());
                    d.setInt(3, i.getQuantity());
                    if (d.executeUpdate() == 0) { // stock ran out since the check
                        conn.rollback();
                        return 0;
                    }
                }
                if (inv.getAdvanceApplied().signum() > 0) {
                    a.setBigDecimal(1, inv.getAdvanceApplied());
                    a.setString(2, inv.getCustomerCode());
                    a.setBigDecimal(3, inv.getAdvanceApplied());
                    if (a.executeUpdate() == 0) { // advance was used elsewhere since the check
                        conn.rollback();
                        return 0;
                    }
                }
                ins.setString(1, inv.getInvoiceNo());
                ins.setInt(2, inv.getOrderId());
                ins.setDate(3, Date.valueOf(inv.getInvoiceDate()));
                ins.setInt(4, inv.getTermsDays());
                ins.setDate(5, Date.valueOf(inv.getDueDate()));
                ins.setBigDecimal(6, inv.getSubtotal());
                ins.setBigDecimal(7, inv.getVatAmount());
                ins.setBigDecimal(8, inv.getTotalAmount());
                ins.setBigDecimal(9, inv.getAdvanceApplied());
                ins.setString(10, inv.getStatus());
                ins.executeUpdate();
                int id;
                try (ResultSet keys = ins.getGeneratedKeys()) {
                    keys.next();
                    id = keys.getInt(1);
                }
                conn.commit();
                return id;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Error adding invoice: " + e.getMessage());
            return 0;
        }
    }

    /**
     * In ONE transaction (only when the invoice has no Posted payments): the invoice becomes Void,
     * the customer gets back the advance that was deducted, the stock comes back, and the order
     * goes back to Confirmed so it can be invoiced again.
     */
    public boolean voidInvoice(int invoiceId, int orderId) {
        String voidIt = "UPDATE tblsales_invoice SET status = 'Void' WHERE id = ? AND status <> 'Void' "
                      + "AND NOT EXISTS (SELECT 1 FROM tblsales_payment p WHERE p.invoice_id = ? AND p.status = 'Posted')";
        String refund = "UPDATE tblcustomer c JOIN tblsales_order o ON o.customer_code = c.customer_code "
                      + "JOIN tblsales_invoice i ON i.order_id = o.id "
                      + "SET c.advance_balance = c.advance_balance + i.advance_applied WHERE i.id = ?";
        String reopen = "UPDATE tblsales_order SET status = 'Confirmed' WHERE id = ? AND status = 'Invoiced'";
        String restock = "UPDATE tblproduct p JOIN tblsales_order_item oi ON oi.product_code = p.product_code "
                       + "SET p.stock_qty = p.stock_qty + oi.quantity WHERE oi.order_id = ?";
        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement v = conn.prepareStatement(voidIt);
                 PreparedStatement f = conn.prepareStatement(refund);
                 PreparedStatement o = conn.prepareStatement(reopen);
                 PreparedStatement r = conn.prepareStatement(restock)) {
                v.setInt(1, invoiceId);
                v.setInt(2, invoiceId);
                o.setInt(1, orderId);
                if (v.executeUpdate() == 0 || o.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
                f.setInt(1, invoiceId);
                f.executeUpdate();
                r.setInt(1, orderId);
                r.executeUpdate();
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Error voiding invoice: " + e.getMessage());
            return false;
        }
    }

    /** Report: billed, paid and unpaid amounts per customer (Void invoices excluded). */
    public List<Object[]> getCustomerBalances() {
        List<Object[]> rows = new ArrayList<>();
        String paid = "(i.advance_applied + " + PAYMENTS + ")";
        String sql = "SELECT c.customer_code, c.customer_name, COUNT(*) AS cnt, "
                   + "COALESCE(SUM(i.total_amount), 0) AS billed, "
                   + "COALESCE(SUM(" + paid + "), 0) AS collected, "
                   + "COALESCE(SUM(i.total_amount - " + paid + "), 0) AS balance, "
                   + "COALESCE(SUM(CASE WHEN i.due_date < CURDATE() THEN i.total_amount - " + paid + " END), 0) AS overdue "
                   + "FROM tblsales_invoice i JOIN tblsales_order o ON o.id = i.order_id "
                   + "JOIN tblcustomer c ON c.customer_code = o.customer_code "
                   + "WHERE i.status <> 'Void' GROUP BY c.customer_code, c.customer_name ORDER BY balance DESC";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[]{rs.getString("customer_code"), rs.getString("customer_name"), rs.getInt("cnt"),
                        rs.getBigDecimal("billed"), rs.getBigDecimal("collected"),
                        rs.getBigDecimal("balance"), rs.getBigDecimal("overdue")});
            }
        } catch (SQLException e) {
            System.err.println("Error loading invoice report: " + e.getMessage());
        }
        return rows;
    }

    private List<SalesInvoiceModel> query(String sql, Object... params) {
        List<SalesInvoiceModel> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) stmt.setObject(i + 1, params[i]);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new SalesInvoiceModel(rs.getInt("id"), rs.getString("invoice_no"), rs.getInt("order_id"),
                            rs.getString("order_no"), rs.getString("customer_code"), rs.getString("customer_name"),
                            rs.getString("payment_mode"), rs.getDate("invoice_date").toLocalDate(), rs.getInt("terms_days"),
                            rs.getDate("due_date").toLocalDate(), rs.getBigDecimal("subtotal"),
                            rs.getBigDecimal("vat_amount"), rs.getBigDecimal("total_amount"),
                            rs.getBigDecimal("advance_applied"), rs.getBigDecimal("amount_paid"), rs.getString("status")));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading invoices: " + e.getMessage());
        }
        return list;
    }
}
