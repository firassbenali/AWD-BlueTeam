package tn.esprit.vehicleservice.mapper;

import tn.esprit.vehicleservice.dto.CategoryRequest;
import tn.esprit.vehicleservice.dto.CategoryResponse;
import tn.esprit.vehicleservice.entity.Category;

public final class CategoryMapper {

    private CategoryMapper() {
    }

    public static CategoryResponse toResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getLabel(), category.getDescription());
    }

    public static void updateEntity(Category category, CategoryRequest request) {
        category.setLabel(request.label().trim());
        category.setDescription(request.description());
    }
}
