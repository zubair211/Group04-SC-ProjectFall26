import javax.swing.SwingUtilities;
import java.sql.*;

public class Main {
    public static void main(String[] args) {
        try (Connection c = DB.getConnection()) {
            System.out.println("Connected!");
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}