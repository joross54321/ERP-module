package employee.common;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Shared look and small helpers for the sales screens (the screens themselves are
 * NetBeans JFrame Forms; this only holds what the Design view can't set).
 */
public final class SalesUi {

    private SalesUi() { }

    // ===== Sidebar menu, in display order =====
    public static final String CUSTOMERS = "Customers";
    public static final String PRODUCTS = "Products";
    public static final String ORDERS = "Sales Orders";
    public static final String INVOICES = "Sales Invoices";
    public static final String PAYMENTS = "Payments";
    public static final String REPORTS = "Sales Reports";
    public static final String[] MENU = {CUSTOMERS, PRODUCTS, ORDERS, PAYMENTS, INVOICES, REPORTS};

    public static final Color NAVY = new Color(0, 51, 102);
    public static final Color ACTIVE = new Color(123, 136, 191);
    public static final Color MUTED = new Color(120, 128, 140);
    public static final Font BOLD = new Font("Segoe UI", Font.BOLD, 12);

    // ---------- Sidebar ----------
    /** The menu labels of a screen, passed in MENU order. */
    public static Map<String, JLabel> menuMap(JLabel... labelsInMenuOrder) {
        Map<String, JLabel> map = new LinkedHashMap<>();
        for (int i = 0; i < MENU.length && i < labelsInMenuOrder.length; i++) map.put(MENU[i], labelsInMenuOrder[i]);
        return map;
    }

    /** Clicking any menu item other than the current screen passes its name to the listener. */
    public static void wireMenu(Map<String, JLabel> menu, String current, Consumer<String> listener) {
        menu.forEach((name, label) -> {
            if (!name.equals(current)) onClick(label, () -> listener.accept(name));
        });
    }

    /** A sidebar menu label made in code (used by CustomerManagementScreen for the newer modules). */
    public static JLabel menuLabel(String text, boolean active) {
        JLabel l = new JLabel("  " + text);
        l.setFont(BOLD);
        l.setForeground(Color.WHITE);
        l.setPreferredSize(new Dimension(138, 30));
        l.setBackground(ACTIVE);
        l.setOpaque(active);
        if (!active) l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return l;
    }

    public static void onClick(JComponent c, Runnable r) {
        c.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { r.run(); }
        });
    }

    // ---------- Tables ----------
    /** Single selection, fixed columns, bold centered header, all text centered. */
    public static void setupTable(JTable t) {
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setFont(BOLD);
        centerTable(t);
    }

    /** Centers every text column and the header; Boolean columns keep their checkbox. */
    public static void centerTable(JTable t) {
        t.setShowGrid(true);
        t.setShowHorizontalLines(true);
        t.setShowVerticalLines(true);
        t.setGridColor(new java.awt.Color(200, 209, 220));
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < t.getColumnCount(); i++) {
            if (t.getColumnClass(i) != Boolean.class) {
                t.getColumnModel().getColumn(i).setCellRenderer(center);
            }
        }
        java.awt.Color line = new java.awt.Color(100, 116, 139);
        DefaultTableCellRenderer header = new DefaultTableCellRenderer() {
            @Override protected void paintComponent(java.awt.Graphics g) {
                super.paintComponent(g);
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setColor(line);
                g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
                g2.drawLine(getWidth() - 1, 0, getWidth() - 1, getHeight());
                g2.dispose();
            }
        };
        header.setHorizontalAlignment(SwingConstants.CENTER);
        header.setOpaque(true);
        header.setBackground(new java.awt.Color(243, 246, 250));
        header.setBorder(null);
        t.getTableHeader().setDefaultRenderer(header);
        t.getTableHeader().setOpaque(true);
        t.getTableHeader().setBorder(null);
    }

    /** A read-only table made in code (line items, reports). */
    public static JTable readOnlyTable(String... columns) {
        JTable t = new JTable(new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        });
        t.setRowHeight(22);
        setupTable(t);
        return t;
    }

    public static void fillTable(JTable table, List<Object[]> rows) {
        DefaultTableModel m = (DefaultTableModel) table.getModel();
        m.setRowCount(0);
        for (Object[] r : rows) m.addRow(r);
    }

    public static void selectRow(JTable table, int row) {
        if (row < 0 || row >= table.getRowCount()) return;
        table.setRowSelectionInterval(row, row);
        table.scrollRectToVisible(table.getCellRect(row, 0, true));
    }

    public static void onRowSelected(JTable table, Runnable r) {
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) r.run();
        });
    }

    // ---------- Inputs ----------
    public static void onTyping(JTextField field, Runnable r) {
        field.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
        });
    }

    /** Puts a combo's items back, keeping nothing selected. */
    public static <T> void fillCombo(JComboBox<T> combo, List<T> items) {
        DefaultComboBoxModel<T> m = new DefaultComboBoxModel<>();
        for (T item : items) m.addElement(item);
        combo.setModel(m);
        combo.setSelectedIndex(-1);
    }

    /** Selects the Option whose id (when id > 0) or code matches. */
    public static void selectOption(JComboBox<Option> combo, int id, String code) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            Option o = combo.getItemAt(i);
            if ((id > 0 && o.getId() == id) || (code != null && code.equals(o.getCode()))) {
                combo.setSelectedIndex(i);
                return;
            }
        }
        combo.setSelectedIndex(-1);
    }

    /** Shows a single fixed choice (an existing document's order or invoice). */
    public static void showFixedOption(JComboBox<Option> combo, Option option) {
        combo.setModel(new DefaultComboBoxModel<>(new Option[]{option}));
    }

    // ---------- Code-built pieces (LineItemsPanel, ReportDialog) ----------
    public static JButton button(String text) {
        JButton b = new JButton(text);
        b.setFont(BOLD);
        b.setForeground(NAVY);
        b.setFocusPainted(false);
        return b;
    }

    public static TitledBorder sectionBorder(String title) {
        return BorderFactory.createTitledBorder(null, title, TitledBorder.DEFAULT_JUSTIFICATION,
                TitledBorder.DEFAULT_POSITION, new Font("Segoe UI", Font.BOLD, 14), NAVY);
    }
}
