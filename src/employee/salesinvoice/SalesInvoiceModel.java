package employee.salesinvoice;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * One sales invoice for a Confirmed sales order (tblsales_invoice).
 *
 *   Total Amount      = Subtotal + 12% VAT
 *   Less: Advance     = the customer's excess payments deducted automatically (advanceApplied)
 *   Amount Due        = Total Amount - Advance
 *   Balance           = Amount Due - payments received (one invoice, many payments)
 */
public class SalesInvoiceModel {
    private final int id;
    private final String invoiceNo;
    private final int orderId;
    private final String orderNo;
    private final String customerCode;
    private final String customerName;
    private final String paymentMode;          // from the order: Cash, Credit, Bank Transfer
    private final LocalDate invoiceDate;
    private final int termsDays;
    private final LocalDate dueDate;
    private final BigDecimal subtotal;
    private final BigDecimal vatAmount;
    private final BigDecimal totalAmount;
    private final BigDecimal advanceApplied;
    private final BigDecimal amountPaid;       // Posted payments, not counting their excess
    private final String status;

    public SalesInvoiceModel(int id, String invoiceNo, int orderId, String orderNo, String customerCode,
                             String customerName, String paymentMode, LocalDate invoiceDate, int termsDays,
                             LocalDate dueDate, BigDecimal subtotal, BigDecimal vatAmount, BigDecimal totalAmount,
                             BigDecimal advanceApplied, BigDecimal amountPaid, String status) {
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
        this.advanceApplied = advanceApplied == null ? BigDecimal.ZERO : advanceApplied;
        this.amountPaid = amountPaid == null ? BigDecimal.ZERO : amountPaid;
        this.status = status;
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
    public BigDecimal getAdvanceApplied() { return advanceApplied; }
    public BigDecimal getAmountPaid() { return amountPaid; }
    public String getStatus() { return status; }

    /** Total less the customer's advance that was deducted. */
    public BigDecimal getAmountDue() {
        return totalAmount.subtract(advanceApplied);
    }

    /** What the customer still owes on this invoice. */
    public BigDecimal getBalance() {
        return "Void".equals(status) ? BigDecimal.ZERO : getAmountDue().subtract(amountPaid);
    }

    /** Unpaid or Partially Paid and past its due date. */
    public boolean isOverdue(LocalDate today) {
        return ("Unpaid".equals(status) || "Partially Paid".equals(status)) && dueDate.isBefore(today);
    }

    /** Status as shown on screen, e.g. "Unpaid (overdue)". */
    public String displayStatus(LocalDate today) {
        return isOverdue(today) ? status + " (overdue)" : status;
    }
}
