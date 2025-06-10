package controller;


import domain.drone.Drone;
import domain.drone.DroneStatus;
import domain.drone.RemovalReason;
import domain.drone.SerialNumber;
import domain.droneLanguage.DroneLanguage;
import domain.droneModel.DroneModel;
import domain.droneModel.DroneType;
import domain.droneModel.ModelName;
import domain.droneModel.WindTolerance;
import domain.maintenance.MaintenanceType;
import domainDTO.DroneDTO;
import domainDTO.DroneLanguageDTO;
import domainDTO.DroneModelDTO;
import domainDTO.mapper.DroneLanguageMapper;
import domainDTO.mapper.DroneMapper;
import domainDTO.mapper.DroneModelMapper;
import factory.DomainFactory;
import repository.*;
import services.auditLog.ActionHistoryService;
import utils.FileReader;
import utils.NotificationService;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller responsible for managing all drone-related operations in the system.
 * This class handles:
 * - Drone inventory management (adding, removing, status updates)
 * - Drone model management
 * - Drone type management
 * - Drone language management and grammar loading
 * - Maintenance operations
 * <p>
 * All significant operations are logged through the ActionHistoryService for audit purposes.
 */
public class DroneController {
    private final DroneRepository droneRepository;
    private final DroneModelRepository droneModelRepository;
    private final DroneTypeRepository droneTypeRepository;
    private final DroneLanguageRepository droneLanguageRepository;
    private final ActionHistoryService actionHistoryService;
    private final MaintenanceRepository maintenanceRepository;


    /**
     * Initializes a new DroneController with all required repositories and services.
     * Sets up:
     * - DroneRepository for drone entity management
     * - DroneModelRepository for drone model management
     * - DroneTypeRepository for drone type definitions
     * - DroneLanguageRepository for supported programming languages
     * - ActionHistoryService for operation logging
     * - MaintenanceRepository for maintenance operations
     */
    public DroneController() {
        this.droneRepository = new DroneRepository();
        this.droneModelRepository = new DroneModelRepository();
        this.droneTypeRepository = new DroneTypeRepository();
        this.droneLanguageRepository = new DroneLanguageRepository();
        this.actionHistoryService = new ActionHistoryService();
        this.maintenanceRepository = new MaintenanceRepository();
    }

    /**
     * Creates and registers a new drone type in the system.
     * Each drone type represents a distinct category of drones with specific characteristics.
     *
     * @param name        The unique name identifier for the drone type
     * @param description A detailed description of the drone type's characteristics
     * @return true if the drone type was successfully created and saved, false if there was an error
     * or if the type already exists
     */
    public boolean createDroneType(String name, String description) {
        try {
            DroneType droneType = DomainFactory.createDroneType(name, description);
            if (droneType == null) {
                return false;
            }
            droneTypeRepository.save(droneType);
            actionHistoryService.logAction("CREATE", "DRONE TYPE", "Drone type " + name + " created.");
            return true;
        } catch (Exception e) {
            NotificationService.error("Error creating the type: " + e.getMessage());
            return false;
        }
    }

    /**
     * Creates and registers a new drone model in the system.
     * A drone model represents a specific make and model with defined characteristics
     * including wind tolerance specifications and programming language support.
     *
     * @param modelName      The unique name for the drone model
     * @param windTolerances A map of wind speeds (in m/s) to maximum altitudes (in meters)
     * @param description    A detailed description of the drone model
     * @param droneTypeName  The name of the existing drone type this model belongs to
     * @param languageCode   The programming language code supported by this model
     * @return true if the model was successfully created and saved, false if there was an error
     * or if the model name already exists
     * @throws IllegalArgumentException if the wind tolerances are invalid or required parameters are missing
     */
    public boolean createDroneModel(String modelName, Map<Double, Double> windTolerances, String description, String droneTypeName, String languageCode) {
        try {
            if (droneModelRepository.existsByName(modelName)) {
                NotificationService.error("Drone model with name " + modelName + " already exists!");
                return false;
            }

            // Create wind tolerance settings for the drone model
            WindTolerance windTolerance = DomainFactory.createWindTolerance(windTolerances);
            if (windTolerance == null) {
                return false;
            }

            // Create the drone model
            DroneType droneType = droneTypeRepository.findByName(droneTypeName);
            if (droneType == null) {
                NotificationService.error("Drone type with name " + droneTypeName + " does not exist!");
                return false;
            }
            DroneLanguage droneLanguage = droneLanguageRepository.findByName(languageCode);
            if (droneLanguage == null) {
                NotificationService.error("Drone language with code " + languageCode + " does not exist!");
                return false;
            }
            ModelName modelName1 = new ModelName(modelName);
            if (modelName1 == null) {
                NotificationService.error("Drone model with name " + modelName + " does not exist!");
            }

            DroneModel droneModel = DomainFactory.createDroneModel(modelName1, description, windTolerance, droneType, droneLanguage);
            if (droneModel != null) {
                droneModelRepository.save(droneModel);
                actionHistoryService.logAction("CREATE", "DRONE MODEL", "Drone model " + modelName + " created.");
                return true;
            }
            return false;
        } catch (Exception e) {
            NotificationService.error("Error creating drone model: " + modelName + " " + e.getMessage());
            //System.out.println(e);
            return false;
        }
    }

