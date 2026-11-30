package tn.esprit.carrental.insurance.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.carrental.insurance.dto.AssuranceRequest;
import tn.esprit.carrental.insurance.dto.AssuranceResponse;
import tn.esprit.carrental.insurance.entity.Assurance;
import tn.esprit.carrental.insurance.exception.ConflictException;
import tn.esprit.carrental.insurance.exception.ResourceNotFoundException;
import tn.esprit.carrental.insurance.repository.AssuranceRepository;

import java.util.List;

@Service
@Transactional
public class AssuranceService {

    private final AssuranceRepository assuranceRepository;

    public AssuranceService(AssuranceRepository assuranceRepository) {
        this.assuranceRepository = assuranceRepository;
    }

    @Transactional(readOnly = true)
    public List<AssuranceResponse> findAll(boolean activeOnly) {
        List<Assurance> list = activeOnly ? assuranceRepository.findByActiveTrue() : assuranceRepository.findAll();
        return list.stream().map(AssuranceResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public AssuranceResponse findById(Long id) {
        return AssuranceResponse.from(getEntity(id));
    }

    public AssuranceResponse create(AssuranceRequest req) {
        if (assuranceRepository.existsByNomIgnoreCase(req.nom())) {
            throw new ConflictException("Une formule nommée '" + req.nom() + "' existe déjà");
        }
        Assurance a = new Assurance();
        apply(a, req);
        a.setActive(true);
        return AssuranceResponse.from(assuranceRepository.save(a));
    }

    public AssuranceResponse update(Long id, AssuranceRequest req) {
        Assurance a = getEntity(id);
        if (assuranceRepository.existsByNomIgnoreCaseAndIdNot(req.nom(), id)) {
            throw new ConflictException("Une autre formule nommée '" + req.nom() + "' existe déjà");
        }
        apply(a, req);
        return AssuranceResponse.from(assuranceRepository.save(a));
    }

    /** Suppression logique : la formule est désactivée pour garder l'historique des sinistres. */
    public void deactivate(Long id) {
        Assurance a = getEntity(id);
        a.setActive(false);
        assuranceRepository.save(a);
    }

    /** Réactiver une formule désactivée. */
    public AssuranceResponse activate(Long id) {
        Assurance a = getEntity(id);
        a.setActive(true);
        return AssuranceResponse.from(assuranceRepository.save(a));
    }

    Assurance getEntity(Long id) {
        return assuranceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Formule d'assurance " + id + " introuvable"));
    }

    private void apply(Assurance a, AssuranceRequest req) {
        a.setNom(req.nom().trim());
        a.setType(req.type());
        a.setDescription(req.description());
        a.setPrixParJour(req.prixParJour());
        a.setFranchise(req.franchise());
        a.setPlafondCouverture(req.plafondCouverture());
    }
}
