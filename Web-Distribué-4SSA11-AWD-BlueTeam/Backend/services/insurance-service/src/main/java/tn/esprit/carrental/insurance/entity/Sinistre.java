package tn.esprit.carrental.insurance.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Sinistre (accident, vol...) déclaré pendant une location.
 * reservationId, vehiculeId et clientId sont de simples identifiants vers les autres
 * microservices (database per service : pas de clé étrangère).
 */
@Entity
@Table(name = "sinistre")
public class Sinistre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long reservationId;

    @Column(nullable = false)
    private Long vehiculeId;

    @Column(nullable = false)
    private Long clientId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assurance_id", nullable = false)
    private Assurance assurance;

    @Column(nullable = false)
    private LocalDate dateSinistre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeSinistre type;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montantEstime;

    /** Ce que paie le client = min(montantEstime, franchise de la formule). */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montantACharge;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutSinistre statut = StatutSinistre.DECLARE;

    @Column(nullable = false, updatable = false)
    private LocalDateTime dateDeclaration;

    public Sinistre() {
    }

    @PrePersist
    void onCreate() {
        if (dateDeclaration == null) {
            dateDeclaration = LocalDateTime.now();
        }
    }

    /** Calcule le montant à la charge du client : le plus petit entre les dégâts et la franchise. */
    public BigDecimal calculerMontantClient() {
        BigDecimal franchise = assurance.getFranchise();
        return montantEstime.min(franchise);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getReservationId() { return reservationId; }
    public void setReservationId(Long reservationId) { this.reservationId = reservationId; }

    public Long getVehiculeId() { return vehiculeId; }
    public void setVehiculeId(Long vehiculeId) { this.vehiculeId = vehiculeId; }

    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }

    public Assurance getAssurance() { return assurance; }
    public void setAssurance(Assurance assurance) { this.assurance = assurance; }

    public LocalDate getDateSinistre() { return dateSinistre; }
    public void setDateSinistre(LocalDate dateSinistre) { this.dateSinistre = dateSinistre; }

    public TypeSinistre getType() { return type; }
    public void setType(TypeSinistre type) { this.type = type; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getMontantEstime() { return montantEstime; }
    public void setMontantEstime(BigDecimal montantEstime) { this.montantEstime = montantEstime; }

    public BigDecimal getMontantACharge() { return montantACharge; }
    public void setMontantACharge(BigDecimal montantACharge) { this.montantACharge = montantACharge; }

    public StatutSinistre getStatut() { return statut; }
    public void setStatut(StatutSinistre statut) { this.statut = statut; }

    public LocalDateTime getDateDeclaration() { return dateDeclaration; }
    public void setDateDeclaration(LocalDateTime dateDeclaration) { this.dateDeclaration = dateDeclaration; }
}
