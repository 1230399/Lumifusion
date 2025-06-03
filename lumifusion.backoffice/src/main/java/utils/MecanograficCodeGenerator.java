package utils;

public abstract class MecanograficCodeGenerator {

    public static String generateUpcomingMecanograficCode(int next, String initialCharacters) {
        return String.format(initialCharacters + "-%08d", next);
    }

    public static String generateUpcomingMecanograficCodeWithYear(int next, int year, String initialCharacters) {
        return String.format(initialCharacters + "-%03d/%d", next, year);
    }
}
