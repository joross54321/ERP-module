package employee.product;

import employee.common.SalesNavigator;

import com.zaxxer.hikari.HikariDataSource;

/**
 * Product - the Main Controller Class of the Product registry screen.
 *
 *   ProductManagementScreen (UI) -> Product (controller) -> ProductService -> ProductDao -> Database
 */
public class Product {

    private final ProductManagementScreen view;
    private final ProductService service;

    public Product(ProductManagementScreen view, HikariDataSource ds) {
        this.view = view;
        this.service = new ProductService(new ProductDao(ds));

        view.setUnits(ProductService.UNITS);

        view.addSaveListener(e -> save());
        view.addUpdateListener(e -> update());
        view.addDeleteListener(e -> delete());
        view.addClearListener(e -> view.clearForm());
        view.addSearchListener(e -> searchProducts());
        view.addSearchTypingListener(this::searchProducts);
        view.addTableSelectionListener(this::showSelectedProduct);
        SalesNavigator.wire(view, ds);

        loadProducts();
        view.clearForm();
    }

    private void save() {
        String[] code = new String[1];
        if (run(() -> code[0] = service.addProduct(readForm()), "Product added successfully!")) {
            loadProducts();
            view.selectProductByCode(code[0]);
        }
    }

    private void update() {
        if (view.getProductId() == 0) {
            view.showWarning("Select a product from the table to update.");
            return;
        }
        String code = view.getProductCode();
        if (run(() -> service.updateProduct(readForm()), "Product updated successfully!")) {
            loadProducts();
            view.selectProductByCode(code);
        }
    }

    private void delete() {
        ProductModel p = view.getSelectedProduct();
        if (p == null) {
            view.showWarning("Select a product from the table to delete.");
            return;
        }
        if (!view.confirm("Are you sure you want to delete product \"" + p.getProductName() + "\"?")) return;
        if (run(() -> service.deleteProduct(p), "Product deleted successfully.")) {
            view.clearForm();
            loadProducts();
        }
    }

    // --- Controller helper methods ---
    private boolean run(Runnable action, String successMessage) {
        try {
            action.run();
            view.showMessage(successMessage);
            return true;
        } catch (IllegalArgumentException ex) {
            view.showWarning(ex.getMessage());
        } catch (IllegalStateException ex) {
            view.showError(ex.getMessage());
        }
        return false;
    }

    private void loadProducts() {
        view.showProducts(service.searchProducts(view.getSearchKeyword()));
        view.setTotalProducts(service.countProducts());
    }

    private void searchProducts() {
        view.showProducts(service.searchProducts(view.getSearchKeyword()));
    }

    private void showSelectedProduct() {
        ProductModel p = view.getSelectedProduct();
        if (p != null) view.setFormData(p);
    }

    /** Reads the form; bad numbers throw IllegalArgumentException, shown as a warning by run(). */
    private ProductModel readForm() {
        return new ProductModel(view.getProductId(), view.getProductCode(), view.getProductName(), view.getUnit(),
                service.parsePrice(view.getPriceText()), service.parseStock(view.getStockText()));
    }
}
