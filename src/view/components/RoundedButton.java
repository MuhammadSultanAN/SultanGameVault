package view.components;

import view.theme.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class RoundedButton extends JButton {
    private final Color base;
    private final Color hover;
    private final boolean outlined;

    public RoundedButton(String text, Color base, Color hover, boolean outlined) {
        super(text);
        this.base = base;
        this.hover = hover;
        this.outlined = outlined;
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setForeground(Theme.TEXT);
        setFont(Theme.font(Font.BOLD, 13));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(9, 16, 9, 16));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color fill;
        if (!isEnabled()) {
            fill = new Color(0x2A2E39);
        } else if (getModel().isPressed()) {
            fill = hover.darker();
        } else if (getModel().isRollover()) {
            fill = hover;
        } else {
            fill = base;
        }

        g2.setColor(fill);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
        if (outlined) {
            g2.setColor(Theme.BORDER);
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, 10, 10));
        }
        g2.dispose();

        setForeground(isEnabled() ? Theme.TEXT : new Color(0xA66F75));
        super.paintComponent(g);
    }
}