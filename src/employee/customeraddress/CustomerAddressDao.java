package employee.customeraddress;

import com.zaxxer.hikari.HikariDataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Database access for tblcustomer_address (the "many" side of Customer -> Addresses). */
public class CustomerAddressDao {
    private final HikariDataSource dataSource;

    public CustomerAddressDao(HikariDataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** All addresses that belong to one customer, default address first. */
    public List<CustomerAddressModel> getAddressesByCustomer(String customerCode) {
        String sql = "SELECT * FROM tblcustomer_address WHERE customer_code = ? ORDER BY is_default DESC, address_type";
        List<CustomerAddressModel> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customerCode);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error loading addresses: " + e.getMessage());
        }
        return list;
    }

    public int countByCustomer(String customerCode) {
        String sql = "SELECT COUNT(*) FROM tblcustomer_address WHERE customer_code = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customerCode);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            System.err.println("Error counting addresses: " + e.getMessage());
            return 0;
        }
    }

    /** True if another address (id != excludeId) of the same customer already has this type. */
    public boolean typeExists(String customerCode, String addressType, int excludeId) {
        String sql = "SELECT COUNT(*) FROM tblcustomer_address WHERE customer_code = ? AND address_type = ? AND id <> ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customerCode);
            stmt.setString(2, addressType);
            stmt.setInt(3, excludeId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking address type: " + e.getMessage());
            return false;
        }
    }

    /**
     * Inserts the address. If it is the default, the customer's other addresses are
     * un-marked in the same transaction so there is only one default address.
     */
    public boolean addAddress(CustomerAddressModel a) {
        String sql = "INSERT INTO tblcustomer_address (customer_code, address_type, street, city, province, is_default) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                if (a.isDefault()) clearDefault(conn, a.getCustomerCode(), 0);
                stmt.setString(1, a.getCustomerCode());
                stmt.setString(2, a.getAddressType());
                stmt.setString(3, a.getStreet());
                stmt.setString(4, a.getCity());
                stmt.setString(5, a.getProvince());
                stmt.setBoolean(6, a.isDefault());
                boolean ok = stmt.executeUpdate() > 0;
                conn.commit();
                return ok;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Error adding address: " + e.getMessage());
            return false;
        }
    }

    /** Updates the address; same one-default rule as addAddress. */
    public boolean updateAddress(CustomerAddressModel a) {
        String sql = "UPDATE tblcustomer_address SET address_type = ?, street = ?, city = ?, province = ?, is_default = ? WHERE id = ? AND customer_code = ?";
        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                if (a.isDefault()) clearDefault(conn, a.getCustomerCode(), a.getId());
                stmt.setString(1, a.getAddressType());
                stmt.setString(2, a.getStreet());
                stmt.setString(3, a.getCity());
                stmt.setString(4, a.getProvince());
                stmt.setBoolean(5, a.isDefault());
                stmt.setInt(6, a.getId());
                stmt.setString(7, a.getCustomerCode());
                boolean ok = stmt.executeUpdate() > 0;
                conn.commit();
                return ok;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Error updating address: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteAddress(int id) {
        String sql = "DELETE FROM tblcustomer_address WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting address: " + e.getMessage());
            return false;
        }
    }

    private void clearDefault(Connection conn, String customerCode, int exceptId) throws SQLException {
        String sql = "UPDATE tblcustomer_address SET is_default = 0 WHERE customer_code = ? AND id <> ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customerCode);
            stmt.setInt(2, exceptId);
            stmt.executeUpdate();
        }
    }

    private CustomerAddressModel map(ResultSet rs) throws SQLException {
        return new CustomerAddressModel(
                rs.getInt("id"),
                rs.getString("customer_code"),
                rs.getString("address_type"),
                rs.getString("street"),
                rs.getString("city"),
                rs.getString("province"),
                rs.getBoolean("is_default"));
    }
}
