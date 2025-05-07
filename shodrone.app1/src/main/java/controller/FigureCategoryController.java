package controller;

import domain.figureCategory.Category;
import domain.figureCategory.Designation;
import domainDTO.CategoryDTO;
import domainDTO.mapper.CategoryMapper;
import factory.DomainFactory;
import repository.FigureCategoryRepository;
import utils.NotificationService;

import java.util.List;

public class FigureCategoryController {
    private final FigureCategoryRepository figureCategoryRepository;

    public FigureCategoryController() {
        figureCategoryRepository = new FigureCategoryRepository();
    }

    public boolean addFigureCategory(String description) {
        //verify if the name is unique
        if (!isDesignationUnique(description)) {
            NotificationService.warning("Category designation must be unique");
            return false;
        }

        try {
            Category a = DomainFactory.createCategory(description);
            if (a == null) return false;
            figureCategoryRepository.save(a);
            return true;
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return false;
        }
    }

    public List<CategoryDTO> getFigureCategories() {
        //faltam tartamentos de exceções quando não há categorias
        return CategoryMapper.toDTOList(figureCategoryRepository.findAll());
    }

    public boolean deactivateFigureCategory(Long id) {
        Category r = figureCategoryRepository.findById(id);
        if (r != null) {
            r.disableCategory();
            figureCategoryRepository.save(r);
            return true;
        } else {
            return false;
        }
    }

    public boolean activateFigureCategory(Long id) {
        Category r = figureCategoryRepository.findById(id);
        if (r != null) {
            r.enableCategory();
            figureCategoryRepository.save(r);
            return true;
        } else {
            return false;
        }
    }

    public boolean isCatEnabled(Long id) {
        Category r = figureCategoryRepository.findById(id);
        if (r != null) {
            return r.isActive();
        }
        return false;
    }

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
                r.setDesignation(new Designation(newDesignation));
                figureCategoryRepository.save(r);
                return true;
            } catch (Exception e) {
                NotificationService.error("Error updating category: " + e.getMessage());
                return false;
            }
        }
        return false;
    }

    public boolean isDesignationUnique(String designation) {
        if (designation == null || designation.trim().isEmpty()) {
            return false;
        }

        List<Category> existingCategories = figureCategoryRepository.findAll();
        for (Category category : existingCategories) {
            // Comparar ignorando maiúsculas/minúsculas e espaços extras
            if (category.getDesignation().getDesignation().trim().equalsIgnoreCase(designation.trim())) {
                return false;
            }
        }
        return true;
    }
}
