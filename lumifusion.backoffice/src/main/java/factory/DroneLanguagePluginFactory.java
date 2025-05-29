package factory;

import services.droneLanguageValidator.DroneLanguagePlugin;
import services.droneLanguageValidator.Plugin;

public class DroneLanguagePluginFactory {
    /**
     * Loads a DroneLanguagePlugin from a given .g4 grammar file path.
     * The grammar file is copied to a dedicated project folder to avoid dependency on the original file.
     *
     * @param g4Path the original path of the grammar file
     * @return an instance of DroneLanguagePlugin
     * @throws Exception if copying or plugin loading fails
     */
    public static DroneLanguagePlugin loadPlugin(String g4Path) throws Exception {
        return new Plugin(g4Path);
    }
}
