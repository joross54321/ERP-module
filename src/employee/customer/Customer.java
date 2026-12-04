package employee.customer;

import employee.common.SalesNavigator;
import employee.customeraddress.CustomerAddress;
import employee.customeraddress.CustomerAddressDao;
import employee.customeraddress.CustomerAddressService;
import employee.customercontact.CustomerContact;
import employee.customercontact.CustomerContactDao;
import employee.customercontact.CustomerContactService;
import employee.employees.Employee;
import employee.employees.EmployeeDao;
import employee.frmLogin;

import com.zaxxer.hikari.HikariDataSource;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Customer {

    private final CustomerManagementScreen view;
    private final CustomerService service;
    private final HikariDataSource ds;
    private final CustomerContactService contactService;
    private final CustomerAddressService addressService;
    private final CustomerContact contactController;
    private final CustomerAddress addressController;

    public Customer(CustomerManagementScreen view, CustomerDao dao, HikariDataSource ds) {
        this.view = view;
        this.service = new CustomerService(dao);
        this.ds = ds;
        this.contactService = new CustomerContactService(new CustomerContactDao(ds));
        this.addressService = new CustomerAddressService(new CustomerAddressDao(ds));
        this.contactController = new CustomerContact(view.getContactPanel(), contactService);
        this.addressController = new CustomerAddress(view.getAddressPanel(), addressService);

        this.view.addSaveListener(new SaveButtonListener());
        this.view.addUpdateListener(new UpdateButtonListener());
        this.view.addDeleteListener(new DeleteButtonListener());
        this.view.addClearListener(new ClearButtonListener());
        this.view.addSearchListener(new SearchButtonListener());
        this.view.addSearchTypingListener(this::searchCustomers);
        this.view.addTableSelectionListener(this::showSelectedCustomer);
        this.view.addLogoutListener(this::logout);
        this.view.addNavigationListener(module -> SalesNavigator.open(module, view, ds));

        loadCustomers();
    }

    private class SaveButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            CustomerModel[] saved = new CustomerModel[1];

            view.clearSelectionForNew();
            if (run(() -> saved[0] = service.addCustomer(readForm(0)),
                    "Customer added successfully!\nYou can now add its contacts and addresses below.")) {
                loadCustomers();
                view.selectCustomerByCode(saved[0].getCustomerCode());
            }
        }
    }

    private class UpdateButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String idText = view.getCustomerId();
            if (idText.isEmpty()) {
                view.showWarning("Select a customer from the table to update.");
                return;
            }
            String code = view.getCustomerCode();
            if (run(() -> service.updateCustomer(readForm(Integer.parseInt(idText))), "Customer updated successfully!")) {
                loadCustomers();
                view.selectCustomerByCode(code);
            }
        }
    }

    private class DeleteButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String idText = view.getCustomerId();
            if (idText.isEmpty()) {
                view.showWarning("Select a customer from the table to delete.");
                return;
            }
            int id = Integer.parseInt(idText);

            String code = view.getCustomerCode();
            int contacts = contactService.countContacts(code);
            int addresses = addressService.countAddresses(code);
            String warning = contacts + addresses > 0
                    ? "\nThis will also delete its " + contacts + " contact(s) and " + addresses + " address(es)."
                    : "";
            if (!view.confirm("Are you sure you want to delete customer \"" + view.getCustomerName() + "\"?" + warning)) {
                return;
            }
            if (run(() -> service.deleteCustomer(id), "Customer deleted successfully.")) {
                view.clearForm();
                loadCustomers();
            }
        }
    }

    private class ClearButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            view.clearForm();
        }
    }

    private class SearchButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            searchCustomers();
        }
    }

    private boolean run(Runnable action, String successMessage) {
        try {
            action.run();
            view.showMessage(successMessage);
            return true;
        } catch (IllegalArgumentException ex) {
            view.showWarning(ex.getMessage());
        } catch (IllegalStateException ex) {
            view.showError(ex.getMessage());
        }
        return false;
    }

    private void loadCustomers() {
        view.showCustomers(service.getAllCustomers());
        view.setTotalCustomers(service.countCustomers());
    }

    private void searchCustomers() {
        view.showCustomers(service.searchCustomers(view.getSearchKeyword()));
    }

    private void showSelectedCustomer() {
        CustomerModel c = view.getSelectedCustomer();
        if (c != null) view.setFormData(c);
        view.setSelectedCustomerHeader(c);
        contactController.setCustomer(c);
        addressController.setCustomer(c);
    }

    private void logout() {
        if (view.confirm("Do you want to log out?")) {
            employee.common.Session.logout();
            view.dispose();
            frmLogin loginView = new frmLogin();
            new Employee(loginView, new EmployeeDao(ds), ds);
            loginView.setVisible(true);
        }
    }

    private CustomerModel readForm(int id) {
        return new CustomerModel(id, view.getCustomerCode(), view.getCustomerName());
    }
}
