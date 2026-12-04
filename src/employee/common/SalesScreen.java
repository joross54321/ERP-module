package employee.common;

import java.awt.Component;
import java.util.function.Consumer;
import javax.swing.JOptionPane;

public interface SalesScreen {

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
