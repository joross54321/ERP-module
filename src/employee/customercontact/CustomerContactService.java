package employee.customercontact;

import java.util.Arrays;
import java.util.List;

/**
 * Service layer for customer contacts (phone numbers / emails): all validation and business rules live here.
 *
 *   CustomerContactPanel (UI) -> CustomerContact (controller) -> CustomerContactService -> CustomerContactDao -> Database
 *
 * A broken rule throws IllegalArgumentException with a message the UI can show.
 * A database failure throws IllegalStateException.
 */
public class CustomerContactService {

    // Business rule: a customer can have at most this many contacts (one per type)
    public static final int MAX_CONTACTS_PER_CUSTOMER = 4;

    private final CustomerContactDao dao;

    public CustomerContactService(CustomerContactDao dao) {
        this.dao = dao;
    }

    public List<CustomerContactModel> getContacts(String customerCode) {
        return dao.getContactsByCustomer(customerCode);
    }

    public int countContacts(String customerCode) {
        return dao.countByCustomer(customerCode);
    }

    public void addContact(CustomerContactModel c) {
        validate(c);
        int existing = dao.countByCustomer(c.getCustomerCode());
        if (existing >= MAX_CONTACTS_PER_CUSTOMER) {
            throw new IllegalArgumentException("A customer can have at most " + MAX_CONTACTS_PER_CUSTOMER + " contacts.");
        }
        if (dao.typeExists(c.getCustomerCode(), c.getContactType(), 0)) {
            throw new IllegalArgumentException("This customer already has a " + c.getContactType() + " contact.\nUpdate that one instead.");
        }
        // Business rule: the first contact of a customer is automatically the default contact
        if (existing == 0) c.setDefault(true);

        if (!dao.addContact(c)) throw new IllegalStateException("Failed to add contact.");
    }

    public void updateContact(CustomerContactModel c, boolean wasDefault) {
        validate(c);
        if (dao.typeExists(c.getCustomerCode(), c.getContactType(), c.getId())) {
            throw new IllegalArgumentException("This customer already has a " + c.getContactType() + " contact.");
        }
        // Business rule: the default contact can only be replaced by marking another contact as default
        if (wasDefault && !c.isDefault()) {
            throw new IllegalArgumentException("Every customer needs a default contact.\nMark another contact as default instead.");
        }
        if (!dao.updateContact(c)) throw new IllegalStateException("Failed to update contact.");
    }

    public void deleteContact(CustomerContactModel c) {
        // Business rule: the default contact can only be deleted when it is the last contact
        if (c.isDefault() && dao.countByCustomer(c.getCustomerCode()) > 1) {
            throw new IllegalArgumentException("You cannot delete the default contact while the customer has other contacts.\n"
                    + "Mark another contact as default first.");
        }
        if (!dao.deleteContact(c.getId())) throw new IllegalStateException("Failed to delete contact.");
    }

    /** Input validation shared by add and update. */
    private void validate(CustomerContactModel c) {
        if (c.getContactType() == null || !Arrays.asList(CustomerContactModel.TYPES).contains(c.getContactType())) {
            throw new IllegalArgumentException("Please choose a contact type.");
        }
        if (c.getPhone().isEmpty() && c.getEmail().isEmpty()) {
            throw new IllegalArgumentException("Enter at least a phone number or an email address.");
        }
        if (!c.getEmail().isEmpty() && !c.getEmail().matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new IllegalArgumentException("Please enter a valid email address (e.g. name@gmail.com).");
        }
        if (c.getEmail().length() > 100) {
            throw new IllegalArgumentException("Email must be 100 characters or less.");
        }
        if (!c.getPhone().isEmpty() && !c.getPhone().replaceAll("[\\s()+-]", "").matches("\\d{7,13}")) {
            throw new IllegalArgumentException("Phone must contain 7 to 13 digits (e.g. 0917-123-4567).");
        }
    }
}
