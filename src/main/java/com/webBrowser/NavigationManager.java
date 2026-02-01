package com.webBrowser;

import javafx.scene.control.Button;
import javafx.scene.layout.HBox;

public class NavigationManager {

    public static void updateNavigationButtons(HBox navBar, CustomStack<String> backStack, CustomStack<String> forwardStack) {
        if (navBar.getChildren().size() > 1) {
            Button backButton = (Button) navBar.getChildren().get(0);
            Button forwardButton = (Button) navBar.getChildren().get(1);

            backButton.setDisable(backStack.isEmpty());
            forwardButton.setDisable(forwardStack.isEmpty());

            // Add tooltips to show navigation history
            updateButtonTooltips(backButton, forwardButton, backStack, forwardStack);
        }
    }

    private static void updateButtonTooltips(Button backButton, Button forwardButton,
                                             CustomStack<String> backStack, CustomStack<String> forwardStack) {
        // Tooltip for back button
        if (!backStack.isEmpty()) {
            String backTooltip = "Go back to: " + extractDomain(backStack.peek());
            backButton.setTooltip(new javafx.scene.control.Tooltip(backTooltip));
        } else {
            backButton.setTooltip(new javafx.scene.control.Tooltip("No back history"));
        }

        // Tooltip for forward button
        if (!forwardStack.isEmpty()) {
            String forwardTooltip = "Go forward to: " + extractDomain(forwardStack.peek());
            forwardButton.setTooltip(new javafx.scene.control.Tooltip(forwardTooltip));
        } else {
            forwardButton.setTooltip(new javafx.scene.control.Tooltip("No forward history"));
        }
    }

    private static String extractDomain(String url) {
        if (url == null || url.equals("HOME_PAGE")) {
            return "Homepage";
        }
        try {
            java.net.URI uri = new java.net.URI(url);
            String domain = uri.getHost();
            return domain != null ? domain.replace("www.", "") : "Unknown";
        } catch (Exception e) {
            return "Unknown";
        }
    }

    public static String handleBackNavigation(TabData tabData) {
        if (tabData == null) return null;

        CustomStack<String> backStack = tabData.backStack;
        CustomStack<String> forwardStack = tabData.forwardStack;

        if (!backStack.isEmpty()) {
            String previousUrl = backStack.pop();

            // Add current page to forward stack
            String currentUrl = tabData.engine.getLocation();
            boolean isOnHomepage = tabData.centerContent.getChildren().contains(tabData.homepageContent);

            if (!isOnHomepage && currentUrl != null && !currentUrl.isEmpty() && !currentUrl.equals("about:blank")) {
                forwardStack.push(currentUrl);
            } else if (isOnHomepage) {
                forwardStack.push("HOME_PAGE");
            }

            updateNavigationButtons(tabData.navBar, backStack, forwardStack);
            return previousUrl;
        }
        return null;
    }

    public static String handleForwardNavigation(TabData tabData) {
        if (tabData == null) return null;

        CustomStack<String> backStack = tabData.backStack;
        CustomStack<String> forwardStack = tabData.forwardStack;

        if (!forwardStack.isEmpty()) {
            String nextUrl = forwardStack.pop();

            // Add current page to back stack
            String currentUrl = tabData.engine.getLocation();
            boolean isOnHomepage = tabData.centerContent.getChildren().contains(tabData.homepageContent);

            if (!isOnHomepage && currentUrl != null && !currentUrl.isEmpty() && !currentUrl.equals("about:blank")) {
                backStack.push(currentUrl);
            } else if (isOnHomepage) {
                backStack.push("HOME_PAGE");
            }

            updateNavigationButtons(tabData.navBar, backStack, forwardStack);
            return nextUrl;
        }
        return null;
    }

    public static void handleNewNavigation(TabData tabData, String oldUrl, String newUrl) {
        if (tabData == null) return;

        if (newUrl != null && !newUrl.isEmpty() && !newUrl.equals("about:blank")) {
            System.out.println("=== NAVIGATION DEBUG ===");
            System.out.println("Old URL: " + oldUrl);
            System.out.println("New URL: " + newUrl);
            System.out.println("Back Stack BEFORE: " + tabData.backStack.size() + " items");

            // Add previous page to back stack
            boolean isOnHomepage = tabData.centerContent.getChildren().contains(tabData.homepageContent);

            if (oldUrl != null && !oldUrl.isEmpty() && !oldUrl.equals("about:blank")) {
                tabData.backStack.push(oldUrl);
                System.out.println("Pushed to back stack: " + oldUrl);
            } else if (isOnHomepage) {
                // If navigating from homepage, add homepage marker
                tabData.backStack.push("HOME_PAGE");
                System.out.println("Pushed to back stack: HOME_PAGE");
            } else {
                // When we're not on homepage but oldUrl is invalid,
                // use current engine location
                String currentLocation = tabData.engine.getLocation();
                if (currentLocation != null && !currentLocation.isEmpty() &&
                        !currentLocation.equals("about:blank")) {
                    tabData.backStack.push(currentLocation);
                    System.out.println("Pushed current location to back stack: " + currentLocation);
                }
            }

            // Clear forward stack on new navigation
            tabData.forwardStack.clear();

            System.out.println("Back Stack AFTER: " + tabData.backStack.size() + " items");
            System.out.println("=== END DEBUG ===");

            updateNavigationButtons(tabData.navBar, tabData.backStack, tabData.forwardStack);
        }
    }

}