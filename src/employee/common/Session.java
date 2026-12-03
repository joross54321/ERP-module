package employee.common;

/**
 * The employee who is currently logged in. Sales screens use this to record
 * "Processed By" / "Received By" automatically instead of asking for input.
 */
public final class Session {

    private static Option user;

    private Session() { }

    public static void login(Option employee) { user = employee; }
    public static void logout() { user = null; }

    public static Option getUser() { return user; }

    public static int getEmployeeId() { return user == null ? 0 : user.getId(); }
    public static String getEmployeeName() { return user == null ? "" : user.getLabel(); }
}
