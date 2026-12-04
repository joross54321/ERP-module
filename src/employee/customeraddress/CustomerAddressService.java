package employee.customeraddress;

import java.util.Arrays;
import java.util.List;

public class CustomerAddressService {

    public static final int MAX_ADDRESSES_PER_CUSTOMER = 4;

    private final CustomerAddressDao dao;

    public CustomerAddressService(CustomerAddressDao dao) {
        this.dao = dao;
    }

    public List<CustomerAddressModel> getAddresses(String customerCode) {
        return dao.getAddressesByCustomer(customerCode);
    }

    public int countAddresses(String customerCode) {
        return dao.countByCustomer(customerCode);
    }

    public void addAddress(CustomerAddressModel a) {
        validate(a);
        int existing = dao.countByCustomer(a.getCustomerCode());
        if (existing >= MAX_ADDRESSES_PER_CUSTOMER) {
            throw new IllegalArgumentException("A customer can have at most " + MAX_ADDRESSES_PER_CUSTOMER + " addresses.");
        }
        if (dao.typeExists(a.getCustomerCode(), a.getAddressType(), 0)) {
            throw new IllegalArgumentException("This customer already has a " + a.getAddressType() + " address.\nUpdate that one instead.");
        }

        if (existing == 0) a.setDefault(true);

        if (!dao.addAddress(a)) throw new IllegalStateException("Failed to add address.");
    }

    public void updateAddress(CustomerAddressModel a, boolean wasDefault) {
        validate(a);
        if (dao.typeExists(a.getCustomerCode(), a.getAddressType(), a.getId())) {
            throw new IllegalArgumentException("This customer already has a " + a.getAddressType() + " address.");
        }

        if (wasDefault && !a.isDefault()) {
            throw new IllegalArgumentException("Every customer needs a default address.\nMark another address as default instead.");
        }
        if (!dao.updateAddress(a)) throw new IllegalStateException("Failed to update address.");
    }

    public void deleteAddress(CustomerAddressModel a) {

        if (a.isDefault() && dao.countByCustomer(a.getCustomerCode()) > 1) {
            throw new IllegalArgumentException("You cannot delete the default address while the customer has other addresses.\n"
                    + "Mark another address as default first.");
        }
        if (!dao.deleteAddress(a.getId())) throw new IllegalStateException("Failed to delete address.");
    }

    private void validate(CustomerAddressModel a) {
        if (a.getAddressType() == null || !Arrays.asList(CustomerAddressModel.TYPES).contains(a.getAddressType())) {
            throw new IllegalArgumentException("Please choose an address type.");
        }
        if (a.getStreet().isEmpty()) {
            throw new IllegalArgumentException("Street / Barangay is required.");
        }
        if (a.getCity().isEmpty()) {
            throw new IllegalArgumentException("City / Municipality is required.");
        }
        if (a.getStreet().length() > 150) {
            throw new IllegalArgumentException("Street must be 150 characters or less.");
        }
        if (a.getCity().length() > 80 || a.getProvince().length() > 80) {
            throw new IllegalArgumentException("City and Province must be 80 characters or less.");
        }
        if (a.getCity().matches(".*\\d.*") || a.getProvince().matches(".*\\d.*")) {
            throw new IllegalArgumentException("City and Province cannot contain numbers.");
        }
    }
}
