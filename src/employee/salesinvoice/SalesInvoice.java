package employee.salesinvoice;

import employee.common.Fmt;
import employee.common.Option;
import employee.common.RegistryLookup;
import employee.common.ReportDialog;
import employee.common.SalesNavigator;
import employee.salesorder.SalesOrderDao;
import employee.salesorder.SalesOrderModel;

import com.zaxxer.hikari.HikariDataSource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * SalesInvoice - the Main Controller Class of the Sales Invoice screen.
 *
 *   SalesInvoiceScreen (UI) -> SalesInvoice (controller) -> SalesInvoiceService -> SalesInvoiceDao -> Database
 */
public class SalesInvoice {

    private final SalesInvoiceScreen view;
    private final SalesInvoiceService service;

    public SalesInvoice(SalesInvoiceScreen view, HikariDataSource ds) {
        this.view = view;
        this.service = new SalesInvoiceService(new SalesInvoiceDao(ds), new SalesOrderDao(ds), new RegistryLookup(ds));

        view.setTerms(service.getTerms());

        view.addCreateListener(e -> createInvoice());
        view.addVoidListener(e -> voidInvoice());
        view.addClearListener(e -> newInvoice());
        view.addReportListener(e -> showReport());
        view.addOrderPickedListener(e -> previewOrder());
        view.addDueDateInputsListener(this::previewDueDate);
        view.addSearchListener(e -> loadInvoices());
        view.addSearchTypingListener(this::loadInvoices);
        view.addTableSelectionListener(this::showSelectedInvoice);
        SalesNavigator.wire(view, ds);

        loadInvoices();
        newInvoice();
    }

    private void createInvoice() {
        int[] id = new int[1];
        if (run(() -> id[0] = service.createInvoice(view.getSelectedOrderOption(),
                        Fmt.parseDate(view.getDateText(), "Invoice Date"), view.getSelectedTerms()), null)) {
            SalesInvoiceModel inv = service.getInvoice(id[0]);
            view.showMessage("Invoice " + (inv == null ? "" : inv.getInvoiceNo()) + " created. The items were taken out of stock."
                    + (inv != null && inv.getAdvanceApplied().signum() > 0
                        ? "\nThe customer's advance of " + Fmt.money(inv.getAdvanceApplied()) + " was deducted." : "")
                    + (inv != null && inv.getBalance().signum() > 0
                        ? "\nBalance to collect: " + Fmt.money(inv.getBalance()) + " - record it in Payments." : "\nFully paid."));
            loadInvoices();
            view.selectInvoiceById(id[0]);
        }
    }

    private void voidInvoice() {
        SalesInvoiceModel inv = view.getSelectedInvoice();
        if (inv == null) {
            view.showWarning("Select an invoice from the table to void.");
            return;
        }
        if (!view.confirm("Void invoice " + inv.getInvoiceNo() + " (" + Fmt.money(inv.getTotalAmount()) + ")?\n"
                + "The items go back to stock, any advance deducted goes back to the customer,\n"
                + "and order " + inv.getOrderNo() + " can be invoiced again.")) return;
        if (run(() -> service.voidInvoice(inv), "Invoice " + inv.getInvoiceNo() + " voided.")) {
            loadInvoices();
            view.selectInvoiceById(inv.getId());
        }
    }

    /**
     * Picking an order previews the mode of payment, amounts (subtotal + VAT), the customer's advance
     * that will be deducted, and the items. Only Credit orders can choose payment terms.
     */
    private void previewOrder() {
        if (view.getInvoiceId() != 0) return; // showing an existing invoice
        Option picked = view.getSelectedOrderOption();
        SalesOrderModel o = picked == null ? null : service.getOrder(picked.getId());
        if (o == null) {
            view.setAmounts("", null, null);
            view.setMode("");
            view.setPaymentInfo(null, null, null);
            view.setTerms(SalesInvoiceService.DEFAULT_TERMS, true);
            view.getItemsPanel().showItems(new ArrayList<>());
            previewDueDate();
            return;
        }
        BigDecimal[] amounts = service.computeAmounts(o.getTotalAmount());
        BigDecimal advance = service.advanceToApply(o.getCustomerCode(), amounts[2]);
        view.setAmounts(o.getCustomerCode() + " - " + o.getCustomerName(), amounts, null);
        view.setMode(o.getPaymentMode());
        view.setTerms(o.isCredit() ? SalesInvoiceService.DEFAULT_TERMS : 0, o.isCredit());
        view.setPaymentInfo(advance, BigDecimal.ZERO, amounts[2].subtract(advance));
        view.getItemsPanel().showItems(o.getItems());
        previewDueDate();
    }

    private void previewDueDate() {
        if (view.getInvoiceId() != 0) return;
        Option terms = view.getSelectedTerms();
        try {
            LocalDate date = Fmt.parseDate(view.getDateText(), "Invoice Date");
            view.setDueDate(terms == null ? null : service.computeDueDate(date, terms.getId()));
        } catch (IllegalArgumentException ex) {
            view.setDueDate(null); // date still being typed
        }
    }

    private void showReport() {
        List<Object[]> rows = new ArrayList<>();
        BigDecimal billed = BigDecimal.ZERO, collected = BigDecimal.ZERO, balance = BigDecimal.ZERO, overdue = BigDecimal.ZERO;
        for (Object[] r : service.getCustomerBalanceReport()) {
            rows.add(new Object[]{r[0], r[1], r[2], Fmt.money((BigDecimal) r[3]), Fmt.money((BigDecimal) r[4]),
                    Fmt.money((BigDecimal) r[5]), Fmt.money((BigDecimal) r[6])});
            billed = billed.add((BigDecimal) r[3]);
            collected = collected.add((BigDecimal) r[4]);
            balance = balance.add((BigDecimal) r[5]);
            overdue = overdue.add((BigDecimal) r[6]);
        }
        new ReportDialog(view, "Sales Invoice Report - Customer Balances",
                new String[]{"Customer Code", "Customer", "Invoices", "Total Billed", "Collected", "Balance", "Overdue"}, rows,
                "Billed " + Fmt.money(billed) + "  |  Collected " + Fmt.money(collected)
                        + "  |  Balance " + Fmt.money(balance) + "  |  Overdue " + Fmt.money(overdue))
                .setVisible(true);
    }

    // --- Controller helper methods ---
    private boolean run(Runnable action, String successMessage) {
        try {
            action.run();
            if (successMessage != null) view.showMessage(successMessage);
            return true;
        } catch (IllegalArgumentException ex) {
            view.showWarning(ex.getMessage());
        } catch (IllegalStateException ex) {
            view.showError(ex.getMessage());
        }
        return false;
    }

    private void loadInvoices() {
        view.showInvoices(service.searchInvoices(view.getSearchKeyword()));
    }

    private void newInvoice() {
        view.clearForm(LocalDate.now(), SalesInvoiceService.DEFAULT_TERMS);
        view.setOrders(service.getOrdersToInvoice());
        view.getItemsPanel().showItems(new ArrayList<>());
        previewDueDate();
    }

    private void showSelectedInvoice() {
        SalesInvoiceModel selected = view.getSelectedInvoice();
        if (selected == null) return;
        SalesInvoiceModel inv = service.getInvoice(selected.getId());
        if (inv == null) return;
        view.setFormData(inv);
        SalesOrderModel o = service.getOrder(inv.getOrderId());
        view.getItemsPanel().showItems(o == null ? new ArrayList<>() : o.getItems());
    }
}
