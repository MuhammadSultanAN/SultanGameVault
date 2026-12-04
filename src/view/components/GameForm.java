package view.components;

import controller.GameController;
import model.Game;
import view.theme.Theme;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;

public class GameForm extends JPanel {
    private static final String SELECT_GENRE = "Select genre";
    private static final String SELECT_PLATFORM = "Select platform";
    private static final String SELECT_STATUS = "Select status";

    private final JTextField idField = new JTextField();
    private final JTextField titleField = new JTextField();
    private final JComboBox<String> genreBox = new JComboBox<>(Theme.withFirst(SELECT_GENRE, GameController.GENRES));
    private final JComboBox<String> platformBox = new JComboBox<>(Theme.withFirst(SELECT_PLATFORM, GameController.PLATFORMS));
    private final JTextField yearField = new JTextField();
    private final JTextField ratingField = new JTextField();
    private final JComboBox<String> statusBox = new JComboBox<>(Theme.withFirst(SELECT_STATUS, GameController.STATUSES));
    private final JTextField portraitField = new JTextField();
    private final JTextField bannerField = new JTextField();

    private final JButton portraitButton = new JButton("↑  Upload Portrait Cover");
    private final JButton bannerButton = new JButton("↑  Upload Landscape Banner");

    public GameForm() {
        setOpaque(false);
        setLayout(new GridBagLayout());

        Theme.styleField(idField);
        Theme.styleField(titleField);
        Theme.styleField(yearField);
        Theme.styleField(ratingField);
        Theme.styleCombo(genreBox);
        Theme.styleCombo(platformBox);
        Theme.styleCombo(statusBox);
        styleUploadButton(portraitButton);
        styleUploadButton(bannerButton);

        setIdEditable(true);
        idField.setToolTipText("ID dibuat otomatis oleh sistem");
        yearField.setToolTipText("Contoh: 2022");
        ratingField.setToolTipText("0 sampai 10, contoh: 8.5");

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTH;

        int row = 0;
        row = addRow(c, row, "ID", idField);
        row = addRow(c, row, "Title", titleField);
        row = addRow(c, row, "Genre", genreBox);
        row = addRow(c, row, "Platform", platformBox);
        row = addPair(c, row, "Release Year", yearField, "Rating (0-10)", ratingField);
        row = addRow(c, row, "Status", statusBox);

        row = addRow(c, row, "Portrait Cover (2:3)", portraitField);
        c.gridy = row++;
        c.insets = new Insets(5, 0, 0, 0);
        add(portraitButton, c);

        row = addRow(c, row, "Landscape Banner (19:6 / 32:10)", bannerField);
        c.gridy = row++;
        c.insets = new Insets(5, 0, 0, 0);
        add(bannerButton, c);

        portraitField.setEditable(false);
        bannerField.setEditable(false);

        portraitButton.addActionListener(e -> chooseImage(portraitField, "portrait"));
        bannerButton.addActionListener(e -> chooseImage(bannerField, "banner"));

        c.gridy = row;
        c.weighty = 1;
        add(Box.createVerticalGlue(), c);
    }

