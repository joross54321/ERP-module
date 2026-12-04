package employee.customercontact;

import employee.customer.CustomerModel;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class CustomerContact {

    private final CustomerContactPanel view;
    private final CustomerContactService service;
    private CustomerModel customer;

    public CustomerContact(CustomerContactPanel view, CustomerContactService service) {
        this.view = view;
        this.service = service;

        this.view.addAddListener(new AddButtonListener());
        this.view.addUpdateListener(new UpdateButtonListener());
        this.view.addDeleteListener(new DeleteButtonListener());
        this.view.addClearListener(e -> view.clearForm());
        this.view.addTableSelectionListener(this::showSelectedContact);
    }

    public void setCustomer(CustomerModel customer) {
        this.customer = customer;
        view.setCustomerSelected(customer != null);
        if (customer != null) {
            view.clearForm();
            loadContacts();
        }
    }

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
                customer.getCustomerCode(),
                view.getContactType(),
                view.getPhone(),
                view.getEmail(),
                view.isDefaultContact());
    }
}
