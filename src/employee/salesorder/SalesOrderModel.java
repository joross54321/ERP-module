package employee.salesorder;

import employee.common.Fmt;
import employee.common.LineItemModel;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * One sales order (the PARENT record) with its line items (the "many" side):
 *   tblsales_order (1) --< tblsales_order_item (many)
 */
public class SalesOrderModel {
    private final int id;
    private final String orderNo;
    private final String customerCode;
    private final String customerName;
    private final String paymentMode; // Cash, Credit, Bank Transfer
    private final int employeeId;
    private final String employeeName;
    private final LocalDate orderDate;
    private final LocalDate requiredDate;
    private final String status;
    private final BigDecimal totalAmount;
    private List<LineItemModel> items = new ArrayList<>();

    public SalesOrderModel(int id, String orderNo, String customerCode, String customerName, String paymentMode,
                           int employeeId, String employeeName, LocalDate orderDate, LocalDate requiredDate,
                           String status, BigDecimal totalAmount) {
        this.id = id;
        this.orderNo = orderNo;
        this.customerCode = customerCode;
        this.customerName = customerName;
        this.paymentMode = paymentMode;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.orderDate = orderDate;
        this.requiredDate = requiredDate;
        this.status = status;
        this.totalAmount = totalAmount;
    }

    public int getId() { return id; }
    public String getOrderNo() { return orderNo; }
    public String getCustomerCode() { return customerCode; }
    public String getCustomerName() { return customerName; }
    public String getPaymentMode() { return paymentMode; }
    public boolean isCredit() { return "Credit".equals(paymentMode); }
    public int getEmployeeId() { return employeeId; }
    public String getEmployeeName() { return employeeName; }
    public LocalDate getOrderDate() { return orderDate; }
    public LocalDate getRequiredDate() { return requiredDate; }
    public String getStatus() { return status; }
    public BigDecimal getTotalAmount() { return totalAmount; }

    public List<LineItemModel> getItems() { return items; }
    public void setItems(List<LineItemModel> items) { this.items = new ArrayList<>(items); }

    /** Sum of the line totals. */
    public BigDecimal computeTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (LineItemModel i : items) total = total.add(i.getLineTotal());
        return total;
    }

    /** Label used when another module picks this order from a combo box. */
    public String toLabel() {
        return orderNo + " - " + customerName + " (" + paymentMode + ", " + Fmt.money(totalAmount) + ")";
    }
}
