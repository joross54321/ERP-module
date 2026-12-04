package employee.product;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

public class ProductService {

    public static final List<String> UNITS = Arrays.asList("pc", "box", "pack", "ream", "set", "unit", "kg", "liter");
    public static final BigDecimal MAX_PRICE = new BigDecimal("1000000.00");
    public static final int MAX_STOCK = 1000000;

    private final ProductDao dao;

    public ProductService(ProductDao dao) {
        this.dao = dao;
    }

    public List<ProductModel> searchProducts(String keyword) {
        return keyword.isEmpty() ? dao.getAllProducts() : dao.searchProducts(keyword);
    }

    public List<ProductModel> getAllProducts() {
        return dao.getAllProducts();
    }

    public int countProducts() {
        return dao.countProducts();
    }

    public BigDecimal parsePrice(String text) {
        String t = text.replace(",", "").trim();
        if (t.isEmpty()) throw new IllegalArgumentException("Unit Price is required.");
        try {
            BigDecimal value = new BigDecimal(t);
            if (value.scale() > 2) throw new IllegalArgumentException("Unit Price can have at most 2 decimal places.");
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Unit Price must be a number (e.g. 250 or 99.50).");
        }
    }

    public int parseStock(String text) {
        String t = text.replace(",", "").trim();
        if (t.isEmpty()) return 0;
        try {
            return Integer.parseInt(t);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Stock Qty must be a whole number (e.g. 100).");
        }
    }

    public String addProduct(ProductModel form) {
        validate(form);

        String code = dao.generateNextCode();
        if (code == null) throw new IllegalStateException("Could not generate a Product Code. Please try again.");
        ProductModel p = new ProductModel(0, code, form.getProductName().trim(), form.getUnit(),
                form.getUnitPrice(), form.getStockQty());
        if (!dao.addProduct(p)) throw new IllegalStateException("Could not save the product. Please try again.");
        return code;
    }

    public void updateProduct(ProductModel form) {
        validate(form);
        ProductModel p = new ProductModel(form.getId(), form.getProductCode(), form.getProductName().trim(),
                form.getUnit(), form.getUnitPrice(), form.getStockQty());
        if (!dao.updateProduct(p)) throw new IllegalStateException("Could not update the product.");
    }

    public void deleteProduct(ProductModel p) {

        int used = dao.countUsage(p.getProductCode());
        if (used < 0) throw new IllegalStateException("Could not check if the product is in use.");
        if (used > 0) {
            throw new IllegalArgumentException(p.getProductName() + " is used in " + used
                    + " order line(s) and cannot be deleted.");
        }
        if (!dao.deleteProduct(p.getId())) throw new IllegalStateException("Could not delete the product.");
    }

    private void validate(ProductModel p) {
        String name = p.getProductName() == null ? "" : p.getProductName().trim();
        if (name.isEmpty()) throw new IllegalArgumentException("Product Name is required.");
        if (name.length() > 150) throw new IllegalArgumentException("Product Name can have at most 150 characters.");
        if (dao.nameExists(name, p.getId())) throw new IllegalArgumentException("A product named \"" + name + "\" already exists.");
        if (p.getUnit() == null || !UNITS.contains(p.getUnit())) throw new IllegalArgumentException("Select a unit.");
        if (p.getUnitPrice().signum() <= 0) throw new IllegalArgumentException("Unit Price must be greater than 0.");
        if (p.getUnitPrice().compareTo(MAX_PRICE) > 0) {
            throw new IllegalArgumentException("Unit Price cannot be more than 1,000,000.00.");
        }
        if (p.getStockQty() < 0 || p.getStockQty() > MAX_STOCK) {
            throw new IllegalArgumentException("Stock Qty must be from 0 to " + MAX_STOCK + ".");
        }
    }
}
