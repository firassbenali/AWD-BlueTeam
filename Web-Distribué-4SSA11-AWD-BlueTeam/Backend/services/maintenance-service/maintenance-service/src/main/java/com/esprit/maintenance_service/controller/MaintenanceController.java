package com.esprit.maintenance_service.controller;

import com.esprit.maintenance_service.entity.Maintenance;
import com.esprit.maintenance_service.entity.StatutMaintenance;
import com.esprit.maintenance_service.service.MaintenanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/maintenances")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class MaintenanceController {

    private final MaintenanceService maintenanceService;

    @GetMapping
    public List<Maintenance> getAll(@RequestParam(required = false) StatutMaintenance statut,
                                    @RequestParam(required = false) Long vehiculeId) {
        return maintenanceService.findAll(statut, vehiculeId);
    }

    @GetMapping("/{id}")
    public Maintenance getOne(@PathVariable Long id) {
        return maintenanceService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Maintenance create(@Valid @RequestBody Maintenance maintenance) {
        return maintenanceService.create(maintenance);
    }

    @PutMapping("/{id}")
    public Maintenance update(@PathVariable Long id, @Valid @RequestBody Maintenance maintenance) {
        return maintenanceService.update(id, maintenance);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        maintenanceService.delete(id);
    }

    @PatchMapping("/{id}/start")
    public Maintenance start(@PathVariable Long id) {
        return maintenanceService.start(id);
    }

    @PatchMapping("/{id}/complete")
    public Maintenance complete(@PathVariable Long id) {
        return maintenanceService.complete(id);
    }
}