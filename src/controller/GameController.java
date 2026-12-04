package controller;

import model.Game;
import util.CSVHandler;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Pengelola utama data GameVault: penyimpanan, CRUD, filter, statistik, dan ID otomatis.
 */
public class GameController {

    public static final String[] GENRES = {
        "Action", "Adventure", "RPG", "FPS", "Racing",
        "Sports", "Strategy", "Simulation", "Horror", "Other"
    };

    public static final String[] PLATFORMS = {
        "PC", "PlayStation 4", "PlayStation 5", "Xbox One",
        "Xbox Series X/S", "Nintendo Switch", "Other"
    };

    public static final String[] STATUSES = {
        "Plan to Play", "Playing", "Completed", "Dropped"
    };

    public static final int MIN_YEAR = 1950;
    public static final int MAX_YEAR = 2100;

    private final ArrayList<Game> games = new ArrayList<>();
    private final Path dataFile;
    private int highestIdNumber = 0;

    public GameController(Path dataFile) {
        this.dataFile = dataFile;
    }

    // =========================================================
    // LOAD / SAVE
    // =========================================================

    public List<String> loadData() throws IOException {
        List<String> warnings = new ArrayList<>();
        games.clear();

        if (!Files.exists(dataFile) || Files.size(dataFile) == 0) {
            games.addAll(sampleData());
            for (Game g : games) {
                trackIdNumber(g.getId());
            }
            saveData();
            return warnings;
        }

        CSVHandler.ReadResult result = CSVHandler.read(dataFile);

        for (Game game : result.getGames()) {
            String error = GameValidator.normalizeAndCheck(game);
            if (error != null) {
                warnings.add("Game \"" + game.getTitle() + "\" dilewati: " + error);
            } else if (idExists(game.getId())) {
                warnings.add("ID \"" + game.getId() + "\" ganda, baris dilewati.");
            } else {
                games.add(game);
                trackIdNumber(game.getId());
            }
        }

        warnings.addAll(result.getErrors());

        if (!warnings.isEmpty()) {
            try {
                Files.copy(
                    dataFile,
                    dataFile.resolveSibling(dataFile.getFileName() + ".bak"),
                    StandardCopyOption.REPLACE_EXISTING
                );
                warnings.add("File asli dicadangkan sebagai " + dataFile.getFileName() + ".bak");
            } catch (IOException e) {
                warnings.add("Gagal membuat cadangan file: " + e.getMessage());
            }
        }

        return warnings;
    }

    public void saveData() throws IOException {
        CSVHandler.write(dataFile, games);
    }

    private List<Game> sampleData() {
        List<Game> list = new ArrayList<>();
        list.add(new Game("G001", "Elden Ring", "RPG", "PC", 2022, 9.5, "Completed"));
        list.add(new Game("G002", "Red Dead Redemption 2", "Action", "PC", 2018, 9.8, "Completed"));
        list.add(new Game("G003", "Cyberpunk 2077", "RPG", "PC", 2020, 9.0, "Playing"));
        list.add(new Game("G004", "The Witcher 3", "RPG", "PC", 2015, 9.5, "Plan to Play"));
        list.add(new Game("G005", "Resident Evil 4", "Horror", "PC", 2023, 9.0, "Playing"));
        list.add(new Game("G006", "Forza Horizon 5", "Racing", "Xbox Series X/S", 2021, 8.8, "Completed"));
        return list;
    }

    // =========================================================
    // ID GENERATOR (Monotonik / Tidak Mundur Saat Hapus)
    // =========================================================

    void trackIdNumber(String id) {
        if (id != null && id.length() > 1 && (id.charAt(0) == 'G' || id.charAt(0) == 'g')) {
            try {
                int num = Integer.parseInt(id.substring(1).trim());
                if (num > highestIdNumber) {
                    highestIdNumber = num;
                }
            } catch (NumberFormatException ignored) {
                // ID custom tidak dihitung
            }
        }
    }

    public String generateNextId() {
        for (Game game : games) {
            trackIdNumber(game.getId());
        }

        int next = highestIdNumber;
        String candidate;
        do {
            next++;
            candidate = String.format(Locale.ROOT, "G%03d", next);
        } while (idExists(candidate));

        return candidate;
    }

    // =========================================================
    // BUILD GAME (Delegasi ke GameValidator)
    // =========================================================

    public Game buildGame(
        String id, String title, String genre, String platform,
        String yearText, String ratingText, String status
    ) {
        return GameValidator.buildAndValidate(id, title, genre, platform, yearText, ratingText, status, "", "");
    }

    public Game buildGame(
        String id, String title, String genre, String platform,
        String yearText, String ratingText, String status,
        String portraitPath, String bannerPath
    ) {
        return GameValidator.buildAndValidate(
            id, title, genre, platform, yearText, ratingText, status, portraitPath, bannerPath
        );
    }

    // =========================================================
    // CRUD OPERATIONS
    // =========================================================

    public List<Game> getAllGames() {
        return new ArrayList<>(games);
    }

    public int getTotalGames() {
        return games.size();
    }

    public Game findById(String id) {
        if (id == null) return null;
        for (Game game : games) {
            if (game.getId().equalsIgnoreCase(id.trim())) {
                return game;
            }
        }
        return null;
    }

    public boolean idExists(String id) {
        return findById(id) != null;
    }

