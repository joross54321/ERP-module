package employee.customeraddress;

/** One address of a customer (child record of CustomerModel). */
public class CustomerAddressModel {

    public static final String[] TYPES = {"Home", "Billing", "Delivery", "Office"};

    private int id;
    private String customerCode; // the PARENT: foreign key -> tblcustomer.customer_code
    private String addressType;
    private String street;
    private String city;
    private String province;
    private boolean isDefault;

    public CustomerAddressModel(int id, String customerCode, String addressType, String street,
                                String city, String province, boolean isDefault) {
        this.id = id;
        this.customerCode = customerCode;
        this.addressType = addressType;
        this.street = street;
        this.city = city;
        this.province = province;
        this.isDefault = isDefault;
    }

    public int getId() { return id; }
    public String getCustomerCode() { return customerCode; }
    public String getAddressType() { return addressType; }
    public String getStreet() { return street; }
    public String getCity() { return city; }
    public String getProvince() { return province; }
    public boolean isDefault() { return isDefault; }

    public void setDefault(boolean isDefault) { this.isDefault = isDefault; }
}
