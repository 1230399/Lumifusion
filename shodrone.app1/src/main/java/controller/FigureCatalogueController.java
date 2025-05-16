package controller;

import domain.catalogue.Figure;
import domain.catalogue.FigureStyle;
import domain.catalogue.FigureType;
import domain.catalogue.Status;
import domain.costumer.Customer;
import domain.costumer.StatusCostumer;
import domain.figureCategory.Category;
import domainDTO.CategoryDTO;
import domainDTO.FigureDTO;
import domainDTO.mapper.FigureMapper;
import factory.DomainFactory;
import repository.FigureCategoryRepository;
import repository.FigureRepository;
import utils.NotificationService;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller for figure catalogue operations.
 */
public class FigureCatalogueController {
    private final FigureRepository figureRepository;
    private final FigureCategoryRepository figureCategoryRepository;

    /**
     * Default constructor initializing the repository.
     */
    public FigureCatalogueController() {
        this.figureRepository = new FigureRepository();
        this.figureCategoryRepository = new FigureCategoryRepository();
    }

    /**
     * Adds a new figure to the catalogue.
     *
     * @param strVersion     the version
     * @param figureStyle    the style of the figure
     * @param figureType     the type of the figure
     * @param strDescription the description
     * @param IntDuration    the duration in seconds
     * @param strDslCode     the DSL code
     * @param strDslVersion  the DSL version
     * @param listCategory   the list of categories
     * @return true if created successfully, false otherwise
     */
    public boolean createFigure(String strVersion, FigureStyle figureStyle, FigureType figureType, String strDescription, int IntDuration, String strDslCode, String strDslVersion, List<CategoryDTO> listCategory) {
        try {
            List<Category> listCategory1 = new ArrayList<>();
            for (CategoryDTO categoryDTO : listCategory) {
                listCategory1.add(figureCategoryRepository.findById(categoryDTO.internID));
            }

            long figureCount = figureRepository.findAll().size();
            String strCatalogCode = String.format("FG-%08d", figureCount + 1);

            Figure figure = DomainFactory.createFigure(strCatalogCode, strVersion, figureStyle, figureType, strDescription, IntDuration, strDslCode, strDslVersion, listCategory1);
            if (figure == null) return false;
            figureRepository.save(figure);
            return true;
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return false;
        }
    }

    /**
     * Gets all figures in the catalogue as DTOs.
     *
     * @return list of FigureDTO
     */
    public List<FigureDTO> getFigureCatalogue() {
        try{
            return FigureMapper.toDTOList(figureRepository.findAll());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Decommissions (deactivates) a figure by its ID.
     *
     * @param figID the figure ID
     * @return true if decommissioned, false otherwise
     */
    public boolean decommissionFigure(Long figID) {
        Figure figure = figureRepository.findById(figID);
        if (figure != null) {
            figure.decommissionFigure();
            figureRepository.save(figure);
            return true;
        } else {
            return false;
        }
    }

    /**
     * Verifies if the customer is enabled.
     *
     * @return boolean of status Customer
     */
    public List<FigureDTO> activePublicFigures() {
        List<Figure> figureList = new ArrayList<>();
        for (Figure figure : figureRepository.findAll()) {
            if (figure.getStatus() == Status.ACTIVATED && figure.getType() == FigureType.PUBLIC) {
                figureList.add(figure);
            }
        }
        return FigureMapper.toDTOList(figureList);
    }

    /**
     * Searches for figures by category and/or keyword.
     *
     * @param category the category to filter (nullable)
     * @param keyword  the keyword to search (nullable)
     * @return list of matching FigureDTO
     */
    public List<FigureDTO> searchFigure(Category category, String keyword) {
        List<Figure> figures = figureRepository.findAll();

        // Normalize keyword: remove accents and convert to lowercase
        String normalizedKeyword = keyword != null ? normalize(keyword) : null;

        return figures.stream()
                .filter(fig -> {
                    boolean matchesCategory = category == null
                            || (fig.getCategory() != null && fig.getCategory().contains(category));

                    boolean matchesKeyword = true;
                    if (normalizedKeyword != null && !normalizedKeyword.isBlank()) {
                        // Verifica se alguma categoria da figura tem nome compatível
                        boolean categoryNameMatches = fig.getCategory() != null &&
                                fig.getCategory().stream()
                                        .map(cat -> normalize(cat.getDesignation().getDesignation()))
                                        .anyMatch(name -> name.contains(normalizedKeyword));

                        // Verifica se a descrição da figura tem texto compatível
                        String normalizedDescription = fig.getDescription() != null
                                ? normalize(fig.getDescription().getText())
                                : "";

                        matchesKeyword = categoryNameMatches || normalizedDescription.contains(normalizedKeyword);
                    }

                    return matchesCategory && matchesKeyword;
                })
                .map(FigureMapper::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Helper method to normalize a string (remove accents and convert to lowercase).
     *
     * @param input the input string
     * @return the normalized string
     */
    private String normalize(String input) {
        return Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")  // Remove diacritics
                .toLowerCase();            // Case insensitive
    }
    /**
     * Updates an existing figure in the catalogue.
     *
     * @param updatedFigure the figure with updated information
     * @return true if the update was successful, false otherwise
     */
    public boolean updateFigure(Figure updatedFigure) {
        try {
            // Retrieve the existing figure by its ID
            Figure existingFigure = figureRepository.findById(updatedFigure.getInternID());
            if (existingFigure == null) {
                // Figure not found
                return false;
            }


            // Update the fields of the existing figure
            existingFigure.setCatalogCode(updatedFigure.getCatalogCode());
            existingFigure.setVersion(updatedFigure.getVersion());
            existingFigure.setStyle(updatedFigure.getStyle());
            existingFigure.setType(updatedFigure.getType());
            existingFigure.setDescription(updatedFigure.getDescription());
            existingFigure.setDuration(updatedFigure.getDuration());
            existingFigure.setDslCode(updatedFigure.getDslCode());
            existingFigure.setDslVersion(updatedFigure.getDslVersion());
            existingFigure.setCategory(updatedFigure.getCategory());

            // Save the updated figure back to the repository
            figureRepository.save(existingFigure);
            return true;
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return false;
        }
    }
}
