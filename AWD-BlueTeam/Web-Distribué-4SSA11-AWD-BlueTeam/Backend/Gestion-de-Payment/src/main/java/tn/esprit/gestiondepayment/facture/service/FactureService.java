package tn.esprit.gestiondepayment.facture.service;

import tn.esprit.gestiondepayment.common.exception.ConflictException;
import tn.esprit.gestiondepayment.common.exception.ResourceNotFoundException;
import tn.esprit.gestiondepayment.facture.dto.FactureRequest;
import tn.esprit.gestiondepayment.facture.dto.FactureResponse;
import tn.esprit.gestiondepayment.facture.entity.Facture;
import tn.esprit.gestiondepayment.facture.entity.StatutFacture;
import tn.esprit.gestiondepayment.facture.mapper.FactureMapper;
import tn.esprit.gestiondepayment.facture.repository.FactureRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Status flow: EMISE -> PAYEE, or EMISE -> ANNULEE. */
@Service
public class FactureService {

    private final FactureRepository factureRepository;

    public FactureService(FactureRepository factureRepository) {
        this.factureRepository = factureRepository;
    }

    /** Lists invoices, optionally filtered by reservation and/or status; newest first. */
    public List<FactureResponse> search(Long reservationId, StatutFacture statut) {
        Sort sort = Sort.by(Sort.Direction.DESC, "dateEmission");
        List<Facture> factures;
        if (reservationId != null && statut != null) {
            factures = factureRepository.findByReservationIdAndStatut(reservationId, statut, sort);
        } else if (reservationId != null) {
            factures = factureRepository.findByReservationId(reservationId, sort);
        } else if (statut != null) {
            factures = factureRepository.findByStatut(statut, sort);
        } else {
            factures = factureRepository.findAll(sort);
        }
        return factures.stream().map(FactureMapper::toResponse).toList();
    }

    public FactureResponse findById(String id) {
        return FactureMapper.toResponse(getFacture(id));
    }

    public FactureResponse create(FactureRequest request) {
        Facture facture = new Facture();
        FactureMapper.updateEntity(facture, request);
        facture.setNumero(generateNumero());
        facture.setStatut(StatutFacture.EMISE);
        facture.setDateEmission(request.dateEmission() != null ? request.dateEmission() : LocalDate.now());
        return FactureMapper.toResponse(factureRepository.save(facture));
    }

    /** Only an invoice that is still EMISE can be modified. */
    public FactureResponse update(String id, FactureRequest request) {
        Facture facture = getFacture(id);
        requireStatut(facture, "updated", StatutFacture.EMISE);
        FactureMapper.updateEntity(facture, request);
        if (request.dateEmission() != null) {
            facture.setDateEmission(request.dateEmission());
        }
        return FactureMapper.toResponse(factureRepository.save(facture));
    }

    /** EMISE -> PAYEE. */
    public FactureResponse regler(String id) {
        Facture facture = getFacture(id);
        requireStatut(facture, "marked as paid", StatutFacture.EMISE);
        facture.setStatut(StatutFacture.PAYEE);
        return FactureMapper.toResponse(factureRepository.save(facture));
    }

    /** EMISE -> ANNULEE. */
    public FactureResponse annuler(String id) {
        Facture facture = getFacture(id);
        requireStatut(facture, "cancelled", StatutFacture.EMISE);
        facture.setStatut(StatutFacture.ANNULEE);
        return FactureMapper.toResponse(factureRepository.save(facture));
    }

    /** A paid invoice is an accounting record: it cannot be deleted. */
    public void delete(String id) {
        Facture facture = getFacture(id);
        requireStatut(facture, "deleted", StatutFacture.EMISE, StatutFacture.ANNULEE);
        factureRepository.delete(facture);
    }

    public Facture getFacture(String id) {
        return factureRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", id));
    }

    private void requireStatut(Facture facture, String action, StatutFacture... allowed) {
        for (StatutFacture statut : allowed) {
            if (facture.getStatut() == statut) {
                return;
            }
        }
        throw new ConflictException("Invoice " + facture.getId() + " cannot be " + action
                + ": its status is " + facture.getStatut());
    }

    private String generateNumero() {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        String numero = "FAC-" + LocalDate.now().getYear() + "-" + suffix;
        // The unique index is the real guarantee; this just avoids a pointless failed insert.
        return factureRepository.existsByNumero(numero) ? generateNumero() : numero;
    }
}
