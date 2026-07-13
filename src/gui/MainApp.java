package gui;

import javax.swing.SwingUtilities;
import utils.UIHelper;

public class MainApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UIHelper.applyGlobalStyle();
            new LoginUI().setVisible(true);
        });
    }
}
