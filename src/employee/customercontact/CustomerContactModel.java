package employee.customercontact;

/** One phone/email entry of a customer (child record of CustomerModel). */
public class CustomerContactModel {

    public static final String[] TYPES = {"Mobile", "Office", "Home", "Other"};

    private int id;
    private String customerCode; // the PARENT: foreign key -> tblcustomer.customer_code
    private String contactType;
    private String phone;
    private String email;
    private boolean isDefault;

    public CustomerContactModel(int id, String customerCode, String contactType,
                                String phone, String email, boolean isDefault) {
        this.id = id;
        this.customerCode = customerCode;
        this.contactType = contactType;
        this.phone = phone;
        this.email = email;
        this.isDefault = isDefault;
    }

    public int getId() { return id; }
    public String getCustomerCode() { return customerCode; }
    public String getContactType() { return contactType; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public boolean isDefault() { return isDefault; }

    public void setDefault(boolean isDefault) { this.isDefault = isDefault; }
}
