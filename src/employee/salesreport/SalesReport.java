package employee.salesreport;

import employee.common.Fmt;
import employee.common.SalesNavigator;

import com.zaxxer.hikari.HikariDataSource;
import java.time.LocalDate;

/**
 * SalesReport - the Main Controller Class of the Sales Reports screen.
 *
 *   SalesReportScreen (UI) -> SalesReport (controller) -> SalesReportService -> SalesReportDao -> Database
 */
public class SalesReport {

    private final SalesReportScreen view;
    private final SalesReportService service;

    public SalesReport(SalesReportScreen view, HikariDataSource ds) {
        this.view = view;
        this.service = new SalesReportService(new SalesReportDao(ds));

        view.setReportTypes(SalesReportService.TYPES);
        view.setPeriod(service.defaultFrom(), service.defaultTo());

        view.addGenerateListener(e -> generate());
        view.addReportPickedListener(e -> generate());
        view.addPrintListener(e -> view.printReport());
        SalesNavigator.wire(view, ds);

        generate(); // this month's daily sales on opening
    }

    private void generate() {
        try {
            LocalDate from = Fmt.parseDate(view.getFromText(), "Date From");
            LocalDate to = Fmt.parseDate(view.getToText(), "Date To");
            view.showReport(service.generate(view.getReportType(), from, to));
        } catch (IllegalArgumentException ex) {
            view.showWarning(ex.getMessage());
        } catch (IllegalStateException ex) {
            view.showError(ex.getMessage());
        }
    }
}
