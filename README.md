# 🌐 JavaFX Web Browser — DSA Final Project

## 🧾 One-Line Summary
A **JavaFX-based desktop Web Browser** built as a DSA project that implements **stacks, queues, linked lists**, and tab management with **MySQL database** integration for history, bookmarks, and user data.

---

## 📑 Table of Contents
1. [📖 Overview](#-overview)
2. [❗ Problem Statement](#-problem-statement)
3. [📊 Core Data Structures Used](#-core-data-structures-used)
4. [🛠️ Tools & Technologies](#%EF%B8%8F-tools--technologies)
5. [⚙️ Features](#%EF%B8%8F-features)
6. [📂 Project Structure](#-project-structure)
7. [🗄️ Database Setup](#%EF%B8%8F-database-setup)
8. [▶️ How to Run the Project](#%EF%B8%8F-how-to-run-the-project)
9. [🖥️ Dashboard / Model / Output](#%EF%B8%8F-dashboard--model--output)
10. [✅ Results & Conclusion](#-results--conclusion)
11. [🚀 Future Improvements](#-future-improvements)
12. [👤 Author](#-author)

---


## 📖 Overview

This project is a **Data Structures & Algorithms (DSA) Final Project Web Browser** developed using **JavaFX**. It simulates a functional desktop web browser while demonstrating the practical implementation of core data structures in a real-world application.

The browser supports:

- Multiple tab browsing
- Back and forward navigation
- History tracking
- Bookmark management
- User management with persistent storage

The system integrates **JavaFX for GUI**, **custom-built data structures**, and **MySQL database connectivity using JDBC** to create a complete desktop application that resembles the internal working of modern web browsers.

This project bridges the gap between **DSA theory** and **practical software development**.

---

## ❗ Problem Statement

Modern web browsers rely heavily on efficient data structures to manage navigation, history, bookmarks, and multiple tabs seamlessly. However, these concepts are often studied theoretically in Data Structures & Algorithms courses without seeing how they are applied in real software systems.

This project solves that gap by implementing a desktop web browser that uses custom-built data structures to handle core browser functionalities.

The system demonstrates:

- Stack implementation for back and forward navigation
- Queue implementation for maintaining browsing history
- Doubly Linked List for bookmark storage and management
- Structured tab handling for multi-tab browsing
- Database integration for persistent storage of user data

By combining these elements, the project shows how fundamental DSA concepts power real-world applications like web browsers.

---

## 📊 Core Data Structures Used

One of the main objectives of this project is to demonstrate how fundamental **Data Structures** are used inside real-world applications like web browsers.  
Each major browser feature is powered by a custom-implemented data structure.

| 🔧 Browser Functionality        | 🧠 Data Structure        | 📄 Implementation File     | 🎯 Purpose |
|---------------------------------|--------------------------|-----------------------------|------------|
| Back / Forward Navigation       | Custom Stack             | `CustomStack.java`         | Stores previously visited pages to enable backward and forward movement |
| Browsing History Tracking       | Custom Queue             | `CustomQueue.java`         | Maintains ordered record of visited websites |
| Bookmark Management             | Doubly Linked List       | `DoublyLinkedList.java`    | Efficient insertion, deletion, and traversal of bookmarks |
| Multi-Tab Handling              | Tab Manager Structure    | `TabManager.java`          | Manages creation and switching between browser tabs |
| Navigation Control System       | Navigation Manager       | `NavigationManager.java`   | Coordinates page loading and navigation flow |

---

## 🛠️ Tools & Technologies

This project combines modern GUI development with database integration and core Java programming concepts.

| 🛠️ Category            | 🚀 Technology Used                     |
|------------------------|-----------------------------------------|
| Programming Language   | Java (JDK 8+)                          |
| GUI Framework          | JavaFX (WebView, Scene Builder, CSS)   |
| Data Structures        | Custom Stack, Queue, Doubly Linked List|
| Database               | MySQL                                  |
| Database Connectivity  | JDBC                                   |
| Build Tool             | Maven (`pom.xml`)                      |
| IDE                    | IntelliJ IDEA                          |
| Version Control        | Git & GitHub                           |
| Styling                | JavaFX CSS (`dashboard.css`)           |
| Platform               | Windows / Linux / macOS                |

---

## ⚙️ Features

The JavaFX Web Browser provides a rich set of features that closely resemble the internal behavior of modern web browsers while demonstrating DSA concepts.

- 🌐 Multi-tab browsing system
- ⬅️ Back and ➡️ Forward navigation using custom stack
- 🕘 Browsing history tracking using custom queue
- ⭐ Bookmark management using doubly linked list
- 👤 User management and session handling
- 💾 Persistent data storage with MySQL database
- 🎨 Modern and responsive JavaFX UI with custom CSS styling
- 🔍 Search bar for quick website access
- 📂 Organized architecture with dedicated manager classes
- ⚡ Smooth navigation and tab switching
- 🧩 Modular, object-oriented design for easy maintenance and extension

---

## 📂 Project Structure

The repository is organized in a clean and professional manner to clearly separate source code, database files, and documentation.

```text
    📦 Javafx-web-browser
    ├── 📁 src         # Java source code
    ├── 📁 docs        # video, PPT 
    ├── 📁 database    # SQL dump files
    ├── 📄 .gitignore
    ├── 📄 README.md
    └── 📄 pom.xml # Maven configuration
```
---

## 🗄️ Database Setup

This application uses a **MySQL database** to store persistent data such as:

- 👤 User information  
- 🕘 Browsing history  
- ⭐ Bookmarks  

Follow the steps below to correctly configure the database before running the project.

---

### 🔹 Step 1 — Create the Database

Open MySQL and execute the following command:

```sql
    CREATE DATABASE WebBrowserDB;
```
### 🔹 Step 2 — Import the SQL Dump

1. Navigate to the `database/` folder in this repository.
2. Locate the provided `.sql` file.
3. Import it into the newly created **WebBrowserDB** database using **MySQL Workbench** or the command line.

### 🔹 Step 3 — Configure Database Connection

Open the following file in the project:

-DatabaseConnection.java

    Update the database credentials according to your local setup:

    ```java
        String url = "jdbc:mysql://localhost:3306/WebBrowserDB";
        String user = "root";
        String password = "your_password";
    ```
- Save the file after editing.

---

## ▶️ How to Run the Project

Follow these steps to run the JavaFX Web Browser on your system.

### ✅ Prerequisites

Make sure the following are installed:

- Java JDK 8 or higher
- MySQL Server
- Maven
- IntelliJ IDEA (recommended)

---

### 🚀 Steps to Run

1. Clone the repository

```bash
    git clone https://github.com/TalhaIrfan-dev/Javafx-web-browser.git
```
2. Open the project in **IntelliJ IDEA**

3. Allow **Maven** to download all dependencies from `pom.xml`

4. Complete the **Database Setup** steps mentioned above.

5. Locate and run the main file:
    **HelloApplication.java**   

6.💡 If dependencies don’t download automatically, run:
    mvn clean install

🎉 The JavaFX Web Browser application will start successfully.

---

## 🖥️ Dashboard / Model / Output

### 🧭 Application UI Preview

The application provides a modern **JavaFX-based graphical user interface** that simulates the working of a real web browser.

It includes dedicated interface components for:

- 🌐 Multi-tab browsing system
- ⬅️➡️ Back and Forward navigation controls
- 🔍 Search bar for quick website access
- ⭐ Bookmark side panel
- 🕘 Browsing history panel
- 👤 User session handling
- 🎨 Styled interface using custom JavaFX CSS

Each component works together to provide smooth navigation, tab switching, and real-time interaction with stored data from the MySQL database.

---

### 🎥 Video Demonstration

A complete video walkthrough of the application is included in this repository, demonstrating:

- Tab creation and switching
- Stack-based back and forward navigation
- Queue-based history tracking
- Linked list bookmark management
- Real-time database connectivity using JDBC
- JavaFX UI responsiveness and layout design

📹 **Video Demo:**  
[Click here to watch the demo](docs/Web_browser_Demo.mp4)

---

## ✅ Results & Conclusion

The JavaFX Web Browser project successfully demonstrates how core **Data Structures & Algorithms** are used in real-world software applications.

By implementing a working browser, this project connects theoretical DSA concepts with practical implementation using JavaFX and MySQL database integration.

The project effectively showcases:

- Stack usage for back and forward navigation
- Queue usage for browsing history management
- Doubly linked list for bookmark handling
- Tab management and navigation control
- GUI development using JavaFX with modern styling
- Persistent data storage using JDBC and MySQL
- Clean, modular, object-oriented design

Overall, this project fulfills its academic objective by transforming DSA theory into a functional desktop application that resembles the internal behavior of modern web browsers.

---

## 🚀 Future Improvements

This project provides a strong foundation for further enhancements. Some possible future improvements include:

- Adding a download manager
- Implementing incognito/private browsing mode
- Persisting open tabs between sessions
- Enhancing UI/UX with additional themes and layouts
- Adding search and filtering options in history and bookmarks
- Integrating a custom search engine feature
- Improving error handling and security
- Converting the project into a full MVC architecture
- Developing a web or mobile version of the browser

---

## 👤 Author

**Talha Irfan**  
*BS Software Engineering — Sukkur IBA University*  
- 💼 LinkedIn: https://www.linkedin.com/in/talha-irfan-dev/
- 🌐 GitHub: https://github.com/TalhaIrfan-dev  
- ✉️ Email: talhairfanchoudry@gmail.com  
- 📍 Location: Sukkur, Pakistan
