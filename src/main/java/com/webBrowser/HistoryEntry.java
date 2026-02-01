package com.webBrowser;

import java.sql.Timestamp;

public class HistoryEntry {
    private String url;
    private String title;
    private Timestamp visitedAt;

    public HistoryEntry(String url, String title, Timestamp visitedAt) {
        this.url = url;
        this.title = title;
        this.visitedAt = visitedAt;
    }

    public String getUrl() { return url; }
    public String getTitle() { return title; }
    public Timestamp getVisitedAt() { return visitedAt; }
}