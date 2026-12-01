package employee.product;

import employee.common.DocNumbers;

import com.zaxxer.hikari.HikariDataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Product registry: CRUD for the Products screen, plus the picker and stock checks used by the sales screens. */
public class ProductDao {
    private final HikariDataSource dataSource;

    public ProductDao(HikariDataSource dataSource) {
        this.dataSource = dataSource;
    }

    public boolean addProduct(ProductModel p) {
        String sql = "INSERT INTO tblproduct (product_code, product_name, unit, unit_price, stock_qty) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, p.getProductCode());
            stmt.setString(2, p.getProductName());
            stmt.setString(3, p.getUnit());
            stmt.setBigDecimal(4, p.getUnitPrice());
            stmt.setInt(5, p.getStockQty());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding product: " + e.getMessage());
            return false;
        }
    }

    public boolean updateProduct(ProductModel p) {
        // product_code is not updated: it is generated once by the system and never changes
        String sql = "UPDATE tblproduct SET product_name = ?, unit = ?, unit_price = ?, stock_qty = ? WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, p.getProductName());
            stmt.setString(2, p.getUnit());
            stmt.setBigDecimal(3, p.getUnitPrice());
            stmt.setInt(4, p.getStockQty());
            stmt.setInt(5, p.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating product: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteProduct(int id) {
        String sql = "DELETE FROM tblproduct WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting product: " + e.getMessage());
            return false;
        }
    }

    public List<ProductModel> getAllProducts() {
        return query("SELECT * FROM tblproduct ORDER BY product_code");
    }

    /** Matches code, name or unit. */
    public List<ProductModel> searchProducts(String keyword) {
        String like = "%" + keyword + "%";
        return query("SELECT * FROM tblproduct WHERE product_code LIKE ? OR product_name LIKE ? OR unit LIKE ? "
                + "ORDER BY product_code", like, like, like);
    }

    public int countProducts() {
        return count("SELECT COUNT(*) FROM tblproduct");
    }

    /** True if another product (not excludeId) already has this name, ignoring case. */
    public boolean nameExists(String name, int excludeId) {
        return count("SELECT COUNT(*) FROM tblproduct WHERE LOWER(product_name) = LOWER(?) AND id <> ?", name, excludeId) > 0;
    }

    /** How many order lines use this product (such a product can't be deleted). */
    public int countUsage(String productCode) {
        return count("SELECT COUNT(*) FROM tblsales_order_item WHERE product_code = ?", productCode);
    }

    /** Next code in the P-0001, P-0002, ... sequence, or null on error. */
    public String generateNextCode() {
        return DocNumbers.next(dataSource, "tblproduct", "product_code", "P");
    }

    /** Current stock of a product, or -1 when it can't be read. */
    public int getStock(String productCode) {
        String sql = "SELECT stock_qty FROM tblproduct WHERE product_code = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, productCode);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error reading stock: " + e.getMessage());
        }
        return -1;
    }

    private int count(String sql, Object... params) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) stmt.setObject(i + 1, params[i]);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting products: " + e.getMessage());
        }
        return -1;
    }

    private List<ProductModel> query(String sql, Object... params) {
        List<ProductModel> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) stmt.setObject(i + 1, params[i]);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new ProductModel(rs.getInt("id"), rs.getString("product_code"), rs.getString("product_name"),
                            rs.getString("unit"), rs.getBigDecimal("unit_price"), rs.getInt("stock_qty")));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading products: " + e.getMessage());
        }
        return list;
    }
}
