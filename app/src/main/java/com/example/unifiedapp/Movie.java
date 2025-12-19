package com.example.unifiedapp;

import com.google.firebase.firestore.PropertyName;
import java.util.List;

/**
 * Represents a single movie in the /Movies collection.
 * The 'docId' field maps directly to the 'docId' field in the Firestore document,
 * as the movie ID is stored inside the document, not as the document key.
 * UPDATED: Uses @PropertyName annotations for clarity and to fix the isTrending deserialization issue.
 */
public class Movie {
    // This field is used for the foreign key lookup.
    private String docId;

    private String title;
    private String posterUrl;
    private String synopsis;
    private String genre;
    private String language;
    private String rating;

    @PropertyName("isTrending")
    private boolean isTrending;

    private String trailerUrl;

    // NEW FIELD for Cast
    private List<CastMember> cast;

    public Movie() {}

    // --- Getters and Setters ---
    public String getRating(){return rating;}
    public void setRating(String rating){ this.rating = rating; }

    public String getDocId() { return docId; }
    public void setDocId(String docId) { this.docId = docId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getPosterUrl() { return posterUrl; }
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }

    public String getSynopsis() { return synopsis; }
    public void setSynopsis(String synopsis) { this.synopsis = synopsis; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    // Getter for the 'isTrending' field
    @PropertyName("isTrending") // Explicitly link to Firestore field
    public boolean isTrending() { return isTrending; }

    // Setter for the 'isTrending' field
    @PropertyName("isTrending") // Explicitly link to Firestore field
    public void setTrending(boolean trending) { isTrending = trending; }

    public String getTrailerUrl() { return trailerUrl; }
    public void setTrailerUrl(String trailerUrl) { this.trailerUrl = trailerUrl; }

    // --- Getters and Setters for NEW cast field ---

    public List<CastMember> getCast() {
        return cast;
    }

    public void setCast(List<CastMember> cast) {
        this.cast = cast;
    }
}