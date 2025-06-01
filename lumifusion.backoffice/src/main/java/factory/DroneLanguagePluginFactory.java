package factory;

import domain.droneLanguage.DroneLanguage;
import services.droneLanguageValidator.DroneLanguagePlugin;
import services.droneLanguageValidator.Plugin;

import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class DroneLanguagePluginFactory {
    /**
     * Loads a DroneLanguagePlugin from a given .g4 grammar file path.
     * The grammar file is copied to a dedicated project folder to avoid dependency on the original file.
     *
     * @param language the language of the grammar file
     * @return an instance of DroneLanguagePlugin
     * @throws Exception if copying or plugin loading fails
     */
    public static DroneLanguagePlugin loadPlugin(DroneLanguage language) throws Exception {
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

        return new Plugin(g4Path.toString());
    }
}
