package employee.common;

import employee.product.ProductModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class LineItemsPanel extends JPanel {

    private final JComboBox<ProductModel> cboProduct = new JComboBox<>();
    private final JTextField txtQty = new JTextField(5);
    private final JTextField txtDiscount = new JTextField(5);
    private final JButton btnAdd = SalesUi.button("Add Item");
    private final JButton btnRemove = SalesUi.button("Remove Item");
    private final JPanel entryRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    private final JTable table = SalesUi.readOnlyTable(
            "Code", "Product", "Unit", "Qty", "Unit Price", "Disc %", "Line Total");
    private final JLabel lblTotal = new JLabel("Total: 0.00");
    private String title = "Items";

    public LineItemsPanel() {
        super(new BorderLayout(6, 6));
        setBackground(Color.WHITE);
        setBorder(SalesUi.sectionBorder(title));

        entryRow.setOpaque(false);
        cboProduct.setPreferredSize(new Dimension(380, 26));
        entryRow.add(label("Product:"));
        entryRow.add(cboProduct);
        entryRow.add(label("Qty:"));
        entryRow.add(txtQty);
        entryRow.add(label("Discount %:"));
        entryRow.add(txtDiscount);
        entryRow.add(btnAdd);
        entryRow.add(btnRemove);
        add(entryRow, BorderLayout.NORTH);

        table.getColumnModel().getColumn(1).setPreferredWidth(260);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(400, 150));
        add(scroll, BorderLayout.CENTER);

        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTotal.setForeground(SalesUi.NAVY);
        lblTotal.setHorizontalAlignment(SwingConstants.RIGHT);
        add(lblTotal, BorderLayout.SOUTH);
    }

    private static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(SalesUi.BOLD);
        return l;
    }

    public String getTitle() { return title; }

    public void setTitle(String title) {
        this.title = title;
        setBorder(SalesUi.sectionBorder(title));
    }

    public boolean isEntryRowVisible() { return entryRow.isVisible(); }

    public void setEntryRowVisible(boolean visible) { entryRow.setVisible(visible); }

    public void setProducts(List<ProductModel> products) {
        SalesUi.fillCombo(cboProduct, products);
    }

    public void showItems(List<LineItemModel> items) {
        List<Object[]> rows = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (LineItemModel i : items) {
            rows.add(new Object[]{i.getProductCode(), i.getProductName(), i.getUnit(), i.getQuantity(),
                    Fmt.money(i.getUnitPrice()), i.getDiscountPct().stripTrailingZeros().toPlainString(),
                    Fmt.money(i.getLineTotal())});
            total = total.add(i.getLineTotal());
        }
        SalesUi.fillTable(table, rows);
        lblTotal.setText("Total: " + Fmt.money(total));
    }

    public void setEntryEnabled(boolean enabled) {
        for (Component c : entryRow.getComponents()) c.setEnabled(enabled);
    }

    public void clearEntry() {
        cboProduct.setSelectedIndex(-1);
        txtQty.setText("");
        txtDiscount.setText("");
    }

    public ProductModel getSelectedProduct() { return (ProductModel) cboProduct.getSelectedItem(); }
    public String getQtyText() { return txtQty.getText().trim(); }
    public String getDiscountText() { return txtDiscount.getText().trim(); }
    public int getSelectedItemIndex() { return table.getSelectedRow(); }

    public void addAddItemListener(ActionListener l) { btnAdd.addActionListener(l); }
    public void addRemoveItemListener(ActionListener l) { btnRemove.addActionListener(l); }
}
