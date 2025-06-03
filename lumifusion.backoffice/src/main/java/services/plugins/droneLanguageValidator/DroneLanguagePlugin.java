package services.plugins.droneLanguageValidator;

/**
 * Interface for plugins that analyze and validate drone programs
 * written in specific drone languages.
 * <p>
 * Implementations of this interface should use a specific language grammar
 * (e.g., defined in ANTLR) to parse and process the drone program.
 */
public interface DroneLanguagePlugin {

    /**
     * Validates the syntax of a given drone program.
     *
     * @param droneProgram the source code of the drone program as a String
     * @return true if the program is syntactically correct, false otherwise
     */
    boolean validate(String droneProgram);

    /**
     * Performs semantic analysis or inspection of a given drone program.
     * <p>
     * This method may include steps like building an abstract syntax tree,
     * checking for semantic errors, or printing the parse tree for inspection.
     *
     * @param droneProgram the source code of the drone program as a String
     */
    void analyze(String droneProgram);
}
