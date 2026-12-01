package employee.employees;

// --- Data Objects (You can append more data models inside this package space) ---
class EmployeeModel {
    private String username;
    private String password;

    public EmployeeModel(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
}