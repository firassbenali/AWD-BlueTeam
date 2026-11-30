package tn.esprit.carrental.insurance.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.carrental.insurance.entity.Assurance;

import java.util.List;

public interface AssuranceRepository extends JpaRepository<Assurance, Long> {

    List<Assurance> findByActiveTrue();

    boolean existsByNomIgnoreCase(String nom);

    boolean existsByNomIgnoreCaseAndIdNot(String nom, Long id);

    long countByActiveTrue();
}
