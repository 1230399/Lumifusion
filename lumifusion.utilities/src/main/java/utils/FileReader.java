package utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;

/**
 * Utility class for reading the contents of grammar (.g4) files.
 */
public abstract class FileReader {

    /**
     * Reads the entire content of a .g4 grammar file and returns it as a String.
     *
     * @param filePath the path to the .g4 file
     * @return the textual content of the specified file
     * @throws IOException if an I/O error occurs reading from the file or a malformed path is provided
     */
    public static String readCompleteFile(String filePath) throws IOException {
        return Files.readString(Paths.get(filePath));
    }

    /**
     * Extracts and returns the grammar (language) name from a .g4 grammar file.
     * It looks for a line starting with 'grammar' and returns the name declared.
     *
     * @param filePath the path to the .g4 file
     * @return the name of the grammar (language), or null if not found
     * @throws IOException if an I/O error occurs reading from the file
     */
    public static String readGrammarName(String filePath) throws IOException {
        return Files.lines(Paths.get(filePath))
                .map(String::trim)
                .filter(line -> line.startsWith("grammar"))
                .map(line -> line.replaceFirst("grammar\\s+", "").replaceAll(";", "").trim())
                .findFirst()
                .orElse(null);
    }

    public static String readDslVersion(String dsl) {
        try {
            return Arrays.stream(dsl.split("\\R"))
                    .map(String::trim)
                    .filter(line -> line.startsWith("DSL version"))
                    .map(line -> line.replaceFirst("DSL version\\s+", "").replaceAll(";", "").trim())
                    .findFirst()
                    .orElse(null);
        } catch (Exception e) {
            NotificationService.error("Error reading DSL version: " + e.getMessage());
            System.out.println("Error reading DSL version: " + e.getMessage());
            return null;
        }
    }
}
