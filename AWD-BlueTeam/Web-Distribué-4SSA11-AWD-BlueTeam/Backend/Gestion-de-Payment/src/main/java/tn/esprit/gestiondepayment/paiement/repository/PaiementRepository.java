package tn.esprit.gestiondepayment.paiement.repository;

import tn.esprit.gestiondepayment.paiement.entity.Paiement;
import tn.esprit.gestiondepayment.paiement.entity.StatutPaiement;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaiementRepository extends MongoRepository<Paiement, String> {

    boolean existsByReference(String reference);

    List<Paiement> findByReservationId(Long reservationId, Sort sort);

    List<Paiement> findByStatut(StatutPaiement statut, Sort sort);

    List<Paiement> findByReservationIdAndStatut(Long reservationId, StatutPaiement statut, Sort sort);
}
