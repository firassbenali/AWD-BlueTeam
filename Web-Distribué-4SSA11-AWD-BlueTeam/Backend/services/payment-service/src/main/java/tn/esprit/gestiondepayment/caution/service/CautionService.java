package tn.esprit.gestiondepayment.caution.service;

import tn.esprit.gestiondepayment.common.exception.BadRequestException;
import tn.esprit.gestiondepayment.common.exception.ConflictException;
import tn.esprit.gestiondepayment.common.exception.ResourceNotFoundException;
import tn.esprit.gestiondepayment.caution.dto.CautionRequest;
import tn.esprit.gestiondepayment.caution.dto.CautionResponse;
import tn.esprit.gestiondepayment.caution.dto.RetenueRequest;
import tn.esprit.gestiondepayment.caution.entity.Caution;
import tn.esprit.gestiondepayment.caution.entity.StatutCaution;
import tn.esprit.gestiondepayment.caution.mapper.CautionMapper;
import tn.esprit.gestiondepayment.caution.repository.CautionRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Status flow: BLOQUEE -> RESTITUEE, or BLOQUEE -> RETENUE (after a claim) -> RESTITUEE
 * (the rest of the deposit is given back; montantRetenu keeps what was withheld).
 */
@Service
public class CautionService {

    private final CautionRepository cautionRepository;

    public CautionService(CautionRepository cautionRepository) {
        this.cautionRepository = cautionRepository;
    }

    /** Lists deposits, optionally filtered by reservation and/or status; newest first. */
    public List<CautionResponse> search(Long reservationId, StatutCaution statut) {
        Sort sort = Sort.by(Sort.Direction.DESC, "dateBlocage");
        List<Caution> cautions;
        if (reservationId != null && statut != null) {
            cautions = cautionRepository.findByReservationIdAndStatut(reservationId, statut, sort);
        } else if (reservationId != null) {
            cautions = cautionRepository.findByReservationId(reservationId, sort);
        } else if (statut != null) {
            cautions = cautionRepository.findByStatut(statut, sort);
        } else {
            cautions = cautionRepository.findAll(sort);
        }
        return cautions.stream().map(CautionMapper::toResponse).toList();
    }

    public CautionResponse findById(String id) {
        return CautionMapper.toResponse(getCaution(id));
    }

    /** A reservation can only have one active deposit (BLOQUEE or RETENUE) at a time. */
    public CautionResponse create(CautionRequest request) {
        // TODO (Reservation service): check the reservation exists with OpenFeign -> 404 if not.
        if (cautionRepository.existsByReservationIdAndStatutIn(request.reservationId(),
                List.of(StatutCaution.BLOQUEE, StatutCaution.RETENUE))) {
            throw new ConflictException("Reservation " + request.reservationId()
                    + " already has an active deposit");
        }
        Caution caution = new Caution();
        CautionMapper.updateEntity(caution, request);
        caution.setMontantRetenu(BigDecimal.ZERO.setScale(3));
        caution.setStatut(StatutCaution.BLOQUEE);
        caution.setDateBlocage(LocalDateTime.now());
        return CautionMapper.toResponse(cautionRepository.save(caution));
    }

    /** Only a deposit that is still BLOQUEE can be modified. */
    public CautionResponse update(String id, CautionRequest request) {
        Caution caution = getCaution(id);
        requireStatut(caution, "updated", StatutCaution.BLOQUEE);
        CautionMapper.updateEntity(caution, request);
        return CautionMapper.toResponse(cautionRepository.save(caution));
    }

    /** BLOQUEE -> RETENUE: keeps part (or all) of the deposit after a claim. */
    public CautionResponse retenir(String id, RetenueRequest request) {
        Caution caution = getCaution(id);
        requireStatut(caution, "withheld", StatutCaution.BLOQUEE);
        BigDecimal retenu = request.montantRetenu().setScale(3, RoundingMode.HALF_UP);
        if (retenu.compareTo(caution.getMontant()) > 0) {
            throw new BadRequestException("montantRetenu (" + retenu + ") cannot exceed the deposit amount ("
                    + caution.getMontant() + ")");
        }
        caution.setMontantRetenu(retenu);
        caution.setStatut(StatutCaution.RETENUE);
        return CautionMapper.toResponse(cautionRepository.save(caution));
    }

    /** BLOQUEE or RETENUE -> RESTITUEE. */
    public CautionResponse restituer(String id) {
        Caution caution = getCaution(id);
        requireStatut(caution, "returned", StatutCaution.BLOQUEE, StatutCaution.RETENUE);
        caution.setStatut(StatutCaution.RESTITUEE);
        caution.setDateRestitution(LocalDateTime.now());
        return CautionMapper.toResponse(cautionRepository.save(caution));
    }

    /** Money still held (BLOQUEE or RETENUE) cannot be deleted: return it first. */
    public void delete(String id) {
        Caution caution = getCaution(id);
        requireStatut(caution, "deleted", StatutCaution.RESTITUEE);
        cautionRepository.delete(caution);
    }

    public Caution getCaution(String id) {
        return cautionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Deposit", id));
    }

    private void requireStatut(Caution caution, String action, StatutCaution... allowed) {
        for (StatutCaution statut : allowed) {
            if (caution.getStatut() == statut) {
                return;
            }
        }
        throw new ConflictException("Deposit " + caution.getId() + " cannot be " + action
                + ": its status is " + caution.getStatut());
    }
}
