package employee.product;

import employee.common.Fmt;
import java.math.BigDecimal;

/** One product from the Product registry (tblproduct). */
public class ProductModel {
    private final int id;
    private final String productCode;
    private final String productName;
    private final String unit;
    private final BigDecimal unitPrice;
    private final int stockQty;

    public ProductModel(int id, String productCode, String productName, String unit,
                        BigDecimal unitPrice, int stockQty) {
        this.id = id;
        this.productCode = productCode;
        this.productName = productName;
        this.unit = unit;
        this.unitPrice = unitPrice;
        this.stockQty = stockQty;
    }

    public int getId() { return id; }
    public String getProductCode() { return productCode; }
    public String getProductName() { return productName; }
    public String getUnit() { return unit; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getStockQty() { return stockQty; }

    /** Shown in the product combo box. */
    @Override
    public String toString() {
        return productCode + " - " + productName + "  (" + Fmt.money(unitPrice) + " / " + unit + ", stock " + stockQty + ")";
    }
}
