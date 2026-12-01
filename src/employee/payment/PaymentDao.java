package employee.payment;

import employee.common.DocNumbers;

import com.zaxxer.hikari.HikariDataSource;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaymentDao {
    private final HikariDataSource dataSource;

    public PaymentDao(HikariDataSource dataSource) {
        this.dataSource = dataSource;
    }

    private static final String SELECT =
            "SELECT p.*, i.invoice_no, o.customer_code, c.customer_name, e.EmployeeName FROM tblsales_payment p "
          + "JOIN tblsales_invoice i ON i.id = p.invoice_id "
          + "JOIN tblsales_order o ON o.id = i.order_id "
          + "JOIN tblcustomer c ON c.customer_code = o.customer_code "
          + "JOIN tblemployee e ON e.id = p.employee_id ";

    // What has been settled on invoice i: the advance deducted + payments (not counting their excess)
    private static final String SETTLED =
            "(i.advance_applied + COALESCE((SELECT SUM(x.amount - x.excess_amount) FROM tblsales_payment x "
          + "WHERE x.invoice_id = i.id AND x.status = 'Posted'), 0))";

    /** Empty keyword = all payments; otherwise matches OR no, invoice no, customer, type, reference or status. */
    public List<PaymentModel> getPayments(String keyword) {
        String like = "%" + keyword + "%";
        return query(SELECT + "WHERE ? = '' OR p.payment_no LIKE ? OR i.invoice_no LIKE ? OR c.customer_name LIKE ? "
                + "OR p.payment_mode LIKE ? OR p.reference_no LIKE ? OR p.status LIKE ? ORDER BY p.id DESC",
                keyword, like, like, like, like, like, keyword + "%");
    }

    /** All payments of one invoice (the "many" side), oldest first. */
    public List<PaymentModel> getPaymentsByInvoice(int invoiceId) {
        return query(SELECT + "WHERE p.invoice_id = ? ORDER BY p.payment_date, p.id", invoiceId);
    }

    public PaymentModel getPayment(int id) {
        List<PaymentModel> list = query(SELECT + "WHERE p.id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    /** Official receipt numbers: OR-0001, OR-0002, ... */
    public String generateNextNo() {
        return DocNumbers.next(dataSource, "tblsales_payment", "payment_no", "OR");
    }

    /**
     * In ONE transaction: locks the invoice, works out its balance, saves the payment, and sets the
     * invoice to Partially Paid or Paid. Anything paid above the balance is the excess: it is saved on
     * the payment and added to the customer's advance (deducted from their next invoice).
     * Returns the new id, or 0 if the invoice is no longer open.
     */
    public int postPayment(PaymentModel p) {
        String lock = "SELECT i.total_amount - " + SETTLED + ", i.status, o.customer_code "
                    + "FROM tblsales_invoice i JOIN tblsales_order o ON o.id = i.order_id WHERE i.id = ? FOR UPDATE";
        String insert = "INSERT INTO tblsales_payment (payment_no, invoice_id, payment_date, payment_mode, reference_no, "
                      + "amount, excess_amount, employee_id, status, remarks) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'Posted', ?)";
        String setStatus = "UPDATE tblsales_invoice SET status = ? WHERE id = ?";
        String addAdvance = "UPDATE tblcustomer SET advance_balance = advance_balance + ? WHERE customer_code = ?";
        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement l = conn.prepareStatement(lock);
                 PreparedStatement ins = conn.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement st = conn.prepareStatement(setStatus);
                 PreparedStatement adv = conn.prepareStatement(addAdvance)) {
                l.setInt(1, p.getInvoiceId());
                BigDecimal balance;
                String customerCode;
                try (ResultSet rs = l.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return 0;
                    }
                    balance = rs.getBigDecimal(1);
                    String status = rs.getString(2);
                    customerCode = rs.getString(3);
                    if (!("Unpaid".equals(status) || "Partially Paid".equals(status)) || balance.signum() <= 0) {
                        conn.rollback();
                        return 0;
                    }
                }
                BigDecimal excess = p.getAmount().subtract(balance).max(BigDecimal.ZERO);
                ins.setString(1, p.getPaymentNo());
                ins.setInt(2, p.getInvoiceId());
                ins.setDate(3, Date.valueOf(p.getPaymentDate()));
                ins.setString(4, p.getPaymentMode());
                ins.setString(5, p.getReferenceNo());
                ins.setBigDecimal(6, p.getAmount());
                ins.setBigDecimal(7, excess);
                ins.setInt(8, p.getEmployeeId());
                ins.setString(9, p.getRemarks());
                ins.executeUpdate();
                int id;
                try (ResultSet keys = ins.getGeneratedKeys()) {
                    keys.next();
                    id = keys.getInt(1);
                }
                st.setString(1, p.getAmount().compareTo(balance) >= 0 ? "Paid" : "Partially Paid");
                st.setInt(2, p.getInvoiceId());
                st.executeUpdate();
                if (excess.signum() > 0) {
                    adv.setBigDecimal(1, excess);
                    adv.setString(2, customerCode);
                    adv.executeUpdate();
                }
                conn.commit();
                return id;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Error posting payment: " + e.getMessage());
            return 0;
        }
    }

    /**
     * In ONE transaction: Posted -> Void (e.g. a bounced check or a wrong entry). Its excess is taken back
     * from the customer's advance, and the invoice goes back to Unpaid / Partially Paid.
     * Returns null on success, or the reason it could not be voided.
     */
    public String voidPayment(int paymentId) {
        String find = "SELECT p.invoice_id, p.excess_amount, o.customer_code FROM tblsales_payment p "
                    + "JOIN tblsales_invoice i ON i.id = p.invoice_id JOIN tblsales_order o ON o.id = i.order_id "
                    + "WHERE p.id = ? AND p.status = 'Posted' FOR UPDATE";
        String takeBack = "UPDATE tblcustomer SET advance_balance = advance_balance - ? "
                        + "WHERE customer_code = ? AND advance_balance >= ?";
        String voidIt = "UPDATE tblsales_payment SET status = 'Void' WHERE id = ?";
        String recompute = "UPDATE tblsales_invoice i SET i.status = CASE "
                + "WHEN " + SETTLED + " = 0 THEN 'Unpaid' "
                + "WHEN " + SETTLED + " >= i.total_amount THEN 'Paid' "
                + "ELSE 'Partially Paid' END WHERE i.id = ? AND i.status <> 'Void'";
        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement f = conn.prepareStatement(find);
                 PreparedStatement t = conn.prepareStatement(takeBack);
                 PreparedStatement v = conn.prepareStatement(voidIt);
                 PreparedStatement r = conn.prepareStatement(recompute)) {
                f.setInt(1, paymentId);
                int invoiceId;
                BigDecimal excess;
                String customerCode;
                try (ResultSet rs = f.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return "The payment is no longer Posted.";
                    }
                    invoiceId = rs.getInt(1);
                    excess = rs.getBigDecimal(2);
                    customerCode = rs.getString(3);
                }
                if (excess.signum() > 0) {
                    t.setBigDecimal(1, excess);
                    t.setString(2, customerCode);
                    t.setBigDecimal(3, excess);
                    if (t.executeUpdate() == 0) {
                        conn.rollback();
                        return "Its excess of " + excess + " was already deducted from another invoice.\n"
                                + "Void that invoice first so the advance comes back.";
                    }
                }
                v.setInt(1, paymentId);
                v.executeUpdate();
                r.setInt(1, invoiceId);
                r.executeUpdate();
                conn.commit();
                return null;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Error voiding payment: " + e.getMessage());
            return "Database error: " + e.getMessage();
        }
    }

    /** Report: collections per payment type (Posted payments only). */
    public List<Object[]> getModeSummary() {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT payment_mode, COUNT(*) AS cnt, MIN(payment_date) AS first_date, "
                   + "MAX(payment_date) AS last_date, COALESCE(SUM(amount), 0) AS total "
                   + "FROM tblsales_payment WHERE status = 'Posted' GROUP BY payment_mode ORDER BY total DESC";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[]{rs.getString("payment_mode"), rs.getInt("cnt"),
                        rs.getDate("first_date").toString(), rs.getDate("last_date").toString(), rs.getBigDecimal("total")});
            }
        } catch (SQLException e) {
            System.err.println("Error loading payment report: " + e.getMessage());
        }
        return rows;
    }

    private List<PaymentModel> query(String sql, Object... params) {
        List<PaymentModel> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) stmt.setObject(i + 1, params[i]);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new PaymentModel(rs.getInt("id"), rs.getString("payment_no"), rs.getInt("invoice_id"),
                            rs.getString("invoice_no"), rs.getString("customer_code"), rs.getString("customer_name"),
                            rs.getDate("payment_date").toLocalDate(), rs.getString("payment_mode"),
                            rs.getString("reference_no"), rs.getBigDecimal("amount"), rs.getBigDecimal("excess_amount"),
                            rs.getInt("employee_id"), rs.getString("EmployeeName"),
                            rs.getString("status"), rs.getString("remarks")));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading payments: " + e.getMessage());
        }
        return list;
    }
}
