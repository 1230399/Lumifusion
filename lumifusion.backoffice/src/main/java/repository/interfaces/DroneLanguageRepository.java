package repository.interfaces;

import domain.droneLanguage.DroneLanguage;

/**
 * Repository interface for accessing {@link DroneLanguage} entities.
 * <p>
 * Provides method(s) to query drone programming languages by name.
 */
public interface DroneLanguageRepository {

    /**
     * Finds a {@link DroneLanguage} entity by its name.
     *
     * @param languageName the name of the drone language to find
     * @return the {@code DroneLanguage} with the specified name, or {@code null} if not found
     */
    DroneLanguage findByName(String languageName);
}
