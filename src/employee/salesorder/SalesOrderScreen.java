package employee.salesorder;

import employee.common.Fmt;
import employee.common.LineItemsPanel;
import employee.common.Option;
import employee.common.SalesScreen;
import employee.common.SalesUi;

import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.JLabel;

/**
 * Sales Order screen (NetBeans JFrame Form):
 *   top-left  : Sales Orders table (parent records) + search
 *   top-right : Order Detail form (customer, who processed it, dates) + buttons
 *   bottom    : the order's Items (child records, 1-to-many) - LineItemsPanel with the product picker
 *
 * Only shows data and raises events; SalesOrder.java (controller) does the work.
 * Layout, texts, fonts, colors and borders are edited in the Design view (SalesOrderScreen.form).
 */
public class SalesOrderScreen extends javax.swing.JFrame implements SalesScreen {

    private static final String AUTO = "(auto-generated)";

    // ===== Data shown on the screen (NO database / NO DAO here) =====
    private List<SalesOrderModel> shown = new ArrayList<>();
    private Map<String, JLabel> menu;
    private int orderId; // 0 = new order

    /** Creates new form SalesOrderScreen. The buttons are handled by SalesOrder.java. */
    public SalesOrderScreen() {
        initComponents();
        initCustom();
    }

    /** Details the Design view can't set: table behaviour, column widths, window size. */
    private void initCustom() {
        menu = SalesUi.menuMap(lblMenuCustomers, lblMenuProducts, lblMenuOrders,
                lblMenuInvoices, lblMenuPayments, lblMenuReports);
        SalesUi.setupTable(orderTable);
        orderTable.getColumnModel().getColumn(2).setPreferredWidth(200);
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
        orderTable = new javax.swing.JTable();
        detailPanel = new javax.swing.JPanel();
        detailForm = new javax.swing.JPanel();
        lblNo = new javax.swing.JLabel();
        txtNo = new javax.swing.JTextField();
        lblCustomer = new javax.swing.JLabel();
        cboCustomer = new javax.swing.JComboBox<>();
        lblMode = new javax.swing.JLabel();
        cboMode = new javax.swing.JComboBox<>();
        lblCredit = new javax.swing.JLabel();
        txtCredit = new javax.swing.JTextField();
        lblEmployee = new javax.swing.JLabel();
        cboEmployee = new javax.swing.JComboBox<>();
        lblOrderDate = new javax.swing.JLabel();
        txtOrderDate = new javax.swing.JTextField();
        lblRequiredDate = new javax.swing.JLabel();
        txtRequiredDate = new javax.swing.JTextField();
        lblStatus = new javax.swing.JLabel();
        txtStatus = new javax.swing.JTextField();
        detailButtons = new javax.swing.JPanel();
        btnCreate = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        btnReport = new javax.swing.JButton();
        itemsPanel = new employee.common.LineItemsPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("ERP System - Sales Orders");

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
        lblMenuOrders.setOpaque(true);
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
        lblMenuPayments.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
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
        lblTitle.setText("Sales Orders");
        titles.add(lblTitle);
        lblSubtitle.setForeground(new java.awt.Color(120, 128, 140));
        lblSubtitle.setText("Customer + products  →  Cash, Credit or Bank Transfer (Credit is checked against the credit limit)  →  Sales Invoice");
        titles.add(lblSubtitle);
        header.add(titles, java.awt.BorderLayout.WEST);

        lblTotal.setBackground(new java.awt.Color(255, 255, 255));
        lblTotal.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTotal.setForeground(new java.awt.Color(0, 51, 102));
        lblTotal.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTotal.setText("Total Orders: 0");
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
        listPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Sales Orders", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 14), new java.awt.Color(0, 51, 102))); // NOI18N
        listPanel.setLayout(new java.awt.BorderLayout(8, 8));
        searchBar.setOpaque(false);
        searchBar.setLayout(new java.awt.BorderLayout(8, 0));
        lblSearch.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblSearch.setText("Search:");
        searchBar.add(lblSearch, java.awt.BorderLayout.WEST);
        txtSearch.setToolTipText("Search by order no, customer or status");
        searchBar.add(txtSearch, java.awt.BorderLayout.CENTER);
        btnSearch.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnSearch.setForeground(new java.awt.Color(0, 51, 102));
        btnSearch.setText("Search");
        btnSearch.setFocusPainted(false);
        searchBar.add(btnSearch, java.awt.BorderLayout.EAST);
        listPanel.add(searchBar, java.awt.BorderLayout.NORTH);

        orderTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Order No", "Order Date", "Customer", "Mode", "Status", "Total"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        orderTable.setFillsViewportHeight(true);
        orderTable.setRowHeight(22);
        listScroll.setViewportView(orderTable);
        listPanel.add(listScroll, java.awt.BorderLayout.CENTER);

        topRow.add(listPanel);

        detailPanel.setBackground(new java.awt.Color(255, 255, 255));
        detailPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Order Detail", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 14), new java.awt.Color(0, 51, 102))); // NOI18N
        detailPanel.setLayout(new java.awt.BorderLayout(8, 8));
        detailForm.setOpaque(false);
        detailForm.setLayout(new java.awt.GridBagLayout());
        lblNo.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblNo.setText("Order No:");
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
        lblCustomer.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblCustomer.setText("Customer:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblCustomer, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(cboCustomer, gridBagConstraints);
        lblMode.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblMode.setText("Mode of Payment:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblMode, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(cboMode, gridBagConstraints);
        lblCredit.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblCredit.setText("Customer Credit:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblCredit, gridBagConstraints);
        txtCredit.setBackground(new java.awt.Color(245, 246, 248));
        txtCredit.setEditable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(txtCredit, gridBagConstraints);
        lblEmployee.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblEmployee.setText("Processed By:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblEmployee, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(cboEmployee, gridBagConstraints);
        lblOrderDate.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblOrderDate.setText("Order Date:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblOrderDate, gridBagConstraints);
        txtOrderDate.setToolTipText("yyyy-MM-dd");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(txtOrderDate, gridBagConstraints);
        lblRequiredDate.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblRequiredDate.setText("Required Date:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblRequiredDate, gridBagConstraints);
        txtRequiredDate.setToolTipText("yyyy-MM-dd - when the customer needs the goods");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(txtRequiredDate, gridBagConstraints);
        lblStatus.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblStatus.setText("Status:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblStatus, gridBagConstraints);
        txtStatus.setBackground(new java.awt.Color(245, 246, 248));
        txtStatus.setEditable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(txtStatus, gridBagConstraints);
        detailPanel.add(detailForm, java.awt.BorderLayout.NORTH);

        detailButtons.setOpaque(false);
        detailButtons.setLayout(new java.awt.GridLayout(0, 4, 6, 6));
        btnCreate.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnCreate.setForeground(new java.awt.Color(0, 51, 102));
        btnCreate.setText("Create Order");
        btnCreate.setFocusPainted(false);
        detailButtons.add(btnCreate);
        btnCancel.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnCancel.setForeground(new java.awt.Color(0, 51, 102));
        btnCancel.setText("Cancel Order");
        btnCancel.setFocusPainted(false);
        detailButtons.add(btnCancel);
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

        itemsPanel.setTitle("Order Items");
        itemsPanel.setEntryRowVisible(true);
        itemsPanel.setPreferredSize(new java.awt.Dimension(0, 250));
        body.add(itemsPanel, java.awt.BorderLayout.SOUTH);
        content.add(body, java.awt.BorderLayout.CENTER);

        getContentPane().add(content, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    // ---------- Data in ----------
    public void setCustomers(List<Option> customers) { SalesUi.fillCombo(cboCustomer, customers); }
    public void setEmployees(List<Option> employees) { SalesUi.fillCombo(cboEmployee, employees); }
    public void setPaymentModes(List<String> modes) { SalesUi.fillCombo(cboMode, modes); }
    public LineItemsPanel getItemsPanel() { return itemsPanel; }

    public void showOrders(List<SalesOrderModel> list) {
        shown = new ArrayList<>(list);
        List<Object[]> rows = new ArrayList<>();
        for (SalesOrderModel o : list) {
            rows.add(new Object[]{o.getOrderNo(), Fmt.date(o.getOrderDate()), o.getCustomerName(),
                    o.getPaymentMode(), o.getStatus(), Fmt.money(o.getTotalAmount())});
        }
        SalesUi.fillTable(orderTable, rows);
        lblTotal.setText("Total Orders: " + list.size());
    }

    public void setCredit(String credit) { txtCredit.setText(credit); }

    /** Shows an existing order (read-only). */
    public void setFormData(SalesOrderModel o, String credit) {
        orderId = o.getId();
        txtNo.setText(o.getOrderNo());
        SalesUi.selectOption(cboCustomer, 0, o.getCustomerCode());
        cboMode.setSelectedItem(o.getPaymentMode());
        setCredit(credit);
        SalesUi.selectOption(cboEmployee, o.getEmployeeId(), null);
        txtOrderDate.setText(Fmt.date(o.getOrderDate()));
        txtRequiredDate.setText(Fmt.date(o.getRequiredDate()));
        txtStatus.setText(o.getStatus());
        setEditable(false);
    }

    public void clearForm(LocalDate orderDate, LocalDate requiredDate) {
        orderId = 0;
        orderTable.clearSelection();
        txtNo.setText(AUTO);
        cboCustomer.setSelectedIndex(-1);
        cboMode.setSelectedItem(SalesOrderService.CASH);
        setCredit("");
        cboEmployee.setSelectedIndex(-1);
        txtOrderDate.setText(Fmt.date(orderDate));
        txtRequiredDate.setText(Fmt.date(requiredDate));
        txtStatus.setText("(new)");
        itemsPanel.clearEntry();
        setEditable(true);
    }

    /** Only a new order can be edited; saved orders are read-only. */
    private void setEditable(boolean editable) {
        cboCustomer.setEnabled(editable);
        cboMode.setEnabled(editable);
        cboEmployee.setEnabled(editable);
        txtOrderDate.setEditable(editable);
        txtRequiredDate.setEditable(editable);
        btnCreate.setEnabled(editable);
        itemsPanel.setEntryEnabled(editable);
    }

    // ---------- Data out ----------
    public int getOrderId() { return orderId; }
    public Option getSelectedCustomer() { return (Option) cboCustomer.getSelectedItem(); }
    public Option getSelectedEmployee() { return (Option) cboEmployee.getSelectedItem(); }
    public String getPaymentMode() { return (String) cboMode.getSelectedItem(); }
    public String getOrderDateText() { return txtOrderDate.getText(); }
    public String getRequiredDateText() { return txtRequiredDate.getText(); }
    public String getSearchKeyword() { return txtSearch.getText().trim(); }

    public SalesOrderModel getSelectedOrder() {
        int row = orderTable.getSelectedRow();
        return row < 0 || row >= shown.size() ? null : shown.get(row);
    }

    public void selectOrderById(int id) {
        for (int i = 0; i < shown.size(); i++) {
            if (shown.get(i).getId() == id) SalesUi.selectRow(orderTable, i);
        }
    }

    // ---------- Events (handled by the controller) ----------
    public void addCreateListener(ActionListener l) { btnCreate.addActionListener(l); }
    public void addCancelListener(ActionListener l) { btnCancel.addActionListener(l); }
    public void addClearListener(ActionListener l) { btnClear.addActionListener(l); }
    public void addReportListener(ActionListener l) { btnReport.addActionListener(l); }
    public void addCustomerPickedListener(ActionListener l) { cboCustomer.addActionListener(l); }
    public void addSearchListener(ActionListener l) {
        btnSearch.addActionListener(l);
        txtSearch.addActionListener(l);
    }
    public void addSearchTypingListener(Runnable r) { SalesUi.onTyping(txtSearch, r); }
    public void addTableSelectionListener(Runnable r) { SalesUi.onRowSelected(orderTable, r); }

    @Override
    public void addNavigationListener(Consumer<String> listener) { SalesUi.wireMenu(menu, SalesUi.ORDERS, listener); }

    @Override
    public void addLogoutListener(Runnable r) { SalesUi.onClick(lblLogout, r); }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel body;
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnCreate;
    private javax.swing.JButton btnReport;
    private javax.swing.JButton btnSearch;
    private javax.swing.JComboBox<employee.common.Option> cboCustomer;
    private javax.swing.JComboBox<employee.common.Option> cboEmployee;
    private javax.swing.JComboBox<String> cboMode;
    private javax.swing.JPanel content;
    private javax.swing.JPanel detailButtons;
    private javax.swing.JPanel detailForm;
    private javax.swing.JPanel detailPanel;
    private javax.swing.JPanel header;
    private employee.common.LineItemsPanel itemsPanel;
    private javax.swing.JLabel lblApp;
    private javax.swing.JLabel lblCredit;
    private javax.swing.JLabel lblCustomer;
    private javax.swing.JLabel lblEmployee;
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
    private javax.swing.JLabel lblOrderDate;
    private javax.swing.JLabel lblRequiredDate;
    private javax.swing.JLabel lblSearch;
    private javax.swing.JLabel lblSpacer;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JPanel listPanel;
    private javax.swing.JScrollPane listScroll;
    private javax.swing.JTable orderTable;
    private javax.swing.JPanel searchBar;
    private javax.swing.JPanel sidebar;
    private javax.swing.JPanel sidebarTop;
    private javax.swing.JPanel titles;
    private javax.swing.JPanel topRow;
    private javax.swing.JTextField txtCredit;
    private javax.swing.JTextField txtNo;
    private javax.swing.JTextField txtOrderDate;
    private javax.swing.JTextField txtRequiredDate;
    private javax.swing.JTextField txtSearch;
    private javax.swing.JTextField txtStatus;
    // End of variables declaration//GEN-END:variables
}
