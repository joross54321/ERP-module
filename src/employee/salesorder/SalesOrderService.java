package employee.salesorder;

import employee.common.LineItemModel;
import employee.common.Option;
import employee.common.RegistryLookup;
import employee.product.ProductModel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

public class SalesOrderService {

    public static final String CONFIRMED = "Confirmed";
    public static final String INVOICED = "Invoiced";
    public static final String CANCELLED = "Cancelled";

    public static final String CASH = "Cash";
    public static final String CREDIT = "Credit";
    public static final String BANK_TRANSFER = "Bank Transfer";
    public static final List<String> PAYMENT_MODES = Arrays.asList(CASH, CREDIT, BANK_TRANSFER);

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

    public List<Option> getCustomers() { return registry.getCustomers(); }
    public List<Option> getEmployees() { return registry.getEmployees(); }
    public List<ProductModel> getProducts() { return registry.getProducts(); }

    public List<SalesOrderModel> searchOrders(String keyword) {
        return dao.getOrders(keyword.trim());
    }

    public SalesOrderModel getOrder(int id) {
        return dao.getOrder(id);
    }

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

    public int createOrder(Option customer, String paymentMode, Option employee, LocalDate orderDate,
                           LocalDate requiredDate, List<LineItemModel> items) {
        if (customer == null) throw new IllegalArgumentException("Select a customer.");
        if (paymentMode == null || !PAYMENT_MODES.contains(paymentMode)) {
            throw new IllegalArgumentException("Select the mode of payment (Cash, Credit or Bank Transfer).");
        }
        if (employee == null) throw new IllegalArgumentException("Select who processed the order.");
        if (items.isEmpty()) throw new IllegalArgumentException("Add at least one item to the order.");

        if (orderDate.isAfter(LocalDate.now())) throw new IllegalArgumentException("Order Date cannot be in the future.");
        if (requiredDate.isBefore(orderDate)) throw new IllegalArgumentException("Required Date cannot be before the Order Date.");
        if (requiredDate.isAfter(orderDate.plusDays(MAX_LEAD_DAYS))) {
            throw new IllegalArgumentException("Required Date can be at most " + MAX_LEAD_DAYS + " days after the Order Date.");
        }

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

        if (!CONFIRMED.equals(o.getStatus())) {
            throw new IllegalArgumentException("Only Confirmed orders can be cancelled (this one is " + o.getStatus() + ")."
                    + (INVOICED.equals(o.getStatus()) ? "\nVoid its invoice first in the Sales Invoices screen." : ""));
        }
        if (!dao.cancelOrder(o.getId())) throw new IllegalStateException("Could not cancel the order.");
    }
}
