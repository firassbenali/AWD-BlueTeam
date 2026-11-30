package tn.esprit.carrental.insurance.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.carrental.insurance.dto.SinistreRequest;
import tn.esprit.carrental.insurance.dto.SinistreResponse;
import tn.esprit.carrental.insurance.entity.Assurance;
import tn.esprit.carrental.insurance.entity.Sinistre;
import tn.esprit.carrental.insurance.entity.StatutSinistre;
import tn.esprit.carrental.insurance.exception.ConflictException;
import tn.esprit.carrental.insurance.exception.ResourceNotFoundException;
import tn.esprit.carrental.insurance.repository.SinistreRepository;

import java.util.List;

@Service
@Transactional
public class SinistreService {

    private final SinistreRepository sinistreRepository;
    private final AssuranceService assuranceService;

    public SinistreService(SinistreRepository sinistreRepository, AssuranceService assuranceService) {
        this.sinistreRepository = sinistreRepository;
        this.assuranceService = assuranceService;
    }

    @Transactional(readOnly = true)
    public List<SinistreResponse> findAll(StatutSinistre statut, Long clientId) {
        List<Sinistre> list;
        if (statut != null) {
            list = sinistreRepository.findByStatut(statut);
        } else if (clientId != null) {
            list = sinistreRepository.findByClientId(clientId);
        } else {
            list = sinistreRepository.findAllByOrderByDateDeclarationDesc();
        }
        return list.stream().map(SinistreResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public SinistreResponse findById(Long id) {
        return SinistreResponse.from(getEntity(id));
    }

    @Transactional(readOnly = true)
    public List<SinistreResponse> findByReservation(Long reservationId) {
        return sinistreRepository.findByReservationId(reservationId).stream()
                .map(SinistreResponse::from).toList();
    }

    /** Déclaration d'un sinistre : statut DECLARE, montant client = min(dégâts, franchise). */
    public SinistreResponse declare(SinistreRequest req) {
        Sinistre s = new Sinistre();
        apply(s, req);
        s.setStatut(StatutSinistre.DECLARE);
        Sinistre saved = sinistreRepository.save(s);
        // Prochaine étape (S8) : publier l'événement SinistreDeclare sur RabbitMQ
        // -> Billing (franchise), Maintenance (réparation), Notification (client)
        return SinistreResponse.from(saved);
    }

    /** Modification possible seulement tant que le sinistre est au statut DECLARE. */
    public SinistreResponse update(Long id, SinistreRequest req) {
        Sinistre s = getEntity(id);
        if (s.getStatut() != StatutSinistre.DECLARE) {
            throw new ConflictException("Le sinistre " + id + " est au statut " + s.getStatut()
                    + " : il ne peut plus être modifié");
        }
        apply(s, req);
        return SinistreResponse.from(sinistreRepository.save(s));
    }

    public SinistreResponse changeStatus(Long id, StatutSinistre nouveau) {
        Sinistre s = getEntity(id);
        if (!s.getStatut().peutPasserA(nouveau)) {
            throw new ConflictException("Transition interdite : " + s.getStatut() + " -> " + nouveau);
        }
        s.setStatut(nouveau);
        return SinistreResponse.from(sinistreRepository.save(s));
    }

    /** Suppression possible seulement pour un sinistre encore au statut DECLARE (erreur de saisie). */
    public void delete(Long id) {
        Sinistre s = getEntity(id);
        if (s.getStatut() != StatutSinistre.DECLARE) {
            throw new ConflictException("Seul un sinistre au statut DECLARE peut être supprimé");
        }
        sinistreRepository.delete(s);
    }

    private Sinistre getEntity(Long id) {
        return sinistreRepository.findWithAssuranceById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sinistre " + id + " introuvable"));
    }

    private void apply(Sinistre s, SinistreRequest req) {
        Assurance assurance = assuranceService.getEntity(req.assuranceId());
        s.setReservationId(req.reservationId());
        s.setVehiculeId(req.vehiculeId());
        s.setClientId(req.clientId());
        s.setAssurance(assurance);
        s.setDateSinistre(req.dateSinistre());
        s.setType(req.type());
        s.setDescription(req.description());
        s.setMontantEstime(req.montantEstime());
        s.setMontantACharge(s.calculerMontantClient());
    }
}
