package employee.common;

import employee.customer.Customer;
import employee.customer.CustomerDao;
import employee.customer.CustomerManagementScreen;
import employee.employees.Employee;
import employee.employees.EmployeeDao;
import employee.frmLogin;
import employee.payment.Payment;
import employee.payment.PaymentScreen;
import employee.product.Product;
import employee.product.ProductManagementScreen;
import employee.salesinvoice.SalesInvoice;
import employee.salesinvoice.SalesInvoiceScreen;
import employee.salesorder.SalesOrder;
import employee.salesorder.SalesOrderScreen;
import employee.salesreport.SalesReport;
import employee.salesreport.SalesReportScreen;

import com.zaxxer.hikari.HikariDataSource;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

/**
 * Opens a sales sub-module screen (with its controller) from the sidebar menu,
 * replacing the current window:  Customers -> Products -> Orders -> Payments -> Invoices -> Sales Reports.
 */
public final class SalesNavigator {

    private SalesNavigator() { }

    /** Connects a sales screen's sidebar menu and Logout link. */
    public static <T extends JFrame & SalesScreen> void wire(T view, HikariDataSource ds) {
        view.addNavigationListener(module -> open(module, view, ds));
        view.addLogoutListener(() -> {
            if (view.confirm("Do you want to log out?")) logout(view, ds);
        });
    }

    public static void open(String module, JFrame from, HikariDataSource ds) {
        JFrame next;
        try {
            switch (module) {
                case SalesUi.CUSTOMERS: {
                    CustomerManagementScreen s = new CustomerManagementScreen();
                    new Customer(s, new CustomerDao(ds), ds);
                    next = s;
                    break;
                }
                case SalesUi.PRODUCTS: {
                    ProductManagementScreen s = new ProductManagementScreen();
                    new Product(s, ds);
                    next = s;
                    break;
                }
                case SalesUi.ORDERS: {
                    SalesOrderScreen s = new SalesOrderScreen();
                    new SalesOrder(s, ds);
                    next = s;
                    break;
                }
                case SalesUi.INVOICES: {
                    SalesInvoiceScreen s = new SalesInvoiceScreen();
                    new SalesInvoice(s, ds);
                    next = s;
                    break;
                }
                case SalesUi.PAYMENTS: {
                    PaymentScreen s = new PaymentScreen();
                    new Payment(s, ds);
                    next = s;
                    break;
                }
                case SalesUi.REPORTS: {
                    SalesReportScreen s = new SalesReportScreen();
                    new SalesReport(s, ds);
                    next = s;
                    break;
                }
                default:
                    return;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(from, "Error opening " + module + ": " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        // Same size and position as the window being replaced
        next.setBounds(from.getBounds());
        next.setExtendedState(from.getExtendedState());
        next.setVisible(true);
        from.dispose();
    }

    public static void logout(JFrame from, HikariDataSource ds) {
        Session.logout();
        from.dispose();
        frmLogin loginView = new frmLogin();
        new Employee(loginView, new EmployeeDao(ds), ds);
        loginView.setVisible(true);
    }
}
