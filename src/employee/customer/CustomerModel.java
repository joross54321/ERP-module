package employee.customer;

import employee.customeraddress.CustomerAddressModel;
import employee.customercontact.CustomerContactModel;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * One customer (the PARENT record).
 *
 
 */
public class CustomerModel {
    private int id;
    private String customerCode;
    private String customerName;
    private BigDecimal creditLimit;

    // ===== Child records (the "many" side) =====
    private List<CustomerContactModel> contacts = new ArrayList<>();
    private List<CustomerAddressModel> addresses = new ArrayList<>();

    // Read-only summary of the child records, shown in the customer list
    private String defaultPhone;  // from the default row in tblcustomer_contact
    private String defaultEmail;
    private int contactCount;     // rows in tblcustomer_contact
    private int addressCount;     // rows in tblcustomer_address

    /** Used when reading the form (no child summary yet). */
    public CustomerModel(int id, String customerCode, String customerName, BigDecimal creditLimit) {
        this(id, customerCode, customerName, creditLimit, null, null, 0, 0);
    }

    public CustomerModel(int id, String customerCode, String customerName, BigDecimal creditLimit,
                         String defaultPhone, String defaultEmail, int contactCount, int addressCount) {
        this.id = id;
        this.customerCode = customerCode;
        this.customerName = customerName;
        this.creditLimit = creditLimit;
        this.defaultPhone = defaultPhone;
        this.defaultEmail = defaultEmail;
        this.contactCount = contactCount;
        this.addressCount = addressCount;
    }

    public int getId() { return id; }
    public String getCustomerCode() { return customerCode; }
    public String getCustomerName() { return customerName; }
    public BigDecimal getCreditLimit() { return creditLimit; }
    public String getDefaultPhone() { return defaultPhone; }
    public String getDefaultEmail() { return defaultEmail; }
    public int getContactCount() { return contactCount; }
    public int getAddressCount() { return addressCount; }

    // ===== Child records: this customer's contacts and addresses =====
    public List<CustomerContactModel> getContacts() { return contacts; }
    public List<CustomerAddressModel> getAddresses() { return addresses; }

    /** Replaces this customer's contacts with the ones loaded from the database. */
    public void setContacts(List<CustomerContactModel> contacts) {
        this.contacts = new ArrayList<>(contacts);
        this.contactCount = this.contacts.size();
    }

    /** Replaces this customer's addresses with the ones loaded from the database. */
    public void setAddresses(List<CustomerAddressModel> addresses) {
        this.addresses = new ArrayList<>(addresses);
        this.addressCount = this.addresses.size();
    }
}
