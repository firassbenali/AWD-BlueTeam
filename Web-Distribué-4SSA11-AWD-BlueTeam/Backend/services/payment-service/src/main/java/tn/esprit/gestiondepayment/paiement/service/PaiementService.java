package tn.esprit.gestiondepayment.paiement.service;

import tn.esprit.gestiondepayment.common.exception.ConflictException;
import tn.esprit.gestiondepayment.common.exception.ResourceNotFoundException;
import tn.esprit.gestiondepayment.paiement.dto.PaiementRequest;
import tn.esprit.gestiondepayment.paiement.dto.PaiementResponse;
import tn.esprit.gestiondepayment.paiement.dto.PaiementUpdateRequest;
import tn.esprit.gestiondepayment.paiement.entity.Paiement;
import tn.esprit.gestiondepayment.paiement.entity.StatutPaiement;
import tn.esprit.gestiondepayment.paiement.mapper.PaiementMapper;
import tn.esprit.gestiondepayment.paiement.repository.PaiementRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * No @Transactional here on purpose: every operation touches a single document, which MongoDB
 * already applies atomically (multi-document transactions would need a replica set).
 *
 * Status flow: EN_ATTENTE -> VALIDE -> REMBOURSE, or EN_ATTENTE -> ECHOUE.
 */
@Service
public class PaiementService {

    private final PaiementRepository paiementRepository;

    public PaiementService(PaiementRepository paiementRepository) {
        this.paiementRepository = paiementRepository;
    }

    /** Lists payments, optionally filtered by reservation and/or status; newest first. */
    public List<PaiementResponse> search(Long reservationId, StatutPaiement statut) {
        Sort sort = Sort.by(Sort.Direction.DESC, "datePaiement");
        List<Paiement> paiements;
        if (reservationId != null && statut != null) {
            paiements = paiementRepository.findByReservationIdAndStatut(reservationId, statut, sort);
        } else if (reservationId != null) {
            paiements = paiementRepository.findByReservationId(reservationId, sort);
        } else if (statut != null) {
            paiements = paiementRepository.findByStatut(statut, sort);
        } else {
            paiements = paiementRepository.findAll(sort);
        }
        return paiements.stream().map(PaiementMapper::toResponse).toList();
    }

    public PaiementResponse findById(String id) {
        return PaiementMapper.toResponse(getPaiement(id));
    }

    public PaiementResponse create(PaiementRequest request) {
        // TODO (Reservation service): check the reservation exists with OpenFeign -> 404 if not.
        String reference = (request.reference() == null || request.reference().isBlank())
                ? generateReference()
                : request.reference().trim();
        if (paiementRepository.existsByReference(reference)) {
            throw new ConflictException("A payment with reference " + reference + " already exists");
        }
        Paiement paiement = PaiementMapper.toEntity(request, reference);
        paiement.setStatut(StatutPaiement.EN_ATTENTE);
        paiement.setDatePaiement(LocalDateTime.now());
        return PaiementMapper.toResponse(paiementRepository.save(paiement));
    }

    /** Only a payment that is still EN_ATTENTE can be modified. */
    public PaiementResponse update(String id, PaiementUpdateRequest request) {
        Paiement paiement = getPaiement(id);
        requireStatut(paiement, "updated", StatutPaiement.EN_ATTENTE);
        PaiementMapper.updateEntity(paiement, request);
        return PaiementMapper.toResponse(paiementRepository.save(paiement));
    }

    /** EN_ATTENTE -> VALIDE. */
    public PaiementResponse valider(String id) {
        Paiement paiement = getPaiement(id);
        requireStatut(paiement, "validated", StatutPaiement.EN_ATTENTE);
        paiement.setStatut(StatutPaiement.VALIDE);
        paiement.setDatePaiement(LocalDateTime.now());
        return PaiementMapper.toResponse(paiementRepository.save(paiement));
    }

    /** VALIDE -> REMBOURSE. */
    public PaiementResponse rembourser(String id) {
        Paiement paiement = getPaiement(id);
        requireStatut(paiement, "refunded", StatutPaiement.VALIDE);
        paiement.setStatut(StatutPaiement.REMBOURSE);
        return PaiementMapper.toResponse(paiementRepository.save(paiement));
    }

    /** EN_ATTENTE -> ECHOUE (the payment attempt failed). */
    public PaiementResponse marquerEchoue(String id) {
        Paiement paiement = getPaiement(id);
        requireStatut(paiement, "marked as failed", StatutPaiement.EN_ATTENTE);
        paiement.setStatut(StatutPaiement.ECHOUE);
        return PaiementMapper.toResponse(paiementRepository.save(paiement));
    }

    /** A validated or refunded payment is a financial record: it cannot be deleted. */
    public void delete(String id) {
        Paiement paiement = getPaiement(id);
        requireStatut(paiement, "deleted", StatutPaiement.EN_ATTENTE, StatutPaiement.ECHOUE);
        paiementRepository.delete(paiement);
    }

    public Paiement getPaiement(String id) {
        return paiementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", id));
    }

    private void requireStatut(Paiement paiement, String action, StatutPaiement... allowed) {
        for (StatutPaiement statut : allowed) {
            if (paiement.getStatut() == statut) {
                return;
            }
        }
        throw new ConflictException("Payment " + paiement.getId() + " cannot be " + action
                + ": its status is " + paiement.getStatut());
    }

    private String generateReference() {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        return "PAY-" + date + "-" + suffix;
    }
}
