package domainDTO.mapper;

import domain.catalogue.Figure;
import domainDTO.FigureDTO;

import java.util.List;
import java.util.stream.Collectors;

public abstract class FigureMapper {

    /**
         * Converts a Figure domain object to a FigureDTO data transfer object.
         *
         * @param figure The Figure object to be converted
         * @return A FigureDTO representation of the input Figure, or null if the input is null
         */
    public static FigureDTO toDTO(Figure figure) {
        if (figure == null) {
            return null;
        }

        return new FigureDTO(
                figure.getInternID(), figure.getCatalogCode().getCcode(), figure.getVersion().getValueVersion(), figure.getType().toString(), figure.getDescription().toString(), figure.getDuration().getMinutes(), figure.getDslCode().getCode(), figure.getDslVersion().getVersion(), CategoryMapper.toDTOList(figure.getCategory()), figure.getStatus().toString()
        );
    }

    /**
     * Converts a list of Figure domain objects to a list of FigureDTO data transfer objects.
     *
     * @param figure The list of Figure objects to be converted
     * @return A list of FigureDTO objects, or null if the input list is null
     */
    public static List<FigureDTO> toDTOList(List<Figure> figure) {
        if (figure == null) {
            return null;
        }

        return figure.stream()
                .map(FigureMapper::toDTO)
                .collect(Collectors.toList());
    }
}
