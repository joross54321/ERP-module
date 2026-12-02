package employee.payment;

import java.math.BigDecimal;

/**
 * Result of posting a payment: the new payment id and the change to give back
 * when the customer paid more than the invoice balance.
 */
public class PaymentResult {
    private final int id;
    private final BigDecimal change;

    public PaymentResult(int id, BigDecimal change) {
        this.id = id;
        this.change = change == null ? BigDecimal.ZERO : change;
    }

    public int getId() { return id; }

    /** Amount above the invoice balance; given back to the customer as change. */
    public BigDecimal getChange() { return change; }
}
