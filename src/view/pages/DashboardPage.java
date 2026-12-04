package view.pages;

import controller.GameController;
import model.Game;
import view.components.GameCoverPanel;
import view.components.RoundedButton;
import view.components.RoundedPanel;
import view.components.StatisticDonut;
import view.theme.Theme;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Consumer;
import java.time.LocalTime;

public class DashboardPage extends JPanel {

    private final GameController controller;
    private final Consumer<String> navigateTo;

    private final JLabel lblTotal = new JLabel("0");
    private final JLabel lblPlaying = new JLabel("0");
    private final JLabel lblCompleted = new JLabel("0");
    private final JLabel lblPlan = new JLabel("0");
    private final JLabel lblGreeting = Theme.label("GOOD EVENING,", Theme.TEXT2, 12, Font.BOLD);

    private final JPanel recentList = new JPanel();
    private final JPanel dashboardGameCards = new JPanel(new GridLayout(1, 3, 16, 0));
    private final JPanel heroArtwork = new JPanel(new BorderLayout());
    private final JLabel featuredTitle = Theme.label("Your next adventure starts here", Theme.TEXT, 28, Font.BOLD);
    private final StatisticDonut statisticDonut = new StatisticDonut();

    // State carousel untuk Your Collection
    private int collectionIndex = 0;
    private RoundedButton btnPrevCollection;
    private RoundedButton btnNextCollection;

    public DashboardPage(GameController controller, Consumer<String> navigateTo) {
        this.controller = controller;
        this.navigateTo = navigateTo;

        setLayout(new BorderLayout(0, 18));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildScrollableContent(), BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel greeting = new JPanel();
        greeting.setOpaque(false);
        greeting.setLayout(new BoxLayout(greeting, BoxLayout.Y_AXIS));

        updateGreeting(); // Set sapaan langsung saat pertama dibuka
        greeting.add(lblGreeting);
        greeting.add(Theme.label("Welcome to GameVault", Theme.TEXT, 25, Font.BOLD));

        // Cek dan perbarui sapaan setiap 1 menit (60.000 ms) secara real-time
        Timer greetingTimer = new Timer(60_000, e -> updateGreeting());
        greetingTimer.start();

        JTextField search = new JTextField("Search your collection...");
        Theme.styleField(search);
        search.setPreferredSize(new Dimension(280, 42));

        header.add(greeting, BorderLayout.WEST);
        header.add(search, BorderLayout.EAST);
        return header;
    }

    private void updateGreeting() {
        int hour = LocalTime.now().getHour();
        String greetingText;

        if (hour >= 5 && hour < 12) {
            greetingText = "GOOD MORNING,";
        } else if (hour >= 12 && hour < 18) {
            greetingText = "GOOD AFTERNOON,";
        } else {
            greetingText = "GOOD EVENING,";
        }

        lblGreeting.setText(greetingText);
    }

