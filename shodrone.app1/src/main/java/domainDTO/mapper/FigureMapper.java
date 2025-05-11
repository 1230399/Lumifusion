package domainDTO.mapper;

import domain.catalogue.*;
import domain.costumer.Customer;
import domain.valueObjects.Description;
import domain.valueObjects.Duration;
import domainDTO.FigureDTO;

import java.util.Set;

public class FigureMapper {

    public FigureDTO toDTO(Figure figure) {
        if (figure == null) return null;

        FigureDTO dto = new FigureDTO();
        dto.setCatalogCode(figure.getCatalogCode() != null ? figure.getCatalogCode().getCode() : null);
        dto.setVersion(figure.getVersion() != null ? figure.getVersion().toString() : null);
        dto.setStyle(figure.getStyle() != null ? figure.getStyle().name() : null);
        dto.setType(figure.getType() != null ? figure.getType().name() : null);
        dto.setDescription(figure.getDescription() != null ? figure.getDescription().toString() : null);
        dto.setDurationInSeconds(figure.getDuration() != null ? figure.getDuration().getSeconds() : 0);
        dto.setDslCode(figure.getDslCode() != null ? figure.getDslCode().toString() : null);
        dto.setDslVersion(figure.getDslVersion() != null ? figure.getDslVersion().toString() : null);
        dto.setPublic(figure.getType() == FigureType.PUBLIC);
        dto.setEvaluator(figure.isEvaluator());
        if (figure.getCustomer() != null && figure.getCustomer().getInternID() != null) {
            dto.setCustomerId(figure.getCustomer().getInternID().toString());
        }
        dto.setAuthorizedUsers(figure.getAuthorizedUsers());
        return dto;
    }

    public Figure toEntity(FigureDTO dto, Customer customer) {
        if (dto == null) return null;

        return Figure.builder()
                .catalogCode(new CatalogCode(dto.getCatalogCode()))
                .version(dto.getVersion() != null ? new Version(dto.getVersion()) : null)
                .style(dto.getStyle() != null ? FigureStyle.valueOf(dto.getStyle()) : null)
                .type(dto.getType() != null ? FigureType.valueOf(dto.getType()) : null)
                .description(dto.getDescription() != null ? new Description(dto.getDescription()) : null)
                .duration(new Duration((int) dto.getDurationInSeconds()))
                .dslCode(dto.getDslCode() != null ? new DSLCode(dto.getDslCode()) : null)
                .dslVersion(dto.getDslVersion() != null ? new DSLVersion(dto.getDslVersion()) : null)
                .isEvaluator(dto.isEvaluator())
                .customer(customer)
                .authorizedUsers(dto.getAuthorizedUsers())
                .build();
    }

    public void updateEntityFromDTO(Figure existingFigure, FigureDTO dto, Customer customer) {
        if (existingFigure == null || dto == null) return;

        if (dto.getVersion() != null) existingFigure.setVersion(new Version(dto.getVersion()));
        if (dto.getStyle() != null) existingFigure.setStyle(FigureStyle.valueOf(dto.getStyle()));
        if (dto.getType() != null) existingFigure.setType(FigureType.valueOf(dto.getType()));
        if (dto.getDescription() != null) existingFigure.setDescription(new Description(dto.getDescription()));
        if (dto.getDurationInSeconds() > 0) existingFigure.setDuration(new Duration((int) dto.getDurationInSeconds()));
        if (dto.getDslCode() != null) existingFigure.setDslCode(new DSLCode(dto.getDslCode()));
        if (dto.getDslVersion() != null) existingFigure.setDslVersion(new DSLVersion(dto.getDslVersion()));
        existingFigure.setEvaluator(dto.isEvaluator());
        existingFigure.setCustomer(customer);
        if (dto.getAuthorizedUsers() != null) {
            existingFigure.setAuthorizedUsers(dto.getAuthorizedUsers());
        }
    }
}
