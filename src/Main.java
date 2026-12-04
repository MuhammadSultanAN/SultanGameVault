import controller.GameController;
import view.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Entry point GameVault. Jalankan dari folder utama proyek agar data/games.csv terbaca.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame.applyGlobalTheme();

            Path dataFile = Paths.get("data", "games.csv");
            GameController controller = new GameController(dataFile);

            try {
                List<String> warnings = controller.loadData();
                if (!warnings.isEmpty()) {
                    JOptionPane.showMessageDialog(null,
                            "Beberapa data CSV dilewati:\n- " + String.join("\n- ", warnings),
                            "Peringatan Data", JOptionPane.WARNING_MESSAGE);
                }
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null,
                        "Gagal membaca " + dataFile + ":\n" + e.getMessage()
                                + "\n\nAplikasi dibuka dengan koleksi kosong.",
                        "Kesalahan File", JOptionPane.ERROR_MESSAGE);
            }

            new MainFrame(controller).setVisible(true);
        });
    }
}
