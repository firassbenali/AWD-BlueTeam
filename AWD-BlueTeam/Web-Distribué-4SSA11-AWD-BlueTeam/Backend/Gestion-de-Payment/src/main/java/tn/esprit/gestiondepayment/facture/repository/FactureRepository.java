package tn.esprit.gestiondepayment.facture.repository;

import tn.esprit.gestiondepayment.facture.entity.Facture;
import tn.esprit.gestiondepayment.facture.entity.StatutFacture;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FactureRepository extends MongoRepository<Facture, String> {

    boolean existsByNumero(String numero);

    List<Facture> findByReservationId(Long reservationId, Sort sort);

    List<Facture> findByStatut(StatutFacture statut, Sort sort);

    List<Facture> findByReservationIdAndStatut(Long reservationId, StatutFacture statut, Sort sort);
}
