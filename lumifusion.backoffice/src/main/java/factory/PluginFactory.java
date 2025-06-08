package factory;

import controller.FigureCatalogueController;
import domain.droneLanguage.DroneLanguage;
import domain.valueObjects.DSLVersion;
import services.plugins.DSLValidatorFactory;
import services.plugins.droneLanguageValidator.DroneLanguageAnalyzer;
import services.plugins.droneLanguageValidator.DroneLanguageValidator;
import services.plugins.plugin.Plugin;
import services.plugins.plugin.PluginController;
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
    public static Plugin loadDroneLanguagePlugin(String fullFile, DroneLanguage language) {
        try {
            Plugin p = pluginController.createPlugin(new DSLVersion(language.getVersion()),language.getPluginCode());
            DroneLanguageValidator validator = DSLValidatorFactory.createDroneLanguageValidator(language);

            validator.validate(fullFile);

            return p;
        }catch (Exception e) {
            NotificationService.error("Error loading plugin: " + e.getMessage());
            return null;
        }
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
    public static Plugin loadFigureDSLPlugin(String fullFile) {
        try {
            String version = pluginController.extractDslVersion(fullFile);
            Plugin plugin = pluginController.getPluginByVersion(new DSLVersion(version));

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
