package controller;

import domain.catalogue.CatalogCode;
import domain.costumer.Customer;
import domainDTO.FigureDTO;
import services.FigureService;

import java.util.List;

/**
 * Controller for figure catalogue operations.
 */
public class FigureCatalogueController {
    private final FigureService figureService;

    public FigureCatalogueController(FigureService figureService) {
        this.figureService = figureService;
    }

    // US231 - List public or accessible figures
    public List<FigureDTO> listAllFigures(String userId) {
        return figureService.getFiguresForUser(userId);
    }

    // US232 - Search figures by category
    public List<FigureDTO> searchByCategory(List<String> categories, String userId) {
        return figureService.searchByCategory(categories, userId);
    }

    // US232 - Search figures by keyword
    public List<FigureDTO> searchByKeyword(String keyword, String userId) {
        return figureService.searchByKeyword(keyword, userId);
    }

    // US232 - Search figure by ID
    public FigureDTO searchById(String catalogCode, String userId) {
        return figureService.getFigureByCatalogCode(catalogCode, userId);
    }

    // US233 - Add Figure to the catalogue
    public void addFigure(FigureDTO figureDTO, Customer customer) {
        figureService.createFigure(figureDTO, customer);
    }

    // US234 - Decommission Figure
    public void decommissionFigure(CatalogCode code) {
        figureService.deleteFigure(code.toString());
    }

    // Update existing figure
    public void updateFigure(CatalogCode code, FigureDTO updatedDTO, Customer customer) {
        figureService.updateFigure(code.toString(), updatedDTO, customer);
    }
}
