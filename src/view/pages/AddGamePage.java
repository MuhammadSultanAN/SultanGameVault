package view.pages;

import controller.GameController;
import model.Game;
import view.components.GameForm;
import view.components.RoundedButton;
import view.components.RoundedPanel;
import view.theme.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;

public class AddGamePage extends JPanel {

    private final GameController controller;
    private final Runnable onDataChanged;
    private final GameForm addForm = new GameForm();

    public AddGamePage(GameController controller, Runnable onDataChanged) {
        this.controller = controller;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(0, 20));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(30, 30, 30, 30));

        add(Theme.pageHeader("Add Game", "Tambahkan game baru ke koleksi"), BorderLayout.NORTH);

        JPanel holder = new JPanel(new BorderLayout(18, 0));
        holder.setOpaque(false);
        holder.add(buildFormCard(), BorderLayout.WEST);
        holder.add(buildTipsCard(), BorderLayout.CENTER);
        add(holder, BorderLayout.CENTER);

        addForm.reset(controller.generateNextId());
    }

    private JPanel buildFormCard() {
        RoundedPanel card = new RoundedPanel(Theme.PANEL, 22);
        card.setLayout(new BorderLayout(0, 18));
        card.setBorder(new EmptyBorder(28, 30, 28, 30));
        card.setPreferredSize(new Dimension(520, 0));
        card.add(Theme.label("New Game", Theme.TEXT, 18, Font.BOLD), BorderLayout.NORTH);

        JScrollPane addFormScroll = new JScrollPane(addForm);
        addFormScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        addFormScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        addFormScroll.setBorder(null);
        addFormScroll.setOpaque(false);
        addFormScroll.getViewport().setOpaque(false);
        addFormScroll.getViewport().setBackground(Theme.PANEL);
        addFormScroll.getVerticalScrollBar().setUnitIncrement(16);
        card.add(addFormScroll, BorderLayout.CENTER);

        RoundedButton save = Theme.primaryButton("Save Game");
        RoundedButton clear = Theme.secondaryButton("Clear");
        save.addActionListener(e -> saveGame());
        clear.addActionListener(e -> addForm.reset(controller.generateNextId()));

        JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 0));
        buttons.setOpaque(false);
        buttons.add(save);
        buttons.add(clear);
        card.add(buttons, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildTipsCard() {
        RoundedPanel tips = new RoundedPanel(Theme.PANEL, 22);
        tips.setLayout(new BoxLayout(tips, BoxLayout.Y_AXIS));
        tips.setBorder(new EmptyBorder(28, 30, 28, 30));
        tips.add(Theme.label("Tips Pengisian", Theme.TEXT, 18, Font.BOLD));
        tips.add(Box.createVerticalStrut(14));

        String[] lines = {
            "ID dibuat otomatis (G007, G008, ...) dan harus unik.",
            "Title boleh mengandung koma atau tanda kutip.",
            "Release Year berupa angka, contoh 2022.",
            "Rating 0 sampai 10, boleh desimal (8.5 atau 8,5).",
            "Setiap game yang disimpan langsung tersimpan ke data/games.csv.",
            "Untuk mengubah atau menghapus game, buka menu My Games."
        };
        for (String line : lines) {
            JLabel l = Theme.label("<html><body style='width:230px'>" + line + "</body></html>", Theme.TEXT2, 13, Font.PLAIN);
            l.setBorder(new EmptyBorder(0, 0, 12, 0));
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
            tips.add(l);
        }
        tips.add(Box.createVerticalGlue());
        return tips;
    }

    public void prepareNextId() {
        String current = addForm.getIdText();
        if (current.isBlank() || controller.idExists(current)) {
            addForm.setIdText(controller.generateNextId());
        }
    }

    private void saveGame() {
        try {
            Game game = addForm.buildGame(controller);
            controller.addGame(game);
            addForm.reset(controller.generateNextId());
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Game \"" + game.getTitle() + "\" berhasil ditambahkan.",
                    "GameVault", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Data tidak valid", JOptionPane.ERROR_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Data tidak dapat disimpan ke CSV:\n" + e.getMessage(),
                    "Gagal menyimpan", JOptionPane.ERROR_MESSAGE);
        }
    }
}