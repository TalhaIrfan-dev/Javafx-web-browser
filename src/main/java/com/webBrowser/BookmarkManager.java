package com.webBrowser;

import java.util.ArrayList;
import java.util.List;

public class BookmarkManager {
    private UserManager userManager;

    public BookmarkManager(UserManager userManager) {
        this.userManager = userManager;
    }

    public List<Bookmark> getUserBookmarks() {
        if (userManager.isLoggedIn()) {
            return DatabaseConnection.getUserBookmarks(userManager.getCurrentUserId());
        }
        return new ArrayList<>();
    }

    public boolean addBookmark(String name, String url) {
        if (userManager.isLoggedIn()) {
            // Check if bookmark already exists
            if (isBookmarkExists(url)) {
                return false;
            }
            return DatabaseConnection.addBookmark(userManager.getCurrentUserId(), name, url);
        }
        return false;
    }

    public boolean deleteBookmark(String url) {
        if (userManager.isLoggedIn()) {
            return DatabaseConnection.deleteBookmark(userManager.getCurrentUserId(), url);
        }
        return false;
    }

    public boolean isBookmarkExists(String url) {
        List<Bookmark> bookmarks = getUserBookmarks();
        for (Bookmark bookmark : bookmarks) {
            if (bookmark.getUrl().equals(url)) {
                return true;
            }
        }
        return false;
    }


    // Search bookmarks by name or URL
    public List<Bookmark> searchBookmarks(String searchQuery) {
        List<Bookmark> allBookmarks = getUserBookmarks();

        if (searchQuery == null || searchQuery.trim().isEmpty()) {
            return allBookmarks;
        }

        String query = searchQuery.toLowerCase().trim();
        List<Bookmark> results = new ArrayList<>();

        for (Bookmark bookmark : allBookmarks) {
            if (bookmark.getName().toLowerCase().contains(query) ||
                    bookmark.getUrl().toLowerCase().contains(query)) {
                results.add(bookmark);
            }
        }
        return results;
    }

    // Get bookmarks sorted by name (A-Z)
    public List<Bookmark> getBookmarksSortedByName() {
        List<Bookmark> bookmarks = getUserBookmarks();
        bookmarks.sort((b1, b2) -> b1.getName().compareToIgnoreCase(b2.getName()));
        return bookmarks;
    }
}