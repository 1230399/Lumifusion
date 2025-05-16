package domainDTO.mapper;

import domain.catalogue.Figure;
import domainDTO.FigureDTO;

import java.util.List;
import java.util.stream.Collectors;

public abstract class FigureMapper {

    public static FigureDTO toDTO(Figure figure) {
        if (figure == null) {
            return null;
        }

        return new FigureDTO(
                figure.getInternID(), figure.getCatalogCode().getCcode(), figure.getVersion().getValueVersion(), figure.getStyle().toString(), figure.getType().toString(), figure.getDescription().toString(), figure.getDuration().getMinutes(), figure.getDslCode().getCode(), figure.getDslVersion().getVersion(), CategoryMapper.toDTOList(figure.getCategory()), figure.getStatus().toString()
        );
    }

    public static List<FigureDTO> toDTOList(List<Figure> figure) {
        if (figure == null) {
            return null;
        }

        return figure.stream()
                .map(FigureMapper::toDTO)
                .collect(Collectors.toList());
    }


}
