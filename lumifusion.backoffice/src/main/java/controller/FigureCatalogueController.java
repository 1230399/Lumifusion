package controller;

import domain.catalogue.Figure;
import domain.catalogue.FigureType;
import domain.catalogue.Version;
import domain.figureCategory.Category;
import domain.valueObjects.DSLCode;
import domain.valueObjects.DSLVersion;
import domain.valueObjects.Description;
import domain.valueObjects.Duration;
import domainDTO.CategoryDTO;
import domainDTO.FigureDTO;
import domainDTO.mapper.FigureMapper;
import factory.DomainFactory;
import factory.PluginFactory;
import repository.FigureCategoryRepository;
import repository.FigureRepository;
import services.auditLog.ActionHistoryService;
import utils.FileReader;
import utils.MecanograficCodeGenerator;
import utils.NotificationService;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller for figure catalogue operations.
 */
public class FigureCatalogueController {
    private final FigureRepository figureRepository;
    private final FigureCategoryRepository figureCategoryRepository;
    //CORRIGIR classe toda
    //private final PluginController pluginController;
    private final ActionHistoryService actionHistoryService;

    /**
     * Default constructor initializing the repository.
     */
    public FigureCatalogueController() {
        this.figureRepository = new FigureRepository();
        this.figureCategoryRepository = new FigureCategoryRepository();
        //this.pluginController = new PluginController();
        this.actionHistoryService = new ActionHistoryService();
    }

    /**
     * Adds a new figure to the catalogue.
     *
     * @param strVersion     the version
     * @param figureType     the type of the figure
     * @param strDescription the description
     * @param IntDuration    the duration in seconds
     * @param strDslCode     the DSL code
     * @param listCategory   the list of categories
     * @return true if created successfully, false otherwise
     */
    public boolean createFigure(String strVersion, FigureType figureType, String strDescription, int IntDuration, String strDslCode, List<CategoryDTO> listCategory) {
        try {
            List<Category> listCategory1 = new ArrayList<>();
            for (CategoryDTO categoryDTO : listCategory) {
                listCategory1.add(figureCategoryRepository.findById(categoryDTO.internID));
            }

            int figureCount = figureRepository.findAll().size() + 1;
            String strCatalogCode = MecanograficCodeGenerator.generateUpcomingMecanograficCode(figureCount, "FG");
            //String strCatalogCode = String.format("FG-%08d", figureCount + 1);
            String fullFile = FileReader.readCompleteFile(strDslCode);
            /*FigureDSLPlugin plugin = PluginFactory.loadFigureDSLPlugin(fullFile);
            if (plugin == null) {
                NotificationService.error("Error loading DSL plugin.");
                return false;
            }



            String versionDSL = plugin.getVersionNumber(fullFile);
 */
            String versionDSL = "1";
            Figure figure = DomainFactory.createFigure(strCatalogCode, strVersion, figureType, strDescription, IntDuration, fullFile, versionDSL, listCategory1);
            if (figure == null) return false;
            figureRepository.save(figure);
            actionHistoryService.logAction("CREATE", "FIGURE", "Figure " + figure.getCatalogCode() + " created.");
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
            actionHistoryService.logAction("UPDATE", "FIGURE", "Figure " + figure.getCatalogCode() + " decommissioned.");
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
            actionHistoryService.logAction("UPDATE", "FIGURE", "Figure " + figure.getCatalogCode() + " activated.");
            return true;
        } else {
            return false;
        }
    }

    /**
     * Function that gets all the active public figures.
     *
     * @return List of figures
     */
    public List<FigureDTO> activePublicFigures() {
        return FigureMapper.toDTOList(figureRepository.findActivePublicFigures());
    }

    /**
     * Function that gets all the active figures.
     *
     * @return List of figures
     */
    public List<FigureDTO> activeFigures() {
        return FigureMapper.toDTOList(figureRepository.findActiveFigures());
    }

    /**
     * Updates an existing figure in the catalogue by its ID.
     *
     * @param idString        the ID of the figure to update
     * @param strVersion      the updated version
     * @param strType         the updated type as a string
     * @param strDescription  the updated description
     * @param strDuration     the updated duration as a string
     * @param strDslCodeFile  the updated DSL code
     * @param listCategoryIDs the updated list of category IDs as strings
     * @return true if the update was successful, false otherwise
     */
    public boolean updateFigure(Long idString, String strVersion, String strType, String strDescription, String strDuration, String strDslCodeFile, List<String> listCategoryIDs) {
        try {
            // Parse the ID and find the existing figure
            Figure existingFigure = figureRepository.findById(idString);

            if (existingFigure == null) {
                NotificationService.error("Figure with ID " + idString + " not found.");
                return false;
            }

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

            if (strDslCodeFile != null) {

                String dsl = FileReader.readCompleteFile(strDslCodeFile);

                // Extrai a versão diretamente do DSLCode com regex (ou plugin auxiliar simples)
                /*
                String strDslVersion = pluginController.extractDslVersion(dsl);
                DSLVersion dslVersion = new DSLVersion(strDslVersion);

                // Tenta obter o plugin da base de dados
                FigureDSLPlugin plugin = pluginController.getFigurePluginByVersion(dslVersion);
                if (plugin == null) {
                    NotificationService.error("Plugin for version  " + strDslVersion + " not registered.");
                    return false;
                }



                // Valida o DSL antes de guardar
                if (!plugin.analyze(dsl)) {
                    NotificationService.error("DSLCode has errors.");
                    return false;
                }

                // Atualiza os campos
                existingFigure.changeDSLCode(new DSLCode(dsl));
                existingFigure.changeDSLVersion(dslVersion);
                if (plugin == null) {
                    NotificationService.error("Failed to load DSL plugin.");
                    return false;
                } */
            }

            // Update the fields of the existing figure
            existingFigure.changeVersion(new Version(strVersion));
            existingFigure.changeType(figureType);
            existingFigure.changeDescription(new Description(strDescription));
            existingFigure.changeDuration(new Duration((int) intDuration));
            existingFigure.changeCategories(categories);

            // Save the updated figure back to the repository
            figureRepository.save(existingFigure);
            actionHistoryService.logAction("UPDATE", "FIGURE", "Figure " + existingFigure.getCatalogCode() + " changed.");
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

    public boolean analyzeFigureDescription(String figureCode) {
        try {
            boolean flag = false;
            /*
            FigureDSLPlugin plugin = PluginFactory.loadFigureDSLPlugin(figureCode);
            if (plugin == null) {
                NotificationService.error("Failed to load DSL plugin.");
                return flag;
            }
            flag = (plugin.analyze(figureCode));
             */
            return flag;
        } catch (Exception e) {
            NotificationService.error("Error processing DSL: " + e.getMessage());
            return false;
        }
    }

    /**
     * Finds all types of drones of a given figure.
     *
     * @return list of Strings
     */
    public List<String> getAllFigureDroneTypes(Long fID) {
        try {
            String dslCode = figureRepository.findById(fID).getDslCode().getCode();
            /*FigureDSLPlugin plugin = PluginFactory.loadFigureDSLPlugin(dslCode);
            if (plugin == null) {
                NotificationService.error("Failed to load DSL plugin.");
                return null;
            }
            return plugin.getAllDrones(figureRepository.findById(fID).getDslCode().getCode());
             */
            return null;
        } catch (Exception e) {
            NotificationService.error("Error processing DSL: " + e.getMessage());
            return null;
        }
    }
}
