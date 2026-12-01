package com.esprit.maintenance_service.controller;

import com.esprit.maintenance_service.entity.Garage;
import com.esprit.maintenance_service.service.GarageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/garages")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class GarageController {

    private final GarageService garageService;

    @GetMapping
    public List<Garage> getAll(@RequestParam(required = false) String specialite) {
        return garageService.findAll(specialite);
    }

    @GetMapping("/{id}")
    public Garage getOne(@PathVariable Long id) {
        return garageService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Garage create(@Valid @RequestBody Garage garage) {
        return garageService.create(garage);
    }

    @PutMapping("/{id}")
    public Garage update(@PathVariable Long id, @Valid @RequestBody Garage garage) {
        return garageService.update(id, garage);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        garageService.delete(id);
    }
}