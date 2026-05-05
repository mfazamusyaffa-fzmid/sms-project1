import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.SwingUtilities;

public class MainGUI {

    public static void main(String[] args) {

        try {
            FlatLightLaf.setup();
        } catch (Exception e) {
            System.out.println("FlatLaf gagal: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> {
            new LoginFrame();
        });
    }
}