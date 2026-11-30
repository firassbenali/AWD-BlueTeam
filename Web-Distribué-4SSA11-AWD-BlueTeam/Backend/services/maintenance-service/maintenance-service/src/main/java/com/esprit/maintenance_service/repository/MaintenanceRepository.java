package com.esprit.maintenance_service.repository;

import com.esprit.maintenance_service.entity.Maintenance;
import com.esprit.maintenance_service.entity.StatutMaintenance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaintenanceRepository extends JpaRepository<Maintenance, Long> {

    List<Maintenance> findByStatut(StatutMaintenance statut);

    List<Maintenance> findByVehiculeId(Long vehiculeId);

    List<Maintenance> findByGarageId(Long garageId);

    boolean existsByGarageId(Long garageId);
}