package employee.salesinvoice;

import employee.common.Fmt;
import employee.common.Option;
import employee.common.RegistryLookup;
import employee.common.ReportDialog;
import employee.common.SalesNavigator;
import employee.common.Session;
import employee.salesorder.SalesOrderDao;
import employee.salesorder.SalesOrderModel;

import com.zaxxer.hikari.HikariDataSource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;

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
        view.addDraftListener(e -> saveDraft());
        view.addFinalizeListener(e -> finalizeDraft());
        view.addTrackListener(e -> showTrack());
        view.addVoidListener(e -> voidInvoice());
        view.addClearListener(e -> newInvoice());
        view.addPrintListener(e -> printInvoice());
        view.addOrderPickedListener(e -> previewOrder());
        view.addDueDateInputsListener(this::previewDueDate);
        view.addSearchListener(e -> loadInvoices());
        view.addSearchTypingListener(this::loadInvoices);
        view.addTableSelectionListener(this::showSelectedInvoice);
        SalesNavigator.wire(view, ds);

        loadInvoices();
        newInvoice();
    }

    /** If an old invoice is highlighted, switch back to a fresh form first. */
    private boolean ensureNewForm() {
        if (view.getInvoiceId() != 0) {
            newInvoice();
            view.showWarning("Select a Confirmed sales order, then click Create Invoice or Save as Draft.");
            return false;
        }
        return true;
    }

    private void createInvoice() {
        if (!ensureNewForm()) return;
        Option user = Session.getUser();
        if (user == null) {
            view.showWarning("Login session expired. Please log in again.");
            return;
        }
        int[] id = new int[1];
        if (run(() -> id[0] = service.createInvoice(view.getSelectedOrderOption(),
                        Fmt.parseDate(view.getDateText(), "Invoice Date"), view.getSelectedTerms(),
                        user, view.getRemarksText()), null)) {
            SalesInvoiceModel inv = service.getInvoice(id[0]);
            view.showMessage("Invoice " + (inv == null ? "" : inv.getInvoiceNo()) + " created. The items were taken out of stock."
                    + (inv != null && inv.getBalance().signum() > 0
                        ? "\nBalance to collect: " + Fmt.money(inv.getBalance()) + " - record it in Payments." : "\nFully paid."));
            loadInvoices();
            view.selectInvoiceById(id[0]);
        }
    }

    private void saveDraft() {
        if (!ensureNewForm()) return;
        Option user = Session.getUser();
        if (user == null) {
            view.showWarning("Login session expired. Please log in again.");
            return;
        }
        int[] id = new int[1];
        if (run(() -> id[0] = service.createDraft(view.getSelectedOrderOption(),
                        Fmt.parseDate(view.getDateText(), "Invoice Date"), view.getSelectedTerms(),
                        user, view.getRemarksText()), null)) {
            SalesInvoiceModel inv = service.getInvoice(id[0]);
            view.showMessage("Draft " + (inv == null ? "" : inv.getInvoiceNo()) + " saved."
                    + "\nStock is not deducted yet. Click Finalize Draft when ready.");
            loadInvoices();
            view.selectInvoiceById(id[0]);
        }
    }

    private void finalizeDraft() {
        SalesInvoiceModel selected = view.getSelectedInvoice();
        if (selected == null) {
            view.showWarning("Select a Draft invoice from the table to finalize.");
            return;
        }
        SalesInvoiceModel inv = service.getInvoice(selected.getId());
        if (inv == null || !SalesInvoiceService.DRAFT.equals(inv.getStatus())) {
            view.showWarning("Only a Draft invoice can be finalized.");
            return;
        }
        if (!view.confirm("Finalize draft " + inv.getInvoiceNo() + "?\n"
                + "This will deduct stock and mark order " + inv.getOrderNo() + " as Invoiced.")) return;
        if (run(() -> service.finalizeDraft(inv), "Draft " + inv.getInvoiceNo() + " finalized.")) {
            loadInvoices();
            view.selectInvoiceById(inv.getId());
        }
    }

    private void showTrack() {
        SalesInvoiceModel selected = view.getSelectedInvoice();
        if (selected == null) {
            view.showWarning("Select an invoice from the table to view its document track.");
            return;
        }
        SalesInvoiceModel inv = service.getInvoice(selected.getId());
        if (inv == null) return;
        java.util.List<Object[]> rows = new ArrayList<>();
        for (Object[] r : service.getInvoiceTrack(inv.getId())) {
            rows.add(new Object[]{r[0], r[1] == null ? "—" : r[1], r[2], r[3] == null ? "" : r[3]});
        }
        new ReportDialog(view, "Document Track - " + inv.getInvoiceNo(),
                new String[]{"Action", "Processed By", "Date & Time", "Remarks"}, rows,
                "SIN " + inv.getInvoiceNo() + "  |  Status: " + inv.getStatus()
                        + "  |  Processed by: " + (inv.getEmployeeName() == null ? "—" : inv.getEmployeeName()))
                .setVisible(true);
    }

    private void voidInvoice() {
        SalesInvoiceModel inv = view.getSelectedInvoice();
        if (inv == null) {
            view.showWarning("Select an invoice from the table to void.");
            return;
        }
        boolean draft = SalesInvoiceService.DRAFT.equals(inv.getStatus());
        if (!view.confirm((draft ? "Cancel draft " : "Void invoice ") + inv.getInvoiceNo()
                + " (" + Fmt.money(inv.getTotalAmount()) + ")?\n"
                + (draft ? "No stock was deducted, so the order stays ready to invoice again."
                         : "The items go back to stock, and order " + inv.getOrderNo() + " can be invoiced again."))) return;
        if (run(() -> service.voidInvoice(inv), (draft ? "Draft " : "Invoice ") + inv.getInvoiceNo() + (draft ? " cancelled." : " voided."))) {
            loadInvoices();
            view.selectInvoiceById(inv.getId());
        }
    }

    /**
     * Picking an order previews the mode of payment, amounts (subtotal + VAT), and the items.
     * Only Credit orders can choose payment terms.
     */
    private void previewOrder() {
        if (view.getInvoiceId() != 0) return; // showing an existing invoice
        Option picked = view.getSelectedOrderOption();
        SalesOrderModel o = picked == null ? null : service.getOrder(picked.getId());
        if (o == null) {
            view.setAmounts("", null, null);
            view.setMode("");
            view.setPaymentInfo(null, null);
            view.setTerms(SalesInvoiceService.DEFAULT_TERMS, true);
            view.getItemsPanel().showItems(new ArrayList<>());
            previewDueDate();
            return;
        }
        BigDecimal[] amounts = service.computeAmounts(o.getTotalAmount());
        view.setAmounts(o.getCustomerCode() + " - " + o.getCustomerName(), amounts, null);
        view.setMode(o.getPaymentMode());
        view.setTerms(o.isCredit() ? SalesInvoiceService.DEFAULT_TERMS : 0, o.isCredit());
        view.setPaymentInfo(BigDecimal.ZERO, amounts[2]);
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

    /** Prints the invoice selected in the table. */
    private void printInvoice() {
        SalesInvoiceModel selected = view.getSelectedInvoice();
        if (selected == null) {
            view.showWarning("Select an invoice from the table to print.");
            return;
        }
        SalesInvoiceModel inv = service.getInvoice(selected.getId());
        if (inv == null) {
            view.showWarning("Invoice " + selected.getInvoiceNo() + " could not be loaded.");
            return;
        }
        SalesOrderModel order = service.getOrder(inv.getOrderId());
        new InvoicePrintDialog(view, inv, order).setVisible(true);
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
