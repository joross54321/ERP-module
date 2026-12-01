package employee.salesreport;

import employee.common.Fmt;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Service layer for Sales Reports: picks the report, checks the period, formats the rows and totals.
 *
 *   SalesReportScreen (UI) -> SalesReport (controller) -> SalesReportService -> SalesReportDao -> Database
 *
 * Reads what the other sub-modules recorded: Sales Invoices (sales) and Payments (collections).
 */
public class SalesReportService {

    public static final String DAILY = "Daily Sales";
    public static final String MONTHLY = "Monthly Sales";
    public static final String BY_CUSTOMER = "Sales by Customer";
    public static final String BY_PRODUCT = "Sales by Product";
    public static final String BY_MODE = "Collections by Payment Type";
    public static final List<String> TYPES = Arrays.asList(DAILY, MONTHLY, BY_CUSTOMER, BY_PRODUCT, BY_MODE);

    // Business rule: a report covers at most about two years
    public static final int MAX_PERIOD_DAYS = 731;

    private final SalesReportDao dao;

    public SalesReportService(SalesReportDao dao) {
        this.dao = dao;
    }

    /** Default period: the first day of this month until today. */
    public LocalDate defaultFrom() { return LocalDate.now().withDayOfMonth(1); }
    public LocalDate defaultTo() { return LocalDate.now(); }

    public SalesReportModel generate(String type, LocalDate from, LocalDate to) {
        if (type == null || !TYPES.contains(type)) throw new IllegalArgumentException("Select a report.");
        if (to.isBefore(from)) throw new IllegalArgumentException("Date To cannot be before Date From.");
        if (from.plusDays(MAX_PERIOD_DAYS).isBefore(to)) {
            throw new IllegalArgumentException("The period can be at most 2 years.");
        }
        String period = from + " to " + to;
        SalesReportModel report;
        switch (type) {
            case DAILY:
            case MONTHLY: {
                List<Object[]> raw = DAILY.equals(type) ? dao.dailySales(from, to) : dao.monthlySales(from, to);
                BigDecimal[] t = new BigDecimal[3];
                Arrays.fill(t, BigDecimal.ZERO);
                long invoices = 0;
                List<Object[]> rows = new ArrayList<>();
                for (Object[] r : raw) {
                    invoices += num(r[1]).longValue();
                    for (int i = 0; i < 3; i++) t[i] = t[i].add(money(r[i + 2]));
                    rows.add(new Object[]{String.valueOf(r[0]), num(r[1]).longValue(),
                            Fmt.money(money(r[2])), Fmt.money(money(r[3])), Fmt.money(money(r[4]))});
                }
                report = new SalesReportModel(type + "  (" + period + ")",
                        new String[]{DAILY.equals(type) ? "Date" : "Month", "Invoices", "Subtotal", "VAT", "Total Sales"}, rows,
                        "Totals: " + invoices + " invoice(s)  |  Subtotal " + Fmt.money(t[0]) + "  |  VAT " + Fmt.money(t[1])
                                + "  |  Total Sales " + Fmt.money(t[2]));
                break;
            }
            case BY_CUSTOMER: {
                BigDecimal sales = BigDecimal.ZERO, paid = BigDecimal.ZERO, balance = BigDecimal.ZERO;
                List<Object[]> rows = new ArrayList<>();
                for (Object[] r : dao.salesByCustomer(from, to)) {
                    sales = sales.add(money(r[3]));
                    paid = paid.add(money(r[4]));
                    balance = balance.add(money(r[5]));
                    rows.add(new Object[]{r[0], r[1], num(r[2]).longValue(),
                            Fmt.money(money(r[3])), Fmt.money(money(r[4])), Fmt.money(money(r[5]))});
                }
                report = new SalesReportModel(type + "  (" + period + ")",
                        new String[]{"Customer Code", "Customer", "Invoices", "Total Sales", "Paid", "Balance"}, rows,
                        rows.size() + " customer(s)  |  Sales " + Fmt.money(sales) + "  |  Paid " + Fmt.money(paid)
                                + "  |  Balance " + Fmt.money(balance));
                break;
            }
            case BY_PRODUCT: {
                BigDecimal sales = BigDecimal.ZERO;
                List<Object[]> rows = new ArrayList<>();
                for (Object[] r : dao.salesByProduct(from, to)) {
                    sales = sales.add(money(r[4]));
                    rows.add(new Object[]{r[0], r[1], r[2], num(r[3]).longValue(), Fmt.money(money(r[4]))});
                }
                report = new SalesReportModel(type + "  (" + period + ")",
                        new String[]{"Code", "Product", "Unit", "Qty Sold", "Sales (VAT-excl.)"}, rows,
                        rows.size() + " product(s) sold  |  Sales before VAT " + Fmt.money(sales));
                break;
            }
            default: {
                BigDecimal total = BigDecimal.ZERO;
                long count = 0;
                List<Object[]> rows = new ArrayList<>();
                for (Object[] r : dao.collectionsByMode(from, to)) {
                    total = total.add(money(r[2]));
                    count += num(r[1]).longValue();
                    rows.add(new Object[]{r[0], num(r[1]).longValue(), Fmt.money(money(r[2]))});
                }
                report = new SalesReportModel(type + "  (" + period + ")",
                        new String[]{"Payment Type", "No. of Payments", "Amount Collected"}, rows,
                        "Total Collected: " + Fmt.money(total) + " from " + count + " payment(s)");
            }
        }
        Object[] s = dao.summary(from, to);
        report.setSummary(money(s[0]), (Integer) s[1], money(s[2]), money(s[3]));
        return report;
    }

    private static Number num(Object o) {
        return o instanceof Number ? (Number) o : 0;
    }

    private static BigDecimal money(Object o) {
        if (o instanceof BigDecimal) return (BigDecimal) o;
        if (o instanceof Number) return BigDecimal.valueOf(((Number) o).doubleValue());
        return BigDecimal.ZERO;
    }
}
