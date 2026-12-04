package view.components;

import view.theme.Theme;

import javax.swing.*;
import java.awt.*;

public class StatisticDonut extends JPanel {
    private int playing;
    private int completed;
    private int plan;
    private int dropped;

    public StatisticDonut() {
        setOpaque(false);
    }

    public void setCounts(int playing, int completed, int plan, int dropped) {
        this.playing = playing;
        this.completed = completed;
        this.plan = plan;
        this.dropped = dropped;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int size = Math.min(getWidth(), getHeight()) - 25;
        int x = (getWidth() - size) / 2;
        int y = (getHeight() - size) / 2;
        int total = playing + completed + plan + dropped;

        g.setStroke(new BasicStroke(13, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(Theme.COMP);
        g.drawArc(x, y, size, size, 0, 360);

        if (total > 0) {
            int startAngle = 90;
            int[] values = {playing, completed, plan, dropped};
            Color[] colors = {
                new Color(0xE16A70),
                new Color(0xF5C96B),
                new Color(0x8C70D6),
                new Color(0x7C899A)
            };

            for (int i = 0; i < values.length; i++) {
                if (values[i] <= 0) continue;
                int angle = (int) Math.round(values[i] * 360.0 / total);
                g.setColor(colors[i]);
                g.drawArc(x, y, size, size, startAngle, -angle);
                startAngle -= angle;
            }
        }

        String text = String.valueOf(total);
        g.setColor(Theme.TEXT);
        g.setFont(Theme.font(Font.BOLD, 24));
        FontMetrics fm = g.getFontMetrics();
        int textX = (getWidth() - fm.stringWidth(text)) / 2;
        int textY = (getHeight() + fm.getAscent()) / 2 - 3;
        g.drawString(text, textX, textY);

        g.setFont(Theme.font(Font.PLAIN, 10));
        g.setColor(Theme.TEXT2);
        String caption = "TOTAL GAMES";
        fm = g.getFontMetrics();
        g.drawString(caption, (getWidth() - fm.stringWidth(caption)) / 2, textY + 17);

        g.dispose();
    }
}