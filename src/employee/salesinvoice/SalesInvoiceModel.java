package employee.salesinvoice;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SalesInvoiceModel {
    private final int id;
    private final String invoiceNo;
    private final int orderId;
    private final String orderNo;
    private final String customerCode;
    private final String customerName;
    private final String paymentMode;
    private final LocalDate invoiceDate;
    private final int termsDays;
    private final LocalDate dueDate;
    private final BigDecimal subtotal;
    private final BigDecimal vatAmount;
    private final BigDecimal totalAmount;
    private final BigDecimal amountPaid;
    private final String status;
    private final int employeeId;
    private final String employeeName;
    private final String remarks;

    public SalesInvoiceModel(int id, String invoiceNo, int orderId, String orderNo, String customerCode,
                             String customerName, String paymentMode, LocalDate invoiceDate, int termsDays,
                             LocalDate dueDate, BigDecimal subtotal, BigDecimal vatAmount, BigDecimal totalAmount,
                             BigDecimal amountPaid, String status, int employeeId, String employeeName,
                             String remarks) {
        this.id = id;
        this.invoiceNo = invoiceNo;
        this.orderId = orderId;
        this.orderNo = orderNo;
        this.customerCode = customerCode;
        this.customerName = customerName;
        this.paymentMode = paymentMode;
        this.invoiceDate = invoiceDate;
        this.termsDays = termsDays;
        this.dueDate = dueDate;
        this.subtotal = subtotal;
        this.vatAmount = vatAmount;
        this.totalAmount = totalAmount;
        this.amountPaid = amountPaid == null ? BigDecimal.ZERO : amountPaid;
        this.status = status;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.remarks = remarks;
    }

    public int getId() { return id; }
    public String getInvoiceNo() { return invoiceNo; }
    public int getOrderId() { return orderId; }
    public String getOrderNo() { return orderNo; }
    public String getCustomerCode() { return customerCode; }
    public String getCustomerName() { return customerName; }
    public String getPaymentMode() { return paymentMode; }
    public LocalDate getInvoiceDate() { return invoiceDate; }
    public int getTermsDays() { return termsDays; }
    public LocalDate getDueDate() { return dueDate; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getVatAmount() { return vatAmount; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public BigDecimal getAmountPaid() { return amountPaid; }
    public String getStatus() { return status; }
    public int getEmployeeId() { return employeeId; }
    public String getEmployeeName() { return employeeName; }
    public String getRemarks() { return remarks; }

    public BigDecimal getBalance() {
        return "Void".equals(status) ? BigDecimal.ZERO : totalAmount.subtract(amountPaid);
    }

    public boolean isOverdue(LocalDate today) {
        return ("Unpaid".equals(status) || "Partially Paid".equals(status)) && dueDate.isBefore(today);
    }

    public String displayStatus(LocalDate today) {
        return isOverdue(today) ? status + " (overdue)" : status;
    }
}
