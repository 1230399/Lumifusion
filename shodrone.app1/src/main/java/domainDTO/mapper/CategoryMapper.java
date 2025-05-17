package domainDTO.mapper;

import domain.figureCategory.Category;
import domainDTO.CategoryDTO;

import java.util.List;
import java.util.stream.Collectors;

public abstract class CategoryMapper {

    /**
     * Converts a {@link Category} domain object to a {@link CategoryDTO}.
     *
     * @param domain the domain object to convert
     * @return the corresponding DTO, or {@code null} if the input is {@code null}
     */
    public static CategoryDTO toDTO(Category domain) {
        if (domain == null) {
            return null;
        }

        return new CategoryDTO(
                domain.getId(),
                domain.getDesignation().getDesignation(),
                domain.isActive().toString()
        );
    }

    /**
     * Converts a list of {@link Category} domain objects to a list of {@link CategoryDTO}s.
     *
     * @param categories the list of domain objects to convert
     * @return the list of DTOs, or {@code null} if the input list is {@code null}
     */
    public static List<CategoryDTO> toDTOList(List<Category> categories) {
        if (categories == null) {
            return null;
        }

        return categories.stream()
                .map(CategoryMapper::toDTO)
                .collect(Collectors.toList());
    }
}
