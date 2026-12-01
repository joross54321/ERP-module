package employee.product;

import employee.common.Fmt;
import employee.common.SalesScreen;
import employee.common.SalesUi;

import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.JLabel;

/**
 * Product Registry screen (NetBeans JFrame Form):
 *   left  : Products table + search
 *   right : Product Detail form + buttons
 *
 * Only shows data and raises events; Product.java (controller) does the work.
 * Layout, texts, fonts, colors and borders are edited in the Design view (ProductManagementScreen.form).
 */
public class ProductManagementScreen extends javax.swing.JFrame implements SalesScreen {

    private static final String AUTO = "(auto-generated)";

    // ===== Data shown on the screen (NO database / NO DAO here) =====
    private List<ProductModel> shown = new ArrayList<>();
    private Map<String, JLabel> menu;
    private int productId; // 0 = new product

    /** Creates new form ProductManagementScreen. The buttons are handled by Product.java. */
    public ProductManagementScreen() {
        initComponents();
        initCustom();
    }

    /** Details the Design view can't set: table behaviour, column widths, window size. */
    private void initCustom() {
        menu = SalesUi.menuMap(lblMenuCustomers, lblMenuProducts, lblMenuOrders,
                lblMenuInvoices, lblMenuPayments, lblMenuReports);
        SalesUi.setupTable(productTable);
        productTable.getColumnModel().getColumn(1).setPreferredWidth(280);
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
        listPanel = new javax.swing.JPanel();
        searchBar = new javax.swing.JPanel();
        lblSearch = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        listScroll = new javax.swing.JScrollPane();
        productTable = new javax.swing.JTable();
        detailPanel = new javax.swing.JPanel();
        detailTop = new javax.swing.JPanel();
        detailForm = new javax.swing.JPanel();
        lblCode = new javax.swing.JLabel();
        txtCode = new javax.swing.JTextField();
        lblName = new javax.swing.JLabel();
        txtName = new javax.swing.JTextField();
        lblUnit = new javax.swing.JLabel();
        cboUnit = new javax.swing.JComboBox<>();
        lblPrice = new javax.swing.JLabel();
        txtPrice = new javax.swing.JTextField();
        lblStock = new javax.swing.JLabel();
        txtStock = new javax.swing.JTextField();
        lblHint = new javax.swing.JLabel();
        detailButtons = new javax.swing.JPanel();
        btnSave = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        btnReport = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("ERP System - Product Registry");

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
        lblMenuProducts.setOpaque(true);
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
        lblTitle.setText("Products");
        titles.add(lblTitle);
        lblSubtitle.setForeground(new java.awt.Color(120, 128, 140));
        lblSubtitle.setText("Products and prices used by quotations and orders  →  stock is deducted when a delivery ships");
        titles.add(lblSubtitle);
        header.add(titles, java.awt.BorderLayout.WEST);

        lblTotal.setBackground(new java.awt.Color(255, 255, 255));
        lblTotal.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTotal.setForeground(new java.awt.Color(0, 51, 102));
        lblTotal.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTotal.setText("Total Products: 0");
        lblTotal.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(200, 205, 215)));
        lblTotal.setOpaque(true);
        lblTotal.setPreferredSize(new java.awt.Dimension(220, 36));
        header.add(lblTotal, java.awt.BorderLayout.EAST);
        content.add(header, java.awt.BorderLayout.NORTH);

        body.setOpaque(false);
        body.setLayout(new java.awt.GridBagLayout());
        listPanel.setBackground(new java.awt.Color(255, 255, 255));
        listPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Products", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 14), new java.awt.Color(0, 51, 102))); // NOI18N
        listPanel.setLayout(new java.awt.BorderLayout(8, 8));
        searchBar.setOpaque(false);
        searchBar.setLayout(new java.awt.BorderLayout(8, 0));
        lblSearch.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblSearch.setText("Search:");
        searchBar.add(lblSearch, java.awt.BorderLayout.WEST);
        txtSearch.setToolTipText("Search by code, name or unit");
        searchBar.add(txtSearch, java.awt.BorderLayout.CENTER);
        btnSearch.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnSearch.setForeground(new java.awt.Color(0, 51, 102));
        btnSearch.setText("Search");
        btnSearch.setFocusPainted(false);
        searchBar.add(btnSearch, java.awt.BorderLayout.EAST);
        listPanel.add(searchBar, java.awt.BorderLayout.NORTH);

        productTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Code", "Product Name", "Unit", "Unit Price", "Stock Qty"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        productTable.setFillsViewportHeight(true);
        productTable.setRowHeight(22);
        listScroll.setViewportView(productTable);
        listPanel.add(listScroll, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 0.6;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 12);
        body.add(listPanel, gridBagConstraints);

        detailPanel.setBackground(new java.awt.Color(255, 255, 255));
        detailPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Product Detail", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 14), new java.awt.Color(0, 51, 102))); // NOI18N
        detailPanel.setLayout(new java.awt.BorderLayout(8, 8));
        detailTop.setOpaque(false);
        detailTop.setLayout(new java.awt.BorderLayout(0, 12));
        detailForm.setOpaque(false);
        detailForm.setLayout(new java.awt.GridBagLayout());
        lblCode.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblCode.setText("Product Code:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblCode, gridBagConstraints);
        txtCode.setBackground(new java.awt.Color(245, 246, 248));
        txtCode.setEditable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(txtCode, gridBagConstraints);
        lblName.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblName.setText("Product Name: *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblName, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(txtName, gridBagConstraints);
        lblUnit.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblUnit.setText("Unit: *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblUnit, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(cboUnit, gridBagConstraints);
        lblPrice.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblPrice.setText("Unit Price: *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblPrice, gridBagConstraints);
        txtPrice.setToolTipText("Selling price per unit, VAT-exclusive (e.g. 250 or 99.50)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(txtPrice, gridBagConstraints);
        lblStock.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblStock.setText("Stock Qty:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblStock, gridBagConstraints);
        txtStock.setToolTipText("Quantity on hand; blank = 0");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(txtStock, gridBagConstraints);
        lblHint.setFont(new java.awt.Font("Segoe UI", 2, 11)); // NOI18N
        lblHint.setForeground(new java.awt.Color(120, 128, 140));
        lblHint.setText("Price changes don't affect existing quotations and orders.");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(3, 6, 3, 6);
        detailForm.add(lblHint, gridBagConstraints);
        detailTop.add(detailForm, java.awt.BorderLayout.CENTER);

        detailButtons.setOpaque(false);
        detailButtons.setLayout(new java.awt.GridLayout(0, 2, 6, 6));
        btnSave.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnSave.setForeground(new java.awt.Color(0, 51, 102));
        btnSave.setText("Save New");
        btnSave.setFocusPainted(false);
        detailButtons.add(btnSave);
        btnUpdate.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnUpdate.setForeground(new java.awt.Color(0, 51, 102));
        btnUpdate.setText("Update");
        btnUpdate.setFocusPainted(false);
        detailButtons.add(btnUpdate);
        btnDelete.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnDelete.setForeground(new java.awt.Color(0, 51, 102));
        btnDelete.setText("Delete");
        btnDelete.setFocusPainted(false);
        detailButtons.add(btnDelete);
        btnClear.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnClear.setForeground(new java.awt.Color(0, 51, 102));
        btnClear.setText("Clear");
        btnClear.setFocusPainted(false);
        detailButtons.add(btnClear);
        btnReport.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnReport.setForeground(new java.awt.Color(0, 51, 102));
        btnReport.setText("Report");
        btnReport.setFocusPainted(false);
        detailButtons.add(btnReport);
        detailTop.add(detailButtons, java.awt.BorderLayout.SOUTH);

        detailPanel.add(detailTop, java.awt.BorderLayout.NORTH);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 0.4;
        gridBagConstraints.weighty = 1.0;
        body.add(detailPanel, gridBagConstraints);

        content.add(body, java.awt.BorderLayout.CENTER);

        getContentPane().add(content, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    // ---------- Data in ----------
    public void setUnits(List<String> units) { SalesUi.fillCombo(cboUnit, units); }

    public void showProducts(List<ProductModel> list) {
        shown = new ArrayList<>(list);
        List<Object[]> rows = new ArrayList<>();
        for (ProductModel p : list) {
            rows.add(new Object[]{p.getProductCode(), p.getProductName(), p.getUnit(),
                    Fmt.money(p.getUnitPrice()), p.getStockQty()});
        }
        SalesUi.fillTable(productTable, rows);
    }

    public void setTotalProducts(int total) { lblTotal.setText("Total Products: " + total); }

    public void setFormData(ProductModel p) {
        productId = p.getId();
        txtCode.setText(p.getProductCode());
        txtName.setText(p.getProductName());
        cboUnit.setSelectedItem(p.getUnit());
        txtPrice.setText(p.getUnitPrice().toPlainString());
        txtStock.setText(String.valueOf(p.getStockQty()));
    }

    public void clearForm() {
        productId = 0;
        productTable.clearSelection();
        txtCode.setText(AUTO);
        txtName.setText("");
        cboUnit.setSelectedIndex(-1);
        txtPrice.setText("");
        txtStock.setText("");
        txtName.requestFocusInWindow();
    }

    // ---------- Data out ----------
    public int getProductId() { return productId; }
    public String getProductCode() { return productId == 0 ? null : txtCode.getText(); }
    public String getProductName() { return txtName.getText().trim(); }
    public String getUnit() { return (String) cboUnit.getSelectedItem(); }
    public String getPriceText() { return txtPrice.getText(); }
    public String getStockText() { return txtStock.getText(); }
    public String getSearchKeyword() { return txtSearch.getText().trim(); }

    public ProductModel getSelectedProduct() {
        int row = productTable.getSelectedRow();
        return row < 0 || row >= shown.size() ? null : shown.get(row);
    }

    public void selectProductByCode(String code) {
        for (int i = 0; i < shown.size(); i++) {
            if (shown.get(i).getProductCode().equals(code)) SalesUi.selectRow(productTable, i);
        }
    }

    // ---------- Events (handled by the controller) ----------
    public void addSaveListener(ActionListener l) { btnSave.addActionListener(l); }
    public void addUpdateListener(ActionListener l) { btnUpdate.addActionListener(l); }
    public void addDeleteListener(ActionListener l) { btnDelete.addActionListener(l); }
    public void addClearListener(ActionListener l) { btnClear.addActionListener(l); }
    public void addReportListener(ActionListener l) { btnReport.addActionListener(l); }
    public void addSearchListener(ActionListener l) {
        btnSearch.addActionListener(l);
        txtSearch.addActionListener(l);
    }
    public void addSearchTypingListener(Runnable r) { SalesUi.onTyping(txtSearch, r); }
    public void addTableSelectionListener(Runnable r) { SalesUi.onRowSelected(productTable, r); }

    @Override
    public void addNavigationListener(Consumer<String> listener) { SalesUi.wireMenu(menu, SalesUi.PRODUCTS, listener); }

    @Override
    public void addLogoutListener(Runnable r) { SalesUi.onClick(lblLogout, r); }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel body;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnReport;
    private javax.swing.JButton btnSave;
    private javax.swing.JButton btnSearch;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JComboBox<String> cboUnit;
    private javax.swing.JPanel content;
    private javax.swing.JPanel detailButtons;
    private javax.swing.JPanel detailForm;
    private javax.swing.JPanel detailPanel;
    private javax.swing.JPanel detailTop;
    private javax.swing.JPanel header;
    private javax.swing.JLabel lblApp;
    private javax.swing.JLabel lblCode;
    private javax.swing.JLabel lblHint;
    private javax.swing.JLabel lblLogout;
    private javax.swing.JLabel lblMenuCustomers;
    private javax.swing.JLabel lblMenuInvoices;
    private javax.swing.JLabel lblMenuOrders;
    private javax.swing.JLabel lblMenuPayments;
    private javax.swing.JLabel lblMenuProducts;
    private javax.swing.JLabel lblMenuReports;
    private javax.swing.JLabel lblModule;
    private javax.swing.JLabel lblName;
    private javax.swing.JLabel lblPrice;
    private javax.swing.JLabel lblSearch;
    private javax.swing.JLabel lblSpacer;
    private javax.swing.JLabel lblStock;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JLabel lblUnit;
    private javax.swing.JPanel listPanel;
    private javax.swing.JScrollPane listScroll;
    private javax.swing.JTable productTable;
    private javax.swing.JPanel searchBar;
    private javax.swing.JPanel sidebar;
    private javax.swing.JPanel sidebarTop;
    private javax.swing.JPanel titles;
    private javax.swing.JTextField txtCode;
    private javax.swing.JTextField txtName;
    private javax.swing.JTextField txtPrice;
    private javax.swing.JTextField txtSearch;
    private javax.swing.JTextField txtStock;
    // End of variables declaration//GEN-END:variables
}
