package factory;

import services.droneLanguageValidator.DroneLanguagePlugin;
import services.droneLanguageValidator.Plugin;

public class DroneLanguagePluginFactory {
    public static DroneLanguagePlugin loadPlugin(String g4Path) throws Exception {
        return new Plugin(g4Path);
    }
}
