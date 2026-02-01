package com.webBrowser;

public class BrowserManager {
    private UserManager userManager;
    private BookmarkManager bookmarkManager;
    private HistoryManager historyManager;
    private CustomQueue<String> downloadQueue;

    private final String[] popularSites = {
            "Booking.com", "Airbnb", "Free Games", "Finance",
            "YouTube", "AllExpress", "DHgate.com"
    };

    public BrowserManager() {
        this.userManager = new UserManager();
        this.bookmarkManager = new BookmarkManager(userManager);
        this.historyManager = new HistoryManager(userManager);
        this.downloadQueue = new CustomQueue<>(20);
    }

    // Delegated methods to respective managers
    public boolean loginUser(String username, String password) {
        return userManager.loginUser(username, password);
    }

    public boolean registerUser(String username, String password) {
        return userManager.registerUser(username, password);
    }

    public void logout() {
        userManager.logout();
        historyManager.getRecentHistory().clear();
        downloadQueue.clear();
    }

    // Getters for managers
    public UserManager getUserManager() { return userManager; }
    public BookmarkManager getBookmarkManager() { return bookmarkManager; }
    public HistoryManager getHistoryManager() { return historyManager; }
    public CustomQueue<String> getDownloadQueue() { return downloadQueue; }

    // Popular sites
    public String[] getPopularSites() { return popularSites; }

    // URL processing utilities
    public String processUrl(String url) {
        if (url != null && !url.trim().isEmpty()) {
            String processedUrl = url.trim();
            if (!processedUrl.startsWith("http://") && !processedUrl.startsWith("https://")) {
                if (processedUrl.contains(".")) {
                    processedUrl = "https://" + processedUrl;
                } else {
                    processedUrl = "https://www.google.com/search?q=" + processedUrl.replace(" ", "+");
                }
            }
            return processedUrl;
        }
        return null;
    }

    public String getWebsiteUrl(String siteName) {
        switch (siteName) {
            case "Booking.com": return "https://www.booking.com";
            case "Airbnb": return "https://www.airbnb.com";
            case "Free Games": return "https://www.crazygames.com";
            case "Finance": return "https://finance.yahoo.com";
            case "YouTube": return "https://www.youtube.com";
            case "AllExpress": return "https://www.aliexpress.com";
            case "DHgate.com": return "https://www.dhgate.com";
            default: return "https://www.google.com/search?q=" + siteName.replace(" ", "+");
        }
    }

    public String getDomainFromUrl(String url) {
        try {
            java.net.URI uri = new java.net.URI(url);
            String domain = uri.getHost();
            return domain != null ? (domain.startsWith("www.") ? domain.substring(4) : domain) : "New Tab";
        } catch (Exception e) {
            return "New Tab";
        }
    }
}