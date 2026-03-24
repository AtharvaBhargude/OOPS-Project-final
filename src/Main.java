import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            DBHelper db = new DBHelper();
            LoginFrame lf = new LoginFrame(db);
            lf.setVisible(true);
        });
    }
}
