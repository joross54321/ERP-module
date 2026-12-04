package employee;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class frmLogin extends javax.swing.JFrame {

    private Point dragOffset;

    public frmLogin() {
        initComponents();
        initCustom();
    }

    private void initComponents() {

        jLabel6 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        btnOK = new javax.swing.JButton();
        btnClose = new javax.swing.JButton();
        txtPassword = new javax.swing.JPasswordField();
        jLabel7 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);
        addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseDragged(java.awt.event.MouseEvent evt) {
                formMouseDragged(evt);
            }
        });
        addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                formMousePressed(evt);
            }
        });
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel6.setBackground(new java.awt.Color(10, 114, 162));
        jLabel6.setForeground(new java.awt.Color(10, 114, 162));
        jLabel6.setOpaque(true);
        getContentPane().add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 80, 40, 50));

        jLabel2.setFont(new java.awt.Font("Tahoma", 0, 14));
        jLabel2.setForeground(new java.awt.Color(102, 102, 102));
        jLabel2.setText("Username:");
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 40, -1, -1));

        jLabel3.setFont(new java.awt.Font("Tahoma", 0, 14));
        jLabel3.setForeground(new java.awt.Color(102, 102, 102));
        jLabel3.setText("Password:");
        jLabel3.setToolTipText("");
        getContentPane().add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 100, -1, -1));

        txtUsername.setFont(new java.awt.Font("Tahoma", 0, 18));
        txtUsername.setForeground(new java.awt.Color(102, 102, 102));
        txtUsername.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtUsername.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtUsernameActionPerformed(evt);
            }
        });
        txtUsername.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtUsernameKeyPressed(evt);
            }
        });
        getContentPane().add(txtUsername, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 60, 270, 30));

        btnOK.setText("OK");
        btnOK.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOKActionPerformed(evt);
            }
        });
        getContentPane().add(btnOK, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 180, 120, 40));

        btnClose.setText("Close");
        btnClose.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCloseActionPerformed(evt);
            }
        });
        getContentPane().add(btnClose, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 180, 120, 40));

        txtPassword.setFont(new java.awt.Font("Tahoma", 0, 18));
        txtPassword.setForeground(new java.awt.Color(102, 102, 102));
        txtPassword.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtPassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtPasswordActionPerformed(evt);
            }
        });
        txtPassword.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtPasswordKeyPressed(evt);
            }
        });
        getContentPane().add(txtPassword, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 120, 270, -1));

        jLabel7.setFont(new java.awt.Font("Roboto Cn", 0, 18));
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel7.setText("WELCOME");
        jLabel7.setToolTipText("");
        jLabel7.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        getContentPane().add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 140, 150, -1));

        jLabel5.setBackground(new java.awt.Color(10, 114, 162));
        jLabel5.setForeground(new java.awt.Color(10, 114, 162));
        jLabel5.setOpaque(true);
        getContentPane().add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 170, 260));

        jLabel12.setBackground(new java.awt.Color(255, 255, 255));
        jLabel12.setForeground(new java.awt.Color(10, 114, 162));
        jLabel12.setAlignmentY(0.0F);
        jLabel12.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(10, 114, 162), 2, true));
        jLabel12.setOpaque(true);
        jLabel12.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jLabel12MouseEntered(evt);
            }
        });
        getContentPane().add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 0, 330, 260));

        pack();
        setLocationRelativeTo(null);
    }

    private static final Color NAVY = new Color(11, 45, 78);
    private static final Color ACCENT = new Color(10, 114, 162);
    private static final Color TEXT = new Color(30, 41, 59);
    private static final Color MUTED = new Color(100, 116, 139);
    private static final Color BORDER = new Color(203, 213, 225);
    private static final Color PAGE_BG = new Color(244, 247, 251);

    private void initCustom() {
        setTitle("ERP System - Login");

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);
        root.setBorder(new LineBorder(new Color(208, 218, 230), 1));

        BrandPanel brand = new BrandPanel();
        brand.setPreferredSize(new Dimension(340, 0));

        JLabel logo = new JLabel("ERP");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        logo.setForeground(Color.WHITE);
        logo.setBorder(new CompoundBorder(new LineBorder(new Color(255, 255, 255, 90), 1, true),
                new EmptyBorder(8, 14, 8, 14)));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.add(logo);

        brand.add(Box.createVerticalStrut(28));
        JLabel appName = new JLabel("ERP SYSTEM");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 30));
        appName.setForeground(Color.WHITE);
        appName.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.add(appName);

        JLabel module = new JLabel("Sales Management");
        module.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        module.setForeground(new Color(205, 228, 242));
        module.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.add(Box.createVerticalStrut(6));
        brand.add(module);

        JLabel tagline = new JLabel("<html><div style='width:220px'>Customers, products, orders, "
                + "invoices and payments — all in one place.</div></html>");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tagline.setForeground(new Color(190, 216, 232));
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.add(Box.createVerticalStrut(26));
        brand.add(tagline);

        brand.add(Box.createVerticalGlue());
        JLabel copyright = new JLabel("© 2026 ERP System");
        copyright.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        copyright.setForeground(new Color(165, 196, 216));
        copyright.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.add(copyright);

        root.add(brand, BorderLayout.WEST);

        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(PAGE_BG);
        right.setBorder(new EmptyBorder(26, 26, 26, 26));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(new LineBorder(new Color(226, 232, 240), 1, true),
                new EmptyBorder(34, 38, 30, 38)));
        card.setPreferredSize(new Dimension(430, 480));

        JLabel title = new JLabel("Welcome back");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(NAVY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(title);

        JLabel subtitle = new JLabel("Sign in to your ERP account");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(Box.createVerticalStrut(6));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(26));

        JLabel userLabel = new JLabel("Username");
        styleLabel(userLabel);
        card.add(userLabel);
        card.add(Box.createVerticalStrut(6));
        styleField(txtUsername);
        card.add(txtUsername);
        card.add(Box.createVerticalStrut(18));

        JLabel passLabel = new JLabel("Password");
        styleLabel(passLabel);
        card.add(passLabel);
        card.add(Box.createVerticalStrut(6));
        styleField(txtPassword);
        card.add(txtPassword);
        card.add(Box.createVerticalStrut(6));

        JCheckBox showPassword = new JCheckBox("Show password");
        showPassword.setOpaque(false);
        showPassword.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        showPassword.setForeground(MUTED);
        showPassword.setFocusPainted(false);
        showPassword.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        showPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        char echo = txtPassword.getEchoChar() == 0 ? '*' : txtPassword.getEchoChar();
        showPassword.addActionListener(e -> txtPassword.setEchoChar(showPassword.isSelected() ? (char) 0 : echo));
        card.add(showPassword);

        card.add(Box.createVerticalStrut(24));
        stylePrimaryButton(btnOK);
        btnOK.setText("Sign In");
        card.add(btnOK);

        card.add(Box.createVerticalStrut(10));
        styleSecondaryButton(btnClose);
        btnClose.setText("Exit");
        card.add(btnClose);

        card.add(Box.createVerticalStrut(20));
        JLabel hint = new JLabel("Use your assigned ERP username and password.");
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hint.setForeground(new Color(148, 163, 184));
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(hint);

        right.add(card);
        root.add(right, BorderLayout.CENTER);

        setContentPane(root);
        setSize(900, 600);
        setLocationRelativeTo(null);

        txtUsername.addActionListener(e -> btnOK.doClick());
        txtPassword.addActionListener(e -> btnOK.doClick());
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "exit");
        root.getActionMap().put("exit", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                btnClose.doClick();
            }
        });

        installDrag(brand);
        for (Component c : brand.getComponents()) installDrag(c);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowOpened(java.awt.event.WindowEvent e) {
                resetAndFocusFields();
            }
        });
    }

    private static void styleLabel(JLabel label) {
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private static void styleField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setForeground(TEXT);
        field.setBackground(Color.WHITE);
        field.setHorizontalAlignment(JTextField.LEFT);
        field.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(9, 12, 9, 12)));
        field.setPreferredSize(new Dimension(0, 42));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private static void stylePrimaryButton(JButton button) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(ACCENT);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(0, 44));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(new Color(8, 96, 138));
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(ACCENT);
            }
        });
    }

    private static void styleSecondaryButton(JButton button) {
        Color base = new Color(233, 239, 246);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(NAVY);
        button.setBackground(base);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(0, 38));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(new Color(221, 231, 241));
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(base);
            }
        });
    }

    private void installDrag(Component component) {
        java.awt.event.MouseAdapter adapter = new java.awt.event.MouseAdapter() {
            @Override public void mousePressed(java.awt.event.MouseEvent e) {
                dragOffset = SwingUtilities.convertPoint(component, e.getPoint(), frmLogin.this);
            }
            @Override public void mouseDragged(java.awt.event.MouseEvent e) {
                if (dragOffset != null) {
                    Point onScreen = e.getLocationOnScreen();
                    setLocation(onScreen.x - dragOffset.x, onScreen.y - dragOffset.y);
                }
            }
        };
        component.addMouseListener(adapter);
        component.addMouseMotionListener(adapter);
    }

    private static class BrandPanel extends JPanel {
        BrandPanel() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(new EmptyBorder(42, 34, 26, 34));
            setOpaque(false);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, new Color(8, 40, 70), getWidth(), getHeight(),
                    new Color(10, 114, 162)));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(new Color(255, 255, 255, 16));
            g2.fillOval(-110, getHeight() - 190, 300, 300);
            g2.setColor(new Color(255, 255, 255, 10));
            g2.fillOval(getWidth() - 120, -80, 240, 240);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public record StudentRecord(int id, String name) {}

    private void formMouseDragged(java.awt.event.MouseEvent evt) {
        int x = evt.getXOnScreen();
        int y = evt.getYOnScreen();

    }

    private void formMousePressed(java.awt.event.MouseEvent evt) {

    }

    private void txtUsernameKeyPressed(java.awt.event.KeyEvent evt) {
        keyPressed(evt);
    }

    private void btnOKActionPerformed(java.awt.event.ActionEvent evt) {

    }

    private void btnCloseActionPerformed(java.awt.event.ActionEvent evt) {
        System.exit(0);
    }

    private void txtPasswordKeyPressed(java.awt.event.KeyEvent evt) {
        keyPressed(evt);
    }

    private void jLabel12MouseEntered(java.awt.event.MouseEvent evt) {

    }

    private void txtUsernameActionPerformed(java.awt.event.ActionEvent evt) {

    }

    private void txtPasswordActionPerformed(java.awt.event.ActionEvent evt) {

    }

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(frmLogin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(frmLogin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(frmLogin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(frmLogin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new frmLogin().setVisible(true);
            }
        });
    }

    private javax.swing.JButton btnClose;
    public javax.swing.JButton btnOK;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JTextField txtUsername;

        public void keyTyped(KeyEvent ke) {
        try{}catch(Exception e){}
    }

    public void keyPressed(KeyEvent ke) {

    }

    public void keyReleased(KeyEvent ke) {
        try{}catch(Exception e){}
    }

    public String getUsernameText() { return txtUsername.getText().trim(); }
    public String getPasswordText() { return new String(txtPassword.getPassword()); }

    public void addOkButtonListener(ActionListener listener) { btnOK.addActionListener(listener); }
    public void addCloseButtonListener(ActionListener listener) { btnClose.addActionListener(listener); }

    public void resetAndFocusFields() {
        txtUsername.grabFocus();
        txtUsername.selectAll();
    }
}
