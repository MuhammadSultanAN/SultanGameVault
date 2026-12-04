package controller;

import model.Game;

/**
 * Validasi dan normalisasi input form maupun data CSV untuk entitas Game.
 */
public final class GameValidator {

    private GameValidator() {}

    public static Game buildAndValidate(
        String id,
        String title,
        String genre,
        String platform,
        String yearText,
        String ratingText,
        String status,
        String portraitPath,
        String bannerPath
    ) {
        String cleanId = id == null ? "" : id.trim();
        if (cleanId.isBlank()) {
            throw new IllegalArgumentException("ID tidak boleh kosong.");
        }

        String cleanTitle = cleanSpaces(title);
        if (cleanTitle.isBlank()) {
            throw new IllegalArgumentException("Judul game (Title) tidak boleh kosong.");
        }

        String cleanGenre = canonical(genre, GameController.GENRES);
        if (cleanGenre == null) {
            throw new IllegalArgumentException("Genre wajib dipilih.");
        }

        String cleanPlatform = canonical(platform, GameController.PLATFORMS);
        if (cleanPlatform == null) {
            throw new IllegalArgumentException("Platform wajib dipilih.");
        }

        int year;
        try {
            year = Integer.parseInt(yearText == null ? "" : yearText.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Release Year harus berupa angka bulat.", e);
        }
        if (year < GameController.MIN_YEAR || year > GameController.MAX_YEAR) {
            throw new IllegalArgumentException(
                "Release Year harus antara " + GameController.MIN_YEAR + " dan " + GameController.MAX_YEAR + "."
            );
        }

        double rating;
        try {
            rating = Double.parseDouble((ratingText == null ? "" : ratingText.trim()).replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Rating harus berupa angka antara 0 sampai 10.", e);
        }
        if (!(rating >= 0 && rating <= 10)) {
            throw new IllegalArgumentException("Rating harus berada dalam rentang 0 sampai 10.");
        }
        rating = Math.round(rating * 10) / 10.0;

        String cleanStatus = canonical(status, GameController.STATUSES);
        if (cleanStatus == null) {
            throw new IllegalArgumentException("Status wajib dipilih.");
        }

        return new Game(
            cleanId,
            cleanTitle,
            cleanGenre,
            cleanPlatform,
            year,
            rating,
            cleanStatus,
            cleanPath(portraitPath),
            cleanPath(bannerPath)
        );
    }

    /** Validasi objek Game hasil pembacaan CSV sekaligus menormalisasi nilainya. */
    public static String normalizeAndCheck(Game game) {
        try {
            Game validated = buildAndValidate(
                game.getId(),
                game.getTitle(),
                game.getGenre(),
                game.getPlatform(),
                String.valueOf(game.getReleaseYear()),
                String.valueOf(game.getRating()),
                game.getStatus(),
                game.getPortraitPath(),
                game.getBannerPath()
            );

            game.setId(validated.getId());
            game.setTitle(validated.getTitle());
            game.setGenre(validated.getGenre());
            game.setPlatform(validated.getPlatform());
            game.setReleaseYear(validated.getReleaseYear());
            game.setRating(validated.getRating());
            game.setStatus(validated.getStatus());
            game.setPortraitPath(validated.getPortraitPath());
            game.setBannerPath(validated.getBannerPath());

            return null;
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    private static String cleanSpaces(String text) {
        return text == null ? "" : text.trim().replaceAll("\\s+", " ");
    }

    private static String cleanPath(String path) {
        return path == null ? "" : path.trim().replace("\\", "/");
    }

    private static String canonical(String value, String[] options) {
        if (value == null || value.isBlank()) {
            return null;
        }
        for (String option : options) {
            if (option.equalsIgnoreCase(value.trim())) {
                return option;
            }
        }
        return null;
    }
}