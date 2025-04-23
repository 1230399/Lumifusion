package utils;

public abstract class NotificationService {

    public static void warning(String message) {
        System.out.println("⚠️ WARNING: " + message);
    }

    public static void info(String message) {
        System.out.println("ℹ️ INFO: " + message);
    }

    public static void error(String message) {
        System.out.println("❌ ERROR: " + message);
    }
}