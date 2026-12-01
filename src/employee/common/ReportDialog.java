package employee.common;

import java.awt.*;
import java.awt.print.PrinterException;
import java.util.List;
import javax.swing.*;

/** Shows a sub-module report as a table, with a Print button. */
public class ReportDialog extends JDialog {

    public ReportDialog(Frame owner, String title, String[] columns, List<Object[]> rows, String footer) {
        super(owner, title, true);
        JTable table = SalesUi.readOnlyTable(columns);
        SalesUi.fillTable(table, rows);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(SalesUi.NAVY);
        JLabel lblGenerated = new JLabel("Generated: " + java.time.LocalDateTime.now().withNano(0).toString().replace('T', ' '));
        lblGenerated.setForeground(SalesUi.MUTED);
        JPanel top = new JPanel(new GridLayout(2, 1));
        top.setOpaque(false);
        top.add(lblTitle);
        top.add(lblGenerated);

        JLabel lblFooter = new JLabel(footer);
        lblFooter.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblFooter.setForeground(SalesUi.NAVY);
        JButton btnPrint = SalesUi.button("Print");
        JButton btnClose = SalesUi.button("Close");
        btnPrint.addActionListener(e -> {
            try {
                table.print(JTable.PrintMode.FIT_WIDTH, new java.text.MessageFormat(title), null);
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Could not print: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnClose.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);
        buttons.add(btnPrint);
        buttons.add(btnClose);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(lblFooter, BorderLayout.WEST);
        bottom.add(buttons, BorderLayout.EAST);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        root.add(top, BorderLayout.NORTH);
        root.add(new JScrollPane(table), BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);
        setSize(820, 480);
        setLocationRelativeTo(owner);
    }
}
