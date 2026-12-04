package employee.employees;

import employee.DatabaseConfig;
import employee.common.Option;
import employee.common.Session;
import employee.customer.Customer;
import employee.customer.CustomerDao;
import employee.customer.CustomerManagementScreen;
import employee.frmLogin;

import com.zaxxer.hikari.HikariDataSource;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JOptionPane;

public class Employee {

    private final frmLogin view;
    private final EmployeeDao dao;
    private final HikariDataSource ds;

    public Employee(frmLogin view, EmployeeDao dao, HikariDataSource ds) {
        this.view = view;
        this.dao = dao;
        this.ds = ds;

        this.view.addOkButtonListener(new OkButtonListener());
        this.view.addCloseButtonListener(new CloseButtonListener());
    }

    private class OkButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String username = view.getUsernameText();
            String password = view.getPasswordText();

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Please enter both username and password.", "Entry Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Option loggedIn = dao.authenticate(username, password);

            if (loggedIn != null) {
                Session.login(loggedIn);
                JOptionPane.showMessageDialog(view, "Login Successful!", "Welcome", JOptionPane.INFORMATION_MESSAGE);
                view.dispose();

                java.awt.EventQueue.invokeLater(() -> {
                    try {
                        CustomerManagementScreen screen = new CustomerManagementScreen();
                        new Customer(screen, new CustomerDao(ds), ds);
                        screen.setVisible(true);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(null, "Error opening screen: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                });
            } else {
                JOptionPane.showMessageDialog(view, "Invalid Username or Password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                view.resetAndFocusFields();
            }
        }
    }

    private class CloseButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        HikariDataSource ds = DatabaseConfig.createDataSource();
        EmployeeDao employeeDao = new EmployeeDao(ds);

        java.awt.EventQueue.invokeLater(() -> {
            frmLogin loginView = new frmLogin();

            new Employee(loginView, employeeDao, ds);

            loginView.setVisible(true);
            System.out.println("System online: Combined MVC Layer Architecture active.");
        });
    }
}
