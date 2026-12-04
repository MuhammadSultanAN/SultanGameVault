package view.components;

import view.theme.Theme;

import javax.swing.*;
import java.awt.*;

public class NavButton extends JButton {
    private boolean active;
    private final String iconType;

    public NavButton(String iconType) {
        this.iconType = iconType;
        setText("");
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setPreferredSize(new Dimension(58, 52));
        setMinimumSize(new Dimension(58, 52));
        setMaximumSize(new Dimension(58, 52));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public void setActive(boolean active) {
        this.active = active;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        if (active) {
            g.setColor(new Color(0x1D484F));
            g.fillRoundRect(0, 0, w, h, 12, 12);
            g.setColor(Theme.ACCENT);
            g.fillRoundRect(0, 8, 4, h - 16, 4, 4);
        } else if (getModel().isRollover()) {
            g.setColor(Theme.COMP);
            g.fillRoundRect(0, 0, w, h, 12, 12);
        }

        g.setColor(active ? Theme.ACCENT_HOVER : Theme.TEXT2);
        g.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        int cx = w / 2;
        int cy = h / 2;

        switch (iconType) {
            case "home":
                g.drawLine(cx - 12, cy - 2, cx, cy - 13);
                g.drawLine(cx, cy - 13, cx + 12, cy - 2);
                g.drawLine(cx - 9, cy - 4, cx - 9, cy + 11);
                g.drawLine(cx + 9, cy - 4, cx + 9, cy + 11);
                g.drawLine(cx - 9, cy + 11, cx + 9, cy + 11);
                g.drawRoundRect(cx - 3, cy + 3, 6, 8, 2, 2);
                break;

            case "games":
                g.drawRoundRect(cx - 13, cy - 8, 26, 17, 8, 8);
                g.drawLine(cx - 8, cy, cx - 2, cy);
                g.drawLine(cx - 5, cy - 3, cx - 5, cy + 3);
                g.fillOval(cx + 4, cy - 3, 4, 4);
                g.fillOval(cx + 9, cy + 1, 4, 4);
                break;

            case "add":
                g.drawLine(cx - 10, cy, cx + 10, cy);
                g.drawLine(cx, cy - 10, cx, cy + 10);
                break;

            case "import":
                drawTransferIcon(g, cx, cy - 6, true);
                drawCaption(g, "Import", w, h - 7);
                break;

            case "export":
                drawTransferIcon(g, cx, cy - 6, false);
                drawCaption(g, "Export", w, h - 7);
                break;
        }
        g.dispose();
    }

    /** Menggambar wadah kotak terbuka di atas dengan panah masuk (import) atau keluar (export). */
    private void drawTransferIcon(Graphics2D g, int cx, int cy, boolean isImport) {
        // Wadah U (tray)
        g.drawLine(cx - 9, cy + 1, cx - 9, cy + 7);
        g.drawLine(cx - 9, cy + 7, cx + 9, cy + 7);
        g.drawLine(cx + 9, cy + 7, cx + 9, cy + 1);

        // Batang panah vertikal
        g.drawLine(cx, cy - 8, cx, cy + 3);

        if (isImport) {
            // Mata panah menunjuk ke bawah (masuk ke wadah)
            g.drawLine(cx - 4, cy - 1, cx, cy + 3);
            g.drawLine(cx + 4, cy - 1, cx, cy + 3);
        } else {
            // Mata panah menunjuk ke atas (keluar dari wadah)
            g.drawLine(cx - 4, cy - 4, cx, cy - 8);
            g.drawLine(cx + 4, cy - 4, cx, cy - 8);
        }
    }

    private void drawCaption(Graphics2D g, String text, int width, int baselineY) {
        g.setFont(Theme.font(Font.BOLD, 10));
        FontMetrics fm = g.getFontMetrics();
        int textX = (width - fm.stringWidth(text)) / 2;
        g.drawString(text, textX, baselineY);
    }
}