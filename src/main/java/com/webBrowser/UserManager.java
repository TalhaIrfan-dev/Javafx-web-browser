package com.webBrowser;

public class UserManager {
    private String currentUser;
    private int currentUserId;
   // private Map<String, Integer> userSessions;

    public UserManager() {
        this.currentUser = null;
        this.currentUserId = -1;
     //   this.userSessions = new HashMap<>();
    }

    public boolean loginUser(String username, String password) {
        if (DatabaseConnection.validateUser(username, password)) {
            this.currentUser = username;
            this.currentUserId = DatabaseConnection.getUserId(username);
       //     userSessions.put(username, currentUserId);
            return true;
        }
        return false;
    }

    public boolean registerUser(String username, String password) {
        return DatabaseConnection.registerUser(username, password);
    }

    public void logout() {
        this.currentUser = null;
        this.currentUserId = -1;
    }

    public boolean isLoggedIn() {
        return currentUser != null && currentUserId != -1;
    }

    public String getCurrentUser() {
        return currentUser;
    }

    public int getCurrentUserId() {
        return currentUserId;
    }

}