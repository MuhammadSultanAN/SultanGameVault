package controller;

import controller.GameController.ImportSummary;
import model.Game;
import util.CSVHandler;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Menangani proses import dan export koleksi game ke file CSV eksternal.
 */
public final class GameCsvTransfer {

    private GameCsvTransfer() {}

    public static ImportSummary importFrom(Path file, GameController controller, List<Game> targetList)
            throws IOException {
        if (!Files.exists(file)) {
            throw new IOException("File tidak ditemukan: " + file);
        }

        CSVHandler.ReadResult result = CSVHandler.read(file);
        ImportSummary summary = new ImportSummary();
        List<Game> addedGames = new ArrayList<>();

        for (Game game : result.getGames()) {
            String error = GameValidator.normalizeAndCheck(game);
            if (error != null) {
                summary.incrementInvalid();
                summary.addMessage("\"" + game.getTitle() + "\": " + error);
            } else if (controller.idExists(game.getId())) {
                summary.incrementDuplicates();
            } else {
                targetList.add(game);
                addedGames.add(game);
                controller.trackIdNumber(game.getId());
                summary.incrementAdded();
            }
        }

        for (String err : result.getErrors()) {
            summary.incrementInvalid();
            summary.addMessage(err);
        }

        if (!addedGames.isEmpty()) {
            try {
                controller.saveData();
            } catch (IOException e) {
                targetList.removeAll(addedGames);
                throw e;
            }
        }

        return summary;
    }

    public static void exportTo(Path file, List<Game> games) throws IOException {
        CSVHandler.write(file, games);
    }
}