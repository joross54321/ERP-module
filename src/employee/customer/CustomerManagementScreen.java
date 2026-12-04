package employee.customer;

import employee.customeraddress.CustomerAddressPanel;
import employee.customercontact.CustomerContactPanel;

public class CustomerManagementScreen extends javax.swing.JFrame {

    private static final String AUTO_CODE_HINT = "(auto-generated)";

    private java.util.List<CustomerModel> shownCustomers = new java.util.ArrayList<>();
    private javax.swing.table.DefaultTableModel tableModel;

    public CustomerManagementScreen() {
        initComponents();
        initCustom();
    }

    private void initCustom() {

        tableModel = (javax.swing.table.DefaultTableModel) customerTable.getModel();
        customerTable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        customerTable.getTableHeader().setReorderingAllowed(false);
        customerTable.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
        customerTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        customerTable.getColumnModel().getColumn(1).setPreferredWidth(90);
        customerTable.getColumnModel().getColumn(2).setPreferredWidth(300);
        employee.common.SalesUi.centerTable(customerTable);

        setMinimumSize(new java.awt.Dimension(1100, 720));
        setLocationRelativeTo(null);
        clearForm();
        setSelectedCustomerHeader(null);
        addSalesMenus();
    }

    private final java.util.Map<String, javax.swing.JLabel> salesMenus = new java.util.LinkedHashMap<>();

    private void addSalesMenus() {
        for (String module : employee.common.SalesUi.MENU) {
            if (module.equals(employee.common.SalesUi.CUSTOMERS)) continue;
            javax.swing.JLabel l = employee.common.SalesUi.menuLabel(module, false);
            salesMenus.put(module, l);
            sidebarTop.add(l);
        }
    }

    public void addNavigationListener(java.util.function.Consumer<String> listener) {
        salesMenus.forEach((name, label) -> employee.common.SalesUi.onClick(label, () -> listener.accept(name)));
    }

    @SuppressWarnings("unchecked")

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

        lblApp.setFont(new java.awt.Font("Segoe UI", 1, 20));
        lblApp.setForeground(new java.awt.Color(255, 255, 255));
        lblApp.setText("ERP System");
        sidebarTop.add(lblApp);

        lblModule.setForeground(new java.awt.Color(204, 204, 204));
        lblModule.setText("Sales Module");
        sidebarTop.add(lblModule);
        sidebarTop.add(lblSpacer);

        lblMenuCustomers.setBackground(new java.awt.Color(123, 136, 191));
        lblMenuCustomers.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblMenuCustomers.setForeground(new java.awt.Color(255, 255, 255));
        lblMenuCustomers.setText("  Customers");
        lblMenuCustomers.setOpaque(true);
        lblMenuCustomers.setPreferredSize(new java.awt.Dimension(138, 30));
        sidebarTop.add(lblMenuCustomers);

        sidebar.add(sidebarTop, java.awt.BorderLayout.NORTH);

        lblLogout.setFont(new java.awt.Font("Segoe UI", 1, 12));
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

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 20));
        lblTitle.setForeground(new java.awt.Color(0, 51, 102));
        lblTitle.setText("Customer Management");
        titles.add(lblTitle);

        lblSubtitle.setForeground(new java.awt.Color(120, 128, 140));
        lblSubtitle.setText("One customer  →  many contacts and many addresses");
        titles.add(lblSubtitle);

        header.add(titles, java.awt.BorderLayout.WEST);

        lblTotal.setBackground(new java.awt.Color(255, 255, 255));
        lblTotal.setFont(new java.awt.Font("Segoe UI", 1, 14));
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
        customerListPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Customers", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 14), new java.awt.Color(0, 51, 102)));
        customerListPanel.setLayout(new java.awt.BorderLayout(8, 8));

        searchBar.setOpaque(false);
        searchBar.setLayout(new java.awt.BorderLayout(8, 0));

        lblSearch.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblSearch.setText("Search:");
        searchBar.add(lblSearch, java.awt.BorderLayout.WEST);

        txtSearch.setToolTipText("Search by ID, code, name, phone, email or address");
        searchBar.add(txtSearch, java.awt.BorderLayout.CENTER);

        btnSearch.setFont(new java.awt.Font("Segoe UI", 1, 12));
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
                "ID", "Code", "Name"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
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
        customerDetailPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Customer Detail", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 14), new java.awt.Color(0, 51, 102)));
        customerDetailPanel.setMinimumSize(new java.awt.Dimension(360, 240));
        customerDetailPanel.setPreferredSize(new java.awt.Dimension(360, 240));
        customerDetailPanel.setLayout(new java.awt.BorderLayout(8, 8));

        detailForm.setOpaque(false);
        detailForm.setLayout(new java.awt.GridBagLayout());

        lblCustomerId.setFont(new java.awt.Font("Segoe UI", 1, 12));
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

        lblCustomerCode.setFont(new java.awt.Font("Segoe UI", 1, 12));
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

        lblCustomerName.setFont(new java.awt.Font("Segoe UI", 1, 12));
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

        customerDetailPanel.add(detailForm, java.awt.BorderLayout.NORTH);

        detailButtons.setOpaque(false);
        detailButtons.setLayout(new java.awt.GridLayout(2, 2, 8, 8));

        btnSave.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnSave.setForeground(new java.awt.Color(0, 51, 102));
        btnSave.setText("Save New");
        btnSave.setFocusPainted(false);
        btnSave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSaveActionPerformed(evt);
            }
        });
        detailButtons.add(btnSave);

        btnUpdate.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnUpdate.setForeground(new java.awt.Color(51, 51, 255));
        btnUpdate.setText("Update");
        btnUpdate.setFocusPainted(false);
        detailButtons.add(btnUpdate);

        btnDelete.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnDelete.setForeground(new java.awt.Color(204, 0, 41));
        btnDelete.setText("Delete");
        btnDelete.setFocusPainted(false);
        detailButtons.add(btnDelete);

        btnClear.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnClear.setForeground(new java.awt.Color(102, 102, 102));
        btnClear.setText("New / Clear");
        btnClear.setToolTipText("Unhighlights the selected customer and clears the form");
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

        lblChildHeader.setFont(new java.awt.Font("Segoe UI", 1, 14));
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
    }

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {

    }

    public String getCustomerId()      { return txtId.getText().trim(); }
    public String getCustomerCode()    { return txtCode.getText().trim(); }
    public String getCustomerName()    { return txtName.getText().trim(); }
    public String getSearchKeyword()   { return txtSearch.getText().trim(); }

    public CustomerContactPanel getContactPanel() { return contactPanel; }
    public CustomerAddressPanel getAddressPanel() { return addressPanel; }

    public CustomerModel getSelectedCustomer() {
        int row = customerTable.getSelectedRow();
        if (row < 0) return null;
        int modelRow = customerTable.convertRowIndexToModel(row);
        return modelRow < shownCustomers.size() ? shownCustomers.get(modelRow) : null;
    }

    public void showCustomers(java.util.List<CustomerModel> list) {
        shownCustomers = new java.util.ArrayList<>(list);
        tableModel.setRowCount(0);
        for (CustomerModel c : list) {
            tableModel.addRow(new Object[]{
                c.getId(), c.getCustomerCode(), c.getCustomerName()
            });
        }
    }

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

    public void setSelectedCustomerHeader(CustomerModel c) {
        if (c == null) {
            lblChildHeader.setForeground(new java.awt.Color(120, 128, 140));
            lblChildHeader.setText("Contacts and addresses  -  select a customer above");
        } else {
            lblChildHeader.setForeground(new java.awt.Color(0, 51, 102));
            lblChildHeader.setText("Contacts and addresses of:  " + c.getCustomerName() + "  (" + c.getCustomerCode() + ")");
        }
    }

    public void setFormData(CustomerModel c) {
        txtId.setText(String.valueOf(c.getId()));
        txtCode.setText(nz(c.getCustomerCode()));
        txtName.setText(nz(c.getCustomerName()));
    }

    public void clearForm() {
        txtId.setText("");
        txtCode.setText(AUTO_CODE_HINT);
        txtName.setText("");
        customerTable.clearSelection();
        txtName.requestFocus();
    }

    public void clearSelectionForNew() {
        customerTable.clearSelection();
        txtId.setText("");
        txtCode.setText(AUTO_CODE_HINT);
        txtName.requestFocus();
    }

    private static String nz(String s) { return s == null ? "" : s; }

    public void addSaveListener(java.awt.event.ActionListener l)   { btnSave.addActionListener(l); }
    public void addUpdateListener(java.awt.event.ActionListener l) { btnUpdate.addActionListener(l); }
    public void addDeleteListener(java.awt.event.ActionListener l) { btnDelete.addActionListener(l); }
    public void addClearListener(java.awt.event.ActionListener l)  { btnClear.addActionListener(l); }

    public void addSearchListener(java.awt.event.ActionListener l) {
        btnSearch.addActionListener(l);
        txtSearch.addActionListener(l);
    }

    public void addSearchTypingListener(Runnable r) {
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e)  { r.run(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e)  { r.run(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
        });
    }

    public void addTableSelectionListener(Runnable r) {
        customerTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) r.run();
        });
    }

    public void addLogoutListener(Runnable r) {
        lblLogout.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { r.run(); }
        });
    }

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
    private javax.swing.JTextField txtId;
    private javax.swing.JTextField txtName;
    private javax.swing.JTextField txtSearch;

}
