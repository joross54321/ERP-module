package employee.salesreport;

import employee.common.Fmt;
import employee.common.SalesScreen;
import employee.common.SalesUi;

import java.awt.event.ActionListener;
import java.awt.print.PrinterException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Sales Reports screen (NetBeans JFrame Form):
 *   top    : report options (which report, Date From / To) + Generate / Print
 *   middle : summary boxes for the period (Total Sales, Invoices, Collected, Unpaid Balance)
 *   bottom : the report table with its totals line
 *
 * Only shows data and raises events; SalesReport.java (controller) does the work.
 * Layout, texts, fonts, colors and borders are edited in the Design view (SalesReportScreen.form).
 */
public class SalesReportScreen extends javax.swing.JFrame implements SalesScreen {

    private Map<String, JLabel> menu;
    private String reportTitle = "Sales Report";

    // Date inputs are split into year / month / day dropdowns.
    private final javax.swing.JComboBox<String> fromYear = new javax.swing.JComboBox<>();
    private final javax.swing.JComboBox<String> fromMonth = new javax.swing.JComboBox<>();
    private final javax.swing.JComboBox<String> fromDay = new javax.swing.JComboBox<>();
    private final javax.swing.JComboBox<String> toYear = new javax.swing.JComboBox<>();
    private final javax.swing.JComboBox<String> toMonth = new javax.swing.JComboBox<>();
    private final javax.swing.JComboBox<String> toDay = new javax.swing.JComboBox<>();

    /** Creates new form SalesReportScreen. The buttons are handled by SalesReport.java. */
    public SalesReportScreen() {
        initComponents();
        initCustom();
    }

    /** Details the Design view can't set: table behaviour, window size. */
    private void initCustom() {
        menu = SalesUi.menuMap(lblMenuCustomers, lblMenuProducts, lblMenuOrders,
                lblMenuPayments, lblMenuInvoices, lblMenuReports);
        SalesUi.setupTable(reportTable);
        setupDateFields();
        setSize(1280, 800);
        setMinimumSize(new java.awt.Dimension(1100, 720));
        setLocationRelativeTo(null);
    }

    /** Replaces the single yyyy-MM-dd boxes with separate Year / Month / Day dropdowns. */
    private void setupDateFields() {
        optionsPanel.remove(txtFrom);
        optionsPanel.remove(txtTo);

        for (int y = 2000; y <= 2100; y++) {
            String value = String.valueOf(y);
            fromYear.addItem(value);
            toYear.addItem(value);
        }
        for (int m = 1; m <= 12; m++) {
            String value = String.format("%02d", m);
            fromMonth.addItem(value);
            toMonth.addItem(value);
        }
        for (int d = 1; d <= 31; d++) {
            String value = String.format("%02d", d);
            fromDay.addItem(value);
            toDay.addItem(value);
        }

        java.awt.GridBagConstraints gc = new java.awt.GridBagConstraints();
        gc.gridx = 3;
        gc.gridy = 0;
        gc.anchor = java.awt.GridBagConstraints.WEST;
        gc.insets = new java.awt.Insets(4, 0, 6, 8);
        optionsPanel.add(datePanel(fromYear, fromMonth, fromDay), gc);

        gc = new java.awt.GridBagConstraints();
        gc.gridx = 5;
        gc.gridy = 0;
        gc.anchor = java.awt.GridBagConstraints.WEST;
        gc.insets = new java.awt.Insets(4, 0, 6, 8);
        optionsPanel.add(datePanel(toYear, toMonth, toDay), gc);
    }

    private static javax.swing.JPanel datePanel(javax.swing.JComboBox<String> year,
                                                javax.swing.JComboBox<String> month,
                                                javax.swing.JComboBox<String> day) {
        javax.swing.JPanel panel = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 2, 0));
        panel.setOpaque(false);
        styleDateField(year, 66, "Year");
        styleDateField(month, 48, "Month");
        styleDateField(day, 48, "Day");
        panel.add(year);
        panel.add(dash());
        panel.add(month);
        panel.add(dash());
        panel.add(day);
        return panel;
    }

    private static void styleDateField(javax.swing.JComboBox<String> field, int width, String tip) {
        field.setFont(new java.awt.Font("Segoe UI", 0, 13));
        field.setToolTipText(tip);
        field.setPreferredSize(new java.awt.Dimension(width, 28));
        field.setMaximumRowCount(12);
    }

    private static javax.swing.JLabel dash() {
        javax.swing.JLabel label = new javax.swing.JLabel("-");
        label.setForeground(new java.awt.Color(100, 116, 139));
        return label;
    }

    private static String dateText(javax.swing.JComboBox<String> year,
                                   javax.swing.JComboBox<String> month,
                                   javax.swing.JComboBox<String> day) {
        String y = (String) year.getSelectedItem();
        String m = (String) month.getSelectedItem();
        String d = (String) day.getSelectedItem();
        if (y == null || m == null || d == null) return "";
        return y + "-" + m + "-" + d;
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
        reportTop = new javax.swing.JPanel();
        optionsPanel = new javax.swing.JPanel();
        lblReport = new javax.swing.JLabel();
        cboReport = new javax.swing.JComboBox<>();
        lblFrom = new javax.swing.JLabel();
        txtFrom = new javax.swing.JTextField();
        lblTo = new javax.swing.JLabel();
        txtTo = new javax.swing.JTextField();
        btnGenerate = new javax.swing.JButton();
        btnPrint = new javax.swing.JButton();
        summaryRow = new javax.swing.JPanel();
        lblSales = new javax.swing.JLabel();
        lblInvoices = new javax.swing.JLabel();
        lblCollected = new javax.swing.JLabel();
        lblUnpaid = new javax.swing.JLabel();
        resultsPanel = new javax.swing.JPanel();
        reportScroll = new javax.swing.JScrollPane();
        reportTable = new javax.swing.JTable();
        lblFooter = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("ERP System - Sales Reports");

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
        lblMenuReports.setOpaque(true);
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
        lblTitle.setText("Sales Reports");
        titles.add(lblTitle);

        lblSubtitle.setForeground(new java.awt.Color(120, 128, 140));
        lblSubtitle.setText("Sales from invoices and collections from payments, for any period");
        titles.add(lblSubtitle);

        header.add(titles, java.awt.BorderLayout.WEST);

        lblTotal.setBackground(new java.awt.Color(255, 255, 255));
        lblTotal.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTotal.setForeground(new java.awt.Color(0, 51, 102));
        lblTotal.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTotal.setText("Generated: -");
        lblTotal.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(200, 205, 215)));
        lblTotal.setOpaque(true);
        lblTotal.setPreferredSize(new java.awt.Dimension(220, 36));
        header.add(lblTotal, java.awt.BorderLayout.EAST);

        content.add(header, java.awt.BorderLayout.NORTH);

        body.setOpaque(false);
        body.setLayout(new java.awt.BorderLayout(0, 12));

        reportTop.setOpaque(false);
        reportTop.setLayout(new java.awt.BorderLayout(0, 12));

        optionsPanel.setBackground(new java.awt.Color(255, 255, 255));
        optionsPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Report Options", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 14), new java.awt.Color(0, 51, 102))); // NOI18N
        optionsPanel.setLayout(new java.awt.GridBagLayout());

        lblReport.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblReport.setText("Report:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 8, 6, 6);
        optionsPanel.add(lblReport, gridBagConstraints);

        cboReport.setPreferredSize(new java.awt.Dimension(260, 26));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 16);
        optionsPanel.add(cboReport, gridBagConstraints);

        lblFrom.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblFrom.setText("Date From:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 6);
        optionsPanel.add(lblFrom, gridBagConstraints);

        txtFrom.setColumns(9);
        txtFrom.setToolTipText("yyyy-MM-dd");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 16);
        optionsPanel.add(txtFrom, gridBagConstraints);

        lblTo.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTo.setText("Date To:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 4;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 6);
        optionsPanel.add(lblTo, gridBagConstraints);

        txtTo.setColumns(9);
        txtTo.setToolTipText("yyyy-MM-dd");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 5;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 16);
        optionsPanel.add(txtTo, gridBagConstraints);

        btnGenerate.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnGenerate.setForeground(new java.awt.Color(0, 51, 102));
        btnGenerate.setText("Generate");
        btnGenerate.setFocusPainted(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 6;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 6);
        optionsPanel.add(btnGenerate, gridBagConstraints);

        btnPrint.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnPrint.setForeground(new java.awt.Color(0, 51, 102));
        btnPrint.setText("Print");
        btnPrint.setFocusPainted(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 7;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 8);
        optionsPanel.add(btnPrint, gridBagConstraints);

        reportTop.add(optionsPanel, java.awt.BorderLayout.NORTH);

        summaryRow.setOpaque(false);
        summaryRow.setLayout(new java.awt.GridLayout(1, 4, 12, 0));

        lblSales.setBackground(new java.awt.Color(255, 255, 255));
        lblSales.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblSales.setForeground(new java.awt.Color(0, 51, 102));
        lblSales.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblSales.setText("Total Sales: 0.00");
        lblSales.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(200, 205, 215)));
        lblSales.setOpaque(true);
        lblSales.setPreferredSize(new java.awt.Dimension(0, 62));
        summaryRow.add(lblSales);

        lblInvoices.setBackground(new java.awt.Color(255, 255, 255));
        lblInvoices.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblInvoices.setForeground(new java.awt.Color(0, 51, 102));
        lblInvoices.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblInvoices.setText("Invoices: 0.00");
        lblInvoices.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(200, 205, 215)));
        lblInvoices.setOpaque(true);
        lblInvoices.setPreferredSize(new java.awt.Dimension(0, 62));
        summaryRow.add(lblInvoices);

        lblCollected.setBackground(new java.awt.Color(255, 255, 255));
        lblCollected.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblCollected.setForeground(new java.awt.Color(0, 51, 102));
        lblCollected.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblCollected.setText("Collected: 0.00");
        lblCollected.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(200, 205, 215)));
        lblCollected.setOpaque(true);
        lblCollected.setPreferredSize(new java.awt.Dimension(0, 62));
        summaryRow.add(lblCollected);

        lblUnpaid.setBackground(new java.awt.Color(255, 255, 255));
        lblUnpaid.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblUnpaid.setForeground(new java.awt.Color(0, 51, 102));
        lblUnpaid.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblUnpaid.setText("Unpaid Balance: 0.00");
        lblUnpaid.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(200, 205, 215)));
        lblUnpaid.setOpaque(true);
        lblUnpaid.setPreferredSize(new java.awt.Dimension(0, 62));
        summaryRow.add(lblUnpaid);

        reportTop.add(summaryRow, java.awt.BorderLayout.SOUTH);

        body.add(reportTop, java.awt.BorderLayout.NORTH);

        resultsPanel.setBackground(new java.awt.Color(255, 255, 255));
        resultsPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Report", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 14), new java.awt.Color(0, 51, 102))); // NOI18N
        resultsPanel.setLayout(new java.awt.BorderLayout(8, 8));

        reportTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Date", "Invoices", "Subtotal", "VAT", "Total Sales"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        reportTable.setFillsViewportHeight(true);
        reportTable.setRowHeight(22);
        reportScroll.setViewportView(reportTable);

        resultsPanel.add(reportScroll, java.awt.BorderLayout.CENTER);

        lblFooter.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblFooter.setForeground(new java.awt.Color(0, 51, 102));
        lblFooter.setText("Totals");
        resultsPanel.add(lblFooter, java.awt.BorderLayout.SOUTH);

        body.add(resultsPanel, java.awt.BorderLayout.CENTER);

        content.add(body, java.awt.BorderLayout.CENTER);

        getContentPane().add(content, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    // ---------- Data in ----------
    public void setReportTypes(List<String> types) {
        SalesUi.fillCombo(cboReport, types);
        cboReport.setSelectedIndex(0);
    }

    public void setPeriod(LocalDate from, LocalDate to) {
        fromYear.setSelectedItem(String.format("%04d", from.getYear()));
        fromMonth.setSelectedItem(String.format("%02d", from.getMonthValue()));
        fromDay.setSelectedItem(String.format("%02d", from.getDayOfMonth()));
        toYear.setSelectedItem(String.format("%04d", to.getYear()));
        toMonth.setSelectedItem(String.format("%02d", to.getMonthValue()));
        toDay.setSelectedItem(String.format("%02d", to.getDayOfMonth()));
    }

    /** Shows a generated report: its columns and rows change with the report picked. */
    public void showReport(SalesReportModel r) {
        reportTitle = r.getTitle();
        reportTable.setModel(new DefaultTableModel(r.getColumns(), 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        });
        SalesUi.setupTable(reportTable);
        SalesUi.fillTable(reportTable, r.getRows());
        resultsPanel.setBorder(SalesUi.sectionBorder(r.getTitle()));
        lblFooter.setText(r.getRows().isEmpty() ? "No records for this period." : r.getFooter());
        lblSales.setText(box("Total Sales", Fmt.money(r.getTotalSales())));
        lblInvoices.setText(box("Invoices", String.valueOf(r.getInvoiceCount())));
        lblCollected.setText(box("Collected", Fmt.money(r.getCollected())));
        lblUnpaid.setText(box("Unpaid Balance", Fmt.money(r.getUnpaidBalance())));
        lblTotal.setText("Generated: " + LocalDate.now());
    }

    private static String box(String caption, String value) {
        return "<html><center><span style='font-size:10px;color:#78808c'>" + caption
                + "</span><br><span style='font-size:16px'>" + value + "</span></center></html>";
    }

    public void printReport() {
        try {
            reportTable.print(JTable.PrintMode.FIT_WIDTH, new java.text.MessageFormat(reportTitle),
                    new java.text.MessageFormat(lblFooter.getText()));
        } catch (PrinterException ex) {
            showError("Could not print: " + ex.getMessage());
        }
    }

    // ---------- Data out ----------
    public String getReportType() { return (String) cboReport.getSelectedItem(); }
    public String getFromText() { return dateText(fromYear, fromMonth, fromDay); }
    public String getToText() { return dateText(toYear, toMonth, toDay); }

    // ---------- Events (handled by the controller) ----------
    public void addGenerateListener(ActionListener l) {
        btnGenerate.addActionListener(l);
    }
    public void addReportPickedListener(ActionListener l) { cboReport.addActionListener(l); }
    public void addPrintListener(ActionListener l) { btnPrint.addActionListener(l); }

    @Override
    public void addNavigationListener(Consumer<String> listener) { SalesUi.wireMenu(menu, SalesUi.REPORTS, listener); }

    @Override
    public void addLogoutListener(Runnable r) { SalesUi.onClick(lblLogout, r); }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel body;
    private javax.swing.JButton btnGenerate;
    private javax.swing.JButton btnPrint;
    private javax.swing.JComboBox<String> cboReport;
    private javax.swing.JPanel content;
    private javax.swing.JPanel header;
    private javax.swing.JLabel lblApp;
    private javax.swing.JLabel lblCollected;
    private javax.swing.JLabel lblFooter;
    private javax.swing.JLabel lblFrom;
    private javax.swing.JLabel lblInvoices;
    private javax.swing.JLabel lblLogout;
    private javax.swing.JLabel lblMenuCustomers;
    private javax.swing.JLabel lblMenuInvoices;
    private javax.swing.JLabel lblMenuOrders;
    private javax.swing.JLabel lblMenuPayments;
    private javax.swing.JLabel lblMenuProducts;
    private javax.swing.JLabel lblMenuReports;
    private javax.swing.JLabel lblModule;
    private javax.swing.JLabel lblReport;
    private javax.swing.JLabel lblSales;
    private javax.swing.JLabel lblSpacer;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTo;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JLabel lblUnpaid;
    private javax.swing.JPanel optionsPanel;
    private javax.swing.JScrollPane reportScroll;
    private javax.swing.JTable reportTable;
    private javax.swing.JPanel reportTop;
    private javax.swing.JPanel resultsPanel;
    private javax.swing.JPanel sidebar;
    private javax.swing.JPanel sidebarTop;
    private javax.swing.JPanel summaryRow;
    private javax.swing.JPanel titles;
    private javax.swing.JTextField txtFrom;
    private javax.swing.JTextField txtTo;
    // End of variables declaration//GEN-END:variables
}
