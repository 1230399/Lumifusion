package controller;

import domain.figureCategory.Category;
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
}
