
package util;

import model.Game;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public class CSVHandler {

    public static final String HEADER =
        "id,title,genre,platform,releaseYear,rating,status,portraitPath,bannerPath";

    private CSVHandler() { }

    public static class ReadResult {
        private final List<Game> games = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();

        public List<Game> getGames() { return games; }
        public List<String> getErrors() { return errors; }
    }

    public static ReadResult read(Path file) throws IOException {
        ReadResult result = new ReadResult();

        if (!Files.exists(file)) {
            return result;
        }

        try (BufferedReader reader = Files.newBufferedReader(
                file, StandardCharsets.UTF_8)) {

            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (lineNumber == 1 && line.startsWith("\uFEFF")) {
                    line = line.substring(1);
                }

                if (line.isBlank()) continue;

                if (lineNumber == 1 &&
                    line.trim().toLowerCase().startsWith("id,")) {
                    continue;
                }

                try {
                    result.games.add(parseGame(line));
                } catch (IllegalArgumentException e) {
                    result.errors.add(
                        "Baris " + lineNumber + ": " + e.getMessage()
                    );
                }
            }
        }

        return result;
    }

    private static Game parseGame(String line) {
        List<String> f = parseLine(line);

        if (f.size() != 7 && f.size() != 9) {
            throw new IllegalArgumentException(
                "Jumlah kolom harus 7 atau 9, ditemukan " + f.size()
            );
        }

        try {
            int year = Integer.parseInt(f.get(4).trim());
            double rating = Double.parseDouble(f.get(5).trim());

            String portrait = f.size() >= 9 ? f.get(7) : "";
            String banner = f.size() >= 9 ? f.get(8) : "";

            return new Game(
                f.get(0).trim(),
                f.get(1).trim(),
                f.get(2).trim(),
                f.get(3).trim(),
                year,
                rating,
                f.get(6).trim(),
                portrait,
                banner
            );

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                "Release Year atau Rating bukan angka yang valid", e
            );
        }
    }

    public static List<String> parseLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() &&
                        line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ',') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }

        if (inQuotes) {
            throw new IllegalArgumentException(
                "Tanda kutip tidak ditutup"
            );
        }

        fields.add(current.toString());
        return fields;
    }

    public static void write(Path file, List<Game> games)
            throws IOException {

        Path parent = file.toAbsolutePath().getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        Path temp = file.resolveSibling(
            file.getFileName() + ".tmp"
        );

        try (BufferedWriter writer = Files.newBufferedWriter(
                temp, StandardCharsets.UTF_8)) {

            writer.write(HEADER);
            writer.newLine();

            for (Game g : games) {
                writer.write(toCsvLine(g));
                writer.newLine();
            }
        }

        Files.move(
            temp,
            file,
            StandardCopyOption.REPLACE_EXISTING
        );
    }

    public static String toCsvLine(Game g) {
        return String.join(",",
            escape(g.getId()),
            escape(g.getTitle()),
            escape(g.getGenre()),
            escape(g.getPlatform()),
            String.valueOf(g.getReleaseYear()),
            Double.toString(g.getRating()),
            escape(g.getStatus()),
            escape(g.getPortraitPath()),
            escape(g.getBannerPath())
        );
    }

    public static String escape(String value) {
        if (value == null) return "";

        if (value.contains(",") ||
            value.contains("\"") ||
            value.contains("\n") ||
            value.contains("\r")) {

            return "\"" + value.replace("\"", "\"\"") + "\"";
        }

        return value;
    }
}
