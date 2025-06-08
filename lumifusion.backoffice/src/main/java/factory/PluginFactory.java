package factory;

import controller.FigureCatalogueController;
import domain.droneLanguage.DroneLanguage;
import domain.valueObjects.DSLVersion;
import services.plugins.droneLanguageValidator.DroneLanguagePlugin;
import services.plugins.droneLanguageValidator.DroneLanguagePluginImpl;
import services.plugins.figureDSLAnalyser.FigureDSLPlugin;
import services.plugins.figureDSLAnalyser.PluginController;
import utils.NotificationService;

import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Factory class responsible for loading and managing DSL and grammar plugins.
 * This class handles the creation and initialization of language processors for both
 * drone control languages and figure DSL specifications.
 * <p>
 * The factory provides:
 * - Loading and initialization of drone language grammar plugins
 * - Management of figure DSL parser plugins
 * - Validation and error handling for plugin operations
 * <p>
 * All plugin loading operations are isolated to ensure proper resource management
 * and error handling.
 */
public class PluginFactory {
    private static FigureCatalogueController controller = new FigureCatalogueController();
    private static PluginController pluginController = new PluginController();


    /**
     * Loads and initializes a DroneLanguagePlugin from a grammar specification.
     * Creates a temporary grammar file in a dedicated directory and initializes
     * the corresponding plugin.
     *
     * @param language the DroneLanguage containing the grammar specification and metadata
     * @return initialized DroneLanguagePlugin instance
     * @throws Exception if:
     *                   - Grammar file creation fails
     *                   - Plugin initialization fails
     *                   - File system operations fail
     */
    public static DroneLanguagePlugin loadDroneLanguagePlugin(DroneLanguage language) throws Exception {
        Path testDir = Paths.get("testPluginGrammarFiles");
        if (!Files.exists(testDir)) {
            Files.createDirectories(testDir);
        }

        String grammarContent = language.getPluginCode().getCode();

        String fileName = language.getPluginCode().getGrammarName() + ".g4";
        Path g4Path = testDir.resolve(fileName);

        try (FileWriter writer = new FileWriter(g4Path.toFile())) {
            writer.write(grammarContent);
        }

        return new DroneLanguagePluginImpl(g4Path.toString());
    }

    /**
     * Loads a FigureDSL plugin based on the DSL version specified in the input file.
     * Extracts the DSL version from the file content and returns the corresponding plugin.
     *
     * @param fullFile the complete DSL file content to be processed
     * @return matching FigureDSLPlugin instance, or null if no plugin is found
     * @throws Exception if:
     *                   - Version extraction fails
     *                   - Plugin loading fails
     *                   - Invalid DSL content is provided
     */
    public static FigureDSLPlugin loadFigureDSLPlugin(String fullFile) throws Exception {
        try {
            String version = pluginController.extractDslVersion(fullFile);
            FigureDSLPlugin plugin = pluginController.getFigurePluginByVersion(new DSLVersion(version));

            if (plugin == null) {
                NotificationService.error("No plugin found for version " + version);
                return null;
            }


            return plugin;
        } catch (Exception e) {
            NotificationService.error("Error loading figure DSL plugin: " + e.getMessage());
            return null;
        }
    }


}
