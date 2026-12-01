package util;

import model.User;

/** Menyimpan user yang sedang login (session aplikasi). */
public final class UserSession {

    private static User current;

    private UserSession() {
    }

    public static void login(User user) {
        current = user;
    }

    public static void logout() {
        current = null;
    }

    public static User getUser() {
        return current;
    }

    public static boolean isLoggedIn() {
        return current != null;
    }

    public static boolean isAdmin() {
        return current != null && "ADMIN".equalsIgnoreCase(current.getRole());
    }
}
