package employee.common;

public final class Session {

    private static Option user;

    private Session() { }

    public static void login(Option employee) { user = employee; }
    public static void logout() { user = null; }

    public static Option getUser() { return user; }

    public static int getEmployeeId() { return user == null ? 0 : user.getId(); }
    public static String getEmployeeName() { return user == null ? "" : user.getLabel(); }
}
