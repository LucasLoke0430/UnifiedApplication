package com.example.unifiedapp;

import com.google.firebase.Timestamp;

public class Comment {

    private String userId;
    private String userName;
    private String comment;
    private boolean spoiler;
    private Timestamp timestamp;

    public Comment() {

    }

    public Comment(String userId, String userName, String comment, boolean spoiler, Timestamp timestamp) {
        this.userId = userId;
        this.userName = userName;
        this.comment = comment;
        this.spoiler = spoiler;
        this.timestamp = timestamp;
    }

    public String getUserId() { return userId; }
    public String getUserName() { return userName; }
    public String getComment() { return comment; }
    public boolean isSpoiler() { return spoiler; }
    public Timestamp getTimestamp() { return timestamp; }
}
