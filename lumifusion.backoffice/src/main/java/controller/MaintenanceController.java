package controller;

import domain.maintenance.MaintenanceType;
import domain.valueObjects.Description;
import domain.valueObjects.Designation;
import domainDTO.MaintenaceTypeDTO;
import domainDTO.mapper.MaintenanceTypeMapper;
import factory.DomainFactory;
import repository.MaintenanceRepository;
import services.auditLog.ActionHistoryService;
import utils.NotificationService;

import java.util.List;

/**
 * Controller responsible for managing maintenance operations and types in the system.
 * This class provides functionality for:
 * - Creating and managing maintenance types
 * - Retrieving maintenance information
 * - Managing maintenance operations tracking
 * <p>
 * All operations are logged through the ActionHistoryService for audit purposes.
 */
public class MaintenanceController {
    private final MaintenanceRepository maintenanceRepository;
    private final ActionHistoryService actionHistoryService;

    /**
     * Constructs a new MaintenanceController.
     * Initializes the maintenance repository and action history service for logging.
     */
    public MaintenanceController() {
        this.actionHistoryService = new ActionHistoryService();
        this.maintenanceRepository = new MaintenanceRepository();
    }

    /**
     * Creates a new maintenance type in the system.
     *
     * @param designation The name/designation of the maintenance type
     * @param description A detailed description of what this maintenance type involves
     * @return true if the maintenance type was successfully created, false otherwise
     */
    public boolean addMaintenanceType(String designation, String description) {
        if (!isDesignationUnique(designation)) {
            NotificationService.warning("Maintenance Type abbreviation must be unique.");
            return false;
        }
        try {
            MaintenanceType a = DomainFactory.createMaintenanceType(designation, description);
            if (a == null) return false;
            maintenanceRepository.save(a);
            actionHistoryService.logAction("CREATE", "MAINTENANCE TYPE", "Maintenance Type added: " + designation + ".");
            return true;
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return false;
        }
    }

    /**
     * Edits an existing maintenance type in the system.
     *
     * @param id          The unique identifier of the maintenance type
     * @param name        The new name/designation for the maintenance type
     * @param description The new description for the maintenance type
     * @return true if the maintenance type was successfully updated, false otherwise
     */
    public boolean editMaintenanceType(Long id, String name, String description) {
        if (!isDesignationUnique(name)) {
            NotificationService.warning("Maintenance Type abbreviation must be unique.");
            return false;
        }
        try {
            MaintenanceType a = maintenanceRepository.findById(id);
            if (a == null) return false;
            a.changeAbbreviation(new Designation(name));
            a.changeDescription(new Description(description));
            maintenanceRepository.save(a);
            actionHistoryService.logAction("UPDATE", "MAINTENANCE TYPE", "Maintenance Type updated: " + name + ".");
            return true;
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return false;
        }
    }

    /**
     * Retrieves all maintenance types registered in the system.
     *
     * @return A list of MaintenaceTypeDTO objects representing all maintenance types
     */
    public List<MaintenaceTypeDTO> getMaintenanceTypes() {
        return MaintenanceTypeMapper.toDTOList(maintenanceRepository.findAll());
    }

    /**
     * Checks if the given designation is unique among all maintenance types.
     *
     * @param description The designation to check for uniqueness
     * @return true if the designation is unique, false otherwise
     */
    private boolean isDesignationUnique(String description) {
        for (MaintenanceType maintenanceType : maintenanceRepository.findAll()) {
            if (maintenanceType.getAbbreviation().getDesignation().equals(description)) {
                return false;
            }
        }
        return true;
    }
}
