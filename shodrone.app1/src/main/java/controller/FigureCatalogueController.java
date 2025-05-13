package controller;

import domainDTO.mapper.FigureMapper;
import domain.catalogue.CatalogCode;
import domain.figureCategory.Designation;
import domain.catalogue.Figure;
import domain.catalogue.FigureStyle;
import domain.catalogue.FigureType;
import domain.costumer.Customer;
import domain.figureCategory.Category;
import domainDTO.FigureDTO;
import domainDTO.mapper.FigureMapper;
import factory.DomainFactory;
import repository.FigureRepository;
import utils.NotificationService;

import java.text.Normalizer;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller for figure catalogue operations.
 */
public class FigureCatalogueController {
    private final FigureRepository figureRepository;

    public FigureCatalogueController() {
        this.figureRepository = new FigureRepository();
    }


    // Construtor para testes ou injeção de dependência
    public FigureCatalogueController(FigureRepository repository) {
        this.figureRepository = repository;
    }
    // US233 - Add Figure to the catalogue
    public boolean createFigure(String strCatalogCode, String strVersion, FigureStyle figureStyle, FigureType figureType, String strDescription, int IntDuration, String strDslCode, String strDslVersion, List <Category> listCategory, Customer customer) {
        try {
            Figure figure = DomainFactory.createFigure(strCatalogCode,strVersion,figureStyle, figureType, strDescription, IntDuration, strDslCode, strDslVersion, listCategory, customer);
            if (figure == null) return false;
            figureRepository.save(figure);
            return true;
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return false;
        }
    }
    public List<FigureDTO> getFigureCatalogue() {
        return FigureMapper.toDTOList(figureRepository.findAll());
    }
    public boolean decommissionFigure(Long figID) {
        Figure figure = figureRepository.findById(figID);
        if(figure != null){
            figure.decommissionFigure();
            figureRepository.save(figure);
            return true;
        }else{
            return false;
        }
    }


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


    // Helper: remove accents and convert to lowercase
    private String normalize(String input) {
        return Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")  // Remove diacritics
                .toLowerCase();            // Case insensitive
    }


}
