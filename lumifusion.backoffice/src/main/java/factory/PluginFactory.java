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

public class PluginFactory {
    private static FigureCatalogueController controller = new FigureCatalogueController();
    private static PluginController pluginController = new PluginController();


    /**
     * Loads a DroneLanguagePlugin from a given .g4 grammar file path.
     * The grammar file is copied to a dedicated project folder to avoid dependency on the original file.
     *
     * @param language the language of the grammar file
     * @return an instance of DroneLanguagePlugin
     * @throws Exception if copying or plugin loading fails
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
