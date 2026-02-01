package com.webBrowser;

import java.sql.Timestamp;
import java.util.List;

public class HistoryManager {
    private UserManager userManager;
    private DoublyLinkedList<HistoryEntry> recentHistory;  // CHANGED TO DLL

    public HistoryManager(UserManager userManager) {
        this.userManager = userManager;
        this.recentHistory = new DoublyLinkedList<>();  // CHANGED TO DLL
    }

    public DoublyLinkedList<HistoryEntry> getUserHistory() {  // RETURN DLL
        if (userManager.isLoggedIn()) {
            // Load from database and convert to DLL
            List<HistoryEntry> dbHistory = DatabaseConnection.getUserHistory(userManager.getCurrentUserId());
            DoublyLinkedList<HistoryEntry> historyDLL = new DoublyLinkedList<>();

            // Add to DLL in reverse order (newest first)
            for (int i = dbHistory.size() - 1; i >= 0; i--) {
                historyDLL.addFirst(dbHistory.get(i));
            }
            return historyDLL;
        }
        return new DoublyLinkedList<>();  // RETURN EMPTY DLL
    }

    public boolean addHistory(String url, String title) {
        if (userManager.isLoggedIn()) {
            // Create new history entry
            HistoryEntry newEntry = new HistoryEntry(url, title, new Timestamp(System.currentTimeMillis()));

            // Add to recent history (limit to 20)
            if (recentHistory.size() >= 20) {
                recentHistory.removeLast();  //  DLL OPERATION
            }
            recentHistory.addFirst(newEntry);  //  DLL OPERATION

            // Also save to database
            return DatabaseConnection.addHistory(userManager.getCurrentUserId(), url, title);
        }
        return false;
    }

    public boolean clearHistory() {
        if (userManager.isLoggedIn()) {
            recentHistory.clear();  // DLL OPERATION
            return DatabaseConnection.clearUserHistory(userManager.getCurrentUserId());
        }
        return false;
    }

    public DoublyLinkedList<HistoryEntry> getRecentHistory() {
        return recentHistory;
    }


    //Get history sorted by title using DLL
    public DoublyLinkedList<HistoryEntry> getHistorySortedByTitle() {
        List<HistoryEntry> historyList = getUserHistory().toList();
        historyList.sort((h1, h2) -> {
            String title1 = h1.getTitle() != null ? h1.getTitle() : "";
            String title2 = h2.getTitle() != null ? h2.getTitle() : "";
            return title1.compareToIgnoreCase(title2);
        });

        // Convert back to DLL
        DoublyLinkedList<HistoryEntry> sortedDLL = new DoublyLinkedList<>();
        for (HistoryEntry entry : historyList) {
            sortedDLL.addLast(entry);
        }
        return sortedDLL;
    }

    //Get history sorted by URL using DLL
    public DoublyLinkedList<HistoryEntry> getHistorySortedByUrl() {
        List<HistoryEntry> historyList = getUserHistory().toList();
        historyList.sort((h1, h2) -> {
            String url1 = h1.getUrl() != null ? h1.getUrl() : "";
            String url2 = h2.getUrl() != null ? h2.getUrl() : "";
            return url1.compareToIgnoreCase(url2);
        });

        // Convert back to DLL
        DoublyLinkedList<HistoryEntry> sortedDLL = new DoublyLinkedList<>();
        for (HistoryEntry entry : historyList) {
            sortedDLL.addLast(entry);
        }
        return sortedDLL;
    }

    //Search history using DLL
    public DoublyLinkedList<HistoryEntry> searchHistory(String searchQuery) {
        DoublyLinkedList<HistoryEntry> allHistory = getUserHistory();
        DoublyLinkedList<HistoryEntry> results = new DoublyLinkedList<>();

        if (searchQuery == null || searchQuery.trim().isEmpty()) {
            return allHistory;
        }

        String query = searchQuery.toLowerCase().trim();

        // Iterate through DLL
        List<HistoryEntry> historyList = allHistory.toList();
        for (HistoryEntry entry : historyList) {
            if ((entry.getTitle() != null && entry.getTitle().toLowerCase().contains(query)) ||
                    (entry.getUrl() != null && entry.getUrl().toLowerCase().contains(query))) {
                results.addLast(entry);  // DLL OPERATION
            }
        }
        return results;
    }
}

