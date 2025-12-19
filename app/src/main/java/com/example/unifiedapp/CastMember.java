package com.example.unifiedapp;

import com.google.firebase.firestore.IgnoreExtraProperties;

/**
 * Data model for a single cast member (actor/actress) in a movie.
 * Includes fields needed for display in the MovieDetailAdapter.
 */
@IgnoreExtraProperties
public class CastMember {
    private String name;
    private String characterName; // The name of the character played by the actor
    private String imageUrl;      // URL to the actor's avatar/photo

    // Required public no-argument constructor for Firestore deserialization
    public CastMember() {
        // Default constructor required for calls to DataSnapshot.getValue(CastMember.class)
    }

    public CastMember(String name, String characterName, String imageUrl) {
        this.name = name;
        this.characterName = characterName;
        this.imageUrl = imageUrl;
    }

    // --- Getters and Setters ---

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    @Override
    public String toString() {
        return "CastMember{" +
                "name='" + name + '\'' +
                ", characterName='" + characterName + '\'' +
                ", imageUrl='" + imageUrl + '\'' +
                '}';
    }
}