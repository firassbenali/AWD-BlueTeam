package com.esprit.maintenance_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Maintenance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Le véhicule est obligatoire")
    private Long vehiculeId;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "Le type est obligatoire")
    private TypeMaintenance type;

    private LocalDate dateDebut;
    private LocalDate dateFin;

    @PositiveOrZero(message = "Le coût doit être positif")
    private double cout;

    private String description;

    @Enumerated(EnumType.STRING)
    private StatutMaintenance statut = StatutMaintenance.PLANIFIEE;

    @ManyToOne(optional = false)
    @JoinColumn(name = "garage_id")
    private Garage garage;
}