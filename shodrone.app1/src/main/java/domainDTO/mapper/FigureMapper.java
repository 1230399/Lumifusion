package domainDTO.mapper;

import domain.catalogue.*;
import domain.costumer.Customer;
import domain.valueObjects.Description;
import domain.valueObjects.Duration;
import domainDTO.CategoryDTO;
import domainDTO.FigureDTO;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public abstract class FigureMapper {

    public static FigureDTO toDTO(Figure figure) {
        if (figure == null) {
            return null;
        }

        return new FigureDTO(
                figure.getInternID(),figure.getCatalogCode(),figure.getVersion(),figure.getStyle(),figure.getType(),figure.getDescription(),figure.getDuration(),figure.getDslCode(),figure.getDslVersion(),figure.getCategory(),figure.getCustomer(),figure.getStatus()
        );
    }
    public static List<FigureDTO> toDTOList(List<Figure> figure){
        if (figure == null) {
            return null;
        }

        return figure.stream()
                .map(FigureMapper::toDTO)
                .collect(Collectors.toList());
    }



}
