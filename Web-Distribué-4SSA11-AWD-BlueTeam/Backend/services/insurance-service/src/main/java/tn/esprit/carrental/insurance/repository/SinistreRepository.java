package tn.esprit.carrental.insurance.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.carrental.insurance.entity.Sinistre;
import tn.esprit.carrental.insurance.entity.StatutSinistre;

import java.util.List;
import java.util.Optional;

public interface SinistreRepository extends JpaRepository<Sinistre, Long> {

    // EntityGraph : charge l'assurance en une seule requête (évite le problème N+1)
    @EntityGraph(attributePaths = "assurance")
    List<Sinistre> findAllByOrderByDateDeclarationDesc();

    @EntityGraph(attributePaths = "assurance")
    List<Sinistre> findByReservationId(Long reservationId);

    @EntityGraph(attributePaths = "assurance")
    List<Sinistre> findByClientId(Long clientId);

    @EntityGraph(attributePaths = "assurance")
    List<Sinistre> findByStatut(StatutSinistre statut);

    @EntityGraph(attributePaths = "assurance")
    Optional<Sinistre> findWithAssuranceById(Long id);
}
