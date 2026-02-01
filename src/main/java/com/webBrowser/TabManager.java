package com.webBrowser;

import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

public class TabManager {
    private TabPane tabPane;
    private BrowserManager browserManager;

    public TabManager(TabPane tabPane, BrowserManager browserManager) {
        this.tabPane = tabPane;
        this.browserManager = browserManager;
        setupTabClosingHandler();
    }

    // it is a action listner when ever i close tab this will executes
    private void setupTabClosingHandler() {
        // Add listener for when tabs are closed
        tabPane.getTabs().addListener((javafx.collections.ListChangeListener<Tab>) change -> {
            while (change.next()) {                 // The TabPane may change multiple times; this loop checks each change event in order.
                if (change.wasRemoved()) {          // “Did this change remove any tabs?”
                    for (Tab removedTab : change.getRemoved()) {
                        cleanupTabResources(removedTab);              // this will take closed tab and execues this messsae
                    }
                }
            }
        });
    }

    public Tab createNewTab(boolean isHomeTab) {
        Tab newTab = new Tab(isHomeTab ? "Home" : "New Tab");

        if (isHomeTab) {
            newTab.setClosable(true);
            newTab.setOnCloseRequest(e -> {
                closeTab(newTab);
                e.consume(); // Prevent default closing, we handle it ourselves
            });
        } else {
            newTab.setClosable(true);
            // Add close request handler
            newTab.setOnCloseRequest(e -> {
                closeTab(newTab);
                e.consume(); // Prevent default closing, we handle it ourselves
            });
        }

        return newTab;
    }

    public TabData createTabData(Tab tab, WebEngine engine, WebView webView,
                                 HBox mainContent, HBox navBar, VBox homepageContent,
                                 VBox centerContent, VBox bookmarksPanel, VBox historyPanel) {
        CustomStack<String> backStack = new CustomStack<>(50);  // Using optimized CustomStack
        CustomStack<String> forwardStack = new CustomStack<>(50); // Using optimized CustomStack

        TabData tabData = new TabData(engine, webView, mainContent, navBar, homepageContent,
                centerContent, bookmarksPanel, historyPanel, backStack, forwardStack,
                tab.getText().equals("Home"));

        tab.setUserData(tabData);
        return tabData;
    }

    public TabData getCurrentTabData() {
        Tab currentTab = tabPane.getSelectionModel().getSelectedItem();
        return currentTab != null ? (TabData) currentTab.getUserData() : null;
    }

    public void updateTabTitle(Tab tab, String url) {
        if (url == null || url.equals("about:blank") || url.isEmpty()) {
            tab.setText("Home");
        } else {
            String title = browserManager.getDomainFromUrl(url);
            tab.setText(title.length() > 15 ? title.substring(0, 15) + "..." : title);
        }
    }

    // New method to properly close tabs and prevent memory leaks
    public void closeTab(Tab tab) {
        if (tabPane.getTabs().size() <= 1) {
            // Don't close the last tab - reset it to homepage instead
            resetTabToHomepage(tab);
        } else {
            boolean isNextTabHome = tabPane.getTabs().get(0) == tab ;
            // Remove the tab from tab pane
            tabPane.getTabs().remove(tab);
            // Cleanup will be handled by the list change listener
        }

    }

    // Reset last tab to homepage instead of closing
    private void resetTabToHomepage(Tab tab) {
        TabData tabData = (TabData) tab.getUserData();
        if (tabData != null) {

            tabData.engine.load("browser://home");

            // Clear navigation history
            if (tabData.backStack != null) {
                tabData.backStack.clear();
            }
            if (tabData.forwardStack != null) {
                tabData.forwardStack.clear();
            }

            // Update UI to show homepage
            tab.setText("Home");

            // Update navigation buttons
            NavigationManager.updateNavigationButtons(tabData.navBar, tabData.backStack, tabData.forwardStack);

            System.out.println("Tab reset - homepage loaded fresh and data cleared");
        }
    }

    // Clean up resources to prevent memory leaks
    private void cleanupTabResources(Tab tab) {
        TabData tabData = (TabData) tab.getUserData();
        if (tabData != null) {
            tabData.cleanup(); // This calls the cleanup method we added to TabData
        }

        // Remove the user data reference
        tab.setUserData(null);
    }

}