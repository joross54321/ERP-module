package employee.salesinvoice;

import employee.common.Fmt;
import employee.common.LineItemsPanel;
import employee.common.Option;
import employee.common.SalesScreen;
import employee.common.SalesUi;

import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.JLabel;

/**
 * Sales Invoice screen (NetBeans JFrame Form):
 *   top-left  : Invoices table + search
 *   top-right : Invoice Detail form (for a Delivered order) + buttons
 *   bottom    : the items billed (from the sales order)
 *
 * Only shows data and raises events; SalesInvoice.java (controller) does the work.
 * Layout, texts, fonts, colors and borders are edited in the Design view (SalesInvoiceScreen.form).
 */
public class SalesInvoiceScreen extends javax.swing.JFrame implements SalesScreen {

    private static final String AUTO = "(auto-generated)";

    // ===== Data shown on the screen (NO database / NO DAO here) =====
    private List<SalesInvoiceModel> shown = new ArrayList<>();
    private Map<String, JLabel> menu;
    private int invoiceId; // 0 = new invoice
    // Built in code, outside the NetBeans-generated block: a custom bean placed in the
    // form would be dropped whenever the .form is regenerated.
    private employee.common.LineItemsPanel itemsPanel;

    // Draft / finalization and document tracking (built in code).
    private final javax.swing.JButton btnDraft = new javax.swing.JButton("Save as Draft");
    private final javax.swing.JButton btnFinalize = new javax.swing.JButton("Finalize Draft");
    private final javax.swing.JButton btnTrack = new javax.swing.JButton("Document Track");
    private final javax.swing.JTextField txtEmployee = new javax.swing.JTextField();
    private final javax.swing.JTextField txtRemarks = new javax.swing.JTextField();

    /** Creates new form SalesInvoiceScreen. The buttons are handled by SalesInvoice.java. */
    public SalesInvoiceScreen() {
        initComponents();
        initCustom();
    }

    /** Details the Design view can't set: table behaviour, column widths, alignment, window size. */
    private void initCustom() {
        menu = SalesUi.menuMap(lblMenuCustomers, lblMenuProducts, lblMenuOrders,
                lblMenuPayments, lblMenuInvoices, lblMenuReports);
        SalesUi.setupTable(invoiceTable);
        // Wide enough that customer names and "Unpaid (overdue)" are not cut off.
        int[] widths = {80, 195, 75, 75, 65, 80, 80, 120};
        for (int i = 0; i < widths.length; i++) invoiceTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        for (javax.swing.JTextField t : new javax.swing.JTextField[]{txtSubtotal, txtVat, txtTotal, txtPaid, txtBalance}) {
            t.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        }
        txtTotal.setFont(SalesUi.BOLD);

        // Items billed, at the bottom of the screen (created here, not in the generated code).
        itemsPanel = new employee.common.LineItemsPanel();
        itemsPanel.setTitle("Items Billed (from the sales order, VAT-exclusive)");
        itemsPanel.setEntryRowVisible(false);
        itemsPanel.setPreferredSize(new java.awt.Dimension(0, 150));
        body.add(itemsPanel, java.awt.BorderLayout.SOUTH);

        txtEmployee.setEditable(false);
        txtEmployee.setBackground(new java.awt.Color(245, 246, 248));
        addDetailRow("Processed By:", txtEmployee, 13);
        addDetailRow("Remarks:", txtRemarks, 14);

        // 15 rows now share the same vertical space as the old 13: tighten the row padding.
        java.awt.GridBagLayout gbl = (java.awt.GridBagLayout) detailForm.getLayout();
        for (java.awt.Component c : detailForm.getComponents()) {
            java.awt.GridBagConstraints gc = gbl.getConstraints(c);
            gc.insets = new java.awt.Insets(1, 6, 1, 6);
            gbl.setConstraints(c, gc);
        }
        detailForm.revalidate();

        detailButtons.setLayout(new java.awt.GridLayout(0, 2, 6, 4));
        styleSmallButton(btnDraft);
        styleSmallButton(btnFinalize);
        styleSmallButton(btnTrack);
        detailButtons.add(btnDraft);
        detailButtons.add(btnFinalize);
        detailButtons.add(btnTrack);
        btnFinalize.setEnabled(false);

        setSize(1320, 800);
        setMinimumSize(new java.awt.Dimension(1150, 720));
        setLocationRelativeTo(null);
    }

    private void addDetailRow(String text, java.awt.Component field, int row) {
        javax.swing.JLabel label = new javax.swing.JLabel(text);
        label.setFont(new java.awt.Font("Segoe UI", 1, 12));
        java.awt.GridBagConstraints gc = new java.awt.GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = row;
        gc.anchor = java.awt.GridBagConstraints.WEST;
        gc.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(label, gc);
        gc = new java.awt.GridBagConstraints();
        gc.gridx = 1;
        gc.gridy = row;
        gc.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;
        gc.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(field, gc);
    }

    private static void styleSmallButton(javax.swing.JButton button) {
        button.setFont(new java.awt.Font("Segoe UI", 1, 12));
        button.setForeground(new java.awt.Color(0, 51, 102));
        button.setFocusPainted(false);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        sidebar = new javax.swing.JPanel();
        sidebarTop = new javax.swing.JPanel();
        lblApp = new javax.swing.JLabel();
        lblModule = new javax.swing.JLabel();
        lblSpacer = new javax.swing.JLabel();
        lblMenuCustomers = new javax.swing.JLabel();
        lblMenuProducts = new javax.swing.JLabel();
        lblMenuOrders = new javax.swing.JLabel();
        lblMenuInvoices = new javax.swing.JLabel();
        lblMenuPayments = new javax.swing.JLabel();
        lblMenuReports = new javax.swing.JLabel();
        lblLogout = new javax.swing.JLabel();
        content = new javax.swing.JPanel();
        header = new javax.swing.JPanel();
        titles = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        body = new javax.swing.JPanel();
        topRow = new javax.swing.JPanel();
        listPanel = new javax.swing.JPanel();
        searchBar = new javax.swing.JPanel();
        lblSearch = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        listScroll = new javax.swing.JScrollPane();
        invoiceTable = new javax.swing.JTable();
        detailPanel = new javax.swing.JPanel();
        detailForm = new javax.swing.JPanel();
        lblNo = new javax.swing.JLabel();
        txtNo = new javax.swing.JTextField();
        lblOrder = new javax.swing.JLabel();
        cboOrder = new javax.swing.JComboBox<>();
        lblCustomer = new javax.swing.JLabel();
        txtCustomer = new javax.swing.JTextField();
        lblMode = new javax.swing.JLabel();
        txtMode = new javax.swing.JTextField();
        lblDate = new javax.swing.JLabel();
        txtDate = new javax.swing.JTextField();
        lblTerms = new javax.swing.JLabel();
        cboTerms = new javax.swing.JComboBox<>();
        lblDueDate = new javax.swing.JLabel();
        txtDueDate = new javax.swing.JTextField();
        lblSubtotal = new javax.swing.JLabel();
        txtSubtotal = new javax.swing.JTextField();
        lblVat = new javax.swing.JLabel();
        txtVat = new javax.swing.JTextField();
        lblTotalAmount = new javax.swing.JLabel();
        txtTotal = new javax.swing.JTextField();
        lblPaid = new javax.swing.JLabel();
        txtPaid = new javax.swing.JTextField();
        lblBalance = new javax.swing.JLabel();
        txtBalance = new javax.swing.JTextField();
        lblStatus = new javax.swing.JLabel();
        txtStatus = new javax.swing.JTextField();
        detailButtons = new javax.swing.JPanel();
        btnCreate = new javax.swing.JButton();
        btnVoid = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        btnPrint = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("ERP System - Sales Invoices");

        sidebar.setBackground(new java.awt.Color(0, 51, 102));
        sidebar.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 16, 18, 16));
        sidebar.setPreferredSize(new java.awt.Dimension(170, 0));
        sidebar.setLayout(new java.awt.BorderLayout());

        sidebarTop.setOpaque(false);
        sidebarTop.setLayout(new java.awt.GridLayout(0, 1, 0, 6));

        lblApp.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblApp.setForeground(new java.awt.Color(255, 255, 255));
        lblApp.setText("ERP System");
        sidebarTop.add(lblApp);

        lblModule.setForeground(new java.awt.Color(204, 204, 204));
        lblModule.setText("Sales Module");
        sidebarTop.add(lblModule);
        sidebarTop.add(lblSpacer);

        lblMenuCustomers.setBackground(new java.awt.Color(123, 136, 191));
        lblMenuCustomers.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblMenuCustomers.setForeground(new java.awt.Color(255, 255, 255));
        lblMenuCustomers.setText("  Customers");
        lblMenuCustomers.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lblMenuCustomers.setPreferredSize(new java.awt.Dimension(138, 30));
        sidebarTop.add(lblMenuCustomers);

        lblMenuProducts.setBackground(new java.awt.Color(123, 136, 191));
        lblMenuProducts.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblMenuProducts.setForeground(new java.awt.Color(255, 255, 255));
        lblMenuProducts.setText("  Products");
        lblMenuProducts.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lblMenuProducts.setPreferredSize(new java.awt.Dimension(138, 30));
        sidebarTop.add(lblMenuProducts);

        lblMenuOrders.setBackground(new java.awt.Color(123, 136, 191));
        lblMenuOrders.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblMenuOrders.setForeground(new java.awt.Color(255, 255, 255));
        lblMenuOrders.setText("  Sales Orders");
        lblMenuOrders.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lblMenuOrders.setPreferredSize(new java.awt.Dimension(138, 30));
        sidebarTop.add(lblMenuOrders);

        lblMenuInvoices.setBackground(new java.awt.Color(123, 136, 191));
        lblMenuInvoices.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblMenuInvoices.setForeground(new java.awt.Color(255, 255, 255));
        lblMenuInvoices.setText("  Sales Invoices");
        lblMenuInvoices.setOpaque(true);
        lblMenuInvoices.setPreferredSize(new java.awt.Dimension(138, 30));
        sidebarTop.add(lblMenuPayments);

        lblMenuPayments.setBackground(new java.awt.Color(123, 136, 191));
        lblMenuPayments.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblMenuPayments.setForeground(new java.awt.Color(255, 255, 255));
        lblMenuPayments.setText("  Payments");
        lblMenuPayments.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lblMenuPayments.setPreferredSize(new java.awt.Dimension(138, 30));
        sidebarTop.add(lblMenuInvoices);

        lblMenuReports.setBackground(new java.awt.Color(123, 136, 191));
        lblMenuReports.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblMenuReports.setForeground(new java.awt.Color(255, 255, 255));
        lblMenuReports.setText("  Sales Reports");
        lblMenuReports.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lblMenuReports.setPreferredSize(new java.awt.Dimension(138, 30));
        sidebarTop.add(lblMenuReports);

        sidebar.add(sidebarTop, java.awt.BorderLayout.NORTH);

        lblLogout.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblLogout.setForeground(new java.awt.Color(255, 255, 255));
        lblLogout.setText("Logout");
        lblLogout.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        sidebar.add(lblLogout, java.awt.BorderLayout.SOUTH);

        getContentPane().add(sidebar, java.awt.BorderLayout.WEST);

        content.setBackground(new java.awt.Color(236, 239, 244));
        content.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 16, 16, 16));
        content.setPreferredSize(new java.awt.Dimension(1110, 760));
        content.setLayout(new java.awt.BorderLayout(0, 12));

        header.setOpaque(false);
        header.setLayout(new java.awt.BorderLayout());

        titles.setOpaque(false);
        titles.setLayout(new java.awt.GridLayout(2, 1));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(0, 51, 102));
        lblTitle.setText("Sales Invoices");
        titles.add(lblTitle);

        lblSubtitle.setForeground(new java.awt.Color(120, 128, 140));
        lblSubtitle.setText("Confirmed order  →  Invoice (Subtotal + 12% VAT)  →  Payments until Paid");
        titles.add(lblSubtitle);

        header.add(titles, java.awt.BorderLayout.WEST);

        lblTotal.setBackground(new java.awt.Color(255, 255, 255));
        lblTotal.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTotal.setForeground(new java.awt.Color(0, 51, 102));
        lblTotal.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTotal.setText("Total Invoices: 0");
        lblTotal.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(200, 205, 215)));
        lblTotal.setOpaque(true);
        lblTotal.setPreferredSize(new java.awt.Dimension(220, 36));
        header.add(lblTotal, java.awt.BorderLayout.EAST);

        content.add(header, java.awt.BorderLayout.NORTH);

        body.setOpaque(false);
        body.setLayout(new java.awt.BorderLayout(0, 12));

        topRow.setOpaque(false);
        topRow.setLayout(new java.awt.BorderLayout(12, 0));

        listPanel.setBackground(new java.awt.Color(255, 255, 255));
        listPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Sales Invoices", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 14), new java.awt.Color(0, 51, 102))); // NOI18N
        listPanel.setLayout(new java.awt.BorderLayout(8, 8));

        searchBar.setOpaque(false);
        searchBar.setLayout(new java.awt.BorderLayout(8, 0));

        lblSearch.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblSearch.setText("Search:");
        searchBar.add(lblSearch, java.awt.BorderLayout.WEST);

        txtSearch.setToolTipText("Search by invoice no, order no, customer, mode or status");
        searchBar.add(txtSearch, java.awt.BorderLayout.CENTER);

        btnSearch.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnSearch.setForeground(new java.awt.Color(0, 51, 102));
        btnSearch.setText("Search");
        btnSearch.setFocusPainted(false);
        searchBar.add(btnSearch, java.awt.BorderLayout.EAST);

        listPanel.add(searchBar, java.awt.BorderLayout.NORTH);

        invoiceTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "SIN", "Customer", "Date", "Due Date", "Mode", "Total", "Balance", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        invoiceTable.setFillsViewportHeight(true);
        invoiceTable.setRowHeight(22);
        listScroll.setViewportView(invoiceTable);

        listPanel.add(listScroll, java.awt.BorderLayout.CENTER);

        topRow.add(listPanel, java.awt.BorderLayout.CENTER);

        detailPanel.setBackground(new java.awt.Color(255, 255, 255));
        detailPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Invoice Detail", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 14), new java.awt.Color(0, 51, 102))); // NOI18N
        detailPanel.setPreferredSize(new java.awt.Dimension(340, 0));
        detailPanel.setMinimumSize(new java.awt.Dimension(320, 0));
        detailPanel.setLayout(new java.awt.BorderLayout(8, 8));

        detailForm.setOpaque(false);
        detailForm.setLayout(new java.awt.GridBagLayout());

        lblNo.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblNo.setText("SIN:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblNo, gridBagConstraints);

        txtNo.setBackground(new java.awt.Color(245, 246, 248));
        txtNo.setEditable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(txtNo, gridBagConstraints);

        lblOrder.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblOrder.setText("Sales Order:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblOrder, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(cboOrder, gridBagConstraints);

        lblCustomer.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblCustomer.setText("Customer:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblCustomer, gridBagConstraints);

        txtCustomer.setBackground(new java.awt.Color(245, 246, 248));
        txtCustomer.setEditable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(txtCustomer, gridBagConstraints);

        lblMode.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblMode.setText("Mode of Payment:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblMode, gridBagConstraints);

        txtMode.setBackground(new java.awt.Color(245, 246, 248));
        txtMode.setEditable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(txtMode, gridBagConstraints);

        lblDate.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblDate.setText("Invoice Date:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblDate, gridBagConstraints);

        txtDate.setToolTipText("yyyy-MM-dd");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(txtDate, gridBagConstraints);

        lblTerms.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTerms.setText("Payment Terms:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblTerms, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(cboTerms, gridBagConstraints);

        lblDueDate.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblDueDate.setText("Due Date:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblDueDate, gridBagConstraints);

        txtDueDate.setBackground(new java.awt.Color(245, 246, 248));
        txtDueDate.setEditable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(txtDueDate, gridBagConstraints);

        lblSubtotal.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblSubtotal.setText("Subtotal:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblSubtotal, gridBagConstraints);

        txtSubtotal.setBackground(new java.awt.Color(245, 246, 248));
        txtSubtotal.setEditable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(txtSubtotal, gridBagConstraints);

        lblVat.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblVat.setText("VAT (12%):");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblVat, gridBagConstraints);

        txtVat.setBackground(new java.awt.Color(245, 246, 248));
        txtVat.setEditable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(txtVat, gridBagConstraints);

        lblTotalAmount.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTotalAmount.setText("Total Amount:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 9;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblTotalAmount, gridBagConstraints);

        txtTotal.setBackground(new java.awt.Color(245, 246, 248));
        txtTotal.setEditable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 9;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(txtTotal, gridBagConstraints);

        lblPaid.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblPaid.setText("Amount Paid:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 10;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblPaid, gridBagConstraints);

        txtPaid.setBackground(new java.awt.Color(245, 246, 248));
        txtPaid.setEditable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 10;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(txtPaid, gridBagConstraints);

        lblBalance.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblBalance.setText("Balance:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 11;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblBalance, gridBagConstraints);

        txtBalance.setBackground(new java.awt.Color(245, 246, 248));
        txtBalance.setEditable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 11;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(txtBalance, gridBagConstraints);

        lblStatus.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblStatus.setText("Status:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 12;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblStatus, gridBagConstraints);

        txtStatus.setBackground(new java.awt.Color(245, 246, 248));
        txtStatus.setEditable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 12;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(txtStatus, gridBagConstraints);

        detailPanel.add(detailForm, java.awt.BorderLayout.NORTH);

        detailButtons.setOpaque(false);
        detailButtons.setLayout(new java.awt.GridLayout(2, 2, 6, 6));

        btnCreate.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnCreate.setForeground(new java.awt.Color(0, 51, 102));
        btnCreate.setText("Create Invoice");
        btnCreate.setFocusPainted(false);
        detailButtons.add(btnCreate);

        btnVoid.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnVoid.setForeground(new java.awt.Color(0, 51, 102));
        btnVoid.setText("Void Invoice");
        btnVoid.setFocusPainted(false);
        detailButtons.add(btnVoid);

        btnClear.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnClear.setForeground(new java.awt.Color(0, 51, 102));
        btnClear.setText("New / Clear");
        btnClear.setFocusPainted(false);
        detailButtons.add(btnClear);

        btnPrint.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnPrint.setForeground(new java.awt.Color(0, 51, 102));
        btnPrint.setText("Print Invoice");
        btnPrint.setFocusPainted(false);
        detailButtons.add(btnPrint);

        detailPanel.add(detailButtons, java.awt.BorderLayout.SOUTH);

        topRow.add(detailPanel, java.awt.BorderLayout.EAST);

        body.add(topRow, java.awt.BorderLayout.CENTER);

        content.add(body, java.awt.BorderLayout.CENTER);

        getContentPane().add(content, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    // ---------- Data in ----------
    public void setOrders(List<Option> orders) { SalesUi.fillCombo(cboOrder, orders); }
    public void setTerms(List<Option> terms) { SalesUi.fillCombo(cboTerms, terms); }
    public LineItemsPanel getItemsPanel() { return itemsPanel; }

    public void showInvoices(List<SalesInvoiceModel> list) {
        shown = new ArrayList<>(list);
        List<Object[]> rows = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (SalesInvoiceModel i : list) {
            rows.add(new Object[]{i.getInvoiceNo(), i.getCustomerName(), Fmt.date(i.getInvoiceDate()), Fmt.date(i.getDueDate()),
                    i.getPaymentMode(), Fmt.money(i.getTotalAmount()), Fmt.money(i.getBalance()), i.displayStatus(today)});
        }
        SalesUi.fillTable(invoiceTable, rows);
        lblTotal.setText("Total Invoices: " + list.size());
    }

    /** Preview before creating, or the saved values of an existing invoice. */
    public void setAmounts(String customer, BigDecimal[] amounts, LocalDate dueDate) {
        txtCustomer.setText(customer);
        txtSubtotal.setText(amounts == null ? "" : Fmt.money(amounts[0]));
        txtVat.setText(amounts == null ? "" : Fmt.money(amounts[1]));
        txtTotal.setText(amounts == null ? "" : Fmt.money(amounts[2]));
        setDueDate(dueDate);
    }

    /** Amount paid so far and what is left. */
    public void setPaymentInfo(BigDecimal paid, BigDecimal balance) {
        txtPaid.setText(paid == null ? "" : Fmt.money(paid));
        txtBalance.setText(balance == null ? "" : Fmt.money(balance));
    }

    /** Mode of payment of the order being billed (Cash, Credit or Bank Transfer). */
    public void setMode(String mode) { txtMode.setText(mode); }

    /** Selects the terms; only Credit orders may change them. */
    public void setTerms(int days, boolean editable) {
        SalesUi.selectOption(cboTerms, -1, String.valueOf(days));
        cboTerms.setEnabled(editable && invoiceId == 0);
    }

    public void setDueDate(LocalDate dueDate) { txtDueDate.setText(Fmt.date(dueDate)); }

    public void setFormData(SalesInvoiceModel i) {
        invoiceId = i.getId();
        txtNo.setText(i.getInvoiceNo());
        SalesUi.showFixedOption(cboOrder, new Option(i.getOrderId(), i.getOrderNo(), i.getOrderNo()));
        txtDate.setText(Fmt.date(i.getInvoiceDate()));
        SalesUi.selectOption(cboTerms, -1, String.valueOf(i.getTermsDays()));
        setAmounts(i.getCustomerCode() + " - " + i.getCustomerName(),
                new BigDecimal[]{i.getSubtotal(), i.getVatAmount(), i.getTotalAmount()}, i.getDueDate());
        setMode(i.getPaymentMode());
        setPaymentInfo(i.getAmountPaid(), i.getBalance());
        txtEmployee.setText(i.getEmployeeName() == null ? "" : i.getEmployeeName());
        txtRemarks.setText(i.getRemarks() == null ? "" : i.getRemarks());
        txtStatus.setText(i.displayStatus(LocalDate.now()));
        btnFinalize.setEnabled("Draft".equals(i.getStatus()));
        setEditable(false);
    }

    public void clearForm(LocalDate date, int defaultTerms) {
        invoiceId = 0;
        invoiceTable.clearSelection();
        txtNo.setText(AUTO);
        cboOrder.setSelectedIndex(-1);
        txtDate.setText(Fmt.date(date));
        SalesUi.selectOption(cboTerms, -1, String.valueOf(defaultTerms));
        setAmounts("", null, null);
        setMode("");
        setPaymentInfo(null, null);
        txtEmployee.setText(employee.common.Session.getEmployeeName());
        txtRemarks.setText("");
        txtStatus.setText("(new)");
        btnFinalize.setEnabled(false);
        setEditable(true);
    }

    private void setEditable(boolean editable) {
        cboOrder.setEnabled(editable);
        txtDate.setEditable(editable);
        cboTerms.setEnabled(editable);
        txtRemarks.setEditable(editable);
        // Create / Save Draft stay clickable: clicking them while an old invoice is shown
        // switches the form back to a new invoice.
        btnCreate.setEnabled(true);
        btnDraft.setEnabled(true);
    }

    // ---------- Data out ----------
    public int getInvoiceId() { return invoiceId; }
    public Option getSelectedOrderOption() { return (Option) cboOrder.getSelectedItem(); }
    public Option getSelectedTerms() { return (Option) cboTerms.getSelectedItem(); }
    public String getRemarksText() { return txtRemarks.getText().trim(); }
    public String getDateText() { return txtDate.getText(); }
    public String getSearchKeyword() { return txtSearch.getText().trim(); }

    public SalesInvoiceModel getSelectedInvoice() {
        int row = invoiceTable.getSelectedRow();
        return row < 0 || row >= shown.size() ? null : shown.get(row);
    }

    public void selectInvoiceById(int id) {
        for (int i = 0; i < shown.size(); i++) {
            if (shown.get(i).getId() == id) SalesUi.selectRow(invoiceTable, i);
        }
    }

    // ---------- Events (handled by the controller) ----------
    public void addCreateListener(ActionListener l) { btnCreate.addActionListener(l); }
    public void addDraftListener(ActionListener l) { btnDraft.addActionListener(l); }
    public void addFinalizeListener(ActionListener l) { btnFinalize.addActionListener(l); }
    public void addTrackListener(ActionListener l) { btnTrack.addActionListener(l); }
    public void addVoidListener(ActionListener l) { btnVoid.addActionListener(l); }
    public void addClearListener(ActionListener l) { btnClear.addActionListener(l); }
    public void addPrintListener(ActionListener l) { btnPrint.addActionListener(l); }
    public void addOrderPickedListener(ActionListener l) { cboOrder.addActionListener(l); }
    /** Fires when the invoice date or terms change, so the due date can be recomputed. */
    public void addDueDateInputsListener(Runnable r) {
        cboTerms.addActionListener(e -> r.run());
        SalesUi.onTyping(txtDate, r);
    }
    public void addSearchListener(ActionListener l) {
        btnSearch.addActionListener(l);
        txtSearch.addActionListener(l);
    }
    public void addSearchTypingListener(Runnable r) { SalesUi.onTyping(txtSearch, r); }
    public void addTableSelectionListener(Runnable r) { SalesUi.onRowSelected(invoiceTable, r); }

    @Override
    public void addNavigationListener(Consumer<String> listener) { SalesUi.wireMenu(menu, SalesUi.INVOICES, listener); }

    @Override
    public void addLogoutListener(Runnable r) { SalesUi.onClick(lblLogout, r); }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel body;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnCreate;
    private javax.swing.JButton btnPrint;
    private javax.swing.JButton btnSearch;
    private javax.swing.JButton btnVoid;
    private javax.swing.JComboBox<employee.common.Option> cboOrder;
    private javax.swing.JComboBox<employee.common.Option> cboTerms;
    private javax.swing.JPanel content;
    private javax.swing.JPanel detailButtons;
    private javax.swing.JPanel detailForm;
    private javax.swing.JPanel detailPanel;
    private javax.swing.JPanel header;
    private javax.swing.JTable invoiceTable;
    private javax.swing.JLabel lblApp;
    private javax.swing.JLabel lblBalance;
    private javax.swing.JLabel lblCustomer;
    private javax.swing.JLabel lblDate;
    private javax.swing.JLabel lblDueDate;
    private javax.swing.JLabel lblLogout;
    private javax.swing.JLabel lblMenuCustomers;
    private javax.swing.JLabel lblMenuInvoices;
    private javax.swing.JLabel lblMenuOrders;
    private javax.swing.JLabel lblMenuPayments;
    private javax.swing.JLabel lblMenuProducts;
    private javax.swing.JLabel lblMenuReports;
    private javax.swing.JLabel lblMode;
    private javax.swing.JLabel lblModule;
    private javax.swing.JLabel lblNo;
    private javax.swing.JLabel lblOrder;
    private javax.swing.JLabel lblPaid;
    private javax.swing.JLabel lblSearch;
    private javax.swing.JLabel lblSpacer;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblSubtotal;
    private javax.swing.JLabel lblTerms;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JLabel lblTotalAmount;
    private javax.swing.JLabel lblVat;
    private javax.swing.JPanel listPanel;
    private javax.swing.JScrollPane listScroll;
    private javax.swing.JPanel searchBar;
    private javax.swing.JPanel sidebar;
    private javax.swing.JPanel sidebarTop;
    private javax.swing.JPanel titles;
    private javax.swing.JPanel topRow;
    private javax.swing.JTextField txtBalance;
    private javax.swing.JTextField txtCustomer;
    private javax.swing.JTextField txtDate;
    private javax.swing.JTextField txtDueDate;
    private javax.swing.JTextField txtMode;
    private javax.swing.JTextField txtNo;
    private javax.swing.JTextField txtPaid;
    private javax.swing.JTextField txtSearch;
    private javax.swing.JTextField txtStatus;
    private javax.swing.JTextField txtSubtotal;
    private javax.swing.JTextField txtTotal;
    private javax.swing.JTextField txtVat;
    // End of variables declaration//GEN-END:variables
}
