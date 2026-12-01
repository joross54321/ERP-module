package employee.common;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * One line item (the CHILD record) of a sales order:
 *   tblsales_order     (1) --< tblsales_order_item     (many)
 * Line Total = Quantity x Unit Price less Discount %.
 */
public class LineItemModel {
    private final String productCode;
    private final String productName;
    private final String unit;
    private final int quantity;
    private final BigDecimal unitPrice;
    private final BigDecimal discountPct;
    private final BigDecimal lineTotal;

    public LineItemModel(String productCode, String productName, String unit,
                         int quantity, BigDecimal unitPrice, BigDecimal discountPct) {
        this.productCode = productCode;
        this.productName = productName;
        this.unit = unit;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.discountPct = discountPct;
        this.lineTotal = computeLineTotal(quantity, unitPrice, discountPct);
    }

    public static BigDecimal computeLineTotal(int quantity, BigDecimal unitPrice, BigDecimal discountPct) {
        BigDecimal gross = unitPrice.multiply(BigDecimal.valueOf(quantity));
        BigDecimal factor = BigDecimal.valueOf(100).subtract(discountPct).divide(BigDecimal.valueOf(100));
        return gross.multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }

    public String getProductCode() { return productCode; }
    public String getProductName() { return productName; }
    public String getUnit() { return unit; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public BigDecimal getDiscountPct() { return discountPct; }
    public BigDecimal getLineTotal() { return lineTotal; }
}
