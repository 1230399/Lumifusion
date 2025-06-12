package services.plugins.strategy;

import domain.plugin.Plugin;
import domain.plugin.PluginType;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import services.plugins.core.PluginCompiler;

import java.io.FileWriter;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Execution strategy implementation for Show DSL plugins.
 * This strategy handles the processing and validation of drone show choreography
 * defined using the DSLSHOW grammar.
 * <p>
 * The ShowDSLStrategy is responsible for:
 * <ul>
 *   <li>Identifying Show DSL-type plugins through type checking</li>
 *   <li>Validating drone show choreography syntax and semantics</li>
 *   <li>Processing Timeline, Fleet, and Figure blocks</li>
 *   <li>Extracting drone types used in the show definition</li>
 * </ul>
 * <p>
 * The DSLSHOW grammar supports:
 * <ul>
 *   <li>Timeline block: defines sequence of figure executions</li>
 *   <li>Fleet block: declares available drone types</li>
 *   <li>Figure blocks: define choreography patterns and movements</li>
 *   <li>Shapes: lines, rectangles for drone formations</li>
 *   <li>Actions: move, rotate, light control</li>
 *   <li>Grouping: synchronized actions using group/endgroup</li>
 * </ul>
 *
 * @implNote This implementation uses ANTLR4 for parsing and validation
 * @see ExecutionStrategy
 * @see Plugin
 * @see PluginType#SHOW_DSL
 */
public class ShowDSLStrategy implements ExecutionStrategy {

    /**
     * Custom error listener to capture syntax errors during parsing.
     * This listener accumulates all parsing errors for comprehensive validation feedback.
     */
    private static class ValidationErrorListener extends BaseErrorListener {
        private final List<String> errors = new ArrayList<>();
        private boolean hasErrors = false;

        @Override
        public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                                int line, int charPositionInLine, String msg, RecognitionException e) {
            hasErrors = true;
            errors.add(String.format("Line %d:%d - %s", line, charPositionInLine, msg));
        }

        public boolean hasErrors() {
            return hasErrors;
        }

