package employee.payment;

import employee.common.Fmt;
import employee.common.Option;
import employee.common.RegistryLookup;
import employee.common.ReportDialog;
import employee.common.SalesNavigator;
import employee.salesinvoice.SalesInvoiceDao;
import employee.salesinvoice.SalesInvoiceModel;

import com.zaxxer.hikari.HikariDataSource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Payment - the Main Controller Class of the Payment / Collection screen.
 *
 *   PaymentScreen (UI) -> Payment (controller) -> PaymentService -> PaymentDao -> Database
 */
public class Payment {

    private final PaymentScreen view;
    private final PaymentService service;

    public Payment(PaymentScreen view, HikariDataSource ds) {
        this.view = view;
        this.service = new PaymentService(new PaymentDao(ds), new SalesInvoiceDao(ds), new RegistryLookup(ds));

        view.setModes(PaymentService.MODES);
        view.setEmployees(service.getEmployees());

        view.addPostListener(e -> postPayment());
        view.addVoidListener(e -> voidPayment());
        view.addClearListener(e -> newPayment());
        view.addReportListener(e -> showReport());
        view.addInvoicePickedListener(e -> previewInvoice());
        view.addSearchListener(e -> loadPayments());
        view.addSearchTypingListener(this::loadPayments);
        view.addTableSelectionListener(this::showSelectedPayment);
        SalesNavigator.wire(view, ds);

        loadPayments();
        newPayment();
    }

    private void postPayment() {
        Option invoice = view.getSelectedInvoiceOption();
        int[] id = new int[1];
        try {
            id[0] = service.postPayment(invoice, Fmt.parseDate(view.getDateText(), "Payment Date"), view.getMode(),
                    view.getReferenceNo(), service.parseAmount(view.getAmountText()), view.getSelectedEmployee(),
                    view.getRemarks().isEmpty() ? null : view.getRemarks());
        } catch (IllegalArgumentException ex) {
            view.showWarning(ex.getMessage());
            return;
        } catch (IllegalStateException ex) {
            view.showError(ex.getMessage());
            return;
        }
        SalesInvoiceModel inv = service.getInvoice(invoice.getId());
        PaymentModel saved = service.getPayment(id[0]);
        view.showMessage("Payment posted - " + (saved == null ? "" : saved.getPaymentNo()) + "."
                + (inv == null ? "" : "\nInvoice " + inv.getInvoiceNo() + " is now " + inv.getStatus()
                    + " (balance " + Fmt.money(inv.getBalance()) + ").")
                + (saved != null && saved.getExcessAmount().signum() > 0
                    ? "\nExcess of " + Fmt.money(saved.getExcessAmount()) + " was kept as the customer's advance;"
                      + "\nit will be deducted from their next invoice." : ""));
        loadPayments();
        view.selectPaymentById(id[0]);
    }

    private void voidPayment() {
        PaymentModel p = view.getSelectedPayment();
        if (p == null) {
            view.showWarning("Select a payment from the table to void.");
            return;
        }
        if (!view.confirm("Void payment " + p.getPaymentNo() + " (" + p.getPaymentMode() + ", "
                + Fmt.money(p.getAmount()) + ")?\nThe amount goes back to the balance of invoice " + p.getInvoiceNo()
                + (p.getExcessAmount().signum() > 0 ? "\nand its excess of " + Fmt.money(p.getExcessAmount())
                    + " is taken back from the customer's advance." : ".")) ) return;
        try {
            service.voidPayment(p);
            view.showMessage("Payment " + p.getPaymentNo() + " voided.");
            loadPayments();
            view.selectPaymentById(p.getId());
        } catch (IllegalArgumentException ex) {
            view.showWarning(ex.getMessage());
        } catch (IllegalStateException ex) {
            view.showError(ex.getMessage());
        }
    }

    /** Picking an invoice shows its balance (pre-filled as the amount) and its earlier payments. */
    private void previewInvoice() {
        if (view.getPaymentId() != 0) return; // showing an existing payment
        Option picked = view.getSelectedInvoiceOption();
        SalesInvoiceModel inv = picked == null ? null : service.getInvoice(picked.getId());
        if (inv == null) {
            view.setInvoiceInfo("", null, null, null, null);
            view.setAmountText("");
            view.showInvoicePayments(null, new ArrayList<>());
            return;
        }
        BigDecimal advance = service.getCustomerAdvance(inv.getCustomerCode());
        view.setInvoiceInfo(inv.getCustomerCode() + " - " + inv.getCustomerName()
                + (advance.signum() > 0 ? "  (advance on account: " + Fmt.money(advance) + ")" : ""),
                Fmt.date(inv.getInvoiceDate()), paymentType(inv), inv.getAmountDue(), inv.getBalance());
        view.setAmountText(inv.getBalance().toPlainString()); // full payment by default; can be lowered
        view.showInvoicePayments(inv.getInvoiceNo(), service.getPaymentsByInvoice(inv.getId()));
    }

    private void showReport() {
        List<Object[]> rows = new ArrayList<>();
        int count = 0;
        BigDecimal total = BigDecimal.ZERO;
        for (Object[] r : service.getModeReport()) {
            rows.add(new Object[]{r[0], r[1], r[2], r[3], Fmt.money((BigDecimal) r[4])});
            count += (Integer) r[1];
            total = total.add((BigDecimal) r[4]);
        }
        new ReportDialog(view, "Payment Report - Collections by Mode of Payment",
                new String[]{"Payment Type", "No. of Payments", "First Payment", "Last Payment", "Amount Collected"}, rows,
                "Total Collected: " + Fmt.money(total) + " from " + count + " payment(s)  (voided payments excluded)")
                .setVisible(true);
    }

    // --- Controller helper methods ---
    private void loadPayments() {
        view.showPayments(service.searchPayments(view.getSearchKeyword()));
    }

    private void newPayment() {
        view.clearForm(LocalDate.now());
        view.setInvoices(service.getOpenInvoices()); // refreshed: fully paid invoices drop off
        view.showInvoicePayments(null, new ArrayList<>());
    }

    private void showSelectedPayment() {
        PaymentModel selected = view.getSelectedPayment();
        if (selected == null) return;
        PaymentModel p = service.getPayment(selected.getId());
        if (p == null) return;
        SalesInvoiceModel inv = service.getInvoice(p.getInvoiceId());
        view.setFormData(p, inv == null ? null : Fmt.date(inv.getInvoiceDate()), paymentType(inv),
                inv == null ? null : inv.getAmountDue(), inv == null ? null : inv.getBalance());
        view.showInvoicePayments(p.getInvoiceNo(), service.getPaymentsByInvoice(p.getInvoiceId()));
    }

    /** The invoice's payment type from the order; Credit also shows its terms (e.g. "Credit (15 days)"). */
    private String paymentType(SalesInvoiceModel inv) {
        if (inv == null) return null;
        String mode = inv.getPaymentMode();
        if ("Credit".equals(mode)) return mode + " (" + inv.getTermsDays() + " days)";
        return mode;
    }
}
