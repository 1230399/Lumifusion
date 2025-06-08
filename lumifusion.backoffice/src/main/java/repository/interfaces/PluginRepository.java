package repository.interfaces;

import domain.valueObjects.DSLVersion;
import services.plugins.figureDSLAnalyser.Plugin;

/**
 * Repository interface for managing DSL plugins.
 * Provides operations to query and manage plugins for different DSL versions.
 */
public interface PluginRepository {
    /**
     * Finds a plugin that supports a specific DSL version.
     *
     * @param version the DSL version to find a plugin for
     * @return the matching Plugin, or null if not found
     */
    Plugin findByDslVersion(DSLVersion version);

    /**
     * Checks if a plugin exists for a specific DSL version.
     *
     * @param version the DSL version to check
     * @return true if a plugin exists for the version, false otherwise
     */
    boolean existsByDslVersion(DSLVersion version);
}
