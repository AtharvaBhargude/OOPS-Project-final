import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DBHelper db = new DBHelper();
            LoginFrame lf = new LoginFrame(db);
            lf.setVisible(true);
        });
    }
}
