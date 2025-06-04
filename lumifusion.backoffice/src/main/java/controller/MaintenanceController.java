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

public class MaintenanceController {
    private final ActionHistoryService actionHistoryService;
    private final MaintenanceRepository maintenanceRepository;

    public MaintenanceController() {
        this.actionHistoryService = new ActionHistoryService();
        this.maintenanceRepository = new MaintenanceRepository();
    }

    public boolean addMaintenanceType(String name, String description) {
        if (!isDesignationUnique(name)) {
            NotificationService.warning("Maintenance Type abbreviation must be unique.");
            return false;
        }
        try {
            MaintenanceType a = DomainFactory.createMaintenanceType(name, description);
            if (a == null) return false;
            maintenanceRepository.save(a);
            actionHistoryService.logAction("CREATE", "MAINTENANCE TYPE", "Maintenance Type added: " + name + ".");
            return true;
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return false;
        }
    }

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

    public List<MaintenaceTypeDTO> getMaintenanceTypes() {
        return MaintenanceTypeMapper.toDTOList(maintenanceRepository.findAll());
    }

    private boolean isDesignationUnique(String description) {
        for (MaintenanceType maintenanceType : maintenanceRepository.findAll()) {
            if (maintenanceType.getAbbreviation().getDesignation().equals(description)) {
                return false;
            }
        }
        return true;
    }
}
