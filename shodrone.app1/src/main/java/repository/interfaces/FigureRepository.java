package repository.interfaces;

import domain.catalogue.Figure;
import domain.catalogue.FigureStyle;
import domain.catalogue.FigureType;

import java.util.List;
import java.util.Optional;

public interface FigureRepository {
    Optional<Figure> findByCatalogCode(String catalogCode);

    void deleteByCatalogCode(String catalogCode);

    boolean existsByCatalogCode(String catalogCode);

    List<Figure> findByType(FigureType type);

    List<Figure> findByStyle(FigureStyle style);

    List<Figure> findByCustomerId(Long customerId);

    List<Figure> findPublicFigures();
}
