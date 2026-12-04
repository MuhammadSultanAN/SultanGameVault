
package model;

public class Game {

    private String id;
    private String title;
    private String genre;
    private String platform;
    private int releaseYear;
    private double rating;
    private String status;

    private String portraitPath;
    private String bannerPath;

    public Game(String id, String title, String genre,
                String platform, int releaseYear,
                double rating, String status) {

        this(id, title, genre, platform, releaseYear,
             rating, status, "", "");
    }

    public Game(String id, String title, String genre,
                String platform, int releaseYear,
                double rating, String status,
                String portraitPath, String bannerPath) {

        this.id = id;
        this.title = title;
        this.genre = genre;
        this.platform = platform;
        this.releaseYear = releaseYear;
        this.rating = rating;
        this.status = status;
        this.portraitPath = portraitPath;
        this.bannerPath = bannerPath;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }

    public int getReleaseYear() { return releaseYear; }
    public void setReleaseYear(int releaseYear) {
        this.releaseYear = releaseYear;
    }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPortraitPath() { return portraitPath; }
    public void setPortraitPath(String portraitPath) {
        this.portraitPath = portraitPath;
    }

    public String getBannerPath() { return bannerPath; }
    public void setBannerPath(String bannerPath) {
        this.bannerPath = bannerPath;
    }

    @Override
    public String toString() {
        return id + " - " + title + " (" + releaseYear + ")";
    }
}
