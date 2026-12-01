package employee.customeraddress;

import employee.customer.CustomerModel;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * CustomerAddress - controller of the Addresses section of the Customer Management screen
 * (same pattern as Customer for the customer section).
 *
 *   CustomerAddressPanel (UI) -> CustomerAddress (controller) -> CustomerAddressService -> CustomerAddressDao -> Database
 */
public class CustomerAddress {

    private final CustomerAddressPanel view;
    private final CustomerAddressService service;
    private CustomerModel customer; // the selected parent record, or null

    public CustomerAddress(CustomerAddressPanel view, CustomerAddressService service) {
        this.view = view;
        this.service = service;

        this.view.addAddListener(new AddButtonListener());
        this.view.addUpdateListener(new UpdateButtonListener());
        this.view.addDeleteListener(new DeleteButtonListener());
        this.view.addClearListener(e -> view.clearForm());
        this.view.addTableSelectionListener(this::showSelectedAddress);
    }

    /** Called by Customer.java when a different customer is selected (null = none). */
    public void setCustomer(CustomerModel customer) {
        this.customer = customer;
        view.setCustomerSelected(customer != null);
        if (customer != null) {
            view.clearForm();
            loadAddresses();
        }
    }

    // --- Controller Inner Classes for Action Redirection ---
    private class AddButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            run(() -> service.addAddress(readForm(0)), "Address added successfully!");
        }
    }

    private class UpdateButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (view.getEditingId() == 0) {
                view.showWarning("Select an address from the table to update.");
                return;
            }
            run(() -> service.updateAddress(readForm(view.getEditingId()), view.selectedWasDefault()),
                    "Address updated successfully!");
        }
    }

    private class DeleteButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            CustomerAddressModel selected = view.getSelectedAddress();
            if (selected == null) {
                view.showWarning("Select an address from the table to delete.");
                return;
            }
            if (!view.confirm("Are you sure you want to delete the " + selected.getAddressType() + " address?")) {
                return;
            }
            run(() -> service.deleteAddress(selected), "Address deleted successfully.");
        }
    }

    // --- Controller helper methods ---
    /** Runs a service call and shows the result; business-rule messages come from the service. */
    private void run(Runnable action, String successMessage) {
        if (customer == null) return;
        try {
            action.run();
            view.showMessage(successMessage);
            view.clearForm();
            loadAddresses();
        } catch (IllegalArgumentException ex) {
            view.showWarning(ex.getMessage());
        } catch (IllegalStateException ex) {
            view.showError(ex.getMessage());
        }
    }

    /** Loads the addresses INTO the parent customer, then shows the parent's list (1 customer -> many addresses). */
    private void loadAddresses() {
        customer.setAddresses(service.getAddresses(customer.getCustomerCode()));
        view.showAddresses(customer.getAddresses());
    }

    private void showSelectedAddress() {
        CustomerAddressModel a = view.getSelectedAddress();
        if (a != null) view.setFormData(a);
    }

    private CustomerAddressModel readForm(int id) {
        return new CustomerAddressModel(id,
                customer.getCustomerCode(),   // link to the parent
                view.getAddressType(),
                view.getStreet(),
                view.getCity(),
                view.getProvince(),
                view.isDefaultAddress());
    }
}
