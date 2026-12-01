package employee.common;

import java.awt.Component;
import java.util.function.Consumer;
import javax.swing.JOptionPane;

/**
 * What every sales screen (JFrame Form) offers its controller besides its own fields:
 * the sidebar menu, Logout and the message boxes.
 */
public interface SalesScreen {

    /** Clicking another sidebar item passes its name (e.g. "Sales Orders") to the listener. */
    void addNavigationListener(Consumer<String> listener);

    void addLogoutListener(Runnable r);

    default void showMessage(String msg) {
        JOptionPane.showMessageDialog((Component) this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    default void showWarning(String msg) {
        JOptionPane.showMessageDialog((Component) this, msg, "Validation", JOptionPane.WARNING_MESSAGE);
    }

    default void showError(String msg) {
        JOptionPane.showMessageDialog((Component) this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    default boolean confirm(String msg) {
        return JOptionPane.showConfirmDialog((Component) this, msg, "Confirm", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }
}
