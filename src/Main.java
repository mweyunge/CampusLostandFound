import data.LostFoundData;
import view.MainFrame;

import javax.swing.*;

/**
 * Titik awal aplikasi Campus Lost & Found UNS.
 * Data disimpan di file items.csv (dibuat otomatis di folder project).
 */
public class Main {
    public static void main(String[] args) {
        // Tampilan "Metal" dipakai supaya warna tombol sama di macOS & Windows
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) { }

        SwingUtilities.invokeLater(() -> {
            LostFoundData data = new LostFoundData("items.csv");
            new MainFrame(data).setVisible(true);
        });
    }
}
