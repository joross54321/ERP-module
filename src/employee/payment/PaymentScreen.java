package employee.payment;

import employee.common.Fmt;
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
 * Payment / Collection screen (NetBeans JFrame Form):
 *   top-left  : Payments (official receipts) table + search
 *   top-right : Payment Detail form (OR No, invoice, payment type, amount) + buttons
 *   bottom    : all payments of the selected invoice (one invoice, many payments)
 *
 * Only shows data and raises events; Payment.java (controller) does the work.
 * Layout, texts, fonts, colors and borders are edited in the Design view (PaymentScreen.form).
 */
public class PaymentScreen extends javax.swing.JFrame implements SalesScreen {

    private static final String AUTO = "(auto-generated)";

    // ===== Data shown on the screen (NO database / NO DAO here) =====
    private List<PaymentModel> shown = new ArrayList<>();
    private Map<String, JLabel> menu;
    private int paymentId; // 0 = new payment

    /** Creates new form PaymentScreen. The buttons are handled by Payment.java. */
    public PaymentScreen() {
        initComponents();
        initCustom();
    }

    /** Details the Design view can't set: table behaviour, column widths, alignment, window size. */
    private void initCustom() {
        menu = SalesUi.menuMap(lblMenuCustomers, lblMenuProducts, lblMenuOrders,
                lblMenuInvoices, lblMenuPayments, lblMenuReports);
        SalesUi.setupTable(paymentTable);
        SalesUi.setupTable(historyTable);
        paymentTable.getColumnModel().getColumn(3).setPreferredWidth(170);
        for (javax.swing.JTextField t : new javax.swing.JTextField[]{txtInvoiceTotal, txtBalance, txtAmount}) {
            t.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        }
        txtBalance.setFont(SalesUi.BOLD);
        setSize(1280, 800);
        setMinimumSize(new java.awt.Dimension(1100, 720));
        setLocationRelativeTo(null);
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
        paymentTable = new javax.swing.JTable();
        detailPanel = new javax.swing.JPanel();
        detailForm = new javax.swing.JPanel();
        lblNo = new javax.swing.JLabel();
        txtNo = new javax.swing.JTextField();
        lblInvoice = new javax.swing.JLabel();
        cboInvoice = new javax.swing.JComboBox<>();
        lblCustomer = new javax.swing.JLabel();
        txtCustomer = new javax.swing.JTextField();
        lblInvoiceDate = new javax.swing.JLabel();
        txtInvoiceDate = new javax.swing.JTextField();
        lblPaymentType = new javax.swing.JLabel();
        txtPaymentType = new javax.swing.JTextField();
        lblInvoiceTotal = new javax.swing.JLabel();
        txtInvoiceTotal = new javax.swing.JTextField();
        lblBalance = new javax.swing.JLabel();
        txtBalance = new javax.swing.JTextField();
        lblDate = new javax.swing.JLabel();
        txtDate = new javax.swing.JTextField();
        lblMode = new javax.swing.JLabel();
        cboMode = new javax.swing.JComboBox<>();
        lblReference = new javax.swing.JLabel();
        txtReference = new javax.swing.JTextField();
        lblAmount = new javax.swing.JLabel();
        txtAmount = new javax.swing.JTextField();
        lblEmployee = new javax.swing.JLabel();
        cboEmployee = new javax.swing.JComboBox<>();
        lblStatus = new javax.swing.JLabel();
        txtStatus = new javax.swing.JTextField();
        lblRemarks = new javax.swing.JLabel();
        txtRemarks = new javax.swing.JTextField();
        detailButtons = new javax.swing.JPanel();
        btnPost = new javax.swing.JButton();
        btnVoid = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        btnReport = new javax.swing.JButton();
        historyPanel = new javax.swing.JPanel();
        historyScroll = new javax.swing.JScrollPane();
        historyTable = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("ERP System - Payments");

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
        lblMenuInvoices.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lblMenuInvoices.setPreferredSize(new java.awt.Dimension(138, 30));
        sidebarTop.add(lblMenuInvoices);

        lblMenuPayments.setBackground(new java.awt.Color(123, 136, 191));
        lblMenuPayments.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblMenuPayments.setForeground(new java.awt.Color(255, 255, 255));
        lblMenuPayments.setText("  Payments");
        lblMenuPayments.setOpaque(true);
        lblMenuPayments.setPreferredSize(new java.awt.Dimension(138, 30));
        sidebarTop.add(lblMenuPayments);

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
        lblTitle.setText("Payments");
        titles.add(lblTitle);

        lblSubtitle.setForeground(new java.awt.Color(120, 128, 140));
        lblSubtitle.setText("Invoice  →  Payment (Cash, Card, Online or Bank Transfer)  →  Partially Paid / Paid; excess becomes customer advance");
        titles.add(lblSubtitle);

        header.add(titles, java.awt.BorderLayout.WEST);

        lblTotal.setBackground(new java.awt.Color(255, 255, 255));
        lblTotal.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTotal.setForeground(new java.awt.Color(0, 51, 102));
        lblTotal.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTotal.setText("Collected: 0.00");
        lblTotal.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(200, 205, 215)));
        lblTotal.setOpaque(true);
        lblTotal.setPreferredSize(new java.awt.Dimension(220, 36));
        header.add(lblTotal, java.awt.BorderLayout.EAST);

        content.add(header, java.awt.BorderLayout.NORTH);

        body.setOpaque(false);
        body.setLayout(new java.awt.BorderLayout(0, 12));

        topRow.setOpaque(false);
        topRow.setLayout(new java.awt.GridLayout(1, 2, 12, 0));

        listPanel.setBackground(new java.awt.Color(255, 255, 255));
        listPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Payments", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 14), new java.awt.Color(0, 51, 102))); // NOI18N
        listPanel.setLayout(new java.awt.BorderLayout(8, 8));

        searchBar.setOpaque(false);
        searchBar.setLayout(new java.awt.BorderLayout(8, 0));

        lblSearch.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblSearch.setText("Search:");
        searchBar.add(lblSearch, java.awt.BorderLayout.WEST);

        txtSearch.setToolTipText("Search by OR no, invoice no, customer, payment type, reference or status");
        searchBar.add(txtSearch, java.awt.BorderLayout.CENTER);

        btnSearch.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnSearch.setForeground(new java.awt.Color(0, 51, 102));
        btnSearch.setText("Search");
        btnSearch.setFocusPainted(false);
        searchBar.add(btnSearch, java.awt.BorderLayout.EAST);

        listPanel.add(searchBar, java.awt.BorderLayout.NORTH);

        paymentTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "OR No", "Date", "Invoice No", "Customer", "Mode", "Amount", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        paymentTable.setFillsViewportHeight(true);
        paymentTable.setRowHeight(22);
        listScroll.setViewportView(paymentTable);

        listPanel.add(listScroll, java.awt.BorderLayout.CENTER);

        topRow.add(listPanel);

        detailPanel.setBackground(new java.awt.Color(255, 255, 255));
        detailPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Payment Detail", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 14), new java.awt.Color(0, 51, 102))); // NOI18N
        detailPanel.setLayout(new java.awt.BorderLayout(8, 8));

        detailForm.setOpaque(false);
        detailForm.setLayout(new java.awt.GridBagLayout());

        lblNo.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblNo.setText("OR No:");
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

        lblInvoice.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblInvoice.setText("Invoice (SI No):");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblInvoice, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(cboInvoice, gridBagConstraints);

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

        lblInvoiceDate.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblInvoiceDate.setText("Invoice Date:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblInvoiceDate, gridBagConstraints);

        txtInvoiceDate.setBackground(new java.awt.Color(245, 246, 248));
        txtInvoiceDate.setEditable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(txtInvoiceDate, gridBagConstraints);

        lblPaymentType.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblPaymentType.setText("Payment Type:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblPaymentType, gridBagConstraints);

        txtPaymentType.setBackground(new java.awt.Color(245, 246, 248));
        txtPaymentType.setEditable(false);
        txtPaymentType.setToolTipText("From the sales order: Cash, Credit or Bank Transfer");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(txtPaymentType, gridBagConstraints);

        lblInvoiceTotal.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblInvoiceTotal.setText("Amount Due:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblInvoiceTotal, gridBagConstraints);

        txtInvoiceTotal.setBackground(new java.awt.Color(245, 246, 248));
        txtInvoiceTotal.setEditable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(txtInvoiceTotal, gridBagConstraints);

        lblBalance.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblBalance.setText("Balance Due:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblBalance, gridBagConstraints);

        txtBalance.setBackground(new java.awt.Color(245, 246, 248));
        txtBalance.setEditable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(txtBalance, gridBagConstraints);

        lblDate.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblDate.setText("Payment Date:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblDate, gridBagConstraints);

        txtDate.setToolTipText("yyyy-MM-dd");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(txtDate, gridBagConstraints);

        lblMode.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblMode.setText("Mode of Payment:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblMode, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(cboMode, gridBagConstraints);

        lblReference.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblReference.setText("Reference No:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 9;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblReference, gridBagConstraints);

        txtReference.setToolTipText("Required for Card, Online and Bank Transfer: approval code or reference no.");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 9;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(txtReference, gridBagConstraints);

        lblAmount.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblAmount.setText("Amount:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 10;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblAmount, gridBagConstraints);

        txtAmount.setToolTipText("Less than the balance = partial payment; more = the excess becomes customer advance");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 10;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(txtAmount, gridBagConstraints);

        lblEmployee.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblEmployee.setText("Received By:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 11;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblEmployee, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 11;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(cboEmployee, gridBagConstraints);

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

        lblRemarks.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblRemarks.setText("Remarks:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 13;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblRemarks, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 13;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(txtRemarks, gridBagConstraints);

        detailPanel.add(detailForm, java.awt.BorderLayout.NORTH);

        detailButtons.setOpaque(false);
        detailButtons.setLayout(new java.awt.GridLayout(0, 4, 6, 6));

        btnPost.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnPost.setForeground(new java.awt.Color(0, 51, 102));
        btnPost.setText("Post Payment");
        btnPost.setFocusPainted(false);
        detailButtons.add(btnPost);

        btnVoid.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnVoid.setForeground(new java.awt.Color(0, 51, 102));
        btnVoid.setText("Void Payment");
        btnVoid.setFocusPainted(false);
        detailButtons.add(btnVoid);

        btnClear.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnClear.setForeground(new java.awt.Color(0, 51, 102));
        btnClear.setText("New / Clear");
        btnClear.setFocusPainted(false);
        detailButtons.add(btnClear);

        btnReport.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnReport.setForeground(new java.awt.Color(0, 51, 102));
        btnReport.setText("Report");
        btnReport.setFocusPainted(false);
        detailButtons.add(btnReport);

        detailPanel.add(detailButtons, java.awt.BorderLayout.SOUTH);

        topRow.add(detailPanel);

        body.add(topRow, java.awt.BorderLayout.CENTER);

        historyPanel.setBackground(new java.awt.Color(255, 255, 255));
        historyPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Payments of the Selected Invoice", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 14), new java.awt.Color(0, 51, 102))); // NOI18N
        historyPanel.setPreferredSize(new java.awt.Dimension(0, 200));
        historyPanel.setLayout(new java.awt.BorderLayout(8, 8));

        historyTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "OR No", "Date", "Mode of Payment", "Reference No", "Received By", "Amount", "Excess", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        historyTable.setFillsViewportHeight(true);
        historyTable.setRowHeight(22);
        historyScroll.setViewportView(historyTable);

        historyPanel.add(historyScroll, java.awt.BorderLayout.CENTER);

        body.add(historyPanel, java.awt.BorderLayout.SOUTH);

        content.add(body, java.awt.BorderLayout.CENTER);

        getContentPane().add(content, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    // ---------- Data in ----------
    public void setInvoices(List<Option> invoices) { SalesUi.fillCombo(cboInvoice, invoices); }
    public void setModes(List<String> modes) { SalesUi.fillCombo(cboMode, modes); }
    public void setEmployees(List<Option> employees) { SalesUi.fillCombo(cboEmployee, employees); }

    /** True when the Mode of Payment list already offers this mode. */
    public boolean hasMode(String mode) {
        for (int i = 0; i < cboMode.getItemCount(); i++) {
            if (mode.equals(cboMode.getItemAt(i))) return true;
        }
        return false;
    }

    public void showPayments(List<PaymentModel> list) {
        shown = new ArrayList<>(list);
        List<Object[]> rows = new ArrayList<>();
        BigDecimal collected = BigDecimal.ZERO;
        for (PaymentModel p : list) {
            rows.add(new Object[]{p.getPaymentNo(), Fmt.date(p.getPaymentDate()), p.getInvoiceNo(), p.getCustomerName(),
                    p.getPaymentMode(), Fmt.money(p.getAmount()), p.getStatus()});
            if (PaymentService.POSTED.equals(p.getStatus())) collected = collected.add(p.getAmount());
        }
        SalesUi.fillTable(paymentTable, rows);
        lblTotal.setText("Collected: " + Fmt.money(collected));
    }

    /** The bottom table: every payment of the invoice in the form. */
    public void showInvoicePayments(String invoiceNo, List<PaymentModel> payments) {
        List<Object[]> rows = new ArrayList<>();
        for (PaymentModel p : payments) {
            rows.add(new Object[]{p.getPaymentNo(), Fmt.date(p.getPaymentDate()), p.getPaymentMode(),
                    p.getReferenceNo() == null ? "" : p.getReferenceNo(), p.getEmployeeName(),
                    Fmt.money(p.getAmount()), Fmt.money(p.getExcessAmount()), p.getStatus()});
        }
        SalesUi.fillTable(historyTable, rows);
        historyPanel.setBorder(SalesUi.sectionBorder(invoiceNo == null
                ? "Payments of the Selected Invoice" : "Payments of Invoice " + invoiceNo));
        historyPanel.repaint();
    }

    /** Customer, invoice date, payment type, amount due (total less the advance) and balance of the picked invoice. */
    public void setInvoiceInfo(String customer, String invoiceDate, String paymentType,
                               BigDecimal amountDue, BigDecimal balance) {
        txtCustomer.setText(customer);
        txtInvoiceDate.setText(invoiceDate == null ? "" : invoiceDate);
        txtPaymentType.setText(paymentType == null ? "" : paymentType);
        txtInvoiceTotal.setText(amountDue == null ? "" : Fmt.money(amountDue));
        txtBalance.setText(balance == null ? "" : Fmt.money(balance));
    }

    public void setAmountText(String text) { txtAmount.setText(text); }

    public void setFormData(PaymentModel p, String invoiceDate, String paymentType,
                            BigDecimal amountDue, BigDecimal invoiceBalance) {
        paymentId = p.getId();
        txtNo.setText(p.getPaymentNo());
        SalesUi.showFixedOption(cboInvoice, new Option(p.getInvoiceId(), p.getInvoiceNo(), p.getInvoiceNo()));
        setInvoiceInfo(p.getCustomerCode() + " - " + p.getCustomerName(), invoiceDate, paymentType,
                amountDue, invoiceBalance);
        txtDate.setText(Fmt.date(p.getPaymentDate()));
        // Older receipts may hold a mode that is no longer offered (e.g. GCash, Check): show it, don't blank it.
        if (p.getPaymentMode() != null && !hasMode(p.getPaymentMode())) {
            cboMode.addItem(p.getPaymentMode());
        }
        cboMode.setSelectedItem(p.getPaymentMode());
        txtReference.setText(p.getReferenceNo() == null ? "" : p.getReferenceNo());
        txtAmount.setText(p.getAmount().toPlainString());
        SalesUi.selectOption(cboEmployee, p.getEmployeeId(), null);
        txtStatus.setText(p.getStatus());
        txtRemarks.setText(p.getRemarks() == null ? "" : p.getRemarks());
        setEditable(false);
    }

    public void clearForm(LocalDate date) {
        paymentId = 0;
        paymentTable.clearSelection();
        txtNo.setText(AUTO);
        cboInvoice.setSelectedIndex(-1);
        setInvoiceInfo("", null, null, null, null);
        txtDate.setText(Fmt.date(date));
        cboMode.setSelectedItem(PaymentService.CASH);
        txtReference.setText("");
        txtAmount.setText("");
        cboEmployee.setSelectedIndex(-1);
        txtStatus.setText("(new)");
        txtRemarks.setText("");
        setEditable(true);
    }

    private void setEditable(boolean editable) {
        cboInvoice.setEnabled(editable);
        txtDate.setEditable(editable);
        cboMode.setEnabled(editable);
        txtReference.setEditable(editable);
        txtAmount.setEditable(editable);
        cboEmployee.setEnabled(editable);
        txtRemarks.setEditable(editable);
        btnPost.setEnabled(editable);
    }

    // ---------- Data out ----------
    public int getPaymentId() { return paymentId; }
    public Option getSelectedInvoiceOption() { return (Option) cboInvoice.getSelectedItem(); }
    public String getMode() { return (String) cboMode.getSelectedItem(); }
    public Option getSelectedEmployee() { return (Option) cboEmployee.getSelectedItem(); }
    public String getDateText() { return txtDate.getText(); }
    public String getReferenceNo() { return txtReference.getText().trim(); }
    public String getAmountText() { return txtAmount.getText(); }
    public String getRemarks() { return txtRemarks.getText().trim(); }
    public String getSearchKeyword() { return txtSearch.getText().trim(); }

    public PaymentModel getSelectedPayment() {
        int row = paymentTable.getSelectedRow();
        return row < 0 || row >= shown.size() ? null : shown.get(row);
    }

    public void selectPaymentById(int id) {
        for (int i = 0; i < shown.size(); i++) {
            if (shown.get(i).getId() == id) SalesUi.selectRow(paymentTable, i);
        }
    }

    // ---------- Events (handled by the controller) ----------
    public void addPostListener(ActionListener l) { btnPost.addActionListener(l); }
    public void addVoidListener(ActionListener l) { btnVoid.addActionListener(l); }
    public void addClearListener(ActionListener l) { btnClear.addActionListener(l); }
    public void addReportListener(ActionListener l) { btnReport.addActionListener(l); }
    public void addInvoicePickedListener(ActionListener l) { cboInvoice.addActionListener(l); }
    public void addSearchListener(ActionListener l) {
        btnSearch.addActionListener(l);
        txtSearch.addActionListener(l);
    }
    public void addSearchTypingListener(Runnable r) { SalesUi.onTyping(txtSearch, r); }
    public void addTableSelectionListener(Runnable r) { SalesUi.onRowSelected(paymentTable, r); }

    @Override
    public void addNavigationListener(Consumer<String> listener) { SalesUi.wireMenu(menu, SalesUi.PAYMENTS, listener); }

    @Override
    public void addLogoutListener(Runnable r) { SalesUi.onClick(lblLogout, r); }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel body;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnPost;
    private javax.swing.JButton btnReport;
    private javax.swing.JButton btnSearch;
    private javax.swing.JButton btnVoid;
    private javax.swing.JComboBox<employee.common.Option> cboEmployee;
    private javax.swing.JComboBox<employee.common.Option> cboInvoice;
    private javax.swing.JComboBox<String> cboMode;
    private javax.swing.JPanel content;
    private javax.swing.JPanel detailButtons;
    private javax.swing.JPanel detailForm;
    private javax.swing.JPanel detailPanel;
    private javax.swing.JPanel header;
    private javax.swing.JPanel historyPanel;
    private javax.swing.JScrollPane historyScroll;
    private javax.swing.JTable historyTable;
    private javax.swing.JLabel lblAmount;
    private javax.swing.JLabel lblApp;
    private javax.swing.JLabel lblBalance;
    private javax.swing.JLabel lblCustomer;
    private javax.swing.JLabel lblDate;
    private javax.swing.JLabel lblEmployee;
    private javax.swing.JLabel lblInvoice;
    private javax.swing.JLabel lblInvoiceDate;
    private javax.swing.JLabel lblInvoiceTotal;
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
    private javax.swing.JLabel lblPaymentType;
    private javax.swing.JLabel lblReference;
    private javax.swing.JLabel lblRemarks;
    private javax.swing.JLabel lblSearch;
    private javax.swing.JLabel lblSpacer;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JPanel listPanel;
    private javax.swing.JScrollPane listScroll;
    private javax.swing.JTable paymentTable;
    private javax.swing.JPanel searchBar;
    private javax.swing.JPanel sidebar;
    private javax.swing.JPanel sidebarTop;
    private javax.swing.JPanel titles;
    private javax.swing.JPanel topRow;
    private javax.swing.JTextField txtAmount;
    private javax.swing.JTextField txtBalance;
    private javax.swing.JTextField txtCustomer;
    private javax.swing.JTextField txtDate;
    private javax.swing.JTextField txtInvoiceDate;
    private javax.swing.JTextField txtInvoiceTotal;
    private javax.swing.JTextField txtNo;
    private javax.swing.JTextField txtPaymentType;
    private javax.swing.JTextField txtReference;
    private javax.swing.JTextField txtRemarks;
    private javax.swing.JTextField txtSearch;
    private javax.swing.JTextField txtStatus;
    // End of variables declaration//GEN-END:variables
}
