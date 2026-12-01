package employee.customer;

import com.zaxxer.hikari.HikariDataSource;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDao {
    private final HikariDataSource dataSource;

    public CustomerDao(HikariDataSource dataSource) {
        this.dataSource = dataSource;
    }

    public boolean addCustomer(CustomerModel customer) {
        String sql = "INSERT INTO tblcustomer (customer_code, customer_name, credit_limit) VALUES (?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customer.getCustomerCode());
            stmt.setString(2, customer.getCustomerName());
            stmt.setBigDecimal(3, customer.getCreditLimit());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding customer: " + e.getMessage());
            return false;
        }
    }

    public boolean updateCustomer(CustomerModel customer) {
        // customer_code is not updated: it is generated once by the system and never changes
        String sql = "UPDATE tblcustomer SET customer_name = ?, credit_limit = ? WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customer.getCustomerName());
            stmt.setBigDecimal(2, customer.getCreditLimit());
            stmt.setInt(3, customer.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating customer: " + e.getMessage());
            return false;
        }
    }

    /** Deletes the customer; its contacts and addresses are removed by the database (ON DELETE CASCADE). */
    public boolean deleteCustomer(int id) {
        String sql = "DELETE FROM tblcustomer WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting customer: " + e.getMessage());
            return false;
        }
    }

    // Each customer row also carries a summary of its child rows:
    // the default phone/email from tblcustomer_contact and how many contacts/addresses it has
    private static final String SELECT_WITH_CHILD_SUMMARY =
            "SELECT c.*, "
          + "(SELECT k.phone FROM tblcustomer_contact k WHERE k.customer_code = c.customer_code AND k.is_default = 1 LIMIT 1) AS default_phone, "
          + "(SELECT k.email FROM tblcustomer_contact k WHERE k.customer_code = c.customer_code AND k.is_default = 1 LIMIT 1) AS default_email, "
          + "(SELECT COUNT(*) FROM tblcustomer_contact k WHERE k.customer_code = c.customer_code) AS contact_count, "
          + "(SELECT COUNT(*) FROM tblcustomer_address a WHERE a.customer_code = c.customer_code) AS address_count "
          + "FROM tblcustomer c ";

    public List<CustomerModel> getAllCustomers() {
        List<CustomerModel> list = new ArrayList<>();
        String sql = SELECT_WITH_CHILD_SUMMARY + "ORDER BY c.id DESC";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            System.err.println("Error loading customers: " + e.getMessage());
        }
        return list;
    }

    /*
     * Search by exact ID (when the keyword is a number), or partial match on code, name,
     * any of the customer's phones/emails, or any of its addresses (street, city, province).
     */
    public List<CustomerModel> searchCustomers(String keyword) {
        String sql = SELECT_WITH_CHILD_SUMMARY
                   + "WHERE c.id = ? OR c.customer_code LIKE ? OR c.customer_name LIKE ? "
                   + "OR EXISTS (SELECT 1 FROM tblcustomer_contact k WHERE k.customer_code = c.customer_code AND (k.phone LIKE ? OR k.email LIKE ?)) "
                   + "OR EXISTS (SELECT 1 FROM tblcustomer_address a WHERE a.customer_code = c.customer_code AND (a.street LIKE ? OR a.city LIKE ? OR a.province LIKE ?)) "
                   + "ORDER BY c.id DESC";
        List<CustomerModel> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            // -1 never matches an ID, so non-numeric keywords only use the LIKE matches
            int id = keyword.matches("\\d{1,9}") ? Integer.parseInt(keyword) : -1;
            stmt.setInt(1, id);
            String like = "%" + keyword + "%";
            for (int i = 2; i <= 8; i++) stmt.setString(i, like);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error searching customers: " + e.getMessage());
        }
        return list;
    }

    public int countCustomers() {
        String sql = "SELECT COUNT(*) FROM tblcustomer";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            System.err.println("Error counting customers: " + e.getMessage());
            return 0;
        }
    }

    /** Excess payments kept on the customer's account (deducted from their next invoice), or null on error. */
    public BigDecimal getAdvanceBalance(String customerCode) {
        String sql = "SELECT advance_balance FROM tblcustomer WHERE customer_code = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customerCode);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            System.err.println("Error reading customer advance: " + e.getMessage());
            return null;
        }
    }

    /** True if another customer (id != excludeId) already uses this code. */
    public boolean codeExists(String code, int excludeId) {
        String sql = "SELECT COUNT(*) FROM tblcustomer WHERE customer_code = ? AND id <> ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, code);
            stmt.setInt(2, excludeId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking customer code: " + e.getMessage());
            return false;
        }
    }
    /** Next code in the C-0001, C-0002, ... sequence (highest existing C-number + 1), or null on error. */
    public String generateNextCode() {
           String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(customer_code, 3) AS UNSIGNED)), 0) + 1 "
                      + "FROM tblcustomer WHERE customer_code REGEXP '^C-[0-9]+$'";
           try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
               int next = rs.next() ? rs.getInt(1) : 1;
               return String.format("C-%04d", next);
           } catch (SQLException e) {
               System.err.println("Error generating code: " + e.getMessage());
               return null;
           }
    }
    private CustomerModel map(ResultSet rs) throws SQLException {
        return new CustomerModel(
                rs.getInt("id"),
                rs.getString("customer_code"),
                rs.getString("customer_name"),
                rs.getBigDecimal("credit_limit"),
                rs.getString("default_phone"),
                rs.getString("default_email"),
                rs.getInt("contact_count"),
                rs.getInt("address_count"));
    }
}
