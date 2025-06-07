package repository.interfaces;

import domain.valueObjects.DSLVersion;
import services.plugins.figureDSLAnalyser.Plugin;


public interface PluginRepository {
    Plugin findByDslVersion(DSLVersion version);

    boolean existsByDslVersion(DSLVersion version);
}
