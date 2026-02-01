package com.webBrowser;

import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

public class TabData {
    public WebEngine engine;
    public WebView webView;
    public HBox mainContent;
    public HBox navBar;
    public VBox homepageContent;
    public VBox centerContent;
    public VBox bookmarksPanel;
    public VBox historyPanel;
    public CustomStack<String> backStack;
    public CustomStack<String> forwardStack;
    public boolean isHomeTab;

    public TabData(WebEngine engine, WebView webView, HBox mainContent, HBox navBar,
                   VBox homepageContent, VBox centerContent, VBox bookmarksPanel, VBox historyPanel,
                   CustomStack<String> backStack, CustomStack<String> forwardStack, boolean isHomeTab) {
        this.engine = engine;
        this.webView = webView;
        this.mainContent = mainContent;
        this.navBar = navBar;
        this.homepageContent = homepageContent;
        this.centerContent = centerContent;
        this.bookmarksPanel = bookmarksPanel;
        this.historyPanel = historyPanel;
        this.backStack = backStack;
        this.forwardStack = forwardStack;
        this.isHomeTab = isHomeTab;
    }

    // Cleanup method to prevent memory leaks
    public void cleanup() {
        System.out.println("Cleaning up tab resources...");

        // 1. Stop web engine and clear content
        if (engine != null) {
            try {
                engine.load(null); // Load empty content
                engine = null;
            } catch (Exception e) {
                System.err.println("Error cleaning up web engine: " + e.getMessage());
            }
        }

        // 2. Dispose webview (important for memory)
        if (webView != null) {
            try {
                webView.getEngine().load(null);
                // If using newer JavaFX versions, you might need:
                // webView.getEngine().dispose();
                webView = null;
            } catch (Exception e) {
                System.err.println("Error cleaning up webview: " + e.getMessage());
            }
        }

        // 3. Clear navigation stacks
        if (backStack != null) {
            backStack.clear();
            backStack = null;
        }
        if (forwardStack != null) {
            forwardStack.clear();
            forwardStack = null;
        }

        // 4. Clear UI references (help GC)
        mainContent = null;
        navBar = null;
        homepageContent = null;
        centerContent = null;
        bookmarksPanel = null;
        historyPanel = null;

        System.out.println("Tab resources cleaned up successfully.");
    }
}