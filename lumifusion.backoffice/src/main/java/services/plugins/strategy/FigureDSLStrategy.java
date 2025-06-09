package services.plugins.strategy;

import org.antlr.v4.runtime.Parser;
import services.plugins.core.PluginCompiler;
import services.plugins.model.Plugin;
import services.plugins.model.PluginType;

import java.io.FileWriter;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Execution strategy implementation for Figure DSL plugins.
 * This strategy handles the processing and validation of Figure Domain Specific Language
 * specifications within the plugin system.
 * <p>
 * The FigureDSLStrategy is responsible for:
 * <ul>
 *   <li>Identifying Figure DSL-type plugins through type checking</li>
 *   <li>Validating Figure DSL syntax and semantics</li>
 *   <li>Processing figure definitions and geometric specifications</li>
 * </ul>
 * <p>
 * This implementation follows the Strategy pattern, allowing the system to
 * handle different types of plugins through a unified interface while
 * maintaining specific behavior for Figure DSL processing.
 *
 * @implNote This is a concrete implementation of the ExecutionStrategy interface
 * specifically designed for Figure DSL processing workflows.
 * @see ExecutionStrategy
 * @see Plugin
 * @see PluginType#FIGURE_DSL
 */
public class FigureDSLStrategy implements ExecutionStrategy {

    /**
     * Determines whether this strategy can handle the given plugin.
     * <p>
     * This method checks if the provided plugin is of type {@link PluginType#FIGURE_DSL},
     * which indicates that it contains Figure DSL-related functionality that should
     * be processed by this strategy.
     *
     * @param method the plugin to check for compatibility with this strategy.
     *               Must not be null and must have a valid method type.
     * @return {@code true} if the plugin is of type {@link PluginType#FIGURE_DSL},
     * {@code false} otherwise
     * @throws NullPointerException if the method parameter is null or if
     *                              method.getMethod() returns null
     * @apiNote This method is thread-safe as it only performs read operations
     * on the provided plugin object.
     * @example <pre>{@code
     * Plugin figurePlugin = new Plugin(PluginType.FIGURE_DSL);
     * FigureDSLStrategy strategy = new FigureDSLStrategy();
     * boolean canHandle = strategy.supports(figurePlugin); // returns true
     *
     * Plugin dronePlugin = new Plugin(PluginType.DRONE_LANGUAGE);
     * boolean canHandle2 = strategy.supports(dronePlugin); // returns false
     * }</pre>
     * @see PluginType#FIGURE_DSL
     * @see ExecutionStrategy#supports(Plugin)
     */
    @Override
    public boolean supports(Plugin method) {
        return method.getMethod() == PluginType.FIGURE_DSL;
    }

