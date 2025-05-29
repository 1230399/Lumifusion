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
import domainDTO.DroneDTO;
import domainDTO.DroneLanguageDTO;
import domainDTO.DroneModelDTO;
import domainDTO.mapper.DroneLanguageMapper;
import domainDTO.mapper.DroneMapper;
import domainDTO.mapper.DroneModelMapper;
import factory.DomainFactory;
import repository.DroneLanguageRepository;
import repository.DroneModelRepository;
import repository.DroneRepository;
import repository.DroneTypeRepository;
import services.auditLog.ActionHistoryService;
import utils.NotificationService;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller for managing drones, drone models, types, and languages.
 */
public class DroneController {
    private final DroneRepository droneRepository;
    private final DroneModelRepository droneModelRepository;
    private final DroneTypeRepository droneTypeRepository;
    private final DroneLanguageRepository droneLanguageRepository;
    private final ActionHistoryService actionHistoryService;

    /**
     * Constructs a DroneController and initializes repositories.
     */
    public DroneController() {
        this.droneRepository = new DroneRepository();
        this.droneModelRepository = new DroneModelRepository();
        this.droneTypeRepository = new DroneTypeRepository();
        this.droneLanguageRepository = new DroneLanguageRepository();
        this.actionHistoryService = new ActionHistoryService();
    }

    /**
     * Creates a new drone type and saves it to the repository.
     *
     * @param name        the name of the drone type
     * @param description the description of the drone type
     * @return true if created successfully, false otherwise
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
     * Creates a new drone model and saves it to the repository.
     *
     * @param modelName      the model name
     * @param windTolerances map of wind speed to max altitude
     * @param description    the model description
     * @param droneTypeName  the drone type name
     * @param languageCode   the language code
     * @return true if created successfully, false otherwise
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
     * Adds a drone to the inventory.
     *
     * @param modelId      the drone model ID
     * @param serialNumber the drone serial number
     * @return true if added successfully, false otherwise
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
     * Removes a drone from the inventory.
     *
     * @param serialNumber the serial number of the drone to remove
     * @param reason       the reason for removal
     * @return true if removed successfully, false otherwise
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
            actionHistoryService.logAction("REMOVE", "DRONE", "Drone " + drone.getSerialNumber() + " removed.");
            NotificationService.info("Drone removed from inventory: " + serialNumber);
            return true;
        } catch (Exception e) {
            NotificationService.error("Error removing drone from inventory: " + e.getMessage());
            return false;
        }
    }

    /**
     * Lists active drones of a given model in the inventory.
     *
     * @param modelId the ID of the drone model
     * @return list of active drones for the given model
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
            List<DroneDTO> activeDrones = DroneMapper.toDTOList(droneRepository.findActiveByModel(droneModel));
            actionHistoryService.logAction("REQUEST", "DRONE", "Request access to the database to access the list of all drones of a model.");

            return activeDrones;
        } catch (Exception e) {
            NotificationService.error("Error listing drones: " + e.getMessage());
            return List.of();
        }
    }

    /**
     * Marks a drone as broken.
     *
     * @param serialNumber the serial number of the drone
     * @return true if marked as broken successfully, false otherwise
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
            actionHistoryService.logAction("STATUS", "DRONE", "Drone " + drone.getSerialNumber() + " masked as broken.");
            NotificationService.info("Drone marked as broken: " + serialNumber);
            return true;
        } catch (Exception e) {
            NotificationService.error("Error marking drone as broken: " + e.getMessage());
            return false;
        }
    }

    /**
     * Sends a drone to maintenance.
     *
     * @param serialNumber the serial number of the drone
     * @return true if sent to maintenance successfully, false otherwise
     */
    public boolean sendDroneToMaintenance(String serialNumber) {
        try {
            Drone drone = droneRepository.findBySerialNumber(new SerialNumber(serialNumber));
            if (drone == null) {
                NotificationService.error("Drone not found with serial number: " + serialNumber);
                return false;
            }

            drone.sendToMaintenance();
            droneRepository.update(drone);
            actionHistoryService.logAction("STATUS", "DRONE", "Drone " + drone.getSerialNumber() + " sent to maintenance.");
            NotificationService.info("Drone sent to maintenance: " + serialNumber);
            return true;
        } catch (Exception e) {
            NotificationService.error("Error sending drone to maintenance: " + e.getMessage());
            return false;
        }
    }

    /**
     * Restores a drone from maintenance to active status.
     *
     * @param serialNumber the serial number of the drone
     * @return true if restored successfully, false otherwise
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

            drone.changeDroneStatus(DroneStatus.ACTIVE);
            droneRepository.update(drone);
            actionHistoryService.logAction("STATUS", "DRONE", "Drone " + drone.getSerialNumber() + " restored from maintenance.");
            NotificationService.info("Drone restored from maintenance: " + serialNumber);
            return true;
        } catch (Exception e) {
            NotificationService.error("Error restoring drone from maintenance: " + e.getMessage());
            return false;
        }
    }

    /**
     * Gets all drone models in the system.
     *
     * @return list of all drone models
     */
    public List<DroneModelDTO> getAllDroneModels() {
        actionHistoryService.logAction("REQUEST", "DRONE MODEL", "Request access to the database to access the list of all drone models.");
        return DroneModelMapper.toDTOList(droneModelRepository.findAll());
    }

    /**
     * Gets all drones in the system.
     *
     * @return list of all drones
     */
    public List<DroneDTO> getAllDrones() {
        actionHistoryService.logAction("REQUEST", "DRONE", "Request access to the database to access the list of all drones.");
        return DroneMapper.toDTOList(droneRepository.findAll());
    }

    /**
     * Adds a drone language to the repository.
     *
     * @param droneLanguage the drone language to add
     */
    public void addDroneLanguage(DroneLanguage droneLanguage) {
        try {
            if (droneLanguage == null) {
                NotificationService.error("Drone language cannot be null");
                return;
            }
            actionHistoryService.logAction("CREATE", "DRONE LANGUAGE", "Drone language added " + droneLanguage.getLanguageName() + ".");
            droneLanguageRepository.save(droneLanguage);
        } catch (Exception e) {
            NotificationService.error("Error adding drone language: " + e.getMessage());
        }
    }

    /**
     * Gets all drone languages in the system.
     *
     * @return list of all drone languages
     */
    public List<DroneLanguageDTO> getAllDroneLanguages() {
        actionHistoryService.logAction("REQUEST", "DRONE LANGUAGES", "Request access to the database to access the list of all drone languages.");
        return DroneLanguageMapper.toDTOList(droneLanguageRepository.findAll());
    }

    /**
     * Gets the names of all drone languages.
     *
     * @return list of drone language names
     */
    public List<String> getDroneLanguagesNames() {
        return droneLanguageRepository.findAll().stream()
                .map(DroneLanguage::getLanguageName)
                .collect(Collectors.toList());
    }
}