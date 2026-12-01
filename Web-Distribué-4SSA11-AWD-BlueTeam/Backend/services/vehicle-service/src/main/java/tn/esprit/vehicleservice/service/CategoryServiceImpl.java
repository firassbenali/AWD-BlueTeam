package tn.esprit.vehicleservice.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.vehicleservice.dto.CategoryRequest;
import tn.esprit.vehicleservice.dto.CategoryResponse;
import tn.esprit.vehicleservice.entity.Category;
import tn.esprit.vehicleservice.exception.ConflictException;
import tn.esprit.vehicleservice.exception.ResourceNotFoundException;
import tn.esprit.vehicleservice.mapper.CategoryMapper;
import tn.esprit.vehicleservice.repository.CategoryRepository;
import tn.esprit.vehicleservice.repository.VehicleRepository;

import java.util.List;

@Service
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final VehicleRepository vehicleRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository, VehicleRepository vehicleRepository) {
        this.categoryRepository = categoryRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAll() {
        return categoryRepository.findAll().stream()
                .map(CategoryMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getById(Long id) {
        return CategoryMapper.toResponse(findCategory(id));
    }

    @Override
    public CategoryResponse create(CategoryRequest request) {
        String label = request.label().trim();
        if (categoryRepository.existsByLabelIgnoreCase(label)) {
            throw new ConflictException("Category label already used: " + label);
        }

        Category category = new Category();
        category.setLabel(label);
        category.setDescription(request.description());
        return CategoryMapper.toResponse(categoryRepository.save(category));
    }

    @Override
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = findCategory(id);
        String label = request.label().trim();
        if (categoryRepository.existsByLabelIgnoreCaseAndIdNot(label, id)) {
            throw new ConflictException("Category label already used: " + label);
        }

        category.setLabel(label);
        category.setDescription(request.description());
        return CategoryMapper.toResponse(categoryRepository.save(category));
    }

    @Override
    public void delete(Long id) {
        Category category = findCategory(id);
        if (vehicleRepository.existsByCategory_Id(id)) {
            throw new ConflictException("Cannot delete category " + id + ": vehicles still use it");
        }
        categoryRepository.delete(category);
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category " + id + " not found"));
    }
}
