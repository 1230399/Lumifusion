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
 * Execution strategy implementation for proposal-related plugins.
 * This strategy handles the processing and validation of proposal documents
 * and associated business logic within the plugin system.
 * <p>
 * The ProposalStrategy is responsible for:
 * <ul>
 *   <li>Identifying proposal-type plugins through type checking</li>
 *   <li>Validating proposal content and structure</li>
 *   <li>Processing proposal-specific business rules</li>
 * </ul>
 * <p>
 * This implementation follows the Strategy pattern, allowing the system to
 * handle different types of plugins through a unified interface while
 * maintaining specific behavior for proposal processing.
 *
 * @implNote This is a concrete implementation of the ExecutionStrategy interface
 * specifically designed for proposal processing workflows.
 * @see ExecutionStrategy
 * @see Plugin
 * @see PluginType#PROPOSAL
 */
public class ProposalStrategy implements ExecutionStrategy {

    /**
     * Determines whether this strategy can handle the given plugin.
     * <p>
     * This method checks if the provided plugin is of type {@link PluginType#PROPOSAL},
     * which indicates that it contains proposal-related functionality that should
     * be processed by this strategy.
     *
     * @param method the plugin to check for compatibility with this strategy.
     *               Must not be null and must have a valid method type.
     * @return {@code true} if the plugin is of type {@link PluginType#PROPOSAL},
     * {@code false} otherwise
     * @throws NullPointerException if the method parameter is null or if
     *                              method.getMethod() returns null
     * @apiNote This method is thread-safe as it only performs read operations
     * on the provided plugin object.
     * @example <pre>{@code
     * Plugin proposalPlugin = new Plugin(PluginType.PROPOSAL);
     * ProposalStrategy strategy = new ProposalStrategy();
     * boolean canHandle = strategy.supports(proposalPlugin); // returns true
     *
     * Plugin dronePlugin = new Plugin(PluginType.DRONE_LANGUAGE);
     * boolean canHandle2 = strategy.supports(dronePlugin); // returns false
     * }</pre>
     * @see PluginType#PROPOSAL
     * @see ExecutionStrategy#supports(Plugin)
     */
    @Override
    public boolean supports(Plugin method) {
        return method.getMethod() == PluginType.PROPOSAL;
    }

    /**
     * Validates the provided code content for proposal plugins.
     * <p>
     * <strong>Note:</strong> This method is currently not implemented and always
     * returns {@code false}. This is a placeholder for future implementation of
     * proposal validation logic.
     * <p>
     * When fully implemented, this method should validate:
     * <ul>
     *   <li>Proposal document structure and syntax</li>
     *   <li>Required fields and metadata presence</li>
     *   <li>Business rule compliance</li>
     *   <li>Format specifications adherence</li>
     * </ul>
     *
     * @param plugin the proposal plugin containing validation rules and configuration.
     *               Must not be null and should be of type {@link PluginType#PROPOSAL}.
     * @param code   the proposal content to validate. May be null or empty, but
     *               validation behavior for such cases depends on implementation.
     * @return {@code false} always in the current implementation.
     * When implemented, will return {@code true} if the code is valid
     * according to the proposal plugin rules, {@code false} otherwise.
     * @apiNote This method is currently a stub implementation and should be
     * enhanced with actual validation logic in future versions.
     * @implNote Future implementations should consider:
     * <ul>
     *   <li>Performance optimization for large proposal documents</li>
     *   <li>Detailed error reporting and validation messages</li>
     *   <li>Support for different proposal formats (JSON, XML, custom DSL)</li>
     *   <li>Integration with external validation services if needed</li>
     * </ul>
     * @todo Implement actual proposal validation logic
     * @todo Add support for detailed validation error reporting
     * @todo Consider adding async validation for large documents
     * @example <pre>{@code
     * ProposalStrategy strategy = new ProposalStrategy();
     * Plugin proposalPlugin = new Plugin(PluginType.PROPOSAL);
     * String proposalContent = "{ \"title\": \"New Project Proposal\", ... }";
     *
     * // Currently always returns false
     * boolean isValid = strategy.validate(proposalPlugin, proposalContent);
     * }</pre>
     * @see ExecutionStrategy#validate(Plugin, String)
     * @see PluginType#PROPOSAL
     */
    @Override
    public boolean validate(Plugin plugin, String code) {
        try {
            // Verificação básica do código de entrada
            if (code == null || code.trim().isEmpty()) {
                return false;
            }

            String grammarFilePath = createTempDirAndFiles(plugin);
            PluginCompiler pluginCompiler = new PluginCompiler(grammarFilePath, "ProposalLanguageS3") {
                @Override
                public String getEntryPointMethodName() {
                    return "proposta"; // Entry point baseado na gramática DSL fornecida
                }
            };

            Object[] lexerParser = pluginCompiler.createLexerAndParser(code);
            Parser parser = (Parser) lexerParser[1];

            parser.removeErrorListeners(); // Remove listeners padrão
            parser.addErrorListener(new org.antlr.v4.runtime.BaseErrorListener() {
            });

            Method entryPoint = pluginCompiler.getParserClass().getMethod(pluginCompiler.getEntryPointMethodName());
            entryPoint.invoke(parser);

            boolean hasErrors = parser.getNumberOfSyntaxErrors() > 0;

            return !hasErrors;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to validate Proposal code", e);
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
}