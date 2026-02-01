package com.webBrowser;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

import java.net.URL;
import java.util.*;

public class HelloController implements Initializable {

    @FXML
    private TabPane tabPane;

    private BrowserManager browserManager;
    private UserManager userManager;
    private TabManager tabManager;
    private boolean[] isProgrammaticNavigation = {false};
    private TextField homepageSearchField; // Reference to homepage search field

    // Homepage URL constant
    private static final String HOMEPAGE_URL = "browser://home";
    private boolean  isHandlingBackNavigation = false ;

    @Override
    public void initialize(URL arg0, ResourceBundle arg1) {
        this.browserManager = new BrowserManager();
        this.tabManager = new TabManager(tabPane, browserManager);
        showLoginDialog();
    }

    private void showLoginDialog() {
        boolean loginSuccessful = false;

        while (!loginSuccessful) {
            Dialog<Map<String, String>> dialog = createLoginDialog();
            Optional<Map<String, String>> result = dialog.showAndWait();

            // If user clicked Cancel or closed dialog, exit applicatio
            if (result.isEmpty()) {
                javafx.application.Platform.exit();
                return;
            }

            // User clicked Login button
            Map<String, String> credentials = result.get();
            String action = credentials.get("action");
            String usernameInput = credentials.get("username");
            String passwordInput = credentials.get("password");

            if ("signup".equals(action)) {
                showRegistrationDialog();
                continue;
            }

            if (browserManager.loginUser(usernameInput, passwordInput)) {
                loginSuccessful = true;
                createNewTabWithHomepage();
                showAlert("Login Successful", "Welcome, " + browserManager.getUserManager().getCurrentUser() + "!");
            } else {
                showAlert("Login Failed", "Invalid username or password");
                // Loop continues - shows login dialog again
            }
        }
    }

    private Dialog<Map<String, String>> createLoginDialog() {
        Dialog<Map<String, String>> dialog = new Dialog<>();
        dialog.setTitle("Browser Login");
        dialog.setHeaderText("Please login to use the browser");

        ButtonType loginButtonType = new ButtonType("Login", ButtonBar.ButtonData.OK_DONE);
        ButtonType signupButtonType = new ButtonType("Create Account", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(loginButtonType,signupButtonType , ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField username = new TextField();
        username.setPromptText("Username");
        PasswordField password = new PasswordField();
        password.setPromptText("Password");

        grid.add(new Label("Username:"), 0, 0);
        grid.add(username, 1, 0);
        grid.add(new Label("Password:"), 0, 1);
        grid.add(password, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == loginButtonType) {
                Map<String, String> result = new HashMap<>();
                result.put("action", "login");
                result.put("username", username.getText());
                result.put("password", password.getText());
                return result;
            }
            else if(dialogButton == signupButtonType)
            {
                Map<String, String> result = new HashMap<>();
                result.put("action", "signup");
                result.put("username", username.getText());
                result.put("password", password.getText());
                return result;
            }
            return null;
        });

        return dialog;
    }

//    @FXML
//    public void createNewTab(ActionEvent event) {
//        createNewTabWithHomepage();
//    }

    public void createNewTabWithHomepage() {
        boolean isHomeTab = tabPane.getTabs().isEmpty();   // tabPane.getTabs() : this will fetch tabs and make list and isEmpty checks if list is empty
        Tab newTab = tabManager.createNewTab(isHomeTab);

        WebView webView = new WebView();
        WebEngine engine = webView.getEngine();
        webView.setPrefSize(800, 600);

        HBox navBar = createNavigationBar(engine);
        VBox homepageContent = createHomepageContent(engine);
        VBox bookmarksPanel = createBookmarksPanel(engine);
        VBox historyPanel = createHistoryPanel(engine);

        HBox mainContent = new HBox();
        VBox centerContent = new VBox();
        centerContent.getChildren().addAll(navBar, homepageContent);
        VBox.setVgrow(homepageContent, Priority.ALWAYS);
        HBox.setHgrow(centerContent, Priority.ALWAYS);

        mainContent.getChildren().addAll(centerContent);

        TabData tabData = tabManager.createTabData(newTab, engine, webView, mainContent, navBar,
                homepageContent, centerContent, bookmarksPanel, historyPanel);

        setupNavigationListeners(newTab, tabData, engine);

        newTab.setContent(mainContent);
        tabPane.getTabs().add(newTab);
        tabPane.getSelectionModel().select(newTab);

        // Set homepage URL in the navigation bar
        updateUrlFieldForHomepage(navBar);
    }