    /**
     * Adds a new drone instance to the system inventory.
     * Each drone is associated with a specific model and identified by a unique serial number.
     *
     * @param modelId      The unique identifier of the drone model
     * @param serialNumber The unique serial number for the drone
     * @return true if the drone was successfully added to inventory, false if there was an error
     * or if a drone with the same serial number already exists
     */
    public boolean addDroneToInventory(Long modelId, String serialNumber) {
        try {
            // Check if drone model exists
            DroneModel droneModel = droneModelRepository.findById(modelId);
            if (droneModel == null) {
                NotificationService.error("Drone model not found with ID: " + modelId);
                return false;
            }

            // Check if a drone with this serial number already exists
            if (droneRepository.existsBySerialNumber(new SerialNumber(serialNumber))) {
                return false;
            }

            // Create and add the drone
            Drone drone = DomainFactory.createDrone(droneModel, serialNumber);
            if (drone != null) {
                droneRepository.save(drone);
                actionHistoryService.logAction("CREATE", "DRONE", "Drone " + droneModel.getName() + " created.");
                return true;
            }
            return false;
        } catch (Exception e) {
            NotificationService.error("Error creating drone: " + e.getMessage());
            return false;
        }
    }

    /**
     * Removes a drone from active inventory with a specified reason.
     * The drone is not deleted but marked as removed with the removal date and reason recorded.
     *
     * @param serialNumber The serial number of the drone to remove
     * @param reason       The reason for removing the drone from inventory
     * @return true if the drone was successfully marked as removed, false if there was an error
     * or if the drone was not found
     */
    public boolean removeDroneFromInventory(String serialNumber, String reason) {
        try {
            // Find the drone
            Drone drone = droneRepository.findBySerialNumber(new SerialNumber(serialNumber));
            if (drone == null) {
                NotificationService.error("Drone not found with serial number: " + serialNumber);
                return false;
            }

            // Set removal details and update status
            RemovalReason removalReason = DomainFactory.createReason(reason);
            drone.addRemovalReason(removalReason);
            drone.changeRemovalDate(LocalDate.now().atStartOfDay());
            drone.changeDroneStatus(DroneStatus.REMOVED);

            // Update the drone in repository
            droneRepository.update(drone);
            actionHistoryService.logAction("UPDATE", "DRONE", "Drone " + drone.getSerialNumber() + " removed.");
            NotificationService.info("Drone removed from inventory: " + serialNumber);
            return true;
        } catch (Exception e) {
            NotificationService.error("Error removing drone from inventory: " + e.getMessage());
            return false;
        }
    }

    /**
     * Retrieves a list of all active drones of a specific model.
     * Active drones are those that are not removed, broken, or in maintenance.
     *
     * @param modelId The unique identifier of the drone model to filter by
     * @return A list of DroneDTO objects representing active drones of the specified model.
     * Returns an empty list if no drones are found or if the model doesn't exist.
     */
    public List<DroneDTO> listActiveDronesByModel(Long modelId) {
        try {
            // Check if drone model exists
            DroneModel droneModel = droneModelRepository.findById(modelId);
            if (droneModel == null) {
                NotificationService.error("Drone model not found with ID: " + modelId);
                return List.of();
            }

            // Get active drones of the specified model
            return DroneMapper.toDTOList(droneRepository.findActiveByModel(droneModel));
        } catch (Exception e) {
            NotificationService.error("Error listing drones: " + e.getMessage());
            return List.of();
        }
    }

    /**
     * Marks a drone as broken, changing its status and making it unavailable for operations.
     * This status change is logged for maintenance tracking purposes.
     *
     * @param serialNumber The serial number of the drone to mark as broken
     * @return true if the drone's status was successfully updated, false if there was an error
     * or if the drone was not found
     */
    public boolean markDroneAsBroken(String serialNumber) {
        try {
            Drone drone = droneRepository.findBySerialNumber(new SerialNumber(serialNumber));
            if (drone == null) {
                NotificationService.error("Drone not found with serial number: " + serialNumber);
                return false;
            }

            drone.markAsBroken();
            droneRepository.update(drone);
            actionHistoryService.logAction("UPDATE", "DRONE", "Drone " + drone.getSerialNumber() + " masked as broken.");
            NotificationService.info("Drone marked as broken: " + serialNumber);
            return true;
        } catch (Exception e) {
            NotificationService.error("Error marking drone as broken: " + e.getMessage());
            return false;
        }
    }

    /**
     * Sends a drone to maintenance, updating its status and associating it with a maintenance type.
     * The drone becomes unavailable for normal operations while in maintenance.
     *
     * @param serialNumber The serial number of the drone to send to maintenance
     * @param mntID        The unique identifier of the maintenance type to be performed
     * @return true if the drone was successfully marked for maintenance, false if there was an error
     * or if the drone was not found
     */
    public boolean sendDroneToMaintenance(String serialNumber, Long mntID) {
        try {
            Drone drone = droneRepository.findBySerialNumber(new SerialNumber(serialNumber));
            if (drone == null) {
                NotificationService.error("Drone not found with serial number: " + serialNumber);
                return false;
            }

            MaintenanceType a = maintenanceRepository.findById(mntID);
            drone.sendToMaintenance(a);

            droneRepository.update(drone);
            actionHistoryService.logAction("UPDATE", "DRONE", "Drone " + drone.getSerialNumber() + " sent to maintenance.");
            NotificationService.info("Drone sent to maintenance: " + serialNumber);
            return true;
        } catch (Exception e) {
            NotificationService.error("Error sending drone to maintenance: " + e.getMessage());
            return false;
        }
    }

    /**
     * Restores a drone from maintenance status to active status.
     * This can only be done for drones that are currently in maintenance status.
     *
     * @param serialNumber The serial number of the drone to restore
     * @return true if the drone was successfully restored to active status, false if there was an error,
     * if the drone was not found, or if it wasn't in maintenance status
     */
    public boolean restoreDroneFromMaintenance(String serialNumber) {
        try {
            Drone drone = droneRepository.findBySerialNumber(new SerialNumber(serialNumber));
            if (drone == null) {
                NotificationService.error("Drone not found with serial number: " + serialNumber);
                return false;
            }

            if (drone.getDroneStatus() != DroneStatus.MAINTENANCE) {
                NotificationService.error("Drone is not in maintenance status: " + serialNumber);
                return false;
            }

            drone.restoreFromMaintenance();
            droneRepository.update(drone);
            actionHistoryService.logAction("UPDATE", "DRONE", "Drone " + drone.getSerialNumber() + " restored from maintenance.");
            NotificationService.info("Drone restored from maintenance: " + serialNumber);
            return true;
        } catch (Exception e) {
            NotificationService.error("Error restoring drone from maintenance: " + e.getMessage());
            return false;
        }
    }

    /**
     * Retrieves all registered drone models in the system.
     *
     * @return A list of DroneModelDTO objects representing all drone models.
     * Returns an empty list if no models exist.
     */
    public List<DroneModelDTO> getAllDroneModels() {
        return DroneModelMapper.toDTOList(droneModelRepository.findAll());
    }

    /**
     * Retrieves all drones in the system, regardless of their status.
     *
     * @return A list of DroneDTO objects representing all drones.
     * Returns an empty list if no drones exist.
     */
    public List<DroneDTO> getAllDrones() {
        return DroneMapper.toDTOList(droneRepository.findAll());
    }

    /**
     * Registers a new drone programming language in the system by loading its grammar from a file.
     * The grammar file must be in ANTLR4 (.g4) format.
     *
     * @param language   The name of the programming language (e.g., "Python", "Java")
     * @param version    The version of the language implementation (e.g., "1.0")
     * @param pluginFile The absolute path to the ANTLR4 grammar file
     * @return true if the language was successfully added, false if there was an error
     * @throws IllegalArgumentException if the plugin file is null or invalid
     */
    public boolean addDroneLanguage(String language, String version, String pluginFile) {
        try {
            if (pluginFile == null) {
                throw new IllegalArgumentException("Plugin file is null.");
            }
            String pluginCode = FileReader.readCompleteFile(pluginFile);
            String grammarName = FileReader.readGrammarName(pluginFile);
            DroneLanguage droneLanguage = DomainFactory.createDroneLanguage(language, version, pluginCode, grammarName);
            actionHistoryService.logAction("CREATE", "DRONE LANGUAGE", "Drone language added " + droneLanguage.getLanguageName() + ".");
            droneLanguageRepository.save(droneLanguage);
            return true;
        } catch (Exception e) {
            NotificationService.error("Error adding drone language: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Retrieves all registered drone programming languages.
     *
     * @return A list of DroneLanguageDTO objects representing all supported languages.
     * Returns an empty list if no languages are registered.
     */
    public List<DroneLanguageDTO> getAllDroneLanguages() {
        return DroneLanguageMapper.toDTOList(droneLanguageRepository.findAll());
    }

    /**
     * Gets a list of names of all registered drone programming languages.
     *
     * @return A list of language names (strings).
     * Returns an empty list if no languages are registered.
     */
    public List<String> getDroneLanguagesNames() {
        return droneLanguageRepository.findAll().stream()
                .map(DroneLanguage::getLanguageName)
                .collect(Collectors.toList());
    }

    /**
     * Gets a list of all registered drone type names.
     *
     * @return A list of drone type names (strings).
     * Returns an empty list if no types are registered.
     */
    public List<String> getAllTypes() {
        return droneTypeRepository.findAllNames();
    }

    /**
     * Retrieves all drones currently in maintenance status.
     *
     * @return A list of DroneDTO objects representing drones in maintenance.
     * Returns an empty list if no drones are currently in maintenance.
     */
    public List<DroneDTO> getAllDronesInMaintenance() {
        return DroneMapper.toDTOList(droneRepository.getAllInMaintenance());
    }
}