    /**
     * Validates the provided code content for Figure DSL plugins.
     * <p>
     * This method performs comprehensive validation of Figure DSL code by:
     * <ol>
     *   <li>Creating temporary grammar files from the plugin specification</li>
     *   <li>Compiling the ANTLR grammar using {@link PluginCompiler}</li>
     *   <li>Generating lexer and parser instances for the code</li>
     *   <li>Parsing the code using the "prog" entry point (based on the DSL grammar)</li>
     *   <li>Checking for syntax errors in the parsing result</li>
     * </ol>
     * <p>
     * The validation process uses dynamic compilation and reflection to create
     * parser instances specific to the plugin's grammar definition. The method
     * validates various Figure DSL constructs including:
     * <ul>
     *   <li>Version declarations (e.g., "DSL version 1.0;")</li>
     *   <li>Drone type declarations</li>
     *   <li>Position, velocity, and distance declarations</li>
     *   <li>Shape declarations (Line, Rectangle, Circle, Circumference)</li>
     *   <li>Method calls and control flow statements</li>
     *   <li>Group, before, and after blocks</li>
     *   <li>Mathematical expressions and coordinates</li>
     * </ul>
     *
     * @param plugin the Figure DSL plugin containing the ANTLR grammar specification.
     *               Must not be null, should be of type {@link PluginType#FIGURE_DSL},
     *               and must contain a valid G4 file with grammar content.
     * @param code   the Figure DSL content to validate. May be null or empty,
     *               but validation behavior depends on the specific grammar rules.
     * @return {@code true} if the code is syntactically valid according to the
     * plugin's grammar rules and contains no syntax errors,
     * {@code false} if validation fails or if any exception occurs
     * during the validation process
     * @throws RuntimeException if temporary file creation fails or if critical
     *                          resources cannot be accessed
     * @implNote This method creates temporary files in the file system and uses
     * reflection for dynamic method invocation. All exceptions are
     * caught and result in validation failure (false return).
     * @apiNote The method uses "prog" as the entry point method name, which
     * corresponds to the main rule in the Figure DSL grammar.
     * @example <pre>{@code
     * FigureDSLStrategy strategy = new FigureDSLStrategy();
     * Plugin figurePlugin = new Plugin(PluginType.FIGURE_DSL);
     * // Assume plugin has valid G4 grammar file
     * String dslCode = """
     *     DSL version 1.0;
     *     DroneType myDrone;
     *     Position pos1 = (0, 0, 10);
     *     Circle c1 (5, 5, 3);
     *     myDrone.move((10, 10, 10), 5, 2);
     *     """;
     *
     * boolean isValid = strategy.validate(figurePlugin, dslCode);
     * if (isValid) {
     *     System.out.println("Figure DSL code is syntactically correct");
     * }
     * }</pre>
     * @see #createTempDirAndFiles(Plugin)
     * @see PluginCompiler
     * @see ExecutionStrategy#validate(Plugin, String)
     */
    @Override
    public boolean validate(Plugin plugin, String code) {
        try {
            // Verificação básica do código de entrada
            if (code == null || code.trim().isEmpty()) {
                return false;
            }

            String grammarFilePath = createTempDirAndFiles(plugin);
            PluginCompiler pluginCompiler = new PluginCompiler(grammarFilePath, "figure-dsl") {
                @Override
                public String getEntryPointMethodName() {
                    return "prog"; // Entry point baseado na gramática DSL fornecida
                }
            };

            Object[] lexerParser = pluginCompiler.createLexerAndParser(code);
            Parser parser = (Parser) lexerParser[1];

            // Adiciona listener de erro personalizado para capturar detalhes
            parser.removeErrorListeners(); // Remove listeners padrão
            parser.addErrorListener(new org.antlr.v4.runtime.BaseErrorListener() {
                @Override
                public void syntaxError(org.antlr.v4.runtime.Recognizer<?, ?> recognizer,
                                        Object offendingSymbol,
                                        int line, int charPositionInLine,
                                        String msg, org.antlr.v4.runtime.RecognitionException e) {
                }
            });

            Method entryPoint = pluginCompiler.getParserClass().getMethod(pluginCompiler.getEntryPointMethodName());
            entryPoint.invoke(parser);

            boolean hasErrors = parser.getNumberOfSyntaxErrors() > 0;

            return !hasErrors;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to validate Figure DSL code", e);
        }
    }

    /**
     * Creates temporary directory and grammar files required for ANTLR compilation.
     * <p>
     * This method performs the following operations:
     * <ol>
     *   <li>Creates the "testPluginGrammarFiles" directory if it doesn't exist</li>
     *   <li>Extracts the grammar content from the plugin's G4 file</li>
     *   <li>Writes the grammar content to a temporary .g4 file</li>
     *   <li>Returns the full path to the created grammar file</li>
     * </ol>
     * <p>
     * The temporary files are created in a dedicated directory to avoid conflicts
     * and enable proper resource management during the compilation process.
     *
     * @param plugin the plugin containing the G4 file with grammar specifications.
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
     * @example <pre>{@code
     * Plugin plugin = new Plugin(PluginType.FIGURE_DSL);
     * // Assume plugin has G4 file with grammar name "DSL"
     * FigureDSLStrategy strategy = new FigureDSLStrategy();
     *
     * String grammarPath = strategy.createTempDirAndFiles(plugin);
     * // Returns something like: "testPluginGrammarFiles/DSL.g4"
     * }</pre>
     * @see Plugin#getG4File()
     * @see Files#createDirectories(Path, java.nio.file.attribute.FileAttribute...)
     * @see FileWriter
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
            throw new RuntimeException("Failed to create temporary grammar files", e);
        }
    }

    @Override
    public List<String> getDroneTypes(Plugin plugin, String code) {
        return extractDroneTypes(code);

    }

    private List<String> extractDroneTypes(String dslCode) {
        List<String> types = new ArrayList<>();
        Pattern pattern = Pattern.compile("DroneType\\s+(\\w+);");
        Matcher matcher = pattern.matcher(dslCode);
        while (matcher.find()) {
            types.add(matcher.group(1));
        }
        return types;
    }
}