package employee.salesreport;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class SalesReportModel {
    private final String title;
    private final String[] columns;
    private final List<Object[]> rows;
    private final String footer;

    private BigDecimal totalSales = BigDecimal.ZERO;
    private int invoiceCount;
    private BigDecimal collected = BigDecimal.ZERO;
    private BigDecimal unpaidBalance = BigDecimal.ZERO;

    public SalesReportModel(String title, String[] columns, List<Object[]> rows, String footer) {
        this.title = title;
        this.columns = columns;
        this.rows = new ArrayList<>(rows);
        this.footer = footer;
    }

    public String getTitle() { return title; }
    public String[] getColumns() { return columns; }
    public List<Object[]> getRows() { return rows; }
    public String getFooter() { return footer; }

    public BigDecimal getTotalSales() { return totalSales; }
    public int getInvoiceCount() { return invoiceCount; }
    public BigDecimal getCollected() { return collected; }
    public BigDecimal getUnpaidBalance() { return unpaidBalance; }

    public void setSummary(BigDecimal totalSales, int invoiceCount, BigDecimal collected, BigDecimal unpaidBalance) {
        this.totalSales = totalSales;
        this.invoiceCount = invoiceCount;
        this.collected = collected;
        this.unpaidBalance = unpaidBalance;
    }
}
