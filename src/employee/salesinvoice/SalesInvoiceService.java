package employee.salesinvoice;

import employee.common.LineItemModel;
import employee.common.Option;
import employee.common.RegistryLookup;
import employee.salesorder.SalesOrderDao;
import employee.salesorder.SalesOrderModel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Service layer for sales invoices: all validation and business rules live here.
 *
 *   SalesInvoiceScreen (UI) -> SalesInvoice (controller) -> SalesInvoiceService -> SalesInvoiceDao -> Database
 *
 * Input: a Confirmed sales order. Output: an invoice settled in the Payments module
 * (Unpaid -> Partially Paid -> Paid). Creating the invoice takes the items out of stock.
 */
public class SalesInvoiceService {

    public static final String DRAFT = "Draft";                   // saved but not yet official
    public static final String UNPAID = "Unpaid";
    public static final String PARTIALLY_PAID = "Partially Paid"; // set by Payments
    public static final String PAID = "Paid";                     // set by Payments
    public static final String VOID = "Void";

    // Business rules: prices are VAT-exclusive; 12% VAT is added on the invoice
    public static final BigDecimal VAT_RATE = new BigDecimal("0.12");
    // Credit orders get terms; Cash and Bank Transfer orders are due on the invoice date
    public static final List<Integer> CREDIT_TERMS = Arrays.asList(15, 30, 60);
    public static final int DEFAULT_TERMS = 30;

    private final SalesInvoiceDao dao;
    private final SalesOrderDao orderDao;
    private final RegistryLookup registry;

    public SalesInvoiceService(SalesInvoiceDao dao, SalesOrderDao orderDao, RegistryLookup registry) {
        this.dao = dao;
        this.orderDao = orderDao;
        this.registry = registry;
    }

    /** Payment terms for the combo: id = number of days. 0 is used for Cash / Bank Transfer orders. */
    public List<Option> getTerms() {
        List<Option> list = new ArrayList<>();
        list.add(new Option(0, "0", "Due on invoice date (Cash / Bank Transfer)"));
        for (int days : CREDIT_TERMS) list.add(new Option(days, String.valueOf(days), days + " days (Credit)"));
        return list;
    }

    /** Confirmed orders not yet invoiced (the input of this module). */
    public List<Option> getOrdersToInvoice() {
        List<Option> list = new ArrayList<>();
        for (SalesOrderModel o : orderDao.getOrdersReadyForInvoice()) {
            list.add(new Option(o.getId(), o.getOrderNo(), o.toLabel()));
        }
        return list;
    }

    public SalesOrderModel getOrder(int orderId) { return orderDao.getOrder(orderId); }

    /** Employees for the "Processed By" picker. */
    public List<Option> getEmployees() { return registry.getEmployees(); }

    public List<Object[]> getInvoiceTrack(int invoiceId) { return dao.getInvoiceTrack(invoiceId); }

    public List<SalesInvoiceModel> searchInvoices(String keyword) { return dao.getInvoices(keyword.trim()); }

    public SalesInvoiceModel getInvoice(int id) { return dao.getInvoice(id); }

    public List<Object[]> getCustomerBalanceReport() { return dao.getCustomerBalances(); }

    /** {subtotal, VAT, total} for a VAT-exclusive subtotal. */
    public BigDecimal[] computeAmounts(BigDecimal subtotal) {
        BigDecimal vat = subtotal.multiply(VAT_RATE).setScale(2, RoundingMode.HALF_UP);
        return new BigDecimal[]{subtotal, vat, subtotal.add(vat)};
    }

    /** Credit orders use the chosen terms; Cash and Bank Transfer are always due on the invoice date. */
    public int termsFor(SalesOrderModel o, Option chosen) {
        if (!o.isCredit()) return 0;
        if (chosen == null || !CREDIT_TERMS.contains(chosen.getId())) {
            throw new IllegalArgumentException("Select the payment terms for this Credit order (15, 30 or 60 days).");
        }
        return chosen.getId();
    }

    public LocalDate computeDueDate(LocalDate invoiceDate, int termsDays) {
        return invoiceDate.plusDays(termsDays);
    }

    /** Bills a Confirmed order, takes its items out of stock, returns the new id. */
    public int createInvoice(Option orderOption, LocalDate invoiceDate, Option terms,
                             Option employee, String remarks) {
        if (orderOption == null) throw new IllegalArgumentException("Select a Confirmed sales order to invoice.");
        SalesOrderModel o = orderDao.getOrder(orderOption.getId());
        if (o == null || !"Confirmed".equals(o.getStatus())) {
            throw new IllegalArgumentException("Only Confirmed sales orders can be invoiced.");
        }
        int termsDays = termsFor(o, terms);
        if (invoiceDate.isAfter(LocalDate.now())) throw new IllegalArgumentException("Invoice Date cannot be in the future.");
        if (invoiceDate.isBefore(o.getOrderDate())) {
            throw new IllegalArgumentException("Invoice Date cannot be before the order date (" + o.getOrderDate() + ").");
        }
        if (employee == null) throw new IllegalArgumentException("Select who processed the invoice.");
        String note = remarks == null ? "" : remarks.trim();
        if (note.length() > 255) throw new IllegalArgumentException("Remarks can have at most 255 characters.");
        if (dao.hasDraftForOrder(o.getId())) {
            throw new IllegalArgumentException("This order already has a Draft invoice.\n"
                    + "Finalize or cancel that draft first.");
        }

        // Business rule: the goods leave the store when billed, so every item must still be in stock
        StringBuilder shortages = new StringBuilder();
        for (LineItemModel i : o.getItems()) {
            int stock = registry.getStock(i.getProductCode());
            if (stock < i.getQuantity()) {
                shortages.append("\n  ").append(i.getProductName()).append(": needs ").append(i.getQuantity())
                         .append(", in stock ").append(Math.max(stock, 0));
            }
        }
        if (shortages.length() > 0) throw new IllegalArgumentException("Not enough stock to bill this order:" + shortages);

        BigDecimal[] amounts = computeAmounts(o.getTotalAmount());

        String no = dao.generateNextNo();
        if (no == null) throw new IllegalStateException("Could not generate an SIN. Please try again.");
        int id = dao.addInvoice(new SalesInvoiceModel(0, no, o.getId(), o.getOrderNo(), o.getCustomerCode(),
                o.getCustomerName(), o.getPaymentMode(), invoiceDate, termsDays, computeDueDate(invoiceDate, termsDays),
                amounts[0], amounts[1], amounts[2], BigDecimal.ZERO, UNPAID,
                employee.getId(), employee.getLabel(), note.isEmpty() ? null : note), o.getItems(), true);
        if (id == 0) {
            throw new IllegalStateException("Could not create the invoice. The order may already be invoiced, "
                    + "or the stock changed. Please try again.");
        }
        return id;
    }

    /** Saves a Draft invoice. Stock is not deducted and the order stays Confirmed until Finalize. */
    public int createDraft(Option orderOption, LocalDate invoiceDate, Option terms,
                           Option employee, String remarks) {
        if (orderOption == null) throw new IllegalArgumentException("Select a Confirmed sales order to draft.");
        SalesOrderModel o = orderDao.getOrder(orderOption.getId());
        if (o == null || !"Confirmed".equals(o.getStatus())) {
            throw new IllegalArgumentException("Only Confirmed sales orders can be invoiced.");
        }
        int termsDays = termsFor(o, terms);
        if (invoiceDate.isAfter(LocalDate.now())) throw new IllegalArgumentException("Invoice Date cannot be in the future.");
        if (invoiceDate.isBefore(o.getOrderDate())) {
            throw new IllegalArgumentException("Invoice Date cannot be before the order date (" + o.getOrderDate() + ").");
        }
        if (employee == null) throw new IllegalArgumentException("Select who processed the invoice.");
        String note = remarks == null ? "" : remarks.trim();
        if (note.length() > 255) throw new IllegalArgumentException("Remarks can have at most 255 characters.");
        if (dao.hasDraftForOrder(o.getId())) {
            throw new IllegalArgumentException("This order already has a Draft invoice.\n"
                    + "Finalize or cancel that draft first.");
        }

        BigDecimal[] amounts = computeAmounts(o.getTotalAmount());
        String no = dao.generateNextNo();
        if (no == null) throw new IllegalStateException("Could not generate an SIN. Please try again.");
        int id = dao.addInvoice(new SalesInvoiceModel(0, no, o.getId(), o.getOrderNo(), o.getCustomerCode(),
                o.getCustomerName(), o.getPaymentMode(), invoiceDate, termsDays, computeDueDate(invoiceDate, termsDays),
                amounts[0], amounts[1], amounts[2], BigDecimal.ZERO, DRAFT,
                employee.getId(), employee.getLabel(), note.isEmpty() ? null : note), o.getItems(), false);
        if (id == 0) throw new IllegalStateException("Could not save the draft. Please try again.");
        return id;
    }

    /** Turns a Draft into a real invoice: deducts stock, marks the order Invoiced, sets Unpaid. */
    public void finalizeDraft(SalesInvoiceModel inv) {
        if (!DRAFT.equals(inv.getStatus())) {
            throw new IllegalArgumentException("Only a Draft invoice can be finalized.");
        }
        SalesOrderModel o = orderDao.getOrder(inv.getOrderId());
        if (o == null || !"Confirmed".equals(o.getStatus())) {
            throw new IllegalArgumentException("The sales order is no longer Confirmed; it may already be invoiced.");
        }
        StringBuilder shortages = new StringBuilder();
        for (LineItemModel i : o.getItems()) {
            int stock = registry.getStock(i.getProductCode());
            if (stock < i.getQuantity()) {
                shortages.append("\n  ").append(i.getProductName()).append(": needs ").append(i.getQuantity())
                         .append(", in stock ").append(Math.max(stock, 0));
            }
        }
        if (shortages.length() > 0) throw new IllegalArgumentException("Not enough stock to finalize:" + shortages);

        if (!dao.finalizeDraft(inv, o.getItems())) {
            throw new IllegalStateException("Could not finalize the draft. The order or stock may have changed.");
        }
    }

    /** Cancels a wrong invoice: stock comes back, and the order can be invoiced again. */
    public void voidInvoice(SalesInvoiceModel inv) {
        if (VOID.equals(inv.getStatus())) throw new IllegalArgumentException("This invoice is already Void.");
        if (DRAFT.equals(inv.getStatus())) {
            if (!dao.voidDraft(inv.getId())) throw new IllegalStateException("Could not cancel the draft.");
            return;
        }
        // Business rule: an invoice with payments can't be voided; void its payments first
        if (inv.getAmountPaid().signum() > 0) {
            throw new IllegalArgumentException("Invoice " + inv.getInvoiceNo() + " has payments.\n"
                    + "Void its payments first in the Payments screen.");
        }
        if (!dao.voidInvoice(inv.getId(), inv.getOrderId())) throw new IllegalStateException("Could not void the invoice.");
    }
}
