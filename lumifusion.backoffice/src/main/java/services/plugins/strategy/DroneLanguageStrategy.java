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

/**
 * Execution strategy implementation for drone language plugins.
 * This strategy handles the processing and validation of drone control language
 * specifications using ANTLR grammar-based parsing.
 * <p>
 * The DroneLanguageStrategy is responsible for:
 * <ul>
 *   <li>Identifying drone language-type plugins through type checking</li>
 *   <li>Creating temporary grammar files from plugin specifications</li>
 *   <li>Compiling ANTLR grammars for drone language validation</li>
 *   <li>Validating drone command syntax and semantics</li>
 *   <li>Managing temporary file resources during validation</li>
 * </ul>
 * <p>
 * This implementation follows the Strategy pattern and integrates with the
 * ANTLR framework to provide robust parsing and validation capabilities
 * for drone control languages.
 * <p>
 * The strategy creates temporary grammar files in the "testPluginGrammarFiles"
 * directory and uses dynamic compilation to generate parsers for validation.
 *
 *
 * @see ExecutionStrategy
 * @see PluginCompiler
 * @see Plugin
 * @see PluginType#DRONE_LANGUAGE
 *
 * @implNote This implementation creates temporary files and uses reflection
 *           for dynamic parser invocation. Consider cleanup mechanisms
 *           for production environments.
 */
public class DroneLanguageStrategy implements ExecutionStrategy {

    /**
     * Determines whether this strategy can handle the given plugin.
     * <p>
     * This method checks if the provided plugin is of type {@link PluginType#DRONE_LANGUAGE},
     * which indicates that it contains drone language-related functionality that should
     * be processed by this strategy.
     *
     * @param method the plugin to check for compatibility with this strategy.
     *               Must not be null and must have a valid method type.
     * @return {@code true} if the plugin is of type {@link PluginType#DRONE_LANGUAGE},
     *         {@code false} otherwise
     *
     * @throws NullPointerException if the method parameter is null or if
     *                              method.getMethod() returns null
     *
     * @see PluginType#DRONE_LANGUAGE
     * @see ExecutionStrategy#supports(Plugin)
     *
     * @apiNote This method is thread-safe as it only performs read operations
     *          on the provided plugin object.
     *
     * @example
     * <pre>{@code
     * Plugin dronePlugin = new Plugin(PluginType.DRONE_LANGUAGE);
     * DroneLanguageStrategy strategy = new DroneLanguageStrategy();
     * boolean canHandle = strategy.supports(dronePlugin); // returns true
     *
     * Plugin figurePlugin = new Plugin(PluginType.FIGURE_DSL);
     * boolean canHandle2 = strategy.supports(figurePlugin); // returns false
     * }</pre>
     */
    @Override
    public boolean supports(Plugin method) {
        return method.getMethod() == PluginType.DRONE_LANGUAGE;
    }

    /**
     * Validates the provided drone language code using ANTLR grammar parsing.
     * <p>
     * This method performs comprehensive validation of drone language code by:
     * <ol>
     *   <li>Creating temporary grammar files from the plugin specification</li>
     *   <li>Compiling the ANTLR grammar using {@link PluginCompiler}</li>
     *   <li>Generating lexer and parser instances for the code</li>
     *   <li>Parsing the code using the "program" entry point</li>
     *   <li>Checking for syntax errors in the parsing result</li>
     * </ol>
     * <p>
     * The validation process uses dynamic compilation and reflection to create
     * parser instances specific to the plugin's grammar definition.
     *
     * @param plugin the drone language plugin containing the ANTLR grammar specification.
     *               Must not be null, should be of type {@link PluginType#DRONE_LANGUAGE},
     *               and must contain a valid G4 file with grammar content.
     * @param code the drone language code to validate. May be null or empty,
     *             but validation behavior depends on the specific grammar rules.
     * @return {@code true} if the code is syntactically valid according to the
     *         plugin's grammar rules and contains no syntax errors,
     *         {@code false} if validation fails or if any exception occurs
     *         during the validation process
     *
     * @throws RuntimeException if temporary file creation fails or if critical
     *                         resources cannot be accessed
     *
     * @see #createTempDirAndFiles(Plugin)
     * @see PluginCompiler
     * @see ExecutionStrategy#validate(Plugin, String)
     *
     * @implNote This method creates temporary files in the file system and uses
     *           reflection for dynamic method invocation. All exceptions are
     *           caught and result in validation failure (false return).
     *
     * @apiNote The method uses "program" as the hardcoded entry point method name.
     *          Future versions may make this configurable per plugin.
     *
     * @example
     * <pre>{@code
     * DroneLanguageStrategy strategy = new DroneLanguageStrategy();
     * Plugin dronePlugin = new Plugin(PluginType.DRONE_LANGUAGE);
     * // Assume plugin has valid G4 grammar file
     * String droneCode = """
     *     move forward 10
     *     turn right 90
     *     move forward 5
     *     """;
     *
     * boolean isValid = strategy.validate(dronePlugin, droneCode);
     * if (isValid) {
     *     System.out.println("Drone commands are syntactically correct");
     * }
     * }</pre>
     */
    @Override
    public boolean validate(Plugin plugin, String code) {
        try {
            String grammarFilePath = createTempDirAndFiles(plugin);
            PluginCompiler pluginCompiler = new PluginCompiler(grammarFilePath, "antlr") {
                @Override
                public String getEntryPointMethodName() {
                    return "program";
                }
            };

            Object[] lexerParser = pluginCompiler.createLexerAndParser(code);
            Parser parser = (Parser) lexerParser[1];

            Method entryPoint = pluginCompiler.getParserClass().getMethod(pluginCompiler.getEntryPointMethodName());
            entryPoint.invoke(parser);

            return parser.getNumberOfSyntaxErrors() == 0;
        } catch (Exception e) {
            return false;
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
     *
     * @throws RuntimeException if any I/O operation fails, including:
     *                         <ul>
     *                           <li>Directory creation failures</li>
     *                           <li>File writing errors</li>
     *                           <li>Access permission issues</li>
     *                         </ul>
     * @throws NullPointerException if plugin, plugin.getG4File(), or required
     *                              G4 file properties are null
     *
     * @see Plugin#getG4File()
     * @see Files#createDirectories(Path, java.nio.file.attribute.FileAttribute...)
     * @see FileWriter
     *
     * @implNote This method creates files in the current working directory under
     *           "testPluginGrammarFiles". Consider using system temp directories
     *           or configurable paths for production use.
     *
     * @apiNote The method does not clean up previously created files. Implement
     *          cleanup mechanisms if file accumulation becomes an issue.
     *
     * @example
     * <pre>{@code
     * Plugin plugin = new Plugin(PluginType.DRONE_LANGUAGE);
     * // Assume plugin has G4 file with grammar name "DroneLanguage"
     * DroneLanguageStrategy strategy = new DroneLanguageStrategy();
     *
     * String grammarPath = strategy.createTempDirAndFiles(plugin);
     * // Returns something like: "testPluginGrammarFiles/DroneLanguage.g4"
     * }</pre>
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
            throw new RuntimeException(e);
        }
    }
}