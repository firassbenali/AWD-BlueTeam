package tn.esprit.gestiondepayment.caution.repository;

import tn.esprit.gestiondepayment.caution.entity.Caution;
import tn.esprit.gestiondepayment.caution.entity.StatutCaution;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface CautionRepository extends MongoRepository<Caution, String> {

    /** True when the reservation already has a deposit in one of the given statuses. */
    boolean existsByReservationIdAndStatutIn(Long reservationId, Collection<StatutCaution> statuts);

    List<Caution> findByReservationId(Long reservationId, Sort sort);

    List<Caution> findByStatut(StatutCaution statut, Sort sort);

    List<Caution> findByReservationIdAndStatut(Long reservationId, StatutCaution statut, Sort sort);
}
