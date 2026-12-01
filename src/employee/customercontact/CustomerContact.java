package employee.customercontact;

import employee.customer.CustomerModel;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * CustomerContact - controller of the Contacts section of the Customer Management screen
 * (same pattern as Customer for the customer section).
 *
 *   CustomerContactPanel (UI) -> CustomerContact (controller) -> CustomerContactService -> CustomerContactDao -> Database
 */
public class CustomerContact {

    private final CustomerContactPanel view;
    private final CustomerContactService service;
    private CustomerModel customer; // the selected parent record, or null

    public CustomerContact(CustomerContactPanel view, CustomerContactService service) {
        this.view = view;
        this.service = service;

        this.view.addAddListener(new AddButtonListener());
        this.view.addUpdateListener(new UpdateButtonListener());
        this.view.addDeleteListener(new DeleteButtonListener());
        this.view.addClearListener(e -> view.clearForm());
        this.view.addTableSelectionListener(this::showSelectedContact);
    }

    /** Called by Customer.java when a different customer is selected (null = none). */
    public void setCustomer(CustomerModel customer) {
        this.customer = customer;
        view.setCustomerSelected(customer != null);
        if (customer != null) {
            view.clearForm();
            loadContacts();
        }
    }

    // --- Controller Inner Classes for Action Redirection ---
    private class AddButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            run(() -> service.addContact(readForm(0)), "Contact added successfully!");
        }
    }

    private class UpdateButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (view.getEditingId() == 0) {
                view.showWarning("Select a contact from the table to update.");
                return;
            }
            run(() -> service.updateContact(readForm(view.getEditingId()), view.selectedWasDefault()),
                    "Contact updated successfully!");
        }
    }

    private class DeleteButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            CustomerContactModel selected = view.getSelectedContact();
            if (selected == null) {
                view.showWarning("Select a contact from the table to delete.");
                return;
            }
            if (!view.confirm("Are you sure you want to delete the " + selected.getContactType() + " contact?")) {
                return;
            }
            run(() -> service.deleteContact(selected), "Contact deleted successfully.");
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
            loadContacts();
        } catch (IllegalArgumentException ex) {
            view.showWarning(ex.getMessage());
        } catch (IllegalStateException ex) {
            view.showError(ex.getMessage());
        }
    }

    /** Loads the contacts INTO the parent customer, then shows the parent's list (1 customer -> many contacts). */
    private void loadContacts() {
        customer.setContacts(service.getContacts(customer.getCustomerCode()));
        view.showContacts(customer.getContacts());
    }

    private void showSelectedContact() {
        CustomerContactModel c = view.getSelectedContact();
        if (c != null) view.setFormData(c);
    }

    private CustomerContactModel readForm(int id) {
        return new CustomerContactModel(id,
                customer.getCustomerCode(),   // link to the parent
                view.getContactType(),
                view.getPhone(),
                view.getEmail(),
                view.isDefaultContact());
    }
}
