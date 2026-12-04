package view.components;

import model.Game;
import view.theme.Theme;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Locale;

public class GameCoverPanel extends JPanel {
    private final Game game;
    private final boolean featured;
    private BufferedImage coverImage;

    public GameCoverPanel(Game game, boolean featured) {
        this.game = game;
        this.featured = featured;
        setOpaque(false);
        loadCover();
    }

    // @Override
    // public Dimension getPreferredSize() {
    //     if (!featured) {
    //         int w = getParent() != null && getParent().getWidth() > 0
    //                 ? getParent().getWidth() - 18
    //                 : 384;
    //         // Rasio 32:10 (atau gunakan coverImage jika ada)
    //         double ratio = (coverImage != null)
    //                 ? (double) coverImage.getHeight() / coverImage.getWidth()
    //                 : (10.0 / 32.0);
    //         return new Dimension(w, (int) Math.round(w * ratio));
    //     }
    //     return super.getPreferredSize();
    // }

    @Override
    public Dimension getPreferredSize() {
        if (!featured) {
            // Rasio 32:10 standar yang stabil untuk layout manager
            return new Dimension(320, 105);
        }
        return new Dimension(180, 270);
    }

    private void loadCover() {
        String imagePath = featured ? game.getPortraitPath() : game.getBannerPath();
        try {
            if (imagePath != null && !imagePath.isBlank()) {
                File file = new File(imagePath);
                if (file.exists()) {
                    coverImage = ImageIO.read(file);
                }
            }

            if (coverImage == null) {
                String fileName = game.getTitle()
                        .toLowerCase(Locale.ROOT)
                        .replaceAll("[^a-z0-9]+", "-")
                        .replaceAll("^-|-$", "");
                String folder = featured ? "portrait" : "banner";
                String[] extensions = {".png", ".jpg", ".jpeg", ".webp"};
                String[] locations = {"data/assets/covers/" + folder + "/", "assets/covers/"};

                for (String location : locations) {
                    for (String ext : extensions) {
                        File candidate = new File(location + fileName + ext);
                        if (candidate.exists()) {
                            coverImage = ImageIO.read(candidate);
                            if (coverImage != null) return;
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Gagal membaca gambar game " + game.getTitle() + ": " + e.getMessage());
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) {
            g.dispose();
            return;
        }

        g.setColor(Theme.COMP);
        g.fill(new RoundRectangle2D.Float(0, 0, width, height, 14, 14));


        Shape oldClip = g.getClip();
        // Gunakan g.clip() agar tetap terpotong rapi oleh JScrollPane saat di-scroll
        g.clip(new RoundRectangle2D.Float(0, 0, width, height, 14, 14));

        if (coverImage != null) {
            if (featured) {
                // Featured portrait tetap fit-contain agar tidak terpotong
                double scale = Math.min((double) width / coverImage.getWidth(), (double) height / coverImage.getHeight());
                int scaledWidth = (int) (coverImage.getWidth() * scale);
                int scaledHeight = (int) (coverImage.getHeight() * scale);
                int x = (width - scaledWidth) / 2;
                int y = (height - scaledHeight) / 2;
                g.drawImage(coverImage, x, y, scaledWidth, scaledHeight, this);
            } else {
                // Banner mengisi penuh kotak karena rasio panel sudah mengikuti rasio gambar
                g.drawImage(coverImage, 0, 0, width, height, this);
            }
        } else {
            Color base = new Color(70 + Math.abs(game.getTitle().hashCode() % 70), 25, 35);
            g.setPaint(new GradientPaint(0, 0, base.brighter(), width, height, Theme.PANEL));
            g.fillRect(0, 0, width, height);

            g.setColor(new Color(255, 255, 255, 30));
            g.fillOval(width / 2, -height / 2, height, height);

            g.setColor(new Color(255, 255, 255, 40));
            g.setFont(Theme.font(Font.BOLD, featured ? 55 : 42));
            String initials = game.getTitle().substring(0, 1).toUpperCase(Locale.ROOT);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(initials, (width - fm.stringWidth(initials)) / 2, (height + fm.getAscent()) / 2);
        }

        if (featured) {
            g.setColor(new Color(0, 0, 0, 110));
            g.fillRect(0, height - 30, width, 30);
            g.setColor(Color.WHITE);
            g.setFont(Theme.font(Font.BOLD, 11));
            g.drawString(game.getGenre().toUpperCase(Locale.ROOT), 12, height - 11);
        }

        g.setClip(oldClip);
        g.dispose();
    }
}