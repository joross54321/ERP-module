package employee.customeraddress;

import java.awt.*;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Addresses section of the Customer Management screen: the selected customer's
 * addresses (the "many" side of Customer -> Addresses).
 * Only shows data and raises events; CustomerAddress.java handles the buttons.
 */
public class CustomerAddressPanel extends JPanel {

    // Colors and fonts of this section (same as the main screen's form)
    private static final Color NAVY = new Color(0, 51, 102);
    private static final Color BLUE = new Color(51, 51, 255);
    private static final Color RED = new Color(204, 0, 41);
    private static final Color GRAY = new Color(102, 102, 102);
    private static final Color MUTED = new Color(120, 128, 140);
    private static final Font TEXT = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font LABEL = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font SECTION = new Font("Segoe UI", Font.BOLD, 14);

    private final JLabel lblCount = new JLabel();
    private final JTable table = new JTable();
    private final DefaultTableModel tableModel;

    private final JComboBox<String> cboType = new JComboBox<>(CustomerAddressModel.TYPES);
    private final JTextField txtStreet = new JTextField();
    private final JTextField txtCity = new JTextField();
    private final JTextField txtProvince = new JTextField();
    private final JCheckBox chkDefault = new JCheckBox("Default address");

    private final JButton btnAdd = styledButton("Add", NAVY);
    private final JButton btnUpdate = styledButton("Update", BLUE);
    private final JButton btnDelete = styledButton("Delete", RED);
    private final JButton btnClear = styledButton("Clear", GRAY);

    private List<CustomerAddressModel> shownAddresses = new ArrayList<>();
    private int editingId;               // 0 = new address
    private boolean selectedWasDefault;

    public CustomerAddressPanel() {
        super(new BorderLayout());
        // White card with a titled border, like the "Customers" section of the form
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createTitledBorder(null, "Addresses",
                TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, SECTION, NAVY));
        add(card);

        lblCount.setFont(TEXT);
        lblCount.setForeground(MUTED);
        card.add(lblCount, BorderLayout.NORTH);

        // ----- Table -----
        tableModel = new DefaultTableModel(new String[]{"Type", "Street / Barangay", "City", "Province", "Default"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
            @Override public Class<?> getColumnClass(int column) {
                return column == 4 ? Boolean.class : Object.class;
            }
        };
        table.setModel(tableModel);
        table.setFont(TEXT);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(LABEL);
        table.setFillsViewportHeight(true);
        table.getColumnModel().getColumn(0).setPreferredWidth(70);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(90);
        table.getColumnModel().getColumn(4).setPreferredWidth(60);
        employee.common.SalesUi.centerTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(300, 80)); // small hint; the layout gives it the extra space
        card.add(scroll, BorderLayout.CENTER);

        // ----- Form + buttons -----
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        addField(form, "Type:", cboType, 0, 0, 1);
        addField(form, "Street:", txtStreet, 1, 0, 1);
        addField(form, "City:", txtCity, 0, 1, 1);
        addField(form, "Province:", txtProvince, 1, 1, 1);
        chkDefault.setOpaque(false);
        chkDefault.setFont(TEXT);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 1; c.gridy = 2; c.gridwidth = 3; c.anchor = GridBagConstraints.WEST;
        form.add(chkDefault, c);

        JPanel buttons = new JPanel(new GridLayout(1, 4, 6, 0));
        buttons.setOpaque(false);
        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnClear);

        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.setOpaque(false);
        bottom.add(form, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);
        card.add(bottom, BorderLayout.SOUTH);

        setCustomerSelected(false);
    }

    // ---------- Getters: the controller reads the form ----------
    /** ID of the address being edited, or 0 for a new one. */
    public int getEditingId()      { return editingId; }
    public String getAddressType() { return (String) cboType.getSelectedItem(); }
    public String getStreet()      { return txtStreet.getText().trim(); }
    public String getCity()        { return txtCity.getText().trim(); }
    public String getProvince()    { return txtProvince.getText().trim(); }
    public boolean isDefaultAddress() { return chkDefault.isSelected(); }
    /** Whether the selected address was the default before the user edited the checkbox. */
    public boolean selectedWasDefault() { return selectedWasDefault; }

    /** The address in the selected table row, or null. */
    public CustomerAddressModel getSelectedAddress() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        int modelRow = table.convertRowIndexToModel(row);
        return modelRow < shownAddresses.size() ? shownAddresses.get(modelRow) : null;
    }

    // ---------- Setters: the controller updates the panel ----------
    /** Enables the section when a customer is selected; otherwise empties and locks it. */
    public void setCustomerSelected(boolean selected) {
        for (JComponent comp : new JComponent[]{table, cboType, txtStreet, txtCity, txtProvince, chkDefault, btnAdd, btnUpdate, btnDelete, btnClear}) {
            comp.setEnabled(selected);
        }
        if (!selected) {
            showAddresses(new ArrayList<>());
            lblCount.setText("Select a customer above to see its addresses.");
            clearForm();
        }
    }

    public void showAddresses(List<CustomerAddressModel> list) {
        shownAddresses = new ArrayList<>(list);
        tableModel.setRowCount(0);
        for (CustomerAddressModel a : list) {
            tableModel.addRow(new Object[]{ a.getAddressType(), a.getStreet(), nz(a.getCity()), nz(a.getProvince()), a.isDefault() });
        }
        lblCount.setText(list.size() + " of " + CustomerAddressService.MAX_ADDRESSES_PER_CUSTOMER + " addresses");
    }

    public void setFormData(CustomerAddressModel a) {
        editingId = a.getId();
        cboType.setSelectedItem(a.getAddressType());
        txtStreet.setText(nz(a.getStreet()));
        txtCity.setText(nz(a.getCity()));
        txtProvince.setText(nz(a.getProvince()));
        chkDefault.setSelected(a.isDefault());
        selectedWasDefault = a.isDefault();
    }

    public void clearForm() {
        editingId = 0;
        cboType.setSelectedIndex(0);
        txtStreet.setText("");
        txtCity.setText("");
        txtProvince.setText("");
        chkDefault.setSelected(false);
        selectedWasDefault = false;
        table.clearSelection();
    }

    private static String nz(String s) { return s == null ? "" : s; }

    // ---------- Listener registration: buttons -> controller ----------
    public void addAddListener(ActionListener l)    { btnAdd.addActionListener(l); }
    public void addUpdateListener(ActionListener l) { btnUpdate.addActionListener(l); }
    public void addDeleteListener(ActionListener l) { btnDelete.addActionListener(l); }
    public void addClearListener(ActionListener l)  { btnClear.addActionListener(l); }

    public void addTableSelectionListener(Runnable r) {
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) r.run();
        });
    }

    // ---------- Small layout helpers for this panel ----------
    private static JButton styledButton(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(LABEL);
        b.setForeground(color);
        b.setFocusPainted(false);
        return b;
    }

    /** Adds "label  field" at (col, row) of the GridBag form; the field stretches across fieldWidth cells. */
    private static void addField(JPanel form, String label, JComponent field, int col, int row, int fieldWidth) {
        JLabel l = new JLabel(label);
        l.setFont(LABEL);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, col == 0 ? 0 : 14, 4, 4);
        c.gridx = col * 2;
        c.gridy = row;
        c.anchor = GridBagConstraints.WEST;
        form.add(l, c);

        c = new GridBagConstraints();
        c.insets = new Insets(4, 0, 4, 0);
        c.gridx = col * 2 + 1;
        c.gridy = row;
        c.gridwidth = fieldWidth;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        form.add(field, c);
    }

    // ---------- Message boxes ----------
    public void showMessage(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
    public void showWarning(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation", JOptionPane.WARNING_MESSAGE);
    }
    public void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
    public boolean confirm(String msg) {
        return JOptionPane.showConfirmDialog(this, msg, "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
