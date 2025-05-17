package controller;

import domain.catalogue.*;
import domain.figureCategory.Category;
import domain.valueObjects.Description;
import domain.valueObjects.Duration;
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
        try {
            return FigureMapper.toDTOList(figureRepository.findAll());
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            //e.printStackTrace();
        }
        return null;
    }

    /**
     * Gets a list of Figure domain objects from a list of catalog codes.
     *
     * @param figureCodes List of figure catalog codes
     * @return List of corresponding Figure dto objects
     */
    public List<FigureDTO> getFiguresByCode(List<String> figureCodes) {
        if (figureCodes == null || figureCodes.isEmpty()) {
            return new ArrayList<>();
        }

        List<Figure> result = new ArrayList<>();
        for (String code : figureCodes) {
            Figure figure = figureRepository.findByCode(code);
            if (figure != null) {
                result.add(figure);
            }
        }

        return FigureMapper.toDTOList(result);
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
     * Activates a figure by its ID.
     *
     * @param figID the figure ID
     * @return true if decommissioned, false otherwise
     */
    public boolean activateFigure(Long figID) {
        Figure figure = figureRepository.findById(figID);
        if (figure != null) {
            figure.activateFigure();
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
     * Updates an existing figure in the catalogue by its ID.
     *
     * @param idString        the ID of the figure to update
     * @param strVersion      the updated version
     * @param strStyle        the updated style as a string
     * @param strType         the updated type as a string
     * @param strDescription  the updated description
     * @param strDuration     the updated duration as a string
     * @param strDslCode      the updated DSL code
     * @param strDslVersion   the updated DSL version
     * @param listCategoryIDs the updated list of category IDs as strings
     * @return true if the update was successful, false otherwise
     */
    public boolean updateFigure(Long idString, String strVersion, String strStyle, String strType, String strDescription, String strDuration, String strDslCode, String strDslVersion, List<String> listCategoryIDs) {
        try {
            // Parse the ID and find the existing figure
            Figure existingFigure = figureRepository.findById(idString);

            if (existingFigure == null) {
                NotificationService.error("Figure with ID " + idString + " not found.");
                return false;
            }

            // Convert style and type from strings to enums
            FigureStyle figureStyle = FigureStyle.valueOf(strStyle.toUpperCase());
            FigureType figureType = FigureType.valueOf(strType.toUpperCase());

            // Convert duration from string to integer
            double intDuration = Double.parseDouble(strDuration);

            // Convert category IDs from strings to Category objects
            List<Category> categories = new ArrayList<>();
            for (String categoryID : listCategoryIDs) {
                Long categoryId = Long.parseLong(categoryID);
                Category category = figureCategoryRepository.findById(categoryId);
                if (category != null) {
                    categories.add(category);
                } else {
                    NotificationService.warning("Category with ID " + categoryID + " not found.");
                }
            }

            // Update the fields of the existing figure
            existingFigure.setVersion(new Version(strVersion));
            existingFigure.setStyle(figureStyle);
            existingFigure.setType(figureType);
            existingFigure.setDescription(new Description(strDescription));
            existingFigure.setDuration(new Duration((int) intDuration));
            existingFigure.setDslCode(new DSLCode(strDslCode));
            existingFigure.setDslVersion(new DSLVersion(strDslVersion));
            existingFigure.setCategory(categories);

            // Save the updated figure back to the repository
            figureRepository.save(existingFigure);
            return true;
        } catch (NumberFormatException e) {
            NotificationService.error("Invalid format in one of the numeric fields: " + e.getMessage());
            return false;
        } catch (IllegalArgumentException e) {
            NotificationService.error("Invalid value for style or type: " + e.getMessage());
            return false;
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return false;
        }
    }

    /**
     * Finds all figures with a category.
     *
     * @return list of figures DTO
     */
    public List<FigureDTO> getFiguresByCategory(Long id) {
        Category a = figureCategoryRepository.findById(id);
        return FigureMapper.toDTOList(figureRepository.getFiguresByCategory(a));
    }
}
