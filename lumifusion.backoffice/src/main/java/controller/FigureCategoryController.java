package controller;

import domain.figureCategory.Category;
import domain.figureCategory.Designation;
import domain.figureCategory.Status;
import domainDTO.CategoryDTO;
import domainDTO.mapper.CategoryMapper;
import factory.DomainFactory;
import repository.FigureCategoryRepository;
import services.auditLog.ActionHistoryService;
import utils.NotificationService;

import java.util.List;

/**
 * Controller for managing figure categories.
 */
public class FigureCategoryController {
    private final FigureCategoryRepository figureCategoryRepository;
    private final ActionHistoryService actionHistoryService;
    // private final FigureCatalogueController figController;

    /**
     * Default constructor initializing the repository.
     */
    public FigureCategoryController() {
        figureCategoryRepository = new FigureCategoryRepository();
        actionHistoryService = new ActionHistoryService();
        //figController = new FigureCatalogueController();
    }

    /**
     * Adds a new figure category if the designation is unique.
     *
     * @param description the designation of the category
     * @return true if added successfully, false otherwise
     */
    public boolean addFigureCategory(String description) {
        if (!isDesignationUnique(description)) {
            NotificationService.warning("Category designation must be unique");
            return false;
        }

        try {
            Category a = DomainFactory.createCategory(description);
            if (a == null) return false;
            figureCategoryRepository.save(a);
            actionHistoryService.logAction("CREATE", "FIGURE CATEGORY", "Figure Category " + description + " created.");
            return true;
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return false;
        }
    }

    /**
     * Gets all figure categories as DTOs.
     *
     * @return list of CategoryDTO
     */
    public List<CategoryDTO> getFigureCategories() {
        return CategoryMapper.toDTOList(figureCategoryRepository.findAll());
    }

    /**
     * Gets all figure categories as DTOs.
     *
     * @return list of CategoryDTO
     */
    public List<CategoryDTO> getActiveFigureCategories() {
        List<Category> activeCateg = figureCategoryRepository.findActiveCategories();
        return CategoryMapper.toDTOList(activeCateg);
    }

    /**
     * Deactivates a figure category by its ID.
     *
     * @param id the category ID
     * @return true if deactivated, false otherwise
     */
    public boolean deactivateFigureCategory(Long id) {
        Category r = figureCategoryRepository.findById(id);
        if (r != null) {
            r.disableCategory();
            figureCategoryRepository.save(r);
            actionHistoryService.logAction("UPDATE", "FIGURE CATEGORY", "Figure Category " + r.getDesignation().getDesignation() + " deactivated.");
            // List<FigureDTO> toDeactivate = figController.getFiguresByCategory(id);
            // for (FigureDTO figure : toDeactivate) {
            //   figController.decommissionFigure(figure.internID);
            //}
            return true;
        } else {
            return false;
        }
    }

    /**
     * Activates a figure category by its ID.
     *
     * @param id the category ID
     * @return true if activated, false otherwise
     */
    public boolean activateFigureCategory(Long id) {
        Category r = figureCategoryRepository.findById(id);
        if (r != null) {
            r.enableCategory();
            figureCategoryRepository.save(r);
            actionHistoryService.logAction("UPDATE", "FIGURE CATEGORY", "Figure Category " + r.getDesignation().getDesignation() + " activated.");
            //List<FigureDTO> toDeactivate = figController.getFiguresByCategory(id);
            //for (FigureDTO figure : toDeactivate) {
            //   figController.activateFigure(figure.internID);
            //}
            return true;
        } else {
            return false;
        }
    }

    /**
     * Checks if a category is enabled.
     *
     * @param id the category ID
     * @return true if enabled, false otherwise
     */
    public boolean isCatEnabled(Long id) {
        Category r = figureCategoryRepository.findById(id);
        return r != null && r.isActive() == Status.ACTIVE;
    }

    /**
     * Updates the designation of a category.
     *
     * @param internID       the category ID
     * @param newDesignation the new designation
     * @return true if updated, false otherwise
     */
    public boolean updateCategoryDesignation(Long internID, String newDesignation) {
        if (newDesignation == null || newDesignation.trim().isEmpty()) {
            return false;
        }

        List<Category> existingCategories = figureCategoryRepository.findAll();
        for (Category category : existingCategories) {
            if (category.getId().equals(internID)) {
                continue;
            }

            if (category.getDesignation().getDesignation().trim().equalsIgnoreCase(newDesignation.trim())) {
                NotificationService.warning("Category designation must be unique");
                return false;
            }
        }

        Category r = figureCategoryRepository.findById(internID);
        if (r != null) {
            try {
                r.changeDesignation(new Designation(newDesignation));
                figureCategoryRepository.save(r);
                actionHistoryService.logAction("UPDATE", "FIGURE CATEGORY", "Figure Category " + r.getDesignation().getDesignation() + " updated.");
                return true;
            } catch (Exception e) {
                NotificationService.error("Error updating category: " + e.getMessage());
                return false;
            }
        }
        return false;
    }

    /**
     * Checks if a designation is unique among all categories.
     *
     * @param designation the designation to check
     * @return true if unique, false otherwise
     */
    public boolean isDesignationUnique(String designation) {
        if (designation == null || designation.trim().isEmpty()) {
            return false;
        }

        List<Category> existingCategories = figureCategoryRepository.findAll();
        for (Category category : existingCategories) {
            if (category.getDesignation().getDesignation().trim().equalsIgnoreCase(designation.trim())) {
                return false;
            }
        }
        return true;
    }
}
