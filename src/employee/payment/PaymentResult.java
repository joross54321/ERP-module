package employee.payment;

import java.math.BigDecimal;

public class PaymentResult {
    private final int id;
    private final BigDecimal change;

    public PaymentResult(int id, BigDecimal change) {
        this.id = id;
        this.change = change == null ? BigDecimal.ZERO : change;
    }

    public int getId() { return id; }

    public BigDecimal getChange() { return change; }
}