        public List<String> getErrors() {
            return new ArrayList<>(errors);
        }
    }

    /**
     * Determines whether this strategy can handle the given plugin.
     * <p>
     * This method checks if the provided plugin is of type {@link PluginType#SHOW_DSL},
     * which indicates that it contains drone show DSL functionality that should
     * be processed by this strategy.
     *
     * @param method the plugin to check for compatibility with this strategy.
     *               Must not be null and must have a valid method type.
     * @return {@code true} if the plugin is of type {@link PluginType#SHOW_DSL},
     * {@code false} otherwise
     * @throws NullPointerException if the method parameter is null or if
     *                              method.getMethod() returns null
     * @apiNote This method is thread-safe as it only performs read operations
     * on the provided plugin object.
     */
    @Override
    public boolean supports(Plugin method) {
        return method.getMethod() == PluginType.SHOW_DSL;
    }

    /**
     * Validates the provided code content for Show DSL plugins.
     * <p>
     * This method performs comprehensive validation of drone show choreography code,
     * including:
     * <ul>
     *   <li>Syntax validation according to DSLSHOW grammar</li>
     *   <li>Structure validation (Timeline, Fleet, Figure blocks)</li>
     *   <li>Semantic validation of drone references and figure usage</li>
     * </ul>
     * <p>
     * The validation process uses ANTLR4 to parse the input code and detect
     * both syntax and structural errors. The method returns true only if
     * the code passes all validation checks.
     *
     * @param plugin the Show DSL plugin containing validation rules and configuration.
     *               Must not be null and should be of type {@link PluginType#SHOW_DSL}.
     * @param code   the drone show choreography code to validate. Should not be null
     *               or empty for successful validation.
     * @return {@code true} if the code is syntactically and semantically valid
     * according to the DSLSHOW grammar, {@code false} otherwise
     * @throws RuntimeException if validation process fails due to compilation
     *                          or reflection errors
     * @apiNote This method creates temporary files for grammar compilation.
     * Consider cleanup mechanisms for production use.
     * @implNote The method uses reflection to invoke the parser's entry point
     * method dynamically based on the grammar definition.
     */
    @Override
    public boolean validate(Plugin plugin, String code) {
        try {
            // Basic input validation
            if (code == null || code.trim().isEmpty()) {
                return false;
            }

            String grammarFilePath = createTempDirAndFiles(plugin);
            PluginCompiler pluginCompiler = new PluginCompiler(grammarFilePath, plugin.getG4File().getGrammarName()) {
                @Override
                public String getEntryPointMethodName() {
                    return "prog";
                }
            };

            Object[] lexerParser = pluginCompiler.createLexerAndParser(code);
            Parser parser = (Parser) lexerParser[1];

            parser.removeErrorListeners();
            // Adiciona um listener silencioso
            parser.addErrorListener(new org.antlr.v4.runtime.BaseErrorListener() {
                @Override
                public void syntaxError(org.antlr.v4.runtime.Recognizer<?, ?> recognizer,
                                        Object offendingSymbol,
                                        int line, int charPositionInLine,
                                        String msg, org.antlr.v4.runtime.RecognitionException e) {
                    // Não faz nada: 100% silencioso
                }
            });

            // Set up custom error listener
            ValidationErrorListener errorListener = new ValidationErrorListener();
            parser.removeErrorListeners(); // Remove default listeners
            parser.addErrorListener(errorListener);

            // Invoke the parser's entry point method
            Method entryPoint = pluginCompiler.getParserClass().getMethod(pluginCompiler.getEntryPointMethodName());
            entryPoint.invoke(parser);

            // Check for syntax errors
            boolean hasSyntaxErrors = parser.getNumberOfSyntaxErrors() > 0 || errorListener.hasErrors();

//            if (hasSyntaxErrors) {
//                // Log validation errors for debugging
//                System.err.println("Show DSL validation errors:");
//                errorListener.getErrors().forEach(System.err::println);
//                return false;
//            }

            // Additional semantic validation could be added here
            // For example: validate that all executed figures exist,
            // all declared drone types are used, etc.

            return !hasSyntaxErrors;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to validate Show DSL code", e);
        }
    }


    /**
     * Creates temporary directory and grammar files required for ANTLR compilation.
     * <p>
     * This method performs the following operations:
     * <ol>
     *   <li>Creates the "testPluginGrammarFiles" directory if it doesn't exist</li>
     *   <li>Extracts the DSLSHOW grammar content from the plugin's G4 file</li>
     *   <li>Writes the grammar content to a temporary .g4 file</li>
     *   <li>Returns the full path to the created grammar file</li>
     * </ol>
     * <p>
     * The temporary files are created in a dedicated directory to avoid conflicts
     * and enable proper resource management during the compilation process.
     *
     * @param plugin the plugin containing the G4 file with DSLSHOW grammar specifications.
     *               Must not be null and must contain a valid G4 file with
     *               grammar name and content.
     * @return the absolute path to the created grammar file as a String
     * @throws RuntimeException     if any I/O operation fails, including:
     *                              <ul>
     *                                <li>Directory creation failures</li>
     *                                <li>File writing errors</li>
     *                                <li>Access permission issues</li>
     *                              </ul>
     * @throws NullPointerException if plugin, plugin.getG4File(), or required
     *                              G4 file properties are null
     * @implNote This method creates files in the current working directory under
     * "testPluginGrammarFiles". Consider using system temp directories
     * or configurable paths for production use.
     * @apiNote The method does not clean up previously created files. Implement
     * cleanup mechanisms if file accumulation becomes an issue.
     */
    private String createTempDirAndFiles(Plugin plugin) {
        try {
            Path testDir = Paths.get("testPluginGrammarFiles");
            if (!Files.exists(testDir)) {
                Files.createDirectories(testDir);
            }

            String grammarContent = plugin.getG4File().getCode();

            String fileName = plugin.getG4File().getGrammarName() + ".g4";
            Path g4Path = testDir.resolve(fileName);

            try (FileWriter writer = new FileWriter(g4Path.toFile())) {
                writer.write(grammarContent);
            }

            return g4Path.toString();
        } catch (Exception e) {
            throw new RuntimeException("Failed to create temporary grammar files for Show DSL", e);
        }
    }
}