    private void setupNavigationListeners(Tab tab, TabData tabData, WebEngine engine) {
        engine.locationProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && !newValue.isEmpty()) {

                // Only ignore location changes during back navigation if it's NOT the homepage
                if (isHandlingBackNavigation && !newValue.equals(HOMEPAGE_URL)) {
                    System.out.println("Ignoring location change during back navigation: " + newValue);
                    return;
                }

                if (oldValue != null && oldValue.equals(newValue)) {
                    System.out.println("Ignoring duplicate URL: " + newValue);
                    return;
                }

                if (newValue.equals(HOMEPAGE_URL)) {
                    // Homepage navigation - switch to homepage view
                    if (!tabData.centerContent.getChildren().contains(tabData.homepageContent)) {
                        switchToHomepage(tabData.centerContent, tabData.navBar, tabData.homepageContent);
                        resetSearchBars(getUrlFieldFromNavBar(tabData.navBar));
                    }
                    //tab.setText("Home");
                } else if (!newValue.equals("about:blank")) {
                    // Regular website navigation
                    tabManager.updateTabTitle(tab, newValue);

                    boolean wasOnHomepage = tabData.centerContent.getChildren().contains(tabData.homepageContent);

                    if (wasOnHomepage|| !tabData.centerContent.getChildren().contains(tabData.webView)) {
                        // Actually switch to WebView and show website content
                        switchToWebView(tabData.centerContent, tabData.navBar, tabData.webView);
                    }

                    // Update URL field in navigation bar
                    updateUrlField(tabData.navBar, newValue);

                    // !isProgrammaticNavigation[0] it will be false when user searched new navigation but when he go back or forward it will be true so that it can prevent duplicate entries in databse
                    if (!isProgrammaticNavigation[0] ) {     //&& !isCachedPageFlash(oldValue, newValue)
                        String effectiveOldValue = wasOnHomepage ? HOMEPAGE_URL : oldValue;
                        NavigationManager.handleNewNavigation(tabData, effectiveOldValue, newValue);

                        // Use HistoryManager to add history (but not for homepage)
                        if (!newValue.equals(HOMEPAGE_URL)) {
                            browserManager.getHistoryManager().addHistory(newValue, extractDomainFromUrl(newValue));
                        }
                    }
                    NavigationManager.updateNavigationButtons(tabData.navBar, tabData.backStack, tabData.forwardStack);
                }
                isProgrammaticNavigation[0] = false;
            }
        });

        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTabSelected) -> {
            if (newTabSelected != null) {
                TabData selectedTabData = (TabData) newTabSelected.getUserData();
                if (selectedTabData != null) {
                    NavigationManager.updateNavigationButtons(selectedTabData.navBar,
                            selectedTabData.backStack, selectedTabData.forwardStack);

                    // Update URL field based on current view
                    if (selectedTabData.centerContent.getChildren().contains(selectedTabData.homepageContent)) {
                        updateUrlFieldForHomepage(selectedTabData.navBar);
                    } else {
                        // Update URL field with current page URL
                        String currentLocation = selectedTabData.engine.getLocation();
                        if (currentLocation != null && !currentLocation.equals("about:blank")) {
                            updateUrlField(selectedTabData.navBar, currentLocation);
                        }
                    }
                }
            }
        });
    }

    // Helper method to update URL field
    private void updateUrlField(HBox navBar, String url) {
        if (navBar.getChildren().size() > 4) {
            TextField urlField = (TextField) navBar.getChildren().get(4);
            urlField.setText(url);
        }
    }

    private void updateUrlFieldForHomepage(HBox navBar) {
        if (navBar.getChildren().size() > 4) {
            TextField urlField = (TextField) navBar.getChildren().get(4);
            urlField.setText(HOMEPAGE_URL);
        }
    }

    private HBox createNavigationBar(WebEngine engine) {
        HBox navBar = new HBox(10);
        navBar.setAlignment(Pos.CENTER_LEFT);
        navBar.setPadding(new Insets(10));
        navBar.getStyleClass().add("nav-bar");

        Button backButton = new Button("←");
        Button forwardButton = new Button("→");
        Button refreshButton = new Button("↻");
        Button homeButton = new Button("🏠");
        TextField urlField = new TextField();
        Button goButton = new Button("Go");
        Button newTabButton = new Button("+ Tab");
        Button bookmarksButton = new Button("⭐ Bookmarks");
        Button historyButton = new Button("📚 History");
        Button addBookmarkButton = new Button("➕");
        Button userButton = new Button("👤 " + (browserManager.getUserManager().getCurrentUser() != null ?
                browserManager.getUserManager().getCurrentUser() : "Guest"));

        // Apply CSS classes
        backButton.getStyleClass().add("nav-button");
        forwardButton.getStyleClass().add("nav-button");
        refreshButton.getStyleClass().add("nav-button");
        homeButton.getStyleClass().add("nav-button");
        goButton.getStyleClass().add("nav-button");
        newTabButton.getStyleClass().add("nav-button");

        // Special buttons with multiple classes
        bookmarksButton.getStyleClass().addAll("nav-button", "bookmark-button");
        historyButton.getStyleClass().addAll("nav-button", "history-button");
        addBookmarkButton.getStyleClass().addAll("nav-button", "history-button");
        userButton.getStyleClass().addAll("nav-button", "user-button");

        urlField.getStyleClass().add("text-field");
        urlField.setPromptText("Enter URL or search...");

        // Set button actions
        backButton.setOnAction(e -> goBack(engine, urlField));
        forwardButton.setOnAction(e -> goForward(engine, urlField));
        refreshButton.setOnAction(e -> refreshPage(engine));
        homeButton.setOnAction(e -> goHome(engine, urlField));
        urlField.setOnAction(e -> {
            String url = urlField.getText().trim();
            if (url.equals(HOMEPAGE_URL)) {
                goHome(engine, urlField);
            } else {
                clearWebEngineCache(engine);
                loadUrl(url, engine, urlField);
            }
        });

        goButton.setOnAction(e -> {
            String url = urlField.getText().trim();
            if (url.equals(HOMEPAGE_URL)) {
                goHome(engine, urlField);
            } else {
                clearWebEngineCache(engine);
                loadUrl(url, engine, urlField);
            }
        });
        newTabButton.setOnAction(e -> createNewTabWithHomepage());
        bookmarksButton.setOnAction(e -> toggleBookmarksPanel(engine));
        historyButton.setOnAction(e -> toggleHistoryPanel(engine));
        addBookmarkButton.setOnAction(e -> addCurrentPageToBookmarks(engine));
        userButton.setOnAction(e -> showUserMenu());

        // Set initial URL to homepage
        urlField.setText(HOMEPAGE_URL);
        HBox.setHgrow(urlField, Priority.ALWAYS);
        navBar.getChildren().addAll(backButton, forwardButton, refreshButton, homeButton,
                urlField, goButton, newTabButton, bookmarksButton,
                historyButton, addBookmarkButton, userButton);

        return navBar;
    }

    private VBox createHomepageContent(WebEngine engine) {
        VBox homepage = new VBox(20);
        homepage.setPadding(new Insets(40));
        homepage.setAlignment(Pos.TOP_CENTER);
        homepage.getStyleClass().add("homepage-container");

        Label welcomeLabel = new Label("Welcome to Web Browser");
        welcomeLabel.getStyleClass().add("main-title");

        HBox searchBox = createGoogleSearchBar(engine);
        Label popularLabel = new Label("Popular Sites");
        popularLabel.getStyleClass().add("section-title");

        GridPane popularGrid = createPopularSitesGrid(engine);

        homepage.getChildren().addAll(welcomeLabel, searchBox, popularLabel, popularGrid);
        return homepage;
    }

    private GridPane createPopularSitesGrid(WebEngine engine) {
        GridPane popularGrid = new GridPane();
        popularGrid.setHgap(15);
        popularGrid.setVgap(15);
        popularGrid.setAlignment(Pos.CENTER);
        popularGrid.getStyleClass().add("popular-sites-grid");

        int col = 0;
        int row = 0;
        for (String site : browserManager.getPopularSites()) {
            Button siteButton = new Button(site);
            siteButton.getStyleClass().add("nav-button");
            siteButton.setOnAction(e -> {
                String url = browserManager.getWebsiteUrl(site);
                // Clear cache before loading popular site
                clearWebEngineCache(engine);
                engine.load(url);
            });

            popularGrid.add(siteButton, col, row);
            col++;
            if (col > 2) {
                col = 0;
                row++;
            }
        }
        return popularGrid;
    }

    private HBox createGoogleSearchBar(WebEngine engine) {
        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER);
        searchBox.setPadding(new Insets(20, 0, 20, 0));
        searchBox.getStyleClass().add("search-box");

        TextField searchField = new TextField();
        searchField.setPromptText("Search Google or type a URL");
        searchField.setPrefWidth(500);
        searchField.setPrefHeight(45);
        searchField.getStyleClass().add("search-field");

        // Store reference to homepage search field
        this.homepageSearchField = searchField;

        Button searchButton = new Button("Google Search");
        searchButton.setPrefSize(140, 45);
        searchButton.getStyleClass().add("search-button");

        searchButton.setOnAction(e -> {
            String query = searchField.getText().trim();
            if (!query.isEmpty()) {
                String searchUrl = browserManager.processUrl(query);
                if (searchUrl != null) {
                    // Clear cache before loading search to prevent cached page flash
                    clearWebEngineCache(engine);

                    // Update URL field in navigation bar
                    TabData tabData = tabManager.getCurrentTabData();
                    if (tabData != null) {
                        TextField urlField = getUrlFieldFromNavBar(tabData.navBar);
                        if (urlField != null) {
                            urlField.setText(searchUrl);
                        }
                    }
                    engine.load(searchUrl);
                }
            }
        });

        searchField.setOnAction(e -> searchButton.fire());
        searchBox.getChildren().addAll(searchField, searchButton);
        return searchBox;
    }

    private VBox createBookmarksPanel(WebEngine engine) {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        panel.setPrefWidth(300);
        panel.getStyleClass().add("side-panel");

        Label title = new Label("Bookmarks");
        title.getStyleClass().add("panel-header");

        // Create the bookmarks list FIRST
        VBox bookmarksList = new VBox(5);
        refreshBookmarksList(bookmarksList, engine, "");

        // NEW: Search box for bookmarks
        HBox searchBox = new HBox(5);
        searchBox.setAlignment(Pos.CENTER_LEFT);

        TextField searchField = new TextField();
        searchField.setPromptText("Search bookmarks...");
        searchField.setPrefWidth(180);
        searchField.getStyleClass().add("search-field-small");

        Button searchButton = new Button("🔍");
        searchButton.getStyleClass().add("nav-button-small");
        searchButton.setOnAction(e -> refreshBookmarksList(bookmarksList, engine, searchField.getText()));

        Button clearButton = new Button("Clear");
        clearButton.getStyleClass().add("nav-button-small");
        clearButton.setOnAction(e -> {
            searchField.setText("");
            refreshBookmarksList(bookmarksList, engine, "");
        });

        searchField.setOnAction(e -> searchButton.fire());

        searchBox.getChildren().addAll(searchField, searchButton, clearButton);

        // Sort options
        HBox sortBox = new HBox(5);
        sortBox.setAlignment(Pos.CENTER_LEFT);

        Label sortLabel = new Label("Sort by:");
        sortLabel.getStyleClass().add("sort-label");

        Button sortByNameButton = new Button("Name");
        sortByNameButton.getStyleClass().add("nav-button-small");
        sortByNameButton.setOnAction(e -> showBookmarksSortedByName(bookmarksList, engine, searchField.getText()));

        Button sortByDateButton = new Button("Date");
        sortByDateButton.getStyleClass().add("nav-button-small");
        sortByDateButton.setOnAction(e -> refreshBookmarksList(bookmarksList, engine, searchField.getText()));

        sortBox.getChildren().addAll(sortLabel, sortByNameButton, sortByDateButton);

        // Create ScrollPane for bookmarks
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setContent(bookmarksList);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(350);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.getStyleClass().add("list-view");

        panel.getChildren().addAll(title, searchBox, sortBox, scrollPane);
        return panel;
    }

    private VBox createHistoryPanel(WebEngine engine) {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        panel.setPrefWidth(300);
        panel.getStyleClass().add("side-panel");

        Label title = new Label("History");
        title.getStyleClass().add("panel-header");

        // Create the history list FIRST
        VBox historyList = new VBox(5);
        refreshHistoryList(historyList, engine, "", "date");

        // Search box for history
        HBox searchBox = new HBox(5);
        searchBox.setAlignment(Pos.CENTER_LEFT);

        TextField searchField = new TextField();
        searchField.setPromptText("Search history...");
        searchField.setPrefWidth(180);
        searchField.getStyleClass().add("search-field-small");

        Button searchButton = new Button("🔍");
        searchButton.getStyleClass().add("nav-button-small");
        searchButton.setOnAction(e -> refreshHistoryList(historyList, engine, searchField.getText(), "date"));

        Button clearButton = new Button("Clear");
        clearButton.getStyleClass().add("nav-button-small");
        clearButton.setOnAction(e -> {
            searchField.setText("");
            refreshHistoryList(historyList, engine, "", "date");
        });

        searchField.setOnAction(e -> searchButton.fire());
        searchBox.getChildren().addAll(searchField, searchButton, clearButton);

        // Sort options for history
        HBox sortBox = new HBox(5);
        sortBox.setAlignment(Pos.CENTER_LEFT);

        Label sortLabel = new Label("Sort by:");
        sortLabel.getStyleClass().add("sort-label");

        Button sortByDateButton = new Button("Date");
        sortByDateButton.getStyleClass().add("nav-button-small");
        sortByDateButton.setOnAction(e -> refreshHistoryList(historyList, engine, searchField.getText(), "date"));

        Button sortByTitleButton = new Button("Title");
        sortByTitleButton.getStyleClass().add("nav-button-small");
        sortByTitleButton.setOnAction(e -> refreshHistoryList(historyList, engine, searchField.getText(), "title"));

        Button sortByUrlButton = new Button("URL");
        sortByUrlButton.getStyleClass().add("nav-button-small");
        sortByUrlButton.setOnAction(e -> refreshHistoryList(historyList, engine, searchField.getText(), "url"));

        sortBox.getChildren().addAll(sortLabel, sortByDateButton, sortByTitleButton, sortByUrlButton);

        // Clear History button
        Button clearHistory = new Button("Clear All History");
        clearHistory.getStyleClass().add("nav-button");
        clearHistory.setOnAction(e -> {
            if (browserManager.getHistoryManager().clearHistory()) {
                refreshHistoryList(historyList, engine, "", "date");
            }
        });

        // Create ScrollPane for history
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setContent(historyList);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(320);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.getStyleClass().add("list-view");

        panel.getChildren().addAll(title, searchBox, sortBox, clearHistory, scrollPane);
        return panel;
    }

    private void refreshBookmarksList(VBox container, WebEngine engine, String searchQuery) {
        container.getChildren().clear();
        List<Bookmark> bookmarks;

        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            bookmarks = browserManager.getBookmarkManager().searchBookmarks(searchQuery);

            // Add search result header
            Label searchHeader = new Label("Search results for: \"" + searchQuery + "\" (" + bookmarks.size() + " found)");
            searchHeader.getStyleClass().add("search-header");
            container.getChildren().add(searchHeader);
        } else {
            bookmarks = browserManager.getBookmarkManager().getUserBookmarks();
        }

        if (bookmarks.isEmpty()) {
            Label noResults = new Label(searchQuery.isEmpty() ? "No bookmarks yet" : "No bookmarks found");
            noResults.getStyleClass().add("no-results-label");
            container.getChildren().add(noResults);
            return;
        }

        for (Bookmark bookmark : bookmarks) {
            HBox bookmarkItem = createBookmarkItem(bookmark, engine);
            container.getChildren().add(bookmarkItem);
        }
    }

    // Method to show bookmarks sorted by name
    private void showBookmarksSortedByName(VBox container, WebEngine engine, String searchQuery) {
        container.getChildren().clear();
        List<Bookmark> bookmarks;

        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            bookmarks = browserManager.getBookmarkManager().searchBookmarks(searchQuery);
            // Sort the search results by name
            bookmarks.sort((b1, b2) -> b1.getName().compareToIgnoreCase(b2.getName()));
        } else {
            bookmarks = browserManager.getBookmarkManager().getBookmarksSortedByName();
        }

        if (bookmarks.isEmpty()) {
            Label noResults = new Label("No bookmarks found");
            noResults.getStyleClass().add("no-results-label");
            container.getChildren().add(noResults);
            return;
        }

        Label sortHeader = new Label("Sorted by Name (A-Z)");
        sortHeader.getStyleClass().add("sort-header");
        container.getChildren().add(sortHeader);

        for (Bookmark bookmark : bookmarks) {
            HBox bookmarkItem = createBookmarkItem(bookmark, engine);
            container.getChildren().add(bookmarkItem);
        }
    }

    // Helper method to create bookmark item
    private HBox createBookmarkItem(Bookmark bookmark, WebEngine engine) {
        HBox bookmarkItem = new HBox(10);
        bookmarkItem.setAlignment(Pos.CENTER_LEFT);
        bookmarkItem.getStyleClass().add("bookmark-item");
        bookmarkItem.setPrefWidth(270);

        // Favicon simulation
        String domain = extractDomainFromUrl(bookmark.getUrl());
        String faviconText = domain.length() > 0 ? domain.substring(0, 1).toUpperCase() : "?";

        Label favicon = new Label(faviconText);
        favicon.getStyleClass().add("favicon");
        favicon.setPrefSize(20, 20);
        favicon.setAlignment(Pos.CENTER);

        VBox textContainer = new VBox(2);
        textContainer.setPrefWidth(150);

        Label nameLabel = new Label(bookmark.getName());
        nameLabel.setMaxWidth(150);
        nameLabel.setWrapText(true);
        nameLabel.getStyleClass().add("bookmark-name");

        Label urlLabel = new Label(bookmark.getUrl());
        urlLabel.setMaxWidth(150);
        urlLabel.setWrapText(true);
        urlLabel.setStyle("-fx-font-size: 9px; -fx-text-fill: #5f6368;");

        textContainer.getChildren().addAll(nameLabel, urlLabel);

        Button goButton = new Button("Go");
        goButton.getStyleClass().add("nav-button-small");
        goButton.setPrefWidth(40);
        goButton.setOnAction(e -> engine.load(bookmark.getUrl()));

        Button deleteButton = new Button("✕");
        deleteButton.getStyleClass().add("delete-button-small");
        deleteButton.setPrefWidth(25);
        deleteButton.setOnAction(e -> {
            browserManager.getBookmarkManager().deleteBookmark(bookmark.getUrl());
            // Refresh the list
            VBox parentContainer = (VBox) bookmarkItem.getParent();
            refreshBookmarksList(parentContainer, engine, "");
        });

        bookmarkItem.getChildren().addAll(favicon, textContainer, goButton, deleteButton);
        return bookmarkItem;
    }

    // Helper method to extract domain from URL
    private String extractDomainFromUrl(String url) {
        try {
            java.net.URI uri = new java.net.URI(url);
            String domain = uri.getHost();
            return domain != null ? domain.replace("www.", "") : "Unknown";
        } catch (Exception e) {
            return "Unknown";
        }
    }

    private void refreshHistoryList(VBox container, WebEngine engine, String searchQuery, String sortBy) {
        container.getChildren().clear();
        DoublyLinkedList<HistoryEntry> history;  //CHANGED TO DLL

        // Get history based on search and sort
        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            history = browserManager.getHistoryManager().searchHistory(searchQuery);
        } else {
            switch (sortBy) {
                case "title":
                    history = browserManager.getHistoryManager().getHistorySortedByTitle();
                    break;
                case "url":
                    history = browserManager.getHistoryManager().getHistorySortedByUrl();
                    break;
                case "date":
                default:
                    history = browserManager.getHistoryManager().getUserHistory();
                    break;
            }
        }

        // Add header with search/sort info
        if (!searchQuery.isEmpty()) {
            Label searchHeader = new Label("Search: \"" + searchQuery + "\" (" + history.size() + " found)");
            searchHeader.getStyleClass().add("search-header");
            container.getChildren().add(searchHeader);
        } else {
            String sortText = "Sorted by " +
                    (sortBy.equals("title") ? "Title (A-Z)" :
                            sortBy.equals("url") ? "URL (A-Z)" : "Date (newest first)");
            Label sortHeader = new Label(sortText);
            sortHeader.getStyleClass().add("sort-header");
            container.getChildren().add(sortHeader);
        }

        if (history.isEmpty()) {
            Label noResults = new Label(searchQuery.isEmpty() ? "No history yet" : "No history found");
            noResults.getStyleClass().add("no-results-label");
            container.getChildren().add(noResults);
            return;
        }

        // ITERATE THROUGH DLL
        java.util.List<HistoryEntry> historyList = history.toList();
        for (HistoryEntry entry : historyList) {
            HBox historyItem = createHistoryItem(entry, engine);
            container.getChildren().add(historyItem);
        }
    }

    // Method to delete individual history entry
    private boolean deleteHistoryEntry(String url) {
        DoublyLinkedList<HistoryEntry> allHistory = browserManager.getHistoryManager().getUserHistory();
        browserManager.getHistoryManager().clearHistory();

        boolean success = true;
        java.util.List<HistoryEntry> historyList = allHistory.toList();
        for (HistoryEntry entry : historyList) {
            if (!entry.getUrl().equals(url)) {
                if (!browserManager.getHistoryManager().addHistory(entry.getUrl(), entry.getTitle())) {
                    success = false;
                }
            }
        }

        if (success) {
            showAlert("Success", "History entry deleted");
        } else {
            showAlert("Error", "Failed to delete history entry");
        }

        return success;
    }

    // Helper method to create history item
    private HBox createHistoryItem(HistoryEntry entry, WebEngine engine) {
        HBox historyItem = new HBox(10);
        historyItem.setAlignment(Pos.CENTER_LEFT);
        historyItem.getStyleClass().add("history-item");
        historyItem.setPrefWidth(270);

        // Favicon simulation
        String domain = extractDomainFromUrl(entry.getUrl());
        String faviconText = domain.length() > 0 ? domain.substring(0, 1).toUpperCase() : "?";

        Label favicon = new Label(faviconText);
        favicon.getStyleClass().add("favicon");
        favicon.setPrefSize(20, 20);
        favicon.setAlignment(Pos.CENTER);

        VBox textContainer = new VBox(2);
        textContainer.setPrefWidth(150);

        Label titleLabel = new Label(entry.getTitle());
        titleLabel.setMaxWidth(150);
        titleLabel.setWrapText(true);
        titleLabel.getStyleClass().add("bookmark-name");

        Label urlLabel = new Label(entry.getUrl());
        urlLabel.setMaxWidth(150);
        urlLabel.setWrapText(true);
        urlLabel.setStyle("-fx-font-size: 9px; -fx-text-fill: #5f6368;");

        // Date label
        Label dateLabel = new Label(formatDate(entry.getVisitedAt()));
        dateLabel.setStyle("-fx-font-size: 8px; -fx-text-fill: #9aa0a6;");

        textContainer.getChildren().addAll(titleLabel, urlLabel, dateLabel);

        Button goButton = new Button("Go");
        goButton.getStyleClass().add("nav-button-small");
        goButton.setPrefWidth(40);
        goButton.setOnAction(e -> engine.load(entry.getUrl()));

        Button deleteButton = new Button("✕");
        deleteButton.getStyleClass().add("delete-button-small");
        deleteButton.setPrefWidth(25);
        deleteButton.setOnAction(e -> {
            if (deleteHistoryEntry(entry.getUrl())) {
                // Refresh the current view
                VBox parent = (VBox) historyItem.getParent();
                refreshHistoryList(parent, engine, "", "date");
            }
        });

        historyItem.getChildren().addAll(favicon, textContainer, goButton, deleteButton);
        return historyItem;
    }

    // Helper method to format date
    private String formatDate(java.sql.Timestamp timestamp) {
        if (timestamp == null) return "Unknown date";

        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("MMM dd, HH:mm");
            return sdf.format(new java.util.Date(timestamp.getTime()));
        } catch (Exception e) {
            return "Unknown date";
        }
    }

    private long lastBackClickTime = 0;
    private static final long MIN_BACK_CLICK_INTERVAL = 300; // 300ms minimum between back clicks

    // Navigation methods with homepage URL support
    private void goBack(WebEngine engine, TextField urlField) {
        // Prevent rapid successive back clicks that might interfere with navigation
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastBackClickTime < MIN_BACK_CLICK_INTERVAL || isHandlingBackNavigation) {
            System.out.println("Back click ignored - too soon after previous click");
            return; // Ignore rapid successive clicks
        }
        lastBackClickTime = currentTime;

        TabData tabData = tabManager.getCurrentTabData();
        if (tabData != null) {
            String previousUrl = NavigationManager.handleBackNavigation(tabData);

            if (previousUrl != null) {
                isProgrammaticNavigation[0] = true;
                isHandlingBackNavigation = true;

                // Cancel any ongoing page load before navigating back
                try {
                    if (engine.getLoadWorker().isRunning()) {
                        System.out.println("Cancelling ongoing page load...");
                        engine.getLoadWorker().cancel();
                        // Small delay to ensure cancellation takes effect
                        try {
                            Thread.sleep(50);

                        } catch (InterruptedException ex) {
                            Thread.currentThread().interrupt();
                        }
                    }
                } catch (Exception e) {
                    System.out.println("Error cancelling load: " + e.getMessage());
                }

                if (previousUrl.equals("HOME_PAGE") || previousUrl.equals(HOMEPAGE_URL)) {
                    // Actually load the homepage URL into WebEngine
                    engine.load(HOMEPAGE_URL);
                    // Reset search bars
                    resetSearchBars(urlField);
                    System.out.println("Navigating back to HOMEPAGE");
                } else {

                    // NAVIGATING BACK TO WEBSITE: Ensure WebView is visible
                    System.out.println("Navigating back to: " + previousUrl);

                    // Check if we're currently showing homepage UI
                    boolean isCurrentlyOnHomepage = tabData.centerContent.getChildren().contains(tabData.homepageContent);
                    if (isCurrentlyOnHomepage) {
                        System.out.println("Switching from homepage UI to WebView UI");
                        switchToWebView(tabData.centerContent, tabData.navBar, tabData.webView);
                    } else {
                        // Already on WebView, make sure it's in the UI
                        if (!tabData.centerContent.getChildren().contains(tabData.webView)) {
                            System.out.println("WebView not found, adding to UI");
                            switchToWebView(tabData.centerContent, tabData.navBar, tabData.webView);
                        }
                    }

                    engine.load(previousUrl);
                    updateUrlField(tabData.navBar, previousUrl);
                    System.out.println("Navigating back to: " + previousUrl);
                }

                NavigationManager.updateNavigationButtons(tabData.navBar, tabData.backStack, tabData.forwardStack);
                new Thread(() -> {
                    try {
                        Thread.sleep(2000); // Wait 2 seconds for any redirects to complete
                        isHandlingBackNavigation = false;
                        System.out.println("Back navigation handling completed");
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }).start();
            } else {
                // If no back history, go to homepage
                System.out.println("No back history - going to homepage");
                goHome(engine, urlField);
            }
        }
    }

    private void goForward(WebEngine engine, TextField urlField) {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastBackClickTime < MIN_BACK_CLICK_INTERVAL || isHandlingBackNavigation) {
            System.out.println("Forward click ignored - navigation in progress");
            return;
        }
        lastBackClickTime = currentTime;

        TabData tabData = tabManager.getCurrentTabData();
        if (tabData != null) {
            String nextUrl = NavigationManager.handleForwardNavigation(tabData);

            if (nextUrl != null) {
                isProgrammaticNavigation[0] = true;
                isHandlingBackNavigation = true;

                // Cancel any ongoing load
                try {
                    if (engine.getLoadWorker().isRunning()) {
                        System.out.println("Cancelling ongoing page load for forward navigation...");
                        engine.getLoadWorker().cancel();
                        try {
                            Thread.sleep(100);
                        } catch (InterruptedException ex) {
                            Thread.currentThread().interrupt();
                        }
                    }
                } catch (Exception e) {
                    System.out.println("Error cancelling load: " + e.getMessage());
                }

                // Ensure WebView is visible BEFORE loading
                if (!nextUrl.equals("HOME_PAGE") && !nextUrl.equals(HOMEPAGE_URL)) {
                    if (tabData.centerContent.getChildren().contains(tabData.homepageContent)) {
                        System.out.println("Switching from homepage to WebView for forward navigation");
                        switchToWebView(tabData.centerContent, tabData.navBar, tabData.webView);
                    }
                }

                if (nextUrl.equals("HOME_PAGE") || nextUrl.equals(HOMEPAGE_URL)) {
                    System.out.println("Navigating forward to HOMEPAGE");
                    engine.load(HOMEPAGE_URL);
                    resetSearchBars(urlField);
                } else {
                    System.out.println("Navigating forward to: " + nextUrl);
                    engine.load(nextUrl);
                    updateUrlField(tabData.navBar, nextUrl);
                }

                NavigationManager.updateNavigationButtons(tabData.navBar, tabData.backStack, tabData.forwardStack);

                new Thread(() -> {
                    try {
                        Thread.sleep(2000);
                        isHandlingBackNavigation = false;
                        System.out.println("Forward navigation handling completed");
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }).start();
            } else {
                System.out.println("No forward history available");
            }
        }
    }

    private void refreshPage(WebEngine engine) {
        TabData tabData = tabManager.getCurrentTabData();
        if (tabData != null) {
            String currentLocation = engine.getLocation();

            // Primary detection: Use WebEngine location
            if (currentLocation != null && currentLocation.equals(HOMEPAGE_URL)) {
                // On homepage - focus the search field
                System.out.println("Refreshing homepage...");
                if (homepageSearchField != null) {
                    homepageSearchField.requestFocus();
                }
            } else if (currentLocation != null && !currentLocation.isEmpty() &&
                    !currentLocation.equals("about:blank")) {
                // On regular webpage - reload
                System.out.println("Refreshing webpage: " + currentLocation);
                engine.reload();
            } else {
                // Fallback: Check UI state if WebEngine location is unclear
                System.out.println("Using UI-based detection fallback...");
                if (tabData.centerContent.getChildren().contains(tabData.homepageContent)) {
                    // UI shows homepage
                    System.out.println("Refreshing homepage (UI detection)...");
                    if (homepageSearchField != null) {
                        homepageSearchField.requestFocus();
                    }
                } else {
                    // UI shows web content
                    System.out.println("Refreshing webpage (UI detection)...");
                    engine.reload();
                }
            }
        }
    }

    private void goHome(WebEngine engine, TextField urlField) {
        TabData tabData = tabManager.getCurrentTabData();
        if (tabData != null) {
            String currentUrl = engine.getLocation();
            boolean isOnWebpage = !tabData.centerContent.getChildren().contains(tabData.homepageContent);
            if (isOnWebpage && currentUrl != null && !currentUrl.isEmpty() && !currentUrl.equals("about:blank")) {
                tabData.backStack.push(currentUrl);
                System.out.println("Pushed to back stack: " + currentUrl);
            } else if (isOnWebpage) {
                tabData.backStack.push(HOMEPAGE_URL);
                System.out.println("Pushed HOMEPAGE to back stack");
            } else {
                System.out.println("Nothing pushed to back stack");
            }

            System.out.println("Back stack size after: " + tabData.backStack.size());
            System.out.println("=== END DEBUG ===");

            // Actually load the homepage URL
            engine.load(HOMEPAGE_URL);

            // Clear forward stack when going home
            tabData.forwardStack.clear();

            // Update button states
            NavigationManager.updateNavigationButtons(tabData.navBar, tabData.backStack, tabData.forwardStack);

            // Hide side panels
            hideSidePanels(engine);
        }
    }

    private void loadUrl(String url, WebEngine engine, TextField urlField) {
        String processedUrl = browserManager.processUrl(url);
        if (processedUrl != null) {
            engine.load(processedUrl);
            hideSidePanels(engine);
        }
    }

    private TextField getUrlFieldFromNavBar(HBox navBar) {
        if (navBar.getChildren().size() > 4) {
            return (TextField) navBar.getChildren().get(4);
        }
        return null;
    }

    // Method to reset both search bars to default state
    private void resetSearchBars(TextField navBarUrlField) {
        // Reset navigation bar URL field to homepage URL
        if (navBarUrlField != null) {
            navBarUrlField.setText(HOMEPAGE_URL);
        }

        // Reset homepage search field
        if (homepageSearchField != null) {
            homepageSearchField.setText("");
            homepageSearchField.setPromptText("Search Google or type a URL");
        }
    }

    // UI helper methods
    private void toggleBookmarksPanel(WebEngine engine) {
        TabData tabData = tabManager.getCurrentTabData();
        if (tabData != null) {
            HBox mainContent = tabData.mainContent;
            VBox bookmarksPanel = tabData.bookmarksPanel;

            if (mainContent.getChildren().contains(bookmarksPanel)) {
                mainContent.getChildren().remove(bookmarksPanel);
                // Refresh bookmarks list when closing panel
                ScrollPane scrollPane = (ScrollPane) bookmarksPanel.getChildren().get(3); // Fixed index
                VBox bookmarksList = (VBox) scrollPane.getContent();
                refreshBookmarksList(bookmarksList, engine, "");
            } else {
                if (mainContent.getChildren().contains(tabData.historyPanel)) {
                    mainContent.getChildren().remove(tabData.historyPanel);
                }
                mainContent.getChildren().add(0, bookmarksPanel);
                // Refresh bookmarks list when opening panel
                ScrollPane scrollPane = (ScrollPane) bookmarksPanel.getChildren().get(3); // Fixed index
                VBox bookmarksList = (VBox) scrollPane.getContent();
                refreshBookmarksList(bookmarksList, engine, "");
            }
        }
    }

    private void toggleHistoryPanel(WebEngine engine) {
        TabData tabData = tabManager.getCurrentTabData();
        if (tabData != null) {
            HBox mainContent = tabData.mainContent;
            VBox historyPanel = tabData.historyPanel;

            if (mainContent.getChildren().contains(historyPanel)) {
                mainContent.getChildren().remove(historyPanel);
            } else {
                if (mainContent.getChildren().contains(tabData.bookmarksPanel)) {
                    mainContent.getChildren().remove(tabData.bookmarksPanel);
                }
                mainContent.getChildren().add(0, historyPanel);
                // Refresh history list when opening panel
                ScrollPane scrollPane = (ScrollPane) historyPanel.getChildren().get(4); // Fixed index
                VBox historyList = (VBox) scrollPane.getContent();
                refreshHistoryList(historyList, engine, "", "date");
            }
        }
    }

    private void switchToWebView(VBox centerContent, HBox navBar, WebView webView) {
        centerContent.getChildren().clear();
        centerContent.getChildren().add(navBar);
        centerContent.getChildren().add(webView);
        VBox.setVgrow(webView, Priority.ALWAYS);
    }

    private void switchToHomepage(VBox centerContent, HBox navBar, VBox homepageContent) {
        centerContent.getChildren().clear();
        centerContent.getChildren().addAll(navBar, homepageContent);
        VBox.setVgrow(homepageContent, Priority.ALWAYS);
        // Reset search fields when showing homepage
        resetSearchBars(getUrlFieldFromNavBar(navBar));
    }

    private void hideSidePanels(WebEngine engine) {
        TabData tabData = tabManager.getCurrentTabData();
        if (tabData != null) {
            tabData.mainContent.getChildren().remove(tabData.bookmarksPanel);
            tabData.mainContent.getChildren().remove(tabData.historyPanel);
        }
    }

    private void showUserMenu() {
        ContextMenu userMenu = new ContextMenu();

        MenuItem logoutItem = new MenuItem("Logout");
        logoutItem.setOnAction(e -> {
            browserManager.logout();
            tabPane.getTabs().clear();
            showLoginDialog();
        });

        MenuItem registerItem = new MenuItem("Register New User");
        registerItem.setOnAction(e -> showRegistrationDialog());

        userMenu.getItems().addAll(registerItem, logoutItem);

        TabData tabData = tabManager.getCurrentTabData();
        if (tabData != null) {
            HBox navBar = tabData.navBar;
            Button userButton = (Button) navBar.getChildren().get(navBar.getChildren().size() - 1);
            userMenu.show(userButton, javafx.geometry.Side.BOTTOM, 0, 0);
        }
    }

    private void showRegistrationDialog() {
        Dialog<Map<String, String>> dialog = new Dialog<>();
        dialog.setTitle("User Registration");
        dialog.setHeaderText("Create a new account");

        ButtonType registerButtonType = new ButtonType("Register", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(registerButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField username = new TextField();
        username.setPromptText("Username");
        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        PasswordField confirmPassword = new PasswordField();
        confirmPassword.setPromptText("Confirm Password");

        grid.add(new Label("Username:"), 0, 0);
        grid.add(username, 1, 0);
        grid.add(new Label("Password:"), 0, 1);
        grid.add(password, 1, 1);
        grid.add(new Label("Confirm Password:"), 0, 2);
        grid.add(confirmPassword, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == registerButtonType) {
                if (DatabaseConnection.validateUserExists(username.getText())) {
                    showAlert("Registration Failed", "Username '" + username.getText() + "' already exists!");
                    return null;
                }
                if (!password.getText().equals(confirmPassword.getText())) {
                    showAlert("Registration Failed", "Passwords do not match!");
                    return null;
                }
                if (username.getText().length() < 3 || password.getText().length() < 3) {
                    showAlert("Registration Failed", "Username and password must be at least 3 characters long!");
                    return null;
                }

                Map<String, String> result = new HashMap<>();
                result.put("username", username.getText());
                result.put("password", password.getText());
                return result;
            }
            return null;
        });

        Optional<Map<String, String>> result = dialog.showAndWait();

        result.ifPresent(credentials -> {
            String usernameInput = credentials.get("username");
            String passwordInput = credentials.get("password");

            if (browserManager.registerUser(usernameInput, passwordInput)) {
                showAlert("Registration Successful", "Account created for: " + usernameInput);
            } else {
                showAlert("Registration Failed", "Failed to create account!");
            }
        });
    }

    private void addCurrentPageToBookmarks(WebEngine engine) {
        String currentUrl = engine.getLocation();
        String currentTitle = getPageTitle(engine);

        // Don't allow bookmarking the homepage
        if (currentUrl != null && !currentUrl.isEmpty() && !currentUrl.equals("about:blank") && !currentUrl.equals(HOMEPAGE_URL)) {
            // Use BookmarkManager to check existence
            if (browserManager.getBookmarkManager().isBookmarkExists(currentUrl)) {
                showAlert("Bookmark Exists", "This page is already bookmarked!");
                return;
            }

            TextInputDialog dialog = new TextInputDialog(currentTitle);
            dialog.setTitle("Add Bookmark");
            dialog.setHeaderText("Add current page to bookmarks");
            dialog.setContentText("Bookmark name:");
            dialog.getEditor().setText(currentTitle);

            Optional<String> result = dialog.showAndWait();
            if (result.isPresent() && !result.get().trim().isEmpty()) {
                String bookmarkName = result.get().trim();
                if (browserManager.getBookmarkManager().addBookmark(bookmarkName, currentUrl)) {
                    showAlert("Success", "Bookmark added: " + bookmarkName);
                } else {
                    showAlert("Error", "Failed to add bookmark");
                }
            }
        } else {
            showAlert("Error", "Cannot bookmark the homepage or empty page");
        }
    }

    private String getPageTitle(WebEngine engine) {
        String title = engine.getTitle();
        return title != null && !title.isEmpty() ? title : "Untitled Page";
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Method to clear WebEngine cache before new navigation
    private void clearWebEngineCache(WebEngine engine) {
        if (engine != null) {
            try {
                // Clear the web engine's cache and history
                engine.getHistory().getEntries().clear();

                // Load a blank page first to clear any pending content
                engine.load("about:blank");

                // Small delay to ensure blank page loads
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            } catch (Exception e) {
                System.out.println("Cache clearing failed: " + e.getMessage());
            }
        }
    }

}