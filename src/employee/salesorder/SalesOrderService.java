package employee.salesorder;

import employee.common.Fmt;
import employee.common.LineItemModel;
import employee.common.Option;
import employee.common.RegistryLookup;
import employee.product.ProductModel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * Service layer for sales orders: all validation and business rules live here.
 *
 *   SalesOrderScreen (UI) -> SalesOrder (controller) -> SalesOrderService -> SalesOrderDao -> Database
 *
 * First step of the sale: customer + items (from the Customer and Product registries).
 * Output: a Confirmed order, picked up by the Sales Invoice module.
 */
public class SalesOrderService {

    public static final String CONFIRMED = "Confirmed";
    public static final String INVOICED = "Invoiced";   // set by Sales Invoice
    public static final String CANCELLED = "Cancelled";

    // Mode of payment: only Credit purchases go on the customer's account (and need credit limit room)
    public static final String CASH = "Cash";
    public static final String CREDIT = "Credit";
    public static final String BANK_TRANSFER = "Bank Transfer";
    public static final List<String> PAYMENT_MODES = Arrays.asList(CASH, CREDIT, BANK_TRANSFER);

    // Business rules
    public static final int DEFAULT_LEAD_DAYS = 3;
    public static final int MAX_LEAD_DAYS = 60;
    public static final BigDecimal MAX_DISCOUNT_PCT = new BigDecimal("30");
    public static final int MAX_QTY_PER_LINE = 10000;

    private final SalesOrderDao dao;
    private final RegistryLookup registry;

    public SalesOrderService(SalesOrderDao dao, RegistryLookup registry) {
        this.dao = dao;
        this.registry = registry;
    }

    // ---------- Registry data for the pickers ----------
    public List<Option> getCustomers() { return registry.getCustomers(); }
    public List<Option> getEmployees() { return registry.getEmployees(); }
    public List<ProductModel> getProducts() { return registry.getProducts(); }

    // ---------- Reading ----------
    public List<SalesOrderModel> searchOrders(String keyword) {
        return dao.getOrders(keyword.trim());
    }

    public SalesOrderModel getOrder(int id) {
        return dao.getOrder(id);
    }

    public List<Object[]> getCustomerReport() {
        return dao.getCustomerSummary();
    }

    /** "Limit 50,000.00 | Open 12,000.00 | Available 38,000.00" for the form. */
    public String describeCredit(String customerCode) {
        BigDecimal limit = dao.getCreditLimit(customerCode);
        BigDecimal open = dao.getOpenBalance(customerCode);
        if (limit == null || open == null) return "";
        return "Limit " + Fmt.money(limit) + "  |  Owed " + Fmt.money(open) + "  |  Available " + Fmt.money(limit.subtract(open));
    }