    private void styleUploadButton(JButton button) {
        button.setFont(Theme.font(Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(0x74343D));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(100, 38));
        button.setMinimumSize(new Dimension(100, 38));
        button.setBorder(new EmptyBorder(9, 12, 9, 12));

        button.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { button.setBackground(new Color(0x98434E)); }
            @Override public void mouseExited(MouseEvent e) { button.setBackground(new Color(0x74343D)); }
        });
    }

    private int addRow(GridBagConstraints c, int row, String text, JComponent field) {
        c.weighty = 0;
        c.gridy = row;
        c.insets = new Insets(row == 0 ? 0 : 10, 0, 4, 0);
        add(Theme.label(text, Theme.TEXT2, 12, Font.BOLD), c);

        c.gridy = row + 1;
        c.insets = new Insets(0, 0, 0, 0);
        field.setPreferredSize(new Dimension(10, 36));
        add(field, c);
        return row + 2;
    }

    private int addPair(GridBagConstraints c, int row, String text1, JComponent f1, String text2, JComponent f2) {
        JPanel pair = new JPanel(new GridLayout(1, 2, 10, 0));
        pair.setOpaque(false);

        for (Object[] item : new Object[][]{{text1, f1}, {text2, f2}}) {
            JPanel cell = new JPanel(new BorderLayout(0, 4));
            cell.setOpaque(false);
            JComponent field = (JComponent) item[1];
            field.setPreferredSize(new Dimension(10, 36));
            cell.add(Theme.label((String) item[0], Theme.TEXT2, 12, Font.BOLD), BorderLayout.NORTH);
            cell.add(field, BorderLayout.CENTER);
            pair.add(cell);
        }

        c.weighty = 0;
        c.gridy = row;
        c.insets = new Insets(10, 0, 0, 0);
        add(pair, c);
        return row + 1;
    }

    public String getIdText() { return idField.getText().trim(); }
    public void setIdText(String id) { idField.setText(id); }

    public Game buildGame(GameController controller) {
        Game game = controller.buildGame(
            idField.getText(),
            titleField.getText(),
            comboValue(genreBox),
            comboValue(platformBox),
            yearField.getText(),
            ratingField.getText(),
            comboValue(statusBox)
        );
        game.setPortraitPath(portraitField.getText().trim());
        game.setBannerPath(bannerField.getText().trim());
        return game;
    }

    public void fill(Game g) {
        idField.setText(g.getId());
        setIdEditable(false);
        titleField.setText(g.getTitle());
        genreBox.setSelectedItem(g.getGenre());
        platformBox.setSelectedItem(g.getPlatform());
        yearField.setText(String.valueOf(g.getReleaseYear()));
        ratingField.setText(Theme.formatRating(g.getRating()));
        statusBox.setSelectedItem(g.getStatus());
        portraitField.setText(g.getPortraitPath());
        bannerField.setText(g.getBannerPath());
    }

    public void reset(String suggestedId) {
        idField.setText(suggestedId);
        setIdEditable(true);
        titleField.setText("");
        genreBox.setSelectedIndex(0);
        platformBox.setSelectedIndex(0);
        yearField.setText("");
        ratingField.setText("");
        statusBox.setSelectedIndex(0);
        portraitField.setText("");
        bannerField.setText("");
    }

    private void setIdEditable(boolean isNewMode) {
        idField.setEditable(false);
        idField.setFocusable(false);
        idField.setBackground(isNewMode ? new Color(0x3D181E) : new Color(0x2A1014));
        idField.setForeground(Theme.TEXT2);
    }

    private void chooseImage(JTextField target, String type) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(type.equals("portrait")
                ? "Pilih Portrait Cover (2:3)"
                : "Pilih Landscape Banner (19:6 / 32:10)");
        chooser.setFileFilter(new FileNameExtensionFilter("Image Files (*.png, *.jpg, *.jpeg)", "png", "jpg", "jpeg"));

        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File selected = chooser.getSelectedFile();
        try {
            BufferedImage image = ImageIO.read(selected);
            if (image == null) {
                JOptionPane.showMessageDialog(this, "File gambar tidak valid.");
                return;
            }

            double actualRatio = (double) image.getWidth() / image.getHeight();
            double targetRatio = type.equals("portrait") ? 2.0 / 3.0 : 19.0 / 6.0;
            double difference = Math.abs(actualRatio - targetRatio) / targetRatio;

            if (difference > 0.10) {
                int answer = JOptionPane.showConfirmDialog(
                    this,
                    "Rasio gambar tidak sesuai rekomendasi.\n\n"
                    + "Rasio gambar: " + String.format("%.2f", actualRatio)
                    + "\nRasio rekomendasi: " + (type.equals("portrait") ? "2:3" : "19:6")
                    + "\n\nTetap gunakan gambar ini?",
                    "Rasio Gambar",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
                );
                if (answer != JOptionPane.YES_OPTION) return;
            }

            String folder = type.equals("portrait") ? "data/assets/covers/portrait" : "data/assets/covers/banner";
            Path directory = Paths.get(folder);
            Files.createDirectories(directory);

            String extension = selected.getName().substring(selected.getName().lastIndexOf(".")).toLowerCase(Locale.ROOT);
            String newName = UUID.randomUUID() + extension;
            Path destination = directory.resolve(newName);

            Files.copy(selected.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
            target.setText(folder.replace("\\", "/") + "/" + newName);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengunggah gambar: " + ex.getMessage(), "Upload Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String comboValue(JComboBox<String> box) {
        return box.getSelectedIndex() <= 0 ? "" : (String) box.getSelectedItem();
    }
}