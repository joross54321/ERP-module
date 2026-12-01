package employee.customercontact;

import com.zaxxer.hikari.HikariDataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Database access for tblcustomer_contact (the "many" side of Customer -> Contacts). */
public class CustomerContactDao {
    private final HikariDataSource dataSource;

    public CustomerContactDao(HikariDataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** All contacts that belong to one customer, default contact first. */
    public List<CustomerContactModel> getContactsByCustomer(String customerCode) {
        String sql = "SELECT * FROM tblcustomer_contact WHERE customer_code = ? ORDER BY is_default DESC, contact_type";
        List<CustomerContactModel> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customerCode);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error loading contacts: " + e.getMessage());
        }
        return list;
    }

    public int countByCustomer(String customerCode) {
        String sql = "SELECT COUNT(*) FROM tblcustomer_contact WHERE customer_code = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customerCode);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            System.err.println("Error counting contacts: " + e.getMessage());
            return 0;
        }
    }

    /** True if another contact (id != excludeId) of the same customer already has this type. */
    public boolean typeExists(String customerCode, String contactType, int excludeId) {
        String sql = "SELECT COUNT(*) FROM tblcustomer_contact WHERE customer_code = ? AND contact_type = ? AND id <> ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customerCode);
            stmt.setString(2, contactType);
            stmt.setInt(3, excludeId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking contact type: " + e.getMessage());
            return false;
        }
    }

    /**
     * Inserts the contact. If it is the default, the customer's other contacts are
     * un-marked in the same transaction so there is only one default contact.
     */
    public boolean addContact(CustomerContactModel c) {
        String sql = "INSERT INTO tblcustomer_contact (customer_code, contact_type, phone, email, is_default) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                if (c.isDefault()) clearDefault(conn, c.getCustomerCode(), 0);
                stmt.setString(1, c.getCustomerCode());
                stmt.setString(2, c.getContactType());
                stmt.setString(3, emptyToNull(c.getPhone()));
                stmt.setString(4, emptyToNull(c.getEmail()));
                stmt.setBoolean(5, c.isDefault());
                boolean ok = stmt.executeUpdate() > 0;
                conn.commit();
                return ok;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Error adding contact: " + e.getMessage());
            return false;
        }
    }

    /** Updates the contact; same one-default rule as addContact. */
    public boolean updateContact(CustomerContactModel c) {
        String sql = "UPDATE tblcustomer_contact SET contact_type = ?, phone = ?, email = ?, is_default = ? WHERE id = ? AND customer_code = ?";
        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                if (c.isDefault()) clearDefault(conn, c.getCustomerCode(), c.getId());
                stmt.setString(1, c.getContactType());
                stmt.setString(2, emptyToNull(c.getPhone()));
                stmt.setString(3, emptyToNull(c.getEmail()));
                stmt.setBoolean(4, c.isDefault());
                stmt.setInt(5, c.getId());
                stmt.setString(6, c.getCustomerCode());
                boolean ok = stmt.executeUpdate() > 0;
                conn.commit();
                return ok;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Error updating contact: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteContact(int id) {
        String sql = "DELETE FROM tblcustomer_contact WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting contact: " + e.getMessage());
            return false;
        }
    }

    private void clearDefault(Connection conn, String customerCode, int exceptId) throws SQLException {
        String sql = "UPDATE tblcustomer_contact SET is_default = 0 WHERE customer_code = ? AND id <> ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customerCode);
            stmt.setInt(2, exceptId);
            stmt.executeUpdate();
        }
    }

    private static String emptyToNull(String s) { return s == null || s.isEmpty() ? null : s; }

    private CustomerContactModel map(ResultSet rs) throws SQLException {
        return new CustomerContactModel(
                rs.getInt("id"),
                rs.getString("customer_code"),
                rs.getString("contact_type"),
                rs.getString("phone"),
                rs.getString("email"),
                rs.getBoolean("is_default"));
    }
}
