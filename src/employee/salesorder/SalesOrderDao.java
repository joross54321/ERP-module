package employee.salesorder;

import employee.common.DocNumbers;
import employee.common.LineItemDao;
import employee.common.LineItemModel;

import com.zaxxer.hikari.HikariDataSource;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SalesOrderDao {
    private static final String ITEM_TABLE = "tblsales_order_item";
    private static final String PARENT_COLUMN = "order_id";

    private final HikariDataSource dataSource;
    private final LineItemDao itemDao;

    public SalesOrderDao(HikariDataSource dataSource) {
        this.dataSource = dataSource;
        this.itemDao = new LineItemDao(dataSource);
    }

    private static final String SELECT =
            "SELECT o.*, c.customer_name, e.EmployeeName FROM tblsales_order o "
          + "JOIN tblcustomer c ON c.customer_code = o.customer_code "
          + "JOIN tblemployee e ON e.ID = o.employee_id ";

    /** Empty keyword = all orders; otherwise matches order no, customer code/name or status. */
    public List<SalesOrderModel> getOrders(String keyword) {
        String sql = SELECT + "WHERE ? = '' OR o.order_no LIKE ? OR o.customer_code LIKE ? "
                   + "OR c.customer_name LIKE ? OR o.status LIKE ? ORDER BY o.id DESC";
        String like = "%" + keyword + "%";
        return query(sql, keyword, like, like, like, keyword + "%");
    }

    /** Confirmed orders that are not invoiced yet (for the Sales Invoice screen). */
    public List<SalesOrderModel> getOrdersReadyForInvoice() {
        return query(SELECT + "WHERE o.status = 'Confirmed' ORDER BY o.id");
    }

    public SalesOrderModel getOrder(int id) {
        List<SalesOrderModel> list = query(SELECT + "WHERE o.id = ?", id);
        if (list.isEmpty()) return null;
        SalesOrderModel o = list.get(0);
        o.setItems(getItems(id));
        return o;
    }

    public List<LineItemModel> getItems(int orderId) {
        return itemDao.getItems(ITEM_TABLE, PARENT_COLUMN, orderId);
    }

    public String generateNextNo() {
        return DocNumbers.next(dataSource, "tblsales_order", "order_no", "SO");
    }

    /** Saves the order and its items in ONE transaction; returns the new id, or 0 on failure. */
    public int addOrder(SalesOrderModel o) {
        String sql = "INSERT INTO tblsales_order (order_no, customer_code, payment_mode, employee_id, order_date, "
                   + "required_date, status, total_amount) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ins = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ins.setString(1, o.getOrderNo());
                ins.setString(2, o.getCustomerCode());
                ins.setString(3, o.getPaymentMode());
                ins.setInt(4, o.getEmployeeId());
                ins.setDate(5, Date.valueOf(o.getOrderDate()));
                ins.setDate(6, Date.valueOf(o.getRequiredDate()));
                ins.setString(7, o.getStatus());
                ins.setBigDecimal(8, o.computeTotal());
                ins.executeUpdate();
                int id;
                try (ResultSet keys = ins.getGeneratedKeys()) {
                    keys.next();
                    id = keys.getInt(1);
                }
                LineItemDao.insertItems(conn, ITEM_TABLE, PARENT_COLUMN, id, o.getItems());
                conn.commit();
                return id;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Error creating sales order: " + e.getMessage());
            return 0;
        }
    }

    /** Cancels a Confirmed order (not invoiced yet). */
    public boolean cancelOrder(int id) {
        String sql = "UPDATE tblsales_order SET status = 'Cancelled' WHERE id = ? AND status = 'Confirmed'";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error cancelling sales order: " + e.getMessage());
            return false;
        }
    }

    public BigDecimal getCreditLimit(String customerCode) {
        return scalar("SELECT credit_limit FROM tblcustomer WHERE customer_code = ?", customerCode);
    }

    /**
     * What the customer owes on CREDIT: Confirmed credit orders + the unpaid balance of credit invoices.
     * Cash and Bank Transfer purchases are paid right away, so they never count against the credit limit.
     */
    public BigDecimal getOpenBalance(String customerCode) {
        return scalar("SELECT "
                + "COALESCE((SELECT SUM(total_amount) FROM tblsales_order "
                + "          WHERE customer_code = ? AND status = 'Confirmed' AND payment_mode = 'Credit'), 0) + "
                + "COALESCE((SELECT SUM(i.total_amount - i.advance_applied - COALESCE((SELECT SUM(p.amount - p.excess_amount) "
                + "          FROM tblsales_payment p WHERE p.invoice_id = i.id AND p.status = 'Posted'), 0)) "
                + "          FROM tblsales_invoice i JOIN tblsales_order o ON o.id = i.order_id "
                + "          WHERE o.customer_code = ? AND o.payment_mode = 'Credit' "
                + "            AND i.status IN ('Unpaid', 'Partially Paid')), 0)",
                customerCode, customerCode);
    }

    /** Report: orders per customer (cancelled orders not counted). */
    public List<Object[]> getCustomerSummary() {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT c.customer_code, c.customer_name, COUNT(*) AS cnt, "
                   + "SUM(o.status = 'Confirmed') AS pending, COALESCE(SUM(o.total_amount), 0) AS total "
                   + "FROM tblsales_order o JOIN tblcustomer c ON c.customer_code = o.customer_code "
                   + "WHERE o.status <> 'Cancelled' GROUP BY c.customer_code, c.customer_name ORDER BY total DESC";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[]{rs.getString("customer_code"), rs.getString("customer_name"),
                        rs.getInt("cnt"), rs.getInt("pending"), rs.getBigDecimal("total")});
            }
        } catch (SQLException e) {
            System.err.println("Error loading sales order report: " + e.getMessage());
        }
        return rows;
    }

    private BigDecimal scalar(String sql, Object... params) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) stmt.setObject(i + 1, params[i]);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal(1);
            }
        } catch (SQLException e) {
            System.err.println("Error reading credit data: " + e.getMessage());
        }
        return null;
    }

    private List<SalesOrderModel> query(String sql, Object... params) {
        List<SalesOrderModel> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) stmt.setObject(i + 1, params[i]);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new SalesOrderModel(rs.getInt("id"), rs.getString("order_no"),
                            rs.getString("customer_code"), rs.getString("customer_name"), rs.getString("payment_mode"),
                            rs.getInt("employee_id"), rs.getString("EmployeeName"),
                            rs.getDate("order_date").toLocalDate(), rs.getDate("required_date").toLocalDate(),
                            rs.getString("status"), rs.getBigDecimal("total_amount")));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading sales orders: " + e.getMessage());
        }
        return list;
    }
}
