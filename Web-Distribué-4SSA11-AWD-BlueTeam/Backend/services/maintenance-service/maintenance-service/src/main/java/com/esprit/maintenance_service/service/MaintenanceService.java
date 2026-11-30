package com.esprit.maintenance_service.service;

import com.esprit.maintenance_service.entity.Maintenance;
import com.esprit.maintenance_service.entity.StatutMaintenance;
import com.esprit.maintenance_service.exception.ConflictException;
import com.esprit.maintenance_service.exception.ResourceNotFoundException;
import com.esprit.maintenance_service.repository.MaintenanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MaintenanceService {

    private final MaintenanceRepository maintenanceRepository;
    private final GarageService garageService;

    public List<Maintenance> findAll(StatutMaintenance statut, Long vehiculeId) {
        if (statut != null) {
            return maintenanceRepository.findByStatut(statut);
        }
        if (vehiculeId != null) {
            return maintenanceRepository.findByVehiculeId(vehiculeId);
        }
        return maintenanceRepository.findAll();
    }

    public Maintenance findById(Long id) {
        return maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance " + id + " introuvable"));
    }

    public Maintenance create(Maintenance maintenance) {
        maintenance.setId(null);
        maintenance.setStatut(StatutMaintenance.PLANIFIEE);
        maintenance.setGarage(garageService.findById(maintenance.getGarage().getId()));
        return maintenanceRepository.save(maintenance);
    }

    public Maintenance update(Long id, Maintenance data) {
        Maintenance maintenance = findById(id);
        if (maintenance.getStatut() == StatutMaintenance.TERMINEE) {
            throw new ConflictException("Une maintenance terminée ne peut plus être modifiée");
        }
        maintenance.setVehiculeId(data.getVehiculeId());
        maintenance.setType(data.getType());
        maintenance.setDateDebut(data.getDateDebut());
        maintenance.setDateFin(data.getDateFin());
        maintenance.setCout(data.getCout());
        maintenance.setDescription(data.getDescription());
        maintenance.setGarage(garageService.findById(data.getGarage().getId()));
        return maintenanceRepository.save(maintenance);
    }

    public void delete(Long id) {
        Maintenance maintenance = findById(id);
        if (maintenance.getStatut() != StatutMaintenance.PLANIFIEE) {
            throw new ConflictException("Seule une maintenance PLANIFIEE peut être supprimée");
        }
        maintenanceRepository.delete(maintenance);
    }

    public Maintenance start(Long id) {
        Maintenance maintenance = findById(id);
        if (maintenance.getStatut() != StatutMaintenance.PLANIFIEE) {
            throw new ConflictException("Transition invalide : la maintenance doit être PLANIFIEE");
        }
        maintenance.setStatut(StatutMaintenance.EN_COURS);
        return maintenanceRepository.save(maintenance);
    }

    public Maintenance complete(Long id) {
        Maintenance maintenance = findById(id);
        if (maintenance.getStatut() != StatutMaintenance.EN_COURS) {
            throw new ConflictException("Transition invalide : la maintenance doit être EN_COURS");
        }
        maintenance.setStatut(StatutMaintenance.TERMINEE);
        if (maintenance.getDateFin() == null) {
            maintenance.setDateFin(LocalDate.now());
        }
        return maintenanceRepository.save(maintenance);
    }
}