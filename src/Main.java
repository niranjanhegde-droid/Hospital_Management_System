import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import ui.AppWindow;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            AppWindow appWindow = AppWindow.getInstance();
            appWindow.showLogin();
            appWindow.setVisible(true);
            appWindow.setExtendedState(JFrame.MAXIMIZED_BOTH);

        });

    }

}