    public void addGame(Game game) throws IOException {
        if (game == null) {
            throw new IllegalArgumentException("Data game tidak boleh kosong.");
        }
        if (idExists(game.getId())) {
            throw new IllegalArgumentException("ID \"" + game.getId() + "\" sudah digunakan.");
        }

        games.add(game);
        try {
            saveData();
            trackIdNumber(game.getId());
        } catch (IOException e) {
            games.remove(game);
            throw e;
        }
    }

    public void updateGame(Game updated) throws IOException {
        if (updated == null) {
            throw new IllegalArgumentException("Data game tidak boleh kosong.");
        }

        Game target = findById(updated.getId());
        if (target == null) {
            throw new IllegalArgumentException("Game dengan ID \"" + updated.getId() + "\" tidak ditemukan.");
        }

        Game backup = new Game(
            target.getId(), target.getTitle(), target.getGenre(), target.getPlatform(),
            target.getReleaseYear(), target.getRating(), target.getStatus(),
            target.getPortraitPath(), target.getBannerPath()
        );

        target.setTitle(updated.getTitle());
        target.setGenre(updated.getGenre());
        target.setPlatform(updated.getPlatform());
        target.setReleaseYear(updated.getReleaseYear());
        target.setRating(updated.getRating());
        target.setStatus(updated.getStatus());
        target.setPortraitPath(updated.getPortraitPath());
        target.setBannerPath(updated.getBannerPath());

        try {
            saveData();
        } catch (IOException e) {
            target.setTitle(backup.getTitle());
            target.setGenre(backup.getGenre());
            target.setPlatform(backup.getPlatform());
            target.setReleaseYear(backup.getReleaseYear());
            target.setRating(backup.getRating());
            target.setStatus(backup.getStatus());
            target.setPortraitPath(backup.getPortraitPath());
            target.setBannerPath(backup.getBannerPath());
            throw e;
        }
    }

    public void deleteGame(String id) throws IOException {
        Game target = findById(id);
        if (target == null) {
            throw new IllegalArgumentException("Game dengan ID \"" + id + "\" tidak ditemukan.");
        }

        int index = games.indexOf(target);
        games.remove(index);

        try {
            saveData();
            // highestIdNumber sengaja tidak dikurangi agar ID baru terus bertambah
        } catch (IOException e) {
            games.add(index, target);
            throw e;
        }
    }

    // =========================================================
    // SEARCH / FILTER & STATISTICS
    // =========================================================

    public List<Game> filter(String keyword, String genre, String platform, String status) {
        String kw = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        List<Game> result = new ArrayList<>();

        for (Game game : games) {
            boolean matchTitle = kw.isEmpty() || game.getTitle().toLowerCase(Locale.ROOT).contains(kw);
            boolean matchGenre = isAll(genre) || game.getGenre().equalsIgnoreCase(genre);
            boolean matchPlatform = isAll(platform) || game.getPlatform().equalsIgnoreCase(platform);
            boolean matchStatus = isAll(status) || game.getStatus().equalsIgnoreCase(status);

            if (matchTitle && matchGenre && matchPlatform && matchStatus) {
                result.add(game);
            }
        }
        return result;
    }

    private boolean isAll(String value) {
        return value == null || value.isBlank();
    }

    public int countByStatus(String status) {
        int count = 0;
        for (Game game : games) {
            if (game.getStatus().equalsIgnoreCase(status)) {
                count++;
            }
        }
        return count;
    }

    public double getAverageRating() {
        if (games.isEmpty()) return 0;
        double sum = 0;
        for (Game game : games) {
            sum += game.getRating();
        }
        return sum / games.size();
    }

    public Map<String, Integer> getGenreCounts() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String genre : GENRES) {
            counts.put(genre, 0);
        }
        for (Game game : games) {
            counts.merge(game.getGenre(), 1, Integer::sum);
        }
        return counts;
    }

    public String getTopGenre() {
        String top = "-";
        int best = 0;
        for (Map.Entry<String, Integer> entry : getGenreCounts().entrySet()) {
            if (entry.getValue() > best) {
                best = entry.getValue();
                top = entry.getKey();
            }
        }
        return top;
    }

    public List<Game> getRecentlyAdded(int n) {
        List<Game> recent = new ArrayList<>();
        for (int i = games.size() - 1; i >= 0 && recent.size() < n; i--) {
            recent.add(games.get(i));
        }
        return recent;
    }

    // =========================================================
    // IMPORT / EXPORT (Delegasi ke GameCsvTransfer)
    // =========================================================

    public static class ImportSummary {
        private int added;
        private int duplicates;
        private int invalid;
        private final List<String> messages = new ArrayList<>();

        public int getAdded() { return added; }
        public int getDuplicates() { return duplicates; }
        public int getInvalid() { return invalid; }
        public List<String> getMessages() { return messages; }

        void incrementAdded() { added++; }
        void incrementDuplicates() { duplicates++; }
        void incrementInvalid() { invalid++; }
        void addMessage(String msg) { messages.add(msg); }
    }

    public ImportSummary importFrom(Path file) throws IOException {
        return GameCsvTransfer.importFrom(file, this, games);
    }

    public void exportTo(Path file) throws IOException {
        GameCsvTransfer.exportTo(file, games);
    }
}