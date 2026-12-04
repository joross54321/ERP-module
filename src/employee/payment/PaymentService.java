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

public class PaymentService {

    public static final String POSTED = "Posted";
    public static final String VOID = "Void";

    public static final String CASH = "Cash";
    public static final String CREDIT = "Credit";
    public static final String BANK = "Bank Transfer";
    public static final List<String> MODES = Arrays.asList(CASH, BANK);

    private final PaymentDao dao;
    private final SalesInvoiceDao invoiceDao;
    private final RegistryLookup registry;

    public PaymentService(PaymentDao dao, SalesInvoiceDao invoiceDao, RegistryLookup registry) {
        this.dao = dao;
        this.invoiceDao = invoiceDao;
        this.registry = registry;
    }

    public List<Option> getEmployees() { return registry.getEmployees(); }

    public List<Option> getOpenInvoices() {
        List<Option> list = new ArrayList<>();
        for (SalesInvoiceModel i : invoiceDao.getOpenInvoices()) {
            list.add(new Option(i.getId(), i.getInvoiceNo(), i.getInvoiceNo() + " - " + i.getCustomerName()
                    + " (" + i.getPaymentMode() + ", balance " + Fmt.money(i.getBalance()) + ", due " + i.getDueDate() + ")"));
        }
        return list;
    }

    public SalesInvoiceModel getInvoice(int invoiceId) { return invoiceDao.getInvoice(invoiceId); }

    public List<String> getPaymentModes(SalesInvoiceModel inv) {
        if (inv == null) return new ArrayList<>();
        String orderMode = inv.getPaymentMode();
        if (CREDIT.equals(orderMode)) return MODES;
        if (CASH.equals(orderMode) || BANK.equals(orderMode)) return Arrays.asList(orderMode);
        return MODES;
    }

    public boolean isModeLocked(SalesInvoiceModel inv) {
        return inv != null && !CREDIT.equals(inv.getPaymentMode());
    }

    public boolean isCredit(SalesInvoiceModel inv) {
        return inv != null && CREDIT.equals(inv.getPaymentMode());
    }

    public List<PaymentModel> searchPayments(String keyword) { return dao.getPayments(keyword.trim()); }

    public List<PaymentModel> getPaymentsByInvoice(int invoiceId) { return dao.getPaymentsByInvoice(invoiceId); }

    public PaymentModel getPayment(int id) { return dao.getPayment(id); }

    public boolean needsReference(String mode) {
        return mode != null && !CASH.equals(mode);
    }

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

    public PaymentResult postPayment(Option invoiceOption, LocalDate date, String mode, String referenceNo,
                                     BigDecimal amount, Option employee, String remarks) {
        if (invoiceOption == null) throw new IllegalArgumentException("Select the invoice being paid.");
        SalesInvoiceModel inv = invoiceDao.getInvoice(invoiceOption.getId());
        if (inv == null || !(inv.getStatus().equals("Unpaid") || inv.getStatus().equals("Partially Paid"))) {
            throw new IllegalArgumentException("Only Unpaid or Partially Paid invoices can receive payments.");
        }
        if (mode == null || !MODES.contains(mode)) throw new IllegalArgumentException("Select the mode of payment.");
        if (!getPaymentModes(inv).contains(mode)) {
            if (isCredit(inv)) {
                throw new IllegalArgumentException("Credit orders can be paid by Cash or Bank Transfer.");
            }
            throw new IllegalArgumentException("This " + inv.getPaymentMode()
                    + " order must be paid by " + inv.getPaymentMode() + ".");
        }

        String ref = referenceNo == null ? "" : referenceNo.trim();
        if (needsReference(mode) && ref.isEmpty()) {
            throw new IllegalArgumentException("Reference No is required for " + mode + " payments\n"
                    + "(bank reference no. or transfer confirmation).");
        }
        if (ref.length() > 50) throw new IllegalArgumentException("Reference No can have at most 50 characters.");

        if (amount.signum() <= 0) throw new IllegalArgumentException("Amount must be greater than 0.");

        BigDecimal balance = inv.getBalance();
        if (!isCredit(inv) && amount.compareTo(balance) < 0) {
            throw new IllegalArgumentException(inv.getPaymentMode() + " orders cannot be paid partially.\n"
                    + "Partial payments are only allowed for Credit orders (balance " + Fmt.money(balance) + ").");
        }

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

    public void voidPayment(PaymentModel p) {
        if (!POSTED.equals(p.getStatus())) {
            throw new IllegalArgumentException("Only Posted payments can be voided (this one is " + p.getStatus() + ").");
        }
        String error = dao.voidPayment(p.getId());
        if (error != null) throw new IllegalArgumentException("Could not void " + p.getPaymentNo() + ":\n" + error);
    }
}
