package utils;

/**
 * Utility class for generating mecanographic codes.
 * Provides methods to generate formatted identification codes with or without year information.
 */
public abstract class MecanograficCodeGenerator {

    /**
     * Generates a mecanographic code with a sequence number and initial characters.
     * Format: [initialCharacters]-[8-digit sequence number]
     *
     * @param next              the next sequence number to use
     * @param initialCharacters the prefix characters for the code
     * @return formatted mecanographic code
     */
    public static String generateUpcomingMecanograficCode(int next, String initialCharacters) {
        return String.format(initialCharacters + "-%08d", next);
    }

    /**
     * Generates a mecanographic code with sequence number, year, and initial characters.
     * Format: [initialCharacters]-[3-digit sequence number]/[year]
     *
     * @param next              the next sequence number to use
     * @param year              the year to include in the code
     * @param initialCharacters the prefix characters for the code
     * @return formatted mecanographic code with year
     */
    public static String generateUpcomingMecanograficCodeWithYear(int next, int year, String initialCharacters) {
        return String.format(initialCharacters + "-%03d/%d", next, year);
    }
}