    private JScrollPane buildScrollableContent() {
        JPanel hero = buildHeroSection();
        JPanel collectionSection = buildCollectionSection();
        JPanel bottom = buildBottomSection();

        hero.setAlignmentX(Component.LEFT_ALIGNMENT);
        collectionSection.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottom.setAlignmentX(Component.LEFT_ALIGNMENT);

        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 310));
        collectionSection.setMaximumSize(new Dimension(Integer.MAX_VALUE, 235));
        bottom.setMaximumSize(new Dimension(Integer.MAX_VALUE, 310));

        JPanel content = new JPanel();
        content.setBackground(Theme.BG);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(hero);
        content.add(Box.createVerticalStrut(24));
        content.add(collectionSection);
        content.add(Box.createVerticalStrut(24));
        content.add(bottom);
        content.add(Box.createVerticalStrut(15));


        JScrollPane scroll = new JScrollPane(content);
        Theme.styleScrollPane(scroll);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG);
        scroll.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        return scroll;
    }

    private JPanel buildHeroSection() {
        RoundedPanel hero = new RoundedPanel(Theme.PANEL, 24);
        hero.setLayout(new BorderLayout(25, 0));
        hero.setBorder(new EmptyBorder(20, 28, 20, 28));
        hero.setPreferredSize(new Dimension(0, 310));
        hero.setMinimumSize(new Dimension(0, 290));

        JPanel heroInfo = new JPanel();
        heroInfo.setOpaque(false);
        heroInfo.setLayout(new BoxLayout(heroInfo, BoxLayout.Y_AXIS));
        heroInfo.add(Theme.label("FEATURED GAME", Theme.TEXT2, 12, Font.BOLD));
        heroInfo.add(Box.createVerticalStrut(16));
        heroInfo.add(featuredTitle);
        heroInfo.add(Box.createVerticalStrut(14));
        heroInfo.add(Theme.label("Manage your favorite games, track your progress,", Theme.TEXT2, 13, Font.PLAIN));
        heroInfo.add(Theme.label("and build your personal gaming collection.", Theme.TEXT2, 13, Font.PLAIN));
        heroInfo.add(Box.createVerticalStrut(22));

        RoundedButton exploreButton = Theme.primaryButton("Explore My Games");
        exploreButton.addActionListener(e -> navigateTo.accept("games"));
        heroInfo.add(exploreButton);

        heroArtwork.setOpaque(false);
        heroArtwork.setPreferredSize(new Dimension(180, 270));
        heroArtwork.setMinimumSize(new Dimension(150, 240));

        hero.add(heroInfo, BorderLayout.CENTER);
        hero.add(heroArtwork, BorderLayout.EAST);
        return hero;
    }

    private JPanel buildCollectionSection() {
        JPanel section = new JPanel(new BorderLayout(0, 14));
        section.setOpaque(false);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(Theme.label("Your Collection", Theme.TEXT, 21, Font.BOLD), BorderLayout.WEST);

        // Kontrol geser kiri/kanan + SEE ALL
        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightControls.setOpaque(false);

        btnPrevCollection = Theme.secondaryButton("‹");
        btnPrevCollection.setBorder(new EmptyBorder(4, 12, 4, 12));
        btnPrevCollection.setToolTipText("Geser ke kiri");
        btnPrevCollection.addActionListener(e -> shiftCollection(-1));

        btnNextCollection = Theme.secondaryButton("›");
        btnNextCollection.setBorder(new EmptyBorder(4, 12, 4, 12));
        btnNextCollection.setToolTipText("Geser ke kanan");
        btnNextCollection.addActionListener(e -> shiftCollection(1));

        JLabel seeMore = Theme.label("SEE ALL  →", Theme.TEXT2, 12, Font.BOLD);
        seeMore.setBorder(new EmptyBorder(0, 8, 0, 0));
        seeMore.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        seeMore.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { navigateTo.accept("games"); }
        });

        rightControls.add(btnPrevCollection);
        rightControls.add(btnNextCollection);
        rightControls.add(seeMore);
        header.add(rightControls, BorderLayout.EAST);

        dashboardGameCards.setOpaque(false);
        dashboardGameCards.setPreferredSize(new Dimension(0, 195));
        dashboardGameCards.setMinimumSize(new Dimension(0, 185));

        // Bisa juga digeser pakai scroll roda mouse saat kursor di atas kartu
        dashboardGameCards.addMouseWheelListener(e -> {
            if (e.getWheelRotation() > 0) {
                shiftCollection(1);
            } else if (e.getWheelRotation() < 0) {
                shiftCollection(-1);
            }
        });

        section.add(header, BorderLayout.NORTH);
        section.add(dashboardGameCards, BorderLayout.CENTER);
        return section;
    }

    private void shiftCollection(int delta) {
        List<Game> allGames = controller.getAllGames();
        if (allGames.size() <= 1) return;

        int size = allGames.size();
        collectionIndex = ((collectionIndex + delta) % size + size) % size;
        renderCollectionCards();
    }

    private void renderCollectionCards() {
        dashboardGameCards.removeAll();
        List<Game> allGames = controller.getAllGames();

        boolean canLoop = allGames.size() > 3;
        if (btnPrevCollection != null) btnPrevCollection.setEnabled(canLoop);
        if (btnNextCollection != null) btnNextCollection.setEnabled(canLoop);

        if (allGames.isEmpty()) {
            dashboardGameCards.add(emptyDashboardCard("No games yet", "Add your first game!"));
        } else {
            int size = allGames.size();
            collectionIndex = ((collectionIndex % size) + size) % size;

            int visibleCount = Math.min(3, size);
            for (int i = 0; i < visibleCount; i++) {
                Game game = allGames.get((collectionIndex + i) % size);
                dashboardGameCards.add(createGameCard(game));
            }
        }

        dashboardGameCards.revalidate();
        dashboardGameCards.repaint();
    }

    private JPanel buildBottomSection() {
        JPanel bottom = new JPanel(new GridLayout(1, 2, 18, 0));
        bottom.setOpaque(false);
        bottom.setPreferredSize(new Dimension(0, 310));
        bottom.setMinimumSize(new Dimension(0, 290));

        RoundedPanel recentCard = new RoundedPanel(Theme.PANEL, 22);
        recentCard.setLayout(new BorderLayout(0, 12));
        recentCard.setBorder(new EmptyBorder(20, 22, 20, 22));
        recentCard.add(Theme.label("Recently Added", Theme.TEXT, 17, Font.BOLD), BorderLayout.NORTH);

        recentList.setOpaque(false);
        recentList.setLayout(new BoxLayout(recentList, BoxLayout.Y_AXIS));
        recentCard.add(recentList, BorderLayout.CENTER);

        RoundedPanel statisticCard = new RoundedPanel(Theme.PANEL, 22);
        statisticCard.setLayout(new BorderLayout(0, 12));
        statisticCard.setBorder(new EmptyBorder(20, 22, 20, 22));
        statisticCard.add(Theme.label("Your Statistics", Theme.TEXT, 17, Font.BOLD), BorderLayout.NORTH);

        JPanel statisticContent = new JPanel(new BorderLayout(15, 0));
        statisticContent.setOpaque(false);
        statisticDonut.setPreferredSize(new Dimension(165, 165));

        JPanel statisticLabels = new JPanel();
        statisticLabels.setOpaque(false);
        statisticLabels.setLayout(new BoxLayout(statisticLabels, BoxLayout.Y_AXIS));
        statisticLabels.add(statLine("Total Games", lblTotal));
        statisticLabels.add(Box.createVerticalStrut(18));
        statisticLabels.add(statLine("Playing", lblPlaying));
        statisticLabels.add(Box.createVerticalStrut(18));
        statisticLabels.add(statLine("Completed", lblCompleted));
        statisticLabels.add(Box.createVerticalStrut(18));
        statisticLabels.add(statLine("Plan to Play", lblPlan));

        statisticContent.add(statisticDonut, BorderLayout.WEST);
        statisticContent.add(statisticLabels, BorderLayout.CENTER);
        statisticCard.add(statisticContent, BorderLayout.CENTER);

        bottom.add(recentCard);
        bottom.add(statisticCard);
        return bottom;
    }

    public void refresh() {
        int total = controller.getTotalGames();
        int playing = controller.countByStatus("Playing");
        int completed = controller.countByStatus("Completed");
        int plan = controller.countByStatus("Plan to Play");

        lblTotal.setText(String.valueOf(total));
        lblPlaying.setText(String.valueOf(playing));
        lblCompleted.setText(String.valueOf(completed));
        lblPlan.setText(String.valueOf(plan));

        // Featured Game
        List<Game> allGames = controller.getAllGames();
        heroArtwork.removeAll();
        if (!allGames.isEmpty()) {
            Game featured = allGames.get(0);
            featuredTitle.setText(featured.getTitle());
            heroArtwork.add(new GameCoverPanel(featured, true), BorderLayout.CENTER);
        } else {
            featuredTitle.setText("Your next adventure starts here");
            heroArtwork.add(Theme.label("Add your first game!", Theme.TEXT2, 15, Font.BOLD), BorderLayout.CENTER);
        }
        heroArtwork.revalidate();
        heroArtwork.repaint();

        // Game Cards Carousel (sesuai urutan My Games)
        renderCollectionCards();

        // Recently Added
        recentList.removeAll();
        List<Game> recent = controller.getRecentlyAdded(4);
        if (recent.isEmpty()) {
            recentList.add(Theme.label("Belum ada game. Tambahkan melalui menu Add Game.", Theme.TEXT2, 13, Font.PLAIN));
        }
        for (Game game : recent) {
            JPanel row = new JPanel(new BorderLayout(10, 0));
            row.setOpaque(false);
            row.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, Theme.BORDER), new EmptyBorder(8, 0, 8, 0)));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

            JPanel info = new JPanel(new GridLayout(2, 1, 0, 3));
            info.setOpaque(false);
            info.add(Theme.label(game.getTitle(), Theme.TEXT, 13, Font.BOLD));
            info.add(Theme.label(game.getGenre() + " • " + game.getPlatform(), Theme.TEXT2, 11, Font.PLAIN));

            JLabel rating = Theme.label(Theme.formatRating(game.getRating()) + " / 10", Theme.ACCENT_HOVER, 12, Font.BOLD);
            row.add(info, BorderLayout.CENTER);
            row.add(rating, BorderLayout.EAST);
            recentList.add(row);
        }
        recentList.revalidate();
        recentList.repaint();

        // Statistics Donut
        statisticDonut.setCounts(playing, completed, plan, Math.max(0, total - playing - completed - plan));
    }

    private JPanel createGameCard(Game game) {
        RoundedPanel card = new RoundedPanel(Theme.PANEL, 20);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(9, 9, 10, 9));

        GameCoverPanel cover = new GameCoverPanel(game, false);

        JPanel info = new JPanel(new BorderLayout(10, 0));
        info.setOpaque(false);
        info.setBorder(new EmptyBorder(2, 5, 2, 5));

        JPanel titleInfo = new JPanel();
        titleInfo.setOpaque(false);
        titleInfo.setLayout(new BoxLayout(titleInfo, BoxLayout.Y_AXIS));

        JLabel title = Theme.label(game.getTitle(), Theme.TEXT, 14, Font.BOLD);
        title.setToolTipText(game.getTitle());

        JLabel details = Theme.label(game.getGenre() + " • " + game.getReleaseYear(), Theme.TEXT2, 11, Font.PLAIN);
        titleInfo.add(title);
        titleInfo.add(Box.createVerticalStrut(4));
        titleInfo.add(details);

        JLabel rating = Theme.label("★ " + Theme.formatRating(game.getRating()), Theme.ACCENT_HOVER, 13, Font.BOLD);
        rating.setFont(new Font("Dialog", Font.BOLD, 13));
        info.add(titleInfo, BorderLayout.CENTER);
        info.add(rating, BorderLayout.EAST);

        card.add(cover, BorderLayout.NORTH);
        card.add(info, BorderLayout.SOUTH);
        card.setToolTipText(game.getTitle());
        return card;
    }

    private JPanel emptyDashboardCard(String title, String subtitle) {
        RoundedPanel card = new RoundedPanel(Theme.PANEL, 20);
        card.setLayout(new GridLayout(2, 1, 0, 5));
        card.setBorder(new EmptyBorder(35, 20, 35, 20));
        card.add(Theme.label(title, Theme.TEXT, 17, Font.BOLD));
        card.add(Theme.label(subtitle, Theme.TEXT2, 12, Font.PLAIN));
        return card;
    }

    private JPanel statLine(String title, JLabel value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(Theme.label(title, Theme.TEXT2, 12, Font.PLAIN), BorderLayout.WEST);

        value.setForeground(Theme.TEXT);
        value.setFont(Theme.font(Font.BOLD, 15));
        value.setHorizontalAlignment(SwingConstants.RIGHT);
        row.add(value, BorderLayout.EAST);
        return row;
    }
}