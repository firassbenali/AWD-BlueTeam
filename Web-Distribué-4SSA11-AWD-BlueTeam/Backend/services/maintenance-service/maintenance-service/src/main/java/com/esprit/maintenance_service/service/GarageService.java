package com.esprit.maintenance_service.service;

import com.esprit.maintenance_service.entity.Garage;
import com.esprit.maintenance_service.exception.ConflictException;
import com.esprit.maintenance_service.exception.ResourceNotFoundException;
import com.esprit.maintenance_service.repository.GarageRepository;
import com.esprit.maintenance_service.repository.MaintenanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GarageService {

    private final GarageRepository garageRepository;
    private final MaintenanceRepository maintenanceRepository;

    public List<Garage> findAll(String specialite) {
        if (specialite != null && !specialite.isBlank()) {
            return garageRepository.findBySpecialiteContainingIgnoreCase(specialite);
        }
        return garageRepository.findAll();
    }

    public Garage findById(Long id) {
        return garageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Garage " + id + " introuvable"));
    }

    public Garage create(Garage garage) {
        garage.setId(null);
        return garageRepository.save(garage);
    }

    public Garage update(Long id, Garage data) {
        Garage garage = findById(id);
        garage.setNom(data.getNom());
        garage.setAdresse(data.getAdresse());
        garage.setTelephone(data.getTelephone());
        garage.setSpecialite(data.getSpecialite());
        return garageRepository.save(garage);
    }

    public void delete(Long id) {
        findById(id);
        if (maintenanceRepository.existsByGarageId(id)) {
            throw new ConflictException("Ce garage a encore des maintenances");
        }
        garageRepository.deleteById(id);
    }
}