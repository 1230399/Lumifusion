package controller;


import domain.drone.Drone;
import domain.drone.DroneStatus;
import domain.drone.RemovalReason;
import domain.drone.SerialNumber;
import domain.droneLanguage.DroneLanguage;
import domain.droneModel.DroneModel;
import domain.droneModel.DroneType;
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
import utils.NotificationService;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


public class DroneController {
    private final DroneRepository droneRepository;
    private final DroneModelRepository droneModelRepository;
    private final DroneTypeRepository droneTypeRepository;
    private final DroneLanguageRepository droneLanguageRepository;

    public DroneController() {
        this.droneRepository = new DroneRepository();
        this.droneModelRepository = new DroneModelRepository();
        this.droneTypeRepository = new DroneTypeRepository();
        this.droneLanguageRepository = new DroneLanguageRepository();
    }

    public boolean createDroneType(String name, String description) {
        try {
            DroneType droneType = DomainFactory.createDroneType(name, description);
            if (droneType == null) {
                return false;
            }
            droneTypeRepository.save(droneType);
            return true;
        } catch (Exception e) {
            System.out.println("Error creating drone type: " + e.getMessage());
            return false;
        }
    }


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

            DroneModel droneModel = DomainFactory.createDroneModel(modelName, description, windTolerance, droneType, droneLanguage);
            if (droneModel != null) {
                droneModelRepository.save(droneModel);
                //NotificationService.info("Drone model created successfully: " + modelName);
                return true;
            }
            return false;
        } catch (Exception e) {
            NotificationService.error("Error creating drone model: " + modelName + " " + e.getMessage());
            System.out.println(e);
            return false;
        }
    }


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
                //NotificationService.error("Drone with serial number " + serialNumber + " already exists!");
                return false;
            }

            // Create and add the drone
            Drone drone = DomainFactory.createDrone(droneModel, serialNumber);
            if (drone != null) {
                droneRepository.save(drone);
                //NotificationService.info("Drone added to inventory successfully: " + serialNumber);
                return true;
            }
            return false;
        } catch (Exception e) {
            NotificationService.error("Error creating drone: " + e.getMessage());
            return false;
        }
    }

    /**
     * US242: Remove a drone from the inventory
     *
     * @param serialNumber The serial number of the drone to remove
     * @param reason       The reason for removal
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
            drone.setRemovalReason(removalReason);
            drone.setRemovalDate(LocalDate.now().atStartOfDay());
            drone.setDroneStatus(DroneStatus.REMOVED);

            // Update the drone in repository
            droneRepository.update(drone);
            NotificationService.info("Drone removed from inventory: " + serialNumber);
            return true;
        } catch (Exception e) {
            NotificationService.error("Error removing drone from inventory: " + e.getMessage());
            return false;
        }
    }

    /**
     * US243: List active drones of a given model in the inventory
     *
     * @param modelId The ID of the drone model
     * @return List of active drones for the given model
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

            return activeDrones;
        } catch (Exception e) {
            NotificationService.error("Error listing drones: " + e.getMessage());
            return List.of();
        }
    }

    /**
     * Mark a drone as broken
     *
     * @param serialNumber The serial number of the drone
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
            NotificationService.info("Drone marked as broken: " + serialNumber);
            return true;
        } catch (Exception e) {
            NotificationService.error("Error marking drone as broken: " + e.getMessage());
            return false;
        }
    }

    /**
     * Send a drone to maintenance
     *
     * @param serialNumber The serial number of the drone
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
            NotificationService.info("Drone sent to maintenance: " + serialNumber);
            return true;
        } catch (Exception e) {
            NotificationService.error("Error sending drone to maintenance: " + e.getMessage());
            return false;
        }
    }

    /**
     * Restore a drone to active status from maintenance
     *
     * @param serialNumber The serial number of the drone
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

            drone.setDroneStatus(DroneStatus.ACTIVE);
            droneRepository.update(drone);
            NotificationService.info("Drone restored from maintenance: " + serialNumber);
            return true;
        } catch (Exception e) {
            NotificationService.error("Error restoring drone from maintenance: " + e.getMessage());
            return false;
        }
    }

    /**
     * Get all drone models in the system
     *
     * @return List of all drone models
     */
    public List<DroneModelDTO> getAllDroneModels() {
        return DroneModelMapper.toDTOList(droneModelRepository.findAll());
    }

    public List<DroneDTO> getAllDrones() {
        return DroneMapper.toDTOList(droneRepository.findAll());
    }

    public void addDroneLanguage(DroneLanguage droneLanguage) {
        try {
            if (droneLanguage == null) {
                NotificationService.error("Drone language cannot be null");
                return;
            }
            droneLanguageRepository.save(droneLanguage);
        } catch (Exception e) {
            NotificationService.error("Error adding drone language: " + e.getMessage());
        }
    }

    public List<DroneLanguageDTO> getAllDroneLanguages() {
        return DroneLanguageMapper.toDTOList(droneLanguageRepository.findAll());
    }

    public List<String> getDroneLanguagesNames() {
        return droneLanguageRepository.findAll().stream()
                .map(DroneLanguage::getLanguageName)
                .collect(Collectors.toList());
    }
}