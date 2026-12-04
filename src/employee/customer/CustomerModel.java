package employee.customer;

import employee.customeraddress.CustomerAddressModel;
import employee.customercontact.CustomerContactModel;
import java.util.ArrayList;
import java.util.List;

public class CustomerModel {
    private int id;
    private String customerCode;
    private String customerName;

    private List<CustomerContactModel> contacts = new ArrayList<>();
    private List<CustomerAddressModel> addresses = new ArrayList<>();

    private String defaultPhone;
    private String defaultEmail;
    private int contactCount;
    private int addressCount;

    public CustomerModel(int id, String customerCode, String customerName) {
        this(id, customerCode, customerName, null, null, 0, 0);
    }

    public CustomerModel(int id, String customerCode, String customerName,
                         String defaultPhone, String defaultEmail, int contactCount, int addressCount) {
        this.id = id;
        this.customerCode = customerCode;
        this.customerName = customerName;
        this.defaultPhone = defaultPhone;
        this.defaultEmail = defaultEmail;
        this.contactCount = contactCount;
        this.addressCount = addressCount;
    }

    public int getId() { return id; }
    public String getCustomerCode() { return customerCode; }
    public String getCustomerName() { return customerName; }
    public String getDefaultPhone() { return defaultPhone; }
    public String getDefaultEmail() { return defaultEmail; }
    public int getContactCount() { return contactCount; }
    public int getAddressCount() { return addressCount; }

    public List<CustomerContactModel> getContacts() { return contacts; }
    public List<CustomerAddressModel> getAddresses() { return addresses; }

    public void setContacts(List<CustomerContactModel> contacts) {
        this.contacts = new ArrayList<>(contacts);
        this.contactCount = this.contacts.size();
    }

    public void setAddresses(List<CustomerAddressModel> addresses) {
        this.addresses = new ArrayList<>(addresses);
        this.addressCount = this.addresses.size();
    }
}
