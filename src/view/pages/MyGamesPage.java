package view.pages;

import controller.GameController;
import model.Game;
import view.components.GameForm;
import view.components.RoundedButton;
import view.components.RoundedPanel;
import view.theme.Theme;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MyGamesPage extends JPanel {

    private final GameController controller;
    private final Runnable onDataChanged;

    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;
    private JComboBox<String> filterGenre, filterPlatform, filterStatus;
    private final List<Game> displayed = new ArrayList<>();
    private final GameForm editForm = new GameForm();
    private RoundedButton btnAdd, btnUpdate, btnDelete, btnClear;
    private final JLabel lblCount = Theme.label("", Theme.TEXT2, 13, Font.PLAIN);
    private String selectedId;
    private boolean suppressSelection;

    public MyGamesPage(GameController controller, Runnable onDataChanged) {
        this.controller = controller;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(18, 18));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(30, 30, 30, 30));

        add(buildTopToolbar(), BorderLayout.NORTH);
        add(buildTableScroll(), BorderLayout.CENTER);
        add(buildFormSidebar(), BorderLayout.EAST);

        editForm.reset(controller.generateNextId());
        updateButtonStates();
    }

    private JPanel buildTopToolbar() {
        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        headerRow.add(Theme.pageHeader("My Games", "Kelola seluruh koleksi game kamu"), BorderLayout.CENTER);
        headerRow.add(lblCount, BorderLayout.EAST);
        top.add(headerRow, BorderLayout.NORTH);

        searchField = new JTextField();
        Theme.styleField(searchField);
        searchField.setToolTipText("Cari berdasarkan judul game");
        searchField.setPreferredSize(new Dimension(240, 38));

        filterGenre = new JComboBox<>(Theme.withFirst("All Genres", GameController.GENRES));
        filterPlatform = new JComboBox<>(Theme.withFirst("All Platforms", GameController.PLATFORMS));
        filterStatus = new JComboBox<>(Theme.withFirst("All Status", GameController.STATUSES));
        for (JComboBox<String> c : List.of(filterGenre, filterPlatform, filterStatus)) {
            Theme.styleCombo(c);
            c.setPreferredSize(new Dimension(170, 38));
        }
        RoundedButton btnReset = Theme.secondaryButton("Reset Filters");

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.setOpaque(false);
        toolbar.add(Theme.label("Search", Theme.TEXT2, 13, Font.BOLD));
        toolbar.add(searchField);
        toolbar.add(filterGenre);
        toolbar.add(filterPlatform);
        toolbar.add(filterStatus);
        toolbar.add(btnReset);
        top.add(toolbar, BorderLayout.CENTER);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refresh(); }
            @Override public void removeUpdate(DocumentEvent e) { refresh(); }
            @Override public void changedUpdate(DocumentEvent e) { refresh(); }
        });
        filterGenre.addActionListener(e -> refresh());
        filterPlatform.addActionListener(e -> refresh());
        filterStatus.addActionListener(e -> refresh());
        btnReset.addActionListener(e -> {
            searchField.setText("");
            filterGenre.setSelectedIndex(0);
            filterPlatform.setSelectedIndex(0);
            filterStatus.setSelectedIndex(0);
            refresh();
        });

        return top;
    }

    private JScrollPane buildTableScroll() {
        tableModel = new DefaultTableModel(
                new String[]{"ID", "Title", "Genre", "Platform", "Release Year", "Rating", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        styleTable(table);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || suppressSelection) return;
            int row = table.getSelectedRow();
            if (row >= 0 && row < displayed.size()) {
                Game g = displayed.get(row);
                selectedId = g.getId();
                editForm.fill(g);
            } else {
                selectedId = null;
                editForm.reset(controller.generateNextId());
            }
            updateButtonStates();
        });

        JScrollPane scroll = new JScrollPane(table);
        Theme.styleScrollPane(scroll);
        return scroll;
    }

    private JPanel buildFormSidebar() {
        RoundedPanel formCard = new RoundedPanel(Theme.PANEL, 22);
        formCard.setLayout(new BorderLayout(0, 14));
        formCard.setBorder(new EmptyBorder(22, 22, 22, 22));
        formCard.setPreferredSize(new Dimension(296, 0));
        formCard.add(Theme.label("Game Details", Theme.TEXT, 17, Font.BOLD), BorderLayout.NORTH);

        JScrollPane formScroll = new JScrollPane(editForm);
        formScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        formScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        formScroll.setBorder(null);
        formScroll.setOpaque(false);
        formScroll.getViewport().setOpaque(false);
        formScroll.getViewport().setBackground(Theme.PANEL);
        formScroll.getVerticalScrollBar().setUnitIncrement(16);
        formScroll.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        formCard.add(formScroll, BorderLayout.CENTER);

        btnAdd = Theme.primaryButton("Add");
        btnUpdate = Theme.secondaryButton("Update");
        btnDelete = Theme.dangerButton("Delete");
        btnClear = Theme.secondaryButton("Clear");

        btnAdd.addActionListener(e -> addGame());
        btnUpdate.addActionListener(e -> updateSelected());
        btnDelete.addActionListener(e -> deleteSelected());
        btnClear.addActionListener(e -> clearSelectionAndForm());

        JPanel buttons = new JPanel(new GridLayout(2, 2, 8, 8));
        buttons.setOpaque(false);
        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnClear);
        formCard.add(buttons, BorderLayout.SOUTH);

        return formCard;
    }

    private void styleTable(JTable t) {
        t.setBackground(Theme.PANEL);
        t.setForeground(Theme.TEXT);
        t.setFont(Theme.font(Font.PLAIN, 13));
        t.setRowHeight(36);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setSelectionBackground(Theme.ROW_SELECTED);
        t.setSelectionForeground(Theme.TEXT);
        t.setFocusable(true);

        int[] widths = {55, 175, 85, 125, 100, 65, 108};
        for (int i = 0; i < widths.length; i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean selected,
                                                           boolean focus, int row, int col) {
                super.getTableCellRendererComponent(tbl, value, selected, false, row, col);
                setBorder(new EmptyBorder(0, 10, 0, 6));
                setBackground(selected ? Theme.ROW_SELECTED : (row % 2 == 0 ? Theme.PANEL : Theme.ROW_ALT));
                setForeground(Theme.TEXT);
                setFont(Theme.font(Font.PLAIN, 13));
                if (col == 0) {
                    setForeground(Theme.TEXT2);
                } else if (col == 1) {
                    setFont(Theme.font(Font.BOLD, 13));
                } else if (col == 6) {
                    setForeground(Theme.statusColor(String.valueOf(value)));
                    setFont(Theme.font(Font.BOLD, 13));
                }
                return this;
            }
        };
        t.setDefaultRenderer(Object.class, cellRenderer);

        JTableHeader header = t.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 40));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean selected,
                                                           boolean focus, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tbl, value, false, false, row, col);
                l.setOpaque(true);
                l.setBackground(Theme.COMP);
                l.setForeground(Theme.TEXT2);
                l.setFont(Theme.font(Font.BOLD, 12));
                l.setHorizontalAlignment(SwingConstants.LEFT);
                l.setBorder(new CompoundBorder(
                        new MatteBorder(0, 0, 2, 0, Theme.ACCENT), new EmptyBorder(0, 10, 0, 6)));
                return l;
            }
        });
    }

    public void refresh() {
        if (tableModel == null) return;

        String genre = filterGenre.getSelectedIndex() == 0 ? null : (String) filterGenre.getSelectedItem();
        String platform = filterPlatform.getSelectedIndex() == 0 ? null : (String) filterPlatform.getSelectedItem();
        String status = filterStatus.getSelectedIndex() == 0 ? null : (String) filterStatus.getSelectedItem();

        suppressSelection = true;
        try {
            displayed.clear();
            displayed.addAll(controller.filter(searchField.getText(), genre, platform, status));

            tableModel.setRowCount(0);
            int selectedRow = -1;
            for (Game g : displayed) {
                tableModel.addRow(new Object[]{g.getId(), g.getTitle(), g.getGenre(), g.getPlatform(),
                        g.getReleaseYear(), Theme.formatRating(g.getRating()), g.getStatus()});
                if (g.getId().equals(selectedId)) {
                    selectedRow = tableModel.getRowCount() - 1;
                }
            }
            if (selectedRow >= 0) {
                table.setRowSelectionInterval(selectedRow, selectedRow);
            } else if (selectedId != null) {
                selectedId = null;
                editForm.reset(controller.generateNextId());
            }
        } finally {
            suppressSelection = false;
        }
        lblCount.setText(displayed.size() + " of " + controller.getTotalGames() + " games");
        updateButtonStates();
    }

    public void resetFormId() {
        if (selectedId == null) {
            editForm.reset(controller.generateNextId());
        }
    }

    private void updateButtonStates() {
        boolean hasSelection = selectedId != null;
        btnAdd.setEnabled(!hasSelection);
        btnUpdate.setEnabled(hasSelection);
        btnDelete.setEnabled(hasSelection);
    }

    private void addGame() {
        try {
            Game game = editForm.buildGame(controller);
            controller.addGame(game);
            editForm.reset(controller.generateNextId());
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

    private void updateSelected() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu game pada tabel terlebih dahulu.",
                    "Belum ada pilihan", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            Game updated = editForm.buildGame(controller);
            controller.updateGame(updated);
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Game \"" + updated.getTitle() + "\" berhasil diperbarui.",
                    "GameVault", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Data tidak valid", JOptionPane.ERROR_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Perubahan tidak dapat disimpan ke CSV:\n" + e.getMessage(),
                    "Gagal menyimpan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelected() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu game pada tabel terlebih dahulu.",
                    "Belum ada pilihan", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Game g = controller.findById(selectedId);
        String name = g == null ? selectedId : g.getTitle();
        int answer = JOptionPane.showConfirmDialog(this,
                "Hapus game \"" + name + "\"?\nTindakan ini tidak dapat dibatalkan.",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;

        try {
            controller.deleteGame(selectedId);
            selectedId = null;
            editForm.reset(controller.generateNextId());
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Game \"" + name + "\" berhasil dihapus.",
                    "GameVault", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Gagal menghapus", JOptionPane.ERROR_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Penghapusan tidak dapat disimpan ke CSV:\n" + e.getMessage(),
                    "Gagal menyimpan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearSelectionAndForm() {
        selectedId = null;
        suppressSelection = true;
        table.clearSelection();
        suppressSelection = false;
        editForm.reset(controller.generateNextId());
        updateButtonStates();
    }
}