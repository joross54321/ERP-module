package employee.customer;

import java.util.List;

public class CustomerService {

    private final CustomerDao dao;

    public CustomerService(CustomerDao dao) {
        this.dao = dao;
    }

    public List<CustomerModel> getAllCustomers() {
        return dao.getAllCustomers();
    }

    public List<CustomerModel> searchCustomers(String keyword) {
        return keyword.isEmpty() ? dao.getAllCustomers() : dao.searchCustomers(keyword);
    }

    public int countCustomers() {
        return dao.countCustomers();
    }

    public CustomerModel addCustomer(CustomerModel form) {
        String name = form.getCustomerName() == null ? "" : form.getCustomerName().trim();
        CustomerModel c = new CustomerModel(0, null, name);
        validate(c);

        String code = dao.generateNextCode();
        if (code == null || dao.codeExists(code, 0)) {
            throw new IllegalStateException("Could not generate a unique Customer Code. Please try again.");
        }
        c = new CustomerModel(0, code, name);
        if (!dao.addCustomer(c)) throw new IllegalStateException("Failed to add customer.");
        return c;
    }

    public void updateCustomer(CustomerModel c) {
        CustomerModel clean = new CustomerModel(c.getId(), c.getCustomerCode(),
                c.getCustomerName() == null ? "" : c.getCustomerName().trim());
        validate(clean);
        if (!dao.updateCustomer(clean)) throw new IllegalStateException("Failed to update customer.");
    }

    public void deleteCustomer(int id) {
        if (!dao.deleteCustomer(id)) throw new IllegalStateException("Delete failed.");
    }

    private void validate(CustomerModel c) {
        String name = c.getCustomerName() == null ? "" : c.getCustomerName();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Customer Name is required.");
        }
        if (name.length() > 150) {
            throw new IllegalArgumentException("Customer Name must be 150 characters or less.");
        }
        if (dao.nameExists(name, c.getId())) {
            throw new IllegalArgumentException("A customer named \"" + name + "\" already exists.\n"
                    + "Type a different Customer Name, or click New / Clear to start a new customer.");
        }
    }
}
