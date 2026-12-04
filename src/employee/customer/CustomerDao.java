package employee.customer;

import com.zaxxer.hikari.HikariDataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDao {
    private final HikariDataSource dataSource;

    public CustomerDao(HikariDataSource dataSource) {
        this.dataSource = dataSource;
    }

    public boolean addCustomer(CustomerModel customer) {
        String sql = "INSERT INTO tblcustomer (customer_code, customer_name) VALUES (?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customer.getCustomerCode());
            stmt.setString(2, customer.getCustomerName());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding customer: " + e.getMessage());
            return false;
        }
    }

    public boolean updateCustomer(CustomerModel customer) {

        String sql = "UPDATE tblcustomer SET customer_name = ? WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customer.getCustomerName());
            stmt.setInt(2, customer.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating customer: " + e.getMessage());
            return false;
        }
    }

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

    public List<CustomerModel> searchCustomers(String keyword) {
        String sql = SELECT_WITH_CHILD_SUMMARY
                   + "WHERE c.id = ? OR c.customer_code LIKE ? OR c.customer_name LIKE ? "
                   + "OR EXISTS (SELECT 1 FROM tblcustomer_contact k WHERE k.customer_code = c.customer_code AND (k.phone LIKE ? OR k.email LIKE ?)) "
                   + "OR EXISTS (SELECT 1 FROM tblcustomer_address a WHERE a.customer_code = c.customer_code AND (a.street LIKE ? OR a.city LIKE ? OR a.province LIKE ?)) "
                   + "ORDER BY c.id DESC";
        List<CustomerModel> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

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

    public boolean nameExists(String name, int excludeId) {
        String sql = "SELECT COUNT(*) FROM tblcustomer WHERE LOWER(TRIM(customer_name)) = LOWER(?) AND id <> ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name.trim());
            stmt.setInt(2, excludeId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking customer name: " + e.getMessage());
            return false;
        }
    }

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
                rs.getString("default_phone"),
                rs.getString("default_email"),
                rs.getInt("contact_count"),
                rs.getInt("address_count"));
    }
}
