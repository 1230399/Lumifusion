package domainDTO.mapper;

import domain.figureCategory.Category;
import domainDTO.CategoryDTO;

import java.util.List;
import java.util.stream.Collectors;

public abstract class CategoryMapper {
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

    public static List<CategoryDTO> toDTOList(List<Category> categories) {
        if (categories == null) {
            return null;
        }

        return categories.stream()
                .map(CategoryMapper::toDTO)
                .collect(Collectors.toList());
    }
}