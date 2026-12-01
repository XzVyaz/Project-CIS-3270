package org.example.javafx_ui;

// Holds the currently logged-in User across JavaFX scene transitions (Admin or Customer)
public class UserSession {

    private static User currentUser;

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void clearSession() {
        currentUser = null;
    }
}
