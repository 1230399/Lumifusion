package controller;

import domain.catalogue.CatalogCode;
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

import java.util.List;

/**
 * Controller for figure catalogue operations.
 */
public class FigureCatalogueController {
    private final FigureRepository figureRepository;

    public FigureCatalogueController() {
        this.figureRepository = new FigureRepository();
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

    /*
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
                        String normalizedName = normalize(fig.getCategory().);
                        String normalizedDescription = normalize(fig.getDescription());
                        matchesKeyword = normalizedName.contains(normalizedKeyword)
                                || normalizedDescription.contains(normalizedKeyword);
                    }

                    return matchesCategory && matchesKeyword;
                })
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Helper: remove accents and convert to lowercase
    private String normalize(String input) {
        return Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")  // Remove diacritics
                .toLowerCase();            // Case insensitive
    }*/


}
