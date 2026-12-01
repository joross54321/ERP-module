package employee.salesreport;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** One generated report: its title, column names, rows and a totals line, plus the summary figures. */
public class SalesReportModel {
    private final String title;
    private final String[] columns;
    private final List<Object[]> rows;
    private final String footer;

    // Summary for the period (shown in the four boxes)
    private BigDecimal totalSales = BigDecimal.ZERO;   // invoiced, VAT included
    private int invoiceCount;
    private BigDecimal collected = BigDecimal.ZERO;    // payments received in the period
    private BigDecimal unpaidBalance = BigDecimal.ZERO; // still owed on the period's invoices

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
