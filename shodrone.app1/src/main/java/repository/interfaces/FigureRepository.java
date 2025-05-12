package repository.interfaces;

import domain.catalogue.Figure;
import domain.catalogue.FigureStyle;
import domain.catalogue.FigureType;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface FigureRepository {
    Figure save(Figure figure);
    Optional<Figure> findByCatalogCode(String catalogCode);
    List<Figure> findAll();
    void deleteByCatalogCode(String catalogCode);
    boolean existsByCatalogCode(String catalogCode);

    List<Figure> findByType(FigureType type);
    List<Figure> findByStyle(FigureStyle style);
    List<Figure> findByCustomerId(Long customerId);
    List<Figure> findPublicFigures();
    List<Figure> findByAuthorizedUser(String userId);

    void updateAuthorizedUsers(String catalogCode, Set<String> authorizedUsers);
    void addAuthorizedUser(String catalogCode, String userId);
    void removeAuthorizedUser(String catalogCode, String userId);
}
