package tn.esprit.vehicleservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.vehicleservice.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    boolean existsByLabelIgnoreCase(String label);

    boolean existsByLabelIgnoreCaseAndIdNot(String label, Long id);
}
