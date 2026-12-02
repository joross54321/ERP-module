package employee.payment;

import employee.common.Fmt;
import employee.common.Option;
import employee.common.RegistryLookup;
import employee.salesinvoice.SalesInvoiceDao;
import employee.salesinvoice.SalesInvoiceModel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Service layer for payments / collections: all validation and business rules live here.
 *
 *   PaymentScreen (UI) -> Payment (controller) -> PaymentService -> PaymentDao -> Database
 *
 * Input: an Unpaid or Partially Paid Sales Invoice. Each payment (official receipt, OR) lowers its balance:
 * Unpaid -> Partially Paid -> Paid. Paying more than the balance is allowed: the amount above the balance
 * is returned as change to the customer and is not stored.
 */
public class PaymentService {

    public static final String POSTED = "Posted";
    public static final String VOID = "Void";

    // Business rule: the modes of payment the store accepts (as on the whiteboard: Cash / Card / Online / Bank)
    public static final String CASH = "Cash";
    public static final String CARD = "Card";
    public static final String ONLINE = "Online (GCash/Maya)";
    public static final String BANK = "Bank Transfer";
    public static final List<String> MODES = Arrays.asList(CASH, CARD, ONLINE, BANK);

    private final PaymentDao dao;
    private final SalesInvoiceDao invoiceDao;
    private final RegistryLookup registry;

    public PaymentService(PaymentDao dao, SalesInvoiceDao invoiceDao, RegistryLookup registry) {
        this.dao = dao;
        this.invoiceDao = invoiceDao;
        this.registry = registry;
    }

    public List<Option> getEmployees() { return registry.getEmployees(); }

    /** Invoices that still have a balance (the input of this module). */
    public List<Option> getOpenInvoices() {
        List<Option> list = new ArrayList<>();
        for (SalesInvoiceModel i : invoiceDao.getOpenInvoices()) {
            list.add(new Option(i.getId(), i.getInvoiceNo(), i.getInvoiceNo() + " - " + i.getCustomerName()
                    + " (" + i.getPaymentMode() + ", balance " + Fmt.money(i.getBalance()) + ", due " + i.getDueDate() + ")"));
        }
        return list;
    }

    public SalesInvoiceModel getInvoice(int invoiceId) { return invoiceDao.getInvoice(invoiceId); }

    public List<PaymentModel> searchPayments(String keyword) { return dao.getPayments(keyword.trim()); }

    public List<PaymentModel> getPaymentsByInvoice(int invoiceId) { return dao.getPaymentsByInvoice(invoiceId); }

    public PaymentModel getPayment(int id) { return dao.getPayment(id); }

    public List<Object[]> getModeReport() { return dao.getModeSummary(); }

    /** The customer's excess payments on account (deducted from their next invoice). */
    public BigDecimal getCustomerAdvance(String customerCode) {
        BigDecimal a = registry.getCustomerAdvance(customerCode);
        return a == null ? BigDecimal.ZERO : a;
    }

    /** Non-cash payments need a reference (card approval code, GCash/Maya ref no., bank reference). */
    public boolean needsReference(String mode) {
        return mode != null && !CASH.equals(mode);
    }

    /** Turns the Amount text box into a number. */
    public BigDecimal parseAmount(String text) {
        String t = text.replace(",", "").trim();
        if (t.isEmpty()) throw new IllegalArgumentException("Amount is required.");
        try {
            BigDecimal value = new BigDecimal(t);
            if (value.scale() > 2) throw new IllegalArgumentException("Amount can have at most 2 decimal places.");
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Amount must be a number (e.g. 5000 or 1250.50).");
        }
    }

    /** Records a payment; returns its id and any change to give the customer. */
    public PaymentResult postPayment(Option invoiceOption, LocalDate date, String mode, String referenceNo,
                                     BigDecimal amount, Option employee, String remarks) {
        if (invoiceOption == null) throw new IllegalArgumentException("Select the invoice being paid.");
        SalesInvoiceModel inv = invoiceDao.getInvoice(invoiceOption.getId());
        if (inv == null || !(inv.getStatus().equals("Unpaid") || inv.getStatus().equals("Partially Paid"))) {
            throw new IllegalArgumentException("Only Unpaid or Partially Paid invoices can receive payments.");
        }
        if (mode == null || !MODES.contains(mode)) throw new IllegalArgumentException("Select the mode of payment.");

        // Business rule: non-cash payments must be traceable
        String ref = referenceNo == null ? "" : referenceNo.trim();
        if (needsReference(mode) && ref.isEmpty()) {
            throw new IllegalArgumentException("Reference No is required for " + mode + " payments\n"
                    + "(card approval code, GCash/Maya reference no. or bank reference).");
        }
        if (ref.length() > 50) throw new IllegalArgumentException("Reference No can have at most 50 characters.");

        // Business rule on the amount: positive. More than the balance is allowed; the difference is
        // given back to the customer as change (the DAO applies only the balance).
        if (amount.signum() <= 0) throw new IllegalArgumentException("Amount must be greater than 0.");

        // Business rules on the date
        if (date.isAfter(LocalDate.now())) throw new IllegalArgumentException("Payment Date cannot be in the future.");
        if (date.isBefore(inv.getInvoiceDate())) {
            throw new IllegalArgumentException("Payment Date cannot be before the invoice date (" + inv.getInvoiceDate() + ").");
        }
        if (employee == null) throw new IllegalArgumentException("Select who received the payment.");
        if (remarks != null && remarks.length() > 255) throw new IllegalArgumentException("Remarks can have at most 255 characters.");

        String no = dao.generateNextNo();
        if (no == null) throw new IllegalStateException("Could not generate an OR No. Please try again.");
        PaymentResult result = dao.postPayment(new PaymentModel(0, no, inv.getId(), inv.getInvoiceNo(),
                inv.getCustomerCode(), inv.getCustomerName(), date, mode, ref.isEmpty() ? null : ref, amount,
                employee.getId(), employee.getLabel(), POSTED, remarks));
        if (result == null) {
            throw new IllegalStateException("Could not post the payment. The invoice may have been paid or "
                    + "changed by another user. Please refresh and try again.");
        }
        return result;
    }

    /** Cancels a wrong or bounced payment; the invoice balance goes back up. */
    public void voidPayment(PaymentModel p) {
        if (!POSTED.equals(p.getStatus())) {
            throw new IllegalArgumentException("Only Posted payments can be voided (this one is " + p.getStatus() + ").");
        }
        String error = dao.voidPayment(p.getId());
        if (error != null) throw new IllegalArgumentException("Could not void " + p.getPaymentNo() + ":\n" + error);
    }
}
