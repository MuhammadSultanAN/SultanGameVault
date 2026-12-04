package view;

import controller.GameController;
import controller.GameController.ImportSummary;
import view.components.NavButton;
import view.components.RoundedButton;
import view.pages.AddGamePage;
import view.pages.DashboardPage;
import view.pages.MyGamesPage;
import view.theme.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

/**
 * Kerangka utama GameVault: sidebar dan navigasi antar-halaman.
 */
public class MainFrame extends JFrame {

    private static final String PAGE_DASHBOARD = "dashboard";
    private static final String PAGE_GAMES = "games";
    private static final String PAGE_ADD = "add";

    private final GameController controller;

    private final CardLayout cards = new CardLayout();
    private final JPanel pages = new JPanel(cards);
    private NavButton navDashboard, navGames, navAdd;

    private final DashboardPage dashboardPage;
    private final MyGamesPage myGamesPage;
    private final AddGamePage addGamePage;

    public MainFrame(GameController controller) {
        super("GameVault — Game Collection Manager");
        this.controller = controller;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1440, 900);
        setMinimumSize(new Dimension(1120, 720));
        setLocationRelativeTo(null);

        dashboardPage = new DashboardPage(controller, this::showPage);
        myGamesPage = new MyGamesPage(controller, this::refreshAll);
        addGamePage = new AddGamePage(controller, () -> {
            myGamesPage.resetFormId();
            refreshAll();
        });

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        root.add(buildSidebar(), BorderLayout.WEST);

        pages.setBackground(Theme.BG);
        pages.add(dashboardPage, PAGE_DASHBOARD);
        pages.add(myGamesPage, PAGE_GAMES);
        pages.add(addGamePage, PAGE_ADD);
        root.add(pages, BorderLayout.CENTER);
        setContentPane(root);

        refreshAll();
        showPage(PAGE_DASHBOARD);
    }

    /** Mengatur warna dialog (JOptionPane, JFileChooser) agar sesuai tema gelap. */
    public static void applyGlobalTheme() {
        Theme.applyGlobalTheme();
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(Theme.PANEL);
        side.setPreferredSize(new Dimension(82, 0));
        side.setBorder(new EmptyBorder(22, 10, 20, 10));

        JLabel logo = new JLabel("GV");
        logo.setFont(Theme.font(Font.BOLD, 25));
        logo.setForeground(Theme.ACCENT_HOVER);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        logo.setHorizontalAlignment(SwingConstants.CENTER);

        side.add(logo);
        side.add(Box.createVerticalStrut(42));

        navDashboard = new NavButton("home");
        navGames = new NavButton("games");
        navAdd = new NavButton("add");

        navDashboard.setToolTipText("Dashboard");
        navGames.setToolTipText("My Games");
        navAdd.setToolTipText("Add Game");

        navDashboard.addActionListener(e -> showPage(PAGE_DASHBOARD));
        navGames.addActionListener(e -> showPage(PAGE_GAMES));
        navAdd.addActionListener(e -> showPage(PAGE_ADD));

        for (NavButton b : new NavButton[]{navDashboard, navGames, navAdd}) {
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
            b.setMaximumSize(new Dimension(58, 52));
            b.setPreferredSize(new Dimension(58, 52));
            side.add(b);
            side.add(Box.createVerticalStrut(13));
        }

        side.add(Box.createVerticalGlue());

        NavButton btnImport = new NavButton("import");
        btnImport.setToolTipText("Import CSV — Masukkan data game dari file CSV");
        btnImport.addActionListener(e -> importCsv());
        btnImport.setAlignmentX(Component.CENTER_ALIGNMENT);

        NavButton btnExport = new NavButton("export");
        btnExport.setToolTipText("Export CSV — Simpan koleksi game ke file CSV");
        btnExport.addActionListener(e -> exportCsv());
        btnExport.setAlignmentX(Component.CENTER_ALIGNMENT);

        side.add(btnImport);
        side.add(Box.createVerticalStrut(10));
        side.add(btnExport);

        return side;
    }

     
    private void showPage(String name) {
        navDashboard.setActive(PAGE_DASHBOARD.equals(name));
        navGames.setActive(PAGE_GAMES.equals(name));
        navAdd.setActive(PAGE_ADD.equals(name));

        if (PAGE_DASHBOARD.equals(name)) {
            dashboardPage.refresh();
        } else if (PAGE_ADD.equals(name)) {
            addGamePage.prepareNextId();
        }
        cards.show(pages, name);
    }

    private void refreshAll() {
        dashboardPage.refresh();
        myGamesPage.refresh();
    }

    // =====================================================================
    // IMPORT / EXPORT CSV
    // =====================================================================

    private void importCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Import CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV files (*.csv)", "csv"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        Path file = chooser.getSelectedFile().toPath();
        try {
            ImportSummary s = controller.importFrom(file);
            refreshAll();

            StringBuilder msg = new StringBuilder();
            msg.append("Import selesai.\n\n")
               .append("Ditambahkan : ").append(s.getAdded()).append(" game\n")
               .append("ID sudah ada (dilewati) : ").append(s.getDuplicates()).append("\n")
               .append("Baris tidak valid (dilewati) : ").append(s.getInvalid());

            if (!s.getMessages().isEmpty()) {
                msg.append("\n\nDetail:");
                int shown = 0;
                for (String m : s.getMessages()) {
                    if (shown++ >= 5) {
                        msg.append("\n- ...dan lainnya");
                        break;
                    }
                    msg.append("\n- ").append(m);
                }
            }

            JOptionPane.showMessageDialog(this, msg.toString(), "Hasil Import",
                    s.getInvalid() > 0 ? JOptionPane.WARNING_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "File tidak dapat dibaca:\n" + e.getMessage(),
                    "Import gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV files (*.csv)", "csv"));
        chooser.setSelectedFile(new File("gamevault_export.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File selected = chooser.getSelectedFile();
        if (!selected.getName().toLowerCase().endsWith(".csv")) {
            selected = new File(selected.getParentFile(), selected.getName() + ".csv");
        }
        if (selected.exists()) {
            int answer = JOptionPane.showConfirmDialog(this,
                    "File \"" + selected.getName() + "\" sudah ada. Timpa file ini?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer != JOptionPane.YES_OPTION) return;
        }
        try {
            controller.exportTo(selected.toPath());
            JOptionPane.showMessageDialog(this, "Koleksi berhasil diekspor ke:\n" + selected.getAbsolutePath(),
                    "GameVault", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "File tidak dapat ditulis:\n" + e.getMessage(),
                    "Export gagal", JOptionPane.ERROR_MESSAGE);
        }
    }
}