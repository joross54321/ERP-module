package employee.customer;

import employee.customeraddress.CustomerAddressPanel;
import employee.customercontact.CustomerContactPanel;

/**
 * Customer Management screen - ONE screen for the whole sub-module (NetBeans JFrame Form):
 *
 *   top    : Customers table (parent records) + Customer Detail form
 *   bottom : the selected customer's Contacts and Addresses (child records, 1-to-many)
 *
 * Only shows data and raises events; Customer.java (controller) handles the customer buttons,
 * CustomerContact.java and CustomerAddress.java handle the two bottom sections.
 *
 * Layout, texts, fonts, colors and borders are edited in the Design view (CustomerManagementScreen.form).
 * Table details the Design view can't set are applied in code by initCustom().
 */
public class CustomerManagementScreen extends javax.swing.JFrame {

    private static final String AUTO_CODE_HINT = "(auto-generated)";

    // ===== Data shown on the screen (NO database / NO DAO here) =====
    private java.util.List<CustomerModel> shownCustomers = new java.util.ArrayList<>();
    private javax.swing.table.DefaultTableModel tableModel;

    /**
     * Creates new form CustomerManagementScreen.
     * The buttons are handled by Customer.java (same idea as frmLogin + Employee).
     */
    public CustomerManagementScreen() {
        initComponents();
        initCustom();
    }

    /** Table details the Design view can't set: selection mode, header, column widths. */
    private void initCustom() {
        // The columns (ID, Code, Name, Credit Limit) and read-only cells are set in the Design view
        tableModel = (javax.swing.table.DefaultTableModel) customerTable.getModel();
        customerTable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        customerTable.getTableHeader().setReorderingAllowed(false);
        customerTable.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
        customerTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        customerTable.getColumnModel().getColumn(1).setPreferredWidth(90);
        customerTable.getColumnModel().getColumn(2).setPreferredWidth(300);
        customerTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        javax.swing.table.DefaultTableCellRenderer right = new javax.swing.table.DefaultTableCellRenderer();
        right.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        customerTable.getColumnModel().getColumn(3).setCellRenderer(right);

        setMinimumSize(new java.awt.Dimension(1100, 720)); // full size (1280 x 800) comes from the form
        setLocationRelativeTo(null);
        clearForm();
        setSelectedCustomerHeader(null);
        addSalesMenus();
    }

    // ===== Sidebar links to the other sales sub-modules (added in code, the Design view layout is unchanged) =====
    private final java.util.Map<String, javax.swing.JLabel> salesMenus = new java.util.LinkedHashMap<>();

    private void addSalesMenus() {
        for (String module : employee.common.SalesUi.MENU) {
            if (module.equals(employee.common.SalesUi.CUSTOMERS)) continue;
            javax.swing.JLabel l = employee.common.SalesUi.menuLabel(module, false);
            salesMenus.put(module, l);
            sidebarTop.add(l);
        }
    }

    /** Clicking Sales Quotations / Orders / Deliveries / Invoices passes that name to the listener. */
    public void addNavigationListener(java.util.function.Consumer<String> listener) {
        salesMenus.forEach((name, label) -> employee.common.SalesUi.onClick(label, () -> listener.accept(name)));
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
        lblLogout = new javax.swing.JLabel();
        content = new javax.swing.JPanel();
        header = new javax.swing.JPanel();
        titles = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        body = new javax.swing.JPanel();
        customerListPanel = new javax.swing.JPanel();
        searchBar = new javax.swing.JPanel();
        lblSearch = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        customerScroll = new javax.swing.JScrollPane();
        customerTable = new javax.swing.JTable();
        customerDetailPanel = new javax.swing.JPanel();
        detailForm = new javax.swing.JPanel();
        lblCustomerId = new javax.swing.JLabel();
        txtId = new javax.swing.JTextField();
        lblCustomerCode = new javax.swing.JLabel();
        txtCode = new javax.swing.JTextField();
        lblCustomerName = new javax.swing.JLabel();
        txtName = new javax.swing.JTextField();
        lblCreditLimit = new javax.swing.JLabel();
        txtCreditLimit = new javax.swing.JTextField();
        lblCreditHint = new javax.swing.JLabel();
        detailButtons = new javax.swing.JPanel();
        btnSave = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        lblChildHeader = new javax.swing.JLabel();
        childrenPanel = new javax.swing.JPanel();
        contactPanel = new employee.customercontact.CustomerContactPanel();
        addressPanel = new employee.customeraddress.CustomerAddressPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("ERP System - Customer Management");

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
        lblMenuCustomers.setOpaque(true);
        lblMenuCustomers.setPreferredSize(new java.awt.Dimension(138, 30));
        sidebarTop.add(lblMenuCustomers);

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
        lblTitle.setText("Customer Management");
        titles.add(lblTitle);

        lblSubtitle.setForeground(new java.awt.Color(120, 128, 140));
        lblSubtitle.setText("One customer  →  many contacts and many addresses");
        titles.add(lblSubtitle);

        header.add(titles, java.awt.BorderLayout.WEST);

        lblTotal.setBackground(new java.awt.Color(255, 255, 255));
        lblTotal.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTotal.setForeground(new java.awt.Color(0, 51, 102));
        lblTotal.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTotal.setText("Total Customers: 0");
        lblTotal.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(200, 205, 215)));
        lblTotal.setOpaque(true);
        lblTotal.setPreferredSize(new java.awt.Dimension(190, 36));
        header.add(lblTotal, java.awt.BorderLayout.EAST);

        content.add(header, java.awt.BorderLayout.NORTH);

        body.setOpaque(false);
        body.setLayout(new java.awt.GridBagLayout());

        customerListPanel.setBackground(new java.awt.Color(255, 255, 255));
        customerListPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Customers", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 14), new java.awt.Color(0, 51, 102))); // NOI18N
        customerListPanel.setLayout(new java.awt.BorderLayout(8, 8));

        searchBar.setOpaque(false);
        searchBar.setLayout(new java.awt.BorderLayout(8, 0));

        lblSearch.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblSearch.setText("Search:");
        searchBar.add(lblSearch, java.awt.BorderLayout.WEST);

        txtSearch.setToolTipText("Search by ID, code, name, phone, email or address");
        searchBar.add(txtSearch, java.awt.BorderLayout.CENTER);

        btnSearch.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnSearch.setForeground(new java.awt.Color(0, 51, 102));
        btnSearch.setText("Search");
        btnSearch.setFocusPainted(false);
        searchBar.add(btnSearch, java.awt.BorderLayout.EAST);

        customerListPanel.add(searchBar, java.awt.BorderLayout.NORTH);

        customerScroll.setPreferredSize(new java.awt.Dimension(400, 150));

        customerTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Code", "Name", "Credit Limit"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        customerTable.setFillsViewportHeight(true);
        customerTable.setRowHeight(24);
        customerScroll.setViewportView(customerTable);

        customerListPanel.add(customerScroll, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 0.45;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 12);
        body.add(customerListPanel, gridBagConstraints);

        customerDetailPanel.setBackground(new java.awt.Color(255, 255, 255));
        customerDetailPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Customer Detail", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 14), new java.awt.Color(0, 51, 102))); // NOI18N
        customerDetailPanel.setMinimumSize(new java.awt.Dimension(360, 240));
        customerDetailPanel.setPreferredSize(new java.awt.Dimension(360, 240));
        customerDetailPanel.setLayout(new java.awt.BorderLayout(8, 8));

        detailForm.setOpaque(false);
        detailForm.setLayout(new java.awt.GridBagLayout());

        lblCustomerId.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblCustomerId.setText("Customer ID:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 4, 8);
        detailForm.add(lblCustomerId, gridBagConstraints);

        txtId.setEditable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 4, 0);
        detailForm.add(txtId, gridBagConstraints);

        lblCustomerCode.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblCustomerCode.setText("Customer Code:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 4, 8);
        detailForm.add(lblCustomerCode, gridBagConstraints);

        txtCode.setEditable(false);
        txtCode.setToolTipText("Generated automatically when the customer is saved");
        txtCode.setFocusable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 4, 0);
        detailForm.add(txtCode, gridBagConstraints);

        lblCustomerName.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblCustomerName.setText("Customer Name: *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 4, 8);
        detailForm.add(lblCustomerName, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 4, 0);
        detailForm.add(txtName, gridBagConstraints);

        lblCreditLimit.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblCreditLimit.setText("Credit Limit:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 4, 8);
        detailForm.add(lblCreditLimit, gridBagConstraints);

        txtCreditLimit.setToolTipText("Leave blank for a new customer to use the default (10,000.00)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 4, 0);
        detailForm.add(txtCreditLimit, gridBagConstraints);

        lblCreditHint.setFont(new java.awt.Font("Segoe UI", 2, 11)); // NOI18N
        lblCreditHint.setForeground(new java.awt.Color(120, 128, 140));
        lblCreditHint.setText("Blank on a new customer = 10,000.00");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        detailForm.add(lblCreditHint, gridBagConstraints);

        customerDetailPanel.add(detailForm, java.awt.BorderLayout.NORTH);

        detailButtons.setOpaque(false);
        detailButtons.setLayout(new java.awt.GridLayout(2, 2, 8, 8));

        btnSave.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnSave.setForeground(new java.awt.Color(0, 51, 102));
        btnSave.setText("Save New");
        btnSave.setFocusPainted(false);
        btnSave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSaveActionPerformed(evt);
            }
        });
        detailButtons.add(btnSave);

        btnUpdate.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnUpdate.setForeground(new java.awt.Color(51, 51, 255));
        btnUpdate.setText("Update");
        btnUpdate.setFocusPainted(false);
        detailButtons.add(btnUpdate);

        btnDelete.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnDelete.setForeground(new java.awt.Color(204, 0, 41));
        btnDelete.setText("Delete");
        btnDelete.setFocusPainted(false);
        detailButtons.add(btnDelete);

        btnClear.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnClear.setForeground(new java.awt.Color(102, 102, 102));
        btnClear.setText("Clear");
        btnClear.setFocusPainted(false);
        detailButtons.add(btnClear);

        customerDetailPanel.add(detailButtons, java.awt.BorderLayout.SOUTH);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weighty = 0.45;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        body.add(customerDetailPanel, gridBagConstraints);

        lblChildHeader.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblChildHeader.setForeground(new java.awt.Color(120, 128, 140));
        lblChildHeader.setText("Contacts and addresses  -  select a customer above");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.insets = new java.awt.Insets(0, 2, 6, 0);
        body.add(lblChildHeader, gridBagConstraints);

        childrenPanel.setOpaque(false);
        childrenPanel.setLayout(new java.awt.GridLayout(1, 2, 12, 0));
        childrenPanel.add(contactPanel);
        childrenPanel.add(addressPanel);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 0.55;
        body.add(childrenPanel, gridBagConstraints);

        content.add(body, java.awt.BorderLayout.CENTER);

        getContentPane().add(content, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnSaveActionPerformed

    // =====================================================================
    //  VIEW API - used by Customer.java (like frmLogin's getters)
    // =====================================================================

    // ---------- Getters: the controller reads the form ----------
    public String getCustomerId()      { return txtId.getText().trim(); }
    public String getCustomerCode()    { return txtCode.getText().trim(); }
    public String getCustomerName()    { return txtName.getText().trim(); }
    public String getCreditLimitText() { return txtCreditLimit.getText().trim(); }
    public String getSearchKeyword()   { return txtSearch.getText().trim(); }

    /** The two child sections, so the controller can give them their own controllers. */
    public CustomerContactPanel getContactPanel() { return contactPanel; }
    public CustomerAddressPanel getAddressPanel() { return addressPanel; }

    /** The customer in the selected table row, or null. */
    public CustomerModel getSelectedCustomer() {
        int row = customerTable.getSelectedRow();
        if (row < 0) return null;
        int modelRow = customerTable.convertRowIndexToModel(row);
        return modelRow < shownCustomers.size() ? shownCustomers.get(modelRow) : null;
    }

    // ---------- Setters: the controller updates the screen ----------
    public void showCustomers(java.util.List<CustomerModel> list) {
        shownCustomers = new java.util.ArrayList<>(list);
        tableModel.setRowCount(0);
        for (CustomerModel c : list) {
            tableModel.addRow(new Object[]{
                c.getId(), c.getCustomerCode(), c.getCustomerName(), money(c.getCreditLimit())
            });
        }
    }

    /** Selects the customer with this code in the table (e.g. right after it was added). */
    public void selectCustomerByCode(String code) {
        for (int i = 0; i < shownCustomers.size(); i++) {
            if (shownCustomers.get(i).getCustomerCode().equals(code)) {
                int viewRow = customerTable.convertRowIndexToView(i);
                customerTable.setRowSelectionInterval(viewRow, viewRow);
                customerTable.scrollRectToVisible(customerTable.getCellRect(viewRow, 0, true));
                return;
            }
        }
    }

    public void setTotalCustomers(int total) {
        lblTotal.setText("Total Customers: " + total);
    }

    /** Text above the Contacts/Addresses sections showing whose records they are. */
    public void setSelectedCustomerHeader(CustomerModel c) {
        if (c == null) {
            lblChildHeader.setForeground(new java.awt.Color(120, 128, 140)); // gray
            lblChildHeader.setText("Contacts and addresses  -  select a customer above");
        } else {
            lblChildHeader.setForeground(new java.awt.Color(0, 51, 102));    // navy
            lblChildHeader.setText("Contacts and addresses of:  " + c.getCustomerName() + "  (" + c.getCustomerCode() + ")");
        }
    }

    public void setFormData(CustomerModel c) {
        txtId.setText(String.valueOf(c.getId()));
        txtCode.setText(nz(c.getCustomerCode()));
        txtName.setText(nz(c.getCustomerName()));
        txtCreditLimit.setText(c.getCreditLimit() == null ? "" : c.getCreditLimit().toPlainString());
    }

    public void clearForm() {
        txtId.setText("");
        txtCode.setText(AUTO_CODE_HINT);
        txtName.setText("");
        txtCreditLimit.setText("");
        customerTable.clearSelection();
        txtName.requestFocus();
    }

    private static String nz(String s) { return s == null ? "" : s; }

    private static String money(java.math.BigDecimal value) {
        return value == null ? "" : String.format("%,.2f", value);
    }

    // ---------- Listener registration: buttons -> controller ----------
    public void addSaveListener(java.awt.event.ActionListener l)   { btnSave.addActionListener(l); }
    public void addUpdateListener(java.awt.event.ActionListener l) { btnUpdate.addActionListener(l); }
    public void addDeleteListener(java.awt.event.ActionListener l) { btnDelete.addActionListener(l); }
    public void addClearListener(java.awt.event.ActionListener l)  { btnClear.addActionListener(l); }

    /** Search button click AND pressing Enter in the search field. */
    public void addSearchListener(java.awt.event.ActionListener l) {
        btnSearch.addActionListener(l);
        txtSearch.addActionListener(l);
    }

    /** Live search while typing. */
    public void addSearchTypingListener(Runnable r) {
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e)  { r.run(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e)  { r.run(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
        });
    }

    /** Clicking a row fills the form and shows that customer's contacts and addresses. */
    public void addTableSelectionListener(Runnable r) {
        customerTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) r.run();
        });
    }

    /** Clicking "Logout" in the sidebar. */
    public void addLogoutListener(Runnable r) {
        lblLogout.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { r.run(); }
        });
    }

    // ---------- Message boxes ----------
    public void showMessage(String msg) {
        javax.swing.JOptionPane.showMessageDialog(this, msg, "Success", javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }
    public void showWarning(String msg) {
        javax.swing.JOptionPane.showMessageDialog(this, msg, "Validation", javax.swing.JOptionPane.WARNING_MESSAGE);
    }
    public void showError(String msg) {
        javax.swing.JOptionPane.showMessageDialog(this, msg, "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
    }
    public boolean confirm(String msg) {
        return javax.swing.JOptionPane.showConfirmDialog(this, msg, "Confirm",
                javax.swing.JOptionPane.YES_NO_OPTION) == javax.swing.JOptionPane.YES_OPTION;
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private employee.customeraddress.CustomerAddressPanel addressPanel;
    private javax.swing.JPanel body;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnSave;
    private javax.swing.JButton btnSearch;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JPanel childrenPanel;
    private employee.customercontact.CustomerContactPanel contactPanel;
    private javax.swing.JPanel content;
    private javax.swing.JPanel customerDetailPanel;
    private javax.swing.JPanel customerListPanel;
    private javax.swing.JScrollPane customerScroll;
    private javax.swing.JTable customerTable;
    private javax.swing.JPanel detailButtons;
    private javax.swing.JPanel detailForm;
    private javax.swing.JPanel header;
    private javax.swing.JLabel lblApp;
    private javax.swing.JLabel lblChildHeader;
    private javax.swing.JLabel lblCreditHint;
    private javax.swing.JLabel lblCreditLimit;
    private javax.swing.JLabel lblCustomerCode;
    private javax.swing.JLabel lblCustomerId;
    private javax.swing.JLabel lblCustomerName;
    private javax.swing.JLabel lblLogout;
    private javax.swing.JLabel lblMenuCustomers;
    private javax.swing.JLabel lblModule;
    private javax.swing.JLabel lblSearch;
    private javax.swing.JLabel lblSpacer;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JPanel searchBar;
    private javax.swing.JPanel sidebar;
    private javax.swing.JPanel sidebarTop;
    private javax.swing.JPanel titles;
    private javax.swing.JTextField txtCode;
    private javax.swing.JTextField txtCreditLimit;
    private javax.swing.JTextField txtId;
    private javax.swing.JTextField txtName;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
