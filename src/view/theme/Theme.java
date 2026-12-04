package view.theme;

import view.components.RoundedButton;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.Locale;

public final class Theme {

    // Palet Dark Slate & Cyan
    public static final Color BG = new Color(0x222831);           // Latar utama (gelap)
    public static final Color PANEL = new Color(0x2C323B);        // Panel / kartu / sidebar
    public static final Color COMP = new Color(0x393E46);         // Input field, combo, tombol sekunder
    public static final Color ACCENT = new Color(0x00ADB5);       // Aksen Cyan utama
    public static final Color ACCENT_HOVER = new Color(0x16D5DE); // Cyan lebih cerah saat hover
    public static final Color TEXT = new Color(0xEEEEEE);         // Teks utama (putih lembut)
    public static final Color TEXT2 = new Color(0xA6AEB8);        // Teks sekunder / subjudul
    public static final Color BORDER = new Color(0x525863);       // Garis tepi abu-abu slate
    public static final Color ROW_ALT = new Color(0x323842);      // Baris tabel selang-seling
    public static final Color ROW_SELECTED = new Color(0x1E565E); // Baris tabel terpilih (nuansa cyan gelap)

    private Theme() {}

    public static void applyGlobalTheme() {
        UIManager.put("Panel.background", PANEL);
        UIManager.put("OptionPane.background", PANEL);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Button.background", COMP);
        UIManager.put("Button.foreground", TEXT);
        UIManager.put("Button.select", BORDER);
        UIManager.put("TextField.background", COMP);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("TextField.caretForeground", TEXT);
        UIManager.put("ComboBox.background", COMP);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("ComboBox.selectionBackground", ACCENT);
        UIManager.put("ComboBox.selectionForeground", TEXT);
        UIManager.put("List.background", COMP);
        UIManager.put("List.foreground", TEXT);
        UIManager.put("List.selectionBackground", ACCENT);
        UIManager.put("List.selectionForeground", TEXT);
        UIManager.put("ScrollPane.background", PANEL);
        UIManager.put("Viewport.background", COMP);
        UIManager.put("ToolTip.background", COMP);
        UIManager.put("ToolTip.foreground", TEXT);
        UIManager.put("ToggleButton.background", COMP);
        UIManager.put("ToggleButton.foreground", TEXT);
        UIManager.put("Table.background", COMP);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("TableHeader.background", COMP);
        UIManager.put("TableHeader.foreground", TEXT);
    }

    public static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    public static JLabel label(String text, Color color, int size, int style) {
        JLabel l = new JLabel(text);
        l.setForeground(color);
        l.setFont(font(style, size));
        return l;
    }

    public static JPanel pageHeader(String title, String subtitle) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 2));
        p.setOpaque(false);
        p.add(label(title, TEXT, 28, Font.BOLD));
        p.add(label(subtitle, TEXT2, 13, Font.PLAIN));
        return p;
    }

    public static RoundedButton primaryButton(String text) {
        return new RoundedButton(text, ACCENT, ACCENT_HOVER, false);
    }

    public static RoundedButton secondaryButton(String text) {
        return new RoundedButton(text, COMP, BORDER, true);
    }

    public static RoundedButton dangerButton(String text) {
        return new RoundedButton(text, new Color(0x7B3039), new Color(0xA83D49), false);
    }

    public static void styleField(JTextField f) {
        f.setBackground(COMP);
        f.setForeground(TEXT);
        f.setCaretColor(TEXT);
        f.setFont(font(Font.PLAIN, 13));
        f.setBorder(fieldBorder(false));
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { f.setBorder(fieldBorder(true)); }
            @Override public void focusLost(FocusEvent e) { f.setBorder(fieldBorder(false)); }
        });
    }

    private static CompoundBorder fieldBorder(boolean focused) {
        return new CompoundBorder(new LineBorder(focused ? ACCENT : BORDER, 1), new EmptyBorder(6, 10, 6, 10));
    }

    public static void styleCombo(JComboBox<String> box) {
        box.setUI(new DarkComboUI());
        box.setBackground(COMP);
        box.setForeground(TEXT);
        box.setFont(font(Font.PLAIN, 13));
        box.setBorder(new LineBorder(BORDER, 1));
        box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                String text = String.valueOf(value);
                boolean placeholder = text.startsWith("Select ") || text.startsWith("All ");
                setBorder(new EmptyBorder(7, 10, 7, 10));
                setFont(font(Font.PLAIN, 13));
                setBackground(index >= 0 && selected ? ACCENT : COMP);
                setForeground(placeholder && !(index >= 0 && selected) ? TEXT2 : TEXT);
                return this;
            }
        });
    }

    public static void styleScrollPane(JScrollPane sp) {
        sp.setBorder(new LineBorder(BORDER, 1));
        sp.getViewport().setBackground(PANEL);
        sp.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(12, 0));
        sp.getHorizontalScrollBar().setUI(new DarkScrollBarUI());
        sp.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 12));
        JPanel corner = new JPanel();
        corner.setBackground(COMP);
        sp.setCorner(ScrollPaneConstants.UPPER_RIGHT_CORNER, corner);
    }

    public static String[] withFirst(String first, String[] items) {
        String[] result = new String[items.length + 1];
        result[0] = first;
        System.arraycopy(items, 0, result, 1, items.length);
        return result;
    }

    public static String formatRating(double rating) {
        return String.format(Locale.US, "%.1f", rating);
    }

    public static Color statusColor(String status) {
        if ("Completed".equalsIgnoreCase(status)) return new Color(0x4CC38A);
        if ("Playing".equalsIgnoreCase(status)) return ACCENT_HOVER;
        if ("Plan to Play".equalsIgnoreCase(status)) return new Color(0xF2B84B);
        return new Color(0xE06C75); // Dropped
    }

    static class DarkComboUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            BasicArrowButton b = new BasicArrowButton(BasicArrowButton.SOUTH, COMP, COMP, TEXT2, COMP);
            b.setBorder(BorderFactory.createEmptyBorder());
            return b;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            g.setColor(COMP);
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox);
            popup.setBorder(new LineBorder(BORDER));
            popup.getList().setBackground(COMP);
            return popup;
        }
    }

    static class DarkScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = BORDER;
            trackColor = PANEL;
        }

        @Override protected JButton createDecreaseButton(int orientation) { return zeroButton(); }
        @Override protected JButton createIncreaseButton(int orientation) { return zeroButton(); }

        private JButton zeroButton() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(trackColor);
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g2.dispose();
        }
    }
}