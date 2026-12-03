package employee.employees;

import employee.common.Option;

import com.zaxxer.hikari.HikariDataSource;
import java.util.ArrayList;
import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EmployeeDao {
    private final HikariDataSource dataSource;

    public EmployeeDao(HikariDataSource dataSource) {
        this.dataSource = dataSource;
    }

    public boolean validateLogin(String username, String password) {
        return authenticate(username, password) != null;
    }

    /** Returns the logged-in employee, or null when the username/password is wrong. */
    public Option authenticate(String username, String password) {
        String query = "SELECT ID, EmployeeName FROM tblemployee WHERE Username = ? AND Password = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, username);
            stmt.setString(2, password);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("ID");
                    return new Option(id, String.valueOf(id), rs.getString("EmployeeName"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Database execution failure: " + e.getMessage());
        }
        return null;
    }

    /** Employee registry for the sales screens' "Prepared / Processed / Delivered by" pickers. */
    public List<Option> getAllEmployees() {
        List<Option> list = new ArrayList<>();
        String query = "SELECT ID, EmployeeName FROM tblemployee ORDER BY EmployeeName";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new Option(rs.getInt("ID"), String.valueOf(rs.getInt("ID")), rs.getString("EmployeeName")));
            }
        } catch (SQLException e) {
            System.err.println("Error loading employees: " + e.getMessage());
        }
        return list;
    }
}
