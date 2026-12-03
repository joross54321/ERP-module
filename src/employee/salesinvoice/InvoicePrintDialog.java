package employee.salesinvoice;

import employee.common.Fmt;
import employee.common.LineItemModel;
import employee.common.SalesUi;
import employee.salesorder.SalesOrderModel;

import java.awt.*;
import java.awt.print.PrinterException;
import java.text.MessageFormat;
import javax.swing.*;

/**
 * Printable preview of one sales invoice.
 * Shows the invoice as text and lets the user send it to a printer.
 */
public class InvoicePrintDialog extends JDialog {

    public InvoicePrintDialog(Frame owner, SalesInvoiceModel inv, SalesOrderModel order) {
        super(owner, "Print Invoice " + inv.getInvoiceNo(), true);

        JTextArea preview = new JTextArea(buildText(inv, order));
        preview.setEditable(false);
        preview.setFont(new Font("Consolas", Font.PLAIN, 12));
        preview.setMargin(new Insets(10, 10, 10, 10));
        preview.setCaretPosition(0);

        JButton btnPrint = SalesUi.button("Print");
        JButton btnClose = SalesUi.button("Close");
        btnPrint.addActionListener(e -> {
            try {
                preview.print(new MessageFormat("Sales Invoice " + inv.getInvoiceNo()),
                        new MessageFormat("Page {0}"));
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Could not print: " + ex.getMessage(),
                        "Print Invoice", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnClose.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(btnPrint);
        buttons.add(btnClose);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.add(new JScrollPane(preview), BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
        setSize(760, 720);
        setLocationRelativeTo(owner);
    }

    private static String buildText(SalesInvoiceModel inv, SalesOrderModel order) {
        StringBuilder b = new StringBuilder();
        center(b, "ERP SYSTEM");
        center(b, "SALES INVOICE");
        b.append('\n');

        row(b, "SIN", inv.getInvoiceNo());
        row(b, "Order No", inv.getOrderNo());
        row(b, "Invoice Date", Fmt.date(inv.getInvoiceDate()));
        row(b, "Due Date", Fmt.date(inv.getDueDate()));
        row(b, "Customer", inv.getCustomerCode() + " - " + inv.getCustomerName());
        String mode = inv.getPaymentMode();
        if ("Credit".equals(mode)) mode += " (" + inv.getTermsDays() + " days)";
        row(b, "Mode of Payment", mode);
        row(b, "Status", inv.getStatus());
        String processedBy = inv.getEmployeeName();
        if (processedBy == null && order != null) processedBy = order.getEmployeeName();
        if (processedBy != null) row(b, "Processed By", processedBy);
        if (inv.getRemarks() != null && !inv.getRemarks().isEmpty()) row(b, "Remarks", inv.getRemarks());
        b.append('\n');

        b.append(String.format("%-8s %-32s %-5s %5s %12s %7s %13s%n",
                "Code", "Product", "Unit", "Qty", "Unit Price", "Disc %", "Line Total"));
        b.append("-".repeat(84)).append('\n');
        if (order != null) {
            for (LineItemModel i : order.getItems()) {
                b.append(String.format("%-8s %-32.32s %-5s %5d %12s %7s %13s%n",
                        i.getProductCode(), i.getProductName(), i.getUnit(), i.getQuantity(),
                        Fmt.money(i.getUnitPrice()), i.getDiscountPct().stripTrailingZeros().toPlainString(),
                        Fmt.money(i.getLineTotal())));
            }
        }
        b.append("-".repeat(84)).append('\n');

        moneyRow(b, "Subtotal", inv.getSubtotal());
        moneyRow(b, "VAT (12%)", inv.getVatAmount());
        moneyRow(b, "Total Amount", inv.getTotalAmount());
        moneyRow(b, "Amount Paid", inv.getAmountPaid());
        moneyRow(b, "Balance", inv.getBalance());
        b.append('\n');

        b.append("Prepared by: ").append(processedBy == null ? "________________" : processedBy);
        b.append("                    Received by: ____________________\n");
        b.append('\n');
        center(b, "This document is system-generated.");
        return b.toString();
    }

    private static void center(StringBuilder b, String text) {
        int width = 84;
        int pad = Math.max(0, (width - text.length()) / 2);
        b.append(" ".repeat(pad)).append(text).append('\n');
    }

    private static void row(StringBuilder b, String label, String value) {
        b.append(String.format("%-18s: %s%n", label, value == null ? "" : value));
    }

    private static void moneyRow(StringBuilder b, String label, java.math.BigDecimal value) {
        b.append(String.format("%-64s %14s%n", label, Fmt.money(value)));
    }
}
