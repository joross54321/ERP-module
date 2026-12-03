package employee.salesorder;

import employee.common.Fmt;
import employee.common.LineItemModel;
import employee.common.Option;
import employee.common.RegistryLookup;
import employee.common.SalesNavigator;

import com.zaxxer.hikari.HikariDataSource;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * SalesOrder - the Main Controller Class of the Sales Order screen.
 *
 *   SalesOrderScreen (UI) -> SalesOrder (controller) -> SalesOrderService -> SalesOrderDao -> Database
 */
public class SalesOrder {

    private final SalesOrderScreen view;
    private final SalesOrderService service;
    private List<LineItemModel> items = new ArrayList<>(); // items of the order in the form

    public SalesOrder(SalesOrderScreen view, HikariDataSource ds) {
        this.view = view;
        this.service = new SalesOrderService(new SalesOrderDao(ds), new RegistryLookup(ds));

        // Registry data: customers, employees and products are picked, never typed
        view.setCustomers(service.getCustomers());
        view.setEmployees(service.getEmployees());
        view.setPaymentModes(SalesOrderService.PAYMENT_MODES);
        view.getItemsPanel().setProducts(service.getProducts());

        view.addCreateListener(e -> createOrder());
        view.addCancelListener(e -> cancelOrder());
        view.addClearListener(e -> newOrder());
        view.addSearchListener(e -> loadOrders());
        view.addSearchTypingListener(this::loadOrders);
        view.addTableSelectionListener(this::showSelectedOrder);
        view.getItemsPanel().addAddItemListener(e -> addItem());
        view.getItemsPanel().addRemoveItemListener(e -> removeItem());
        SalesNavigator.wire(view, ds);

        loadOrders();
        newOrder();
    }

    private void createOrder() {
        int[] id = new int[1];
        if (run(() -> id[0] = service.createOrder(view.getSelectedCustomer(), view.getPaymentMode(), view.getSelectedEmployee(),
                        Fmt.parseDate(view.getOrderDateText(), "Order Date"),
                        Fmt.parseDate(view.getRequiredDateText(), "Required Date"), items),
                "Sales order created (Confirmed)!\nGo to Sales Invoices to bill it.")) {
            loadOrders();
            view.selectOrderById(id[0]);
        }
    }

    private void cancelOrder() {
        SalesOrderModel o = view.getSelectedOrder();
        if (o == null) {
            view.showWarning("Select an order from the table to cancel.");
            return;
        }
        if (!view.confirm("Cancel order " + o.getOrderNo() + "? This cannot be undone.")) return;
        if (run(() -> service.cancelOrder(o), "Order " + o.getOrderNo() + " cancelled.")) {
            loadOrders();
            view.selectOrderById(o.getId());
        }
    }

    private void addItem() {
        if (view.getOrderId() != 0) {
            view.showWarning("Saved orders can't be changed. Click New / Clear to start a new order.");
            return;
        }
        try {
            items.add(service.makeItem(view.getItemsPanel().getSelectedProduct(),
                    view.getItemsPanel().getQtyText(), view.getItemsPanel().getDiscountText(), items));
            view.getItemsPanel().showItems(items);
            view.getItemsPanel().clearEntry();
        } catch (IllegalArgumentException ex) {
            view.showWarning(ex.getMessage());
        }
    }

    private void removeItem() {
        int index = view.getItemsPanel().getSelectedItemIndex();
        if (index < 0) {
            view.showWarning("Select an item to remove.");
            return;
        }
        if (view.getOrderId() != 0) {
            view.showWarning("Saved orders can't be changed.");
            return;
        }
        items.remove(index);
        view.getItemsPanel().showItems(items);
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

    private void loadOrders() {
        view.showOrders(service.searchOrders(view.getSearchKeyword()));
    }

    private void newOrder() {
        LocalDate today = LocalDate.now();
        view.clearForm(today, today.plusDays(SalesOrderService.DEFAULT_LEAD_DAYS));
        view.getItemsPanel().setProducts(service.getProducts()); // fresh stock numbers
        items = new ArrayList<>();
        view.getItemsPanel().showItems(items);
    }

    /** Clicking an order fills the form and shows ITS items (the 1-to-many). */
    private void showSelectedOrder() {
        SalesOrderModel selected = view.getSelectedOrder();
        if (selected == null) return;
        SalesOrderModel o = service.getOrder(selected.getId());
        if (o == null) return;
        view.setFormData(o);
        items = new ArrayList<>(o.getItems());
        view.getItemsPanel().showItems(items);
    }
}