    // ---------- Line items ----------
    /** Builds a line item from the picker row; the price always comes from the Product registry. */
    public LineItemModel makeItem(ProductModel product, String qtyText, String discountText, List<LineItemModel> current) {
        if (product == null) throw new IllegalArgumentException("Select a product from the list.");
        for (LineItemModel i : current) {
            if (i.getProductCode().equals(product.getProductCode())) {
                throw new IllegalArgumentException(product.getProductName() + " is already in the items.\n"
                        + "Remove it first if you want to change its quantity.");
            }
        }
        int qty;
        try {
            qty = Integer.parseInt(qtyText.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Quantity must be a whole number (e.g. 5).");
        }
        if (qty < 1 || qty > MAX_QTY_PER_LINE) {
            throw new IllegalArgumentException("Quantity must be from 1 to " + MAX_QTY_PER_LINE + ".");
        }
        // Business rule: can't order more than what is in stock
        if (qty > product.getStockQty()) {
            throw new IllegalArgumentException("Only " + product.getStockQty() + " " + product.getUnit()
                    + " of " + product.getProductName() + " in stock.");
        }
        BigDecimal discount;
        try {
            discount = discountText.trim().isEmpty() ? BigDecimal.ZERO : new BigDecimal(discountText.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Discount % must be a number (e.g. 5 or 2.5).");
        }
        if (discount.signum() < 0 || discount.compareTo(MAX_DISCOUNT_PCT) > 0) {
            throw new IllegalArgumentException("Discount must be from 0% to " + MAX_DISCOUNT_PCT + "%.");
        }
        if (discount.scale() > 2) throw new IllegalArgumentException("Discount % can have at most 2 decimal places.");
        return new LineItemModel(product.getProductCode(), product.getProductName(), product.getUnit(),
                qty, product.getUnitPrice(), discount);
    }

    // ---------- Saving ----------
    /** Creates a Confirmed order (number generated by the system) and returns its id. */
    public int createOrder(Option customer, String paymentMode, Option employee, LocalDate orderDate,
                           LocalDate requiredDate, List<LineItemModel> items) {
        if (customer == null) throw new IllegalArgumentException("Select a customer.");
        if (paymentMode == null || !PAYMENT_MODES.contains(paymentMode)) {
            throw new IllegalArgumentException("Select the mode of payment (Cash, Credit or Bank Transfer).");
        }
        if (employee == null) throw new IllegalArgumentException("Select who processed the order.");
        if (items.isEmpty()) throw new IllegalArgumentException("Add at least one item to the order.");

        // Business rules on dates
        if (orderDate.isAfter(LocalDate.now())) throw new IllegalArgumentException("Order Date cannot be in the future.");
        if (requiredDate.isBefore(orderDate)) throw new IllegalArgumentException("Required Date cannot be before the Order Date.");
        if (requiredDate.isAfter(orderDate.plusDays(MAX_LEAD_DAYS))) {
            throw new IllegalArgumentException("Required Date can be at most " + MAX_LEAD_DAYS + " days after the Order Date.");
        }

        // Business rule: enough stock for every item (checked again, stock may have changed)
        StringBuilder shortages = new StringBuilder();
        for (LineItemModel i : items) {
            int stock = registry.getStock(i.getProductCode());
            if (stock < i.getQuantity()) {
                shortages.append("\n  ").append(i.getProductName()).append(": ordered ").append(i.getQuantity())
                         .append(", in stock ").append(Math.max(stock, 0));
            }
        }
        if (shortages.length() > 0) throw new IllegalArgumentException("Not enough stock:" + shortages);

        SalesOrderModel o = new SalesOrderModel(0, null, customer.getCode(), customer.getLabel(), paymentMode, employee.getId(),
                employee.getLabel(), orderDate, requiredDate, CONFIRMED, null);
        o.setItems(items);
        BigDecimal total = o.computeTotal();

        // Business rule: a CREDIT purchase must fit the customer's credit limit
        // (what they already owe on credit + this order). Cash and Bank Transfer are paid right away.
        if (CREDIT.equals(paymentMode)) {
            BigDecimal limit = dao.getCreditLimit(customer.getCode());
            BigDecimal open = dao.getOpenBalance(customer.getCode());
            if (limit == null || open == null) throw new IllegalStateException("Could not read the customer's credit data.");
            if (open.add(total).compareTo(limit) > 0) {
                throw new IllegalArgumentException("Credit limit exceeded for " + customer.getLabel() + ".\n"
                        + "Credit Limit: " + Fmt.money(limit) + "\nOwed on Credit: " + Fmt.money(open)
                        + "\nThis Order: " + Fmt.money(total)
                        + "\nAvailable: " + Fmt.money(limit.subtract(open))
                        + "\n\nAsk the customer to pay in Cash or Bank Transfer, or settle their balance first.");
            }
        }

        String no = dao.generateNextNo();
        if (no == null) throw new IllegalStateException("Could not generate an Order No. Please try again.");
        SalesOrderModel toSave = new SalesOrderModel(0, no, o.getCustomerCode(), o.getCustomerName(), paymentMode, o.getEmployeeId(),
                o.getEmployeeName(), orderDate, requiredDate, CONFIRMED, total);
        toSave.setItems(items);
        int id = dao.addOrder(toSave);
        if (id == 0) throw new IllegalStateException("Could not save the order. Please try again.");
        return id;
    }

    public void cancelOrder(SalesOrderModel o) {
        // Business rule: an invoiced order must have its invoice voided first (Sales Invoices screen)
        if (!CONFIRMED.equals(o.getStatus())) {
            throw new IllegalArgumentException("Only Confirmed orders can be cancelled (this one is " + o.getStatus() + ")."
                    + (INVOICED.equals(o.getStatus()) ? "\nVoid its invoice first in the Sales Invoices screen." : ""));
        }
        if (!dao.cancelOrder(o.getId())) throw new IllegalStateException("Could not cancel the order.");
    }
}
