package sinarmartpos;

import gui.MainFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Titik masuk aplikasi kasir SinarMart POS.
 */
public class SinarMartPOS {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            // Tetap jalankan aplikasi dengan look and feel bawaan.
        }

        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
