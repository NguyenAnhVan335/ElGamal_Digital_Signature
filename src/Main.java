import controller.ElGamalController;
import model.ElGamalModel;
import view.ElGamalView;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.FlatDarkLaf;

public class Main {
    public static void main(String[] args) {
     /*   // FlatLaf
        try {
            //UIManager.setLookAndFeel(new FlatLightLaf());

            // (Dark Mode)
             UIManager.setLookAndFeel(new FlatDarkLaf());

        } catch (Exception ex) {
            System.err.println("Không thể khởi tạo FlatLaf. Sẽ dùng giao diện mặc định.");
        }
*/
        // Khởi chạy chương trình
        SwingUtilities.invokeLater(() -> {
            ElGamalModel model = new ElGamalModel();
            ElGamalView view = new ElGamalView();
            new ElGamalController(model, view);

            view.setVisible(true);
        });
    }
}