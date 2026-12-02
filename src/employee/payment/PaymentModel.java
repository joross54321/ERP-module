package employee.payment;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * One customer payment (official receipt) against a sales invoice (tblsales_payment).
 *   tblsales_invoice (1) --< tblsales_payment (many)   an invoice can be paid in parts
 */
public class PaymentModel {
    private final int id;
    private final String paymentNo;
    private final int invoiceId;
    private final String invoiceNo;
    private final String customerCode;
    private final String customerName;
    private final LocalDate paymentDate;
    private final String paymentMode;
    private final String referenceNo;
    private final BigDecimal amount;       // amount applied to the invoice (change is not stored)
    private final int employeeId;
    private final String employeeName;
    private final String status;
    private final String remarks;

    public PaymentModel(int id, String paymentNo, int invoiceId, String invoiceNo, String customerCode,
                        String customerName, LocalDate paymentDate, String paymentMode, String referenceNo,
                        BigDecimal amount, int employeeId, String employeeName,
                        String status, String remarks) {
        this.id = id;
        this.paymentNo = paymentNo;
        this.invoiceId = invoiceId;
        this.invoiceNo = invoiceNo;
        this.customerCode = customerCode;
        this.customerName = customerName;
        this.paymentDate = paymentDate;
        this.paymentMode = paymentMode;
        this.referenceNo = referenceNo;
        this.amount = amount;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.status = status;
        this.remarks = remarks;
    }

    public int getId() { return id; }
    public String getPaymentNo() { return paymentNo; }
    public int getInvoiceId() { return invoiceId; }
    public String getInvoiceNo() { return invoiceNo; }
    public String getCustomerCode() { return customerCode; }
    public String getCustomerName() { return customerName; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public String getPaymentMode() { return paymentMode; }
    public String getReferenceNo() { return referenceNo; }
    public BigDecimal getAmount() { return amount; }
    public int getEmployeeId() { return employeeId; }
    public String getEmployeeName() { return employeeName; }
    public String getStatus() { return status; }
    public String getRemarks() { return remarks; }
}
