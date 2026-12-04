package employee.common;

import employee.customer.CustomerDao;
import employee.customer.CustomerModel;
import employee.employees.EmployeeDao;
import employee.product.ProductDao;
import employee.product.ProductModel;

import com.zaxxer.hikari.HikariDataSource;
import java.util.ArrayList;
import java.util.List;

public class RegistryLookup {
    private final CustomerDao customerDao;
    private final EmployeeDao employeeDao;
    private final ProductDao productDao;

    public RegistryLookup(HikariDataSource ds) {
        this.customerDao = new CustomerDao(ds);
        this.employeeDao = new EmployeeDao(ds);
        this.productDao = new ProductDao(ds);
    }

    public List<Option> getCustomers() {
        List<Option> list = new ArrayList<>();
        for (CustomerModel c : customerDao.getAllCustomers()) {
            list.add(new Option(c.getId(), c.getCustomerCode(), c.getCustomerCode() + " - " + c.getCustomerName()));
        }
        list.sort((a, b) -> a.getCode().compareTo(b.getCode()));
        return list;
    }

    public List<Option> getEmployees() {
        return employeeDao.getAllEmployees();
    }

    public List<ProductModel> getProducts() {
        return productDao.getAllProducts();
    }

    public int getStock(String productCode) {
        return productDao.getStock(productCode);
    }

}
