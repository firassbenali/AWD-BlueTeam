package tn.esprit.vehicleservice.service;

import tn.esprit.vehicleservice.dto.CategoryRequest;
import tn.esprit.vehicleservice.dto.CategoryResponse;

import java.util.List;

public interface CategoryService {

    List<CategoryResponse> getAll();

    CategoryResponse getById(Long id);

    CategoryResponse create(CategoryRequest request);

    CategoryResponse update(Long id, CategoryRequest request);

    void delete(Long id);
}
