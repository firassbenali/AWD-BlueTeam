package com.esprit.maintenance_service.repository;

import com.esprit.maintenance_service.entity.Garage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GarageRepository extends JpaRepository<Garage, Long> {

    List<Garage> findBySpecialiteContainingIgnoreCase(String specialite);
}