package tn.esprit.reservationservice.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Contrat de location associé à une réservation (association 1 à 0..1).
 */
@Entity
@Table(name = "rental_contracts")
public class RentalContract {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reservation_id", nullable = false, unique = true)
    private Long reservationId;

    @Column(length = 2000)
    private String terms;

    private LocalDateTime signedAt;

    @Column(nullable = false)
    private Integer kilometrageDepart;

    @Column(nullable = false, length = 500)
    private String etatDepart;

    private Integer kilometrageRetour;

    @Column(length = 500)
    private String etatRetour;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.signedAt == null) {
            this.signedAt = now;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getReservationId() { return reservationId; }
    public void setReservationId(Long reservationId) { this.reservationId = reservationId; }

    public String getTerms() { return terms; }
    public void setTerms(String terms) { this.terms = terms; }

    public LocalDateTime getSignedAt() { return signedAt; }
    public void setSignedAt(LocalDateTime signedAt) { this.signedAt = signedAt; }

    public Integer getKilometrageDepart() { return kilometrageDepart; }
    public void setKilometrageDepart(Integer kilometrageDepart) { this.kilometrageDepart = kilometrageDepart; }

    public String getEtatDepart() { return etatDepart; }
    public void setEtatDepart(String etatDepart) { this.etatDepart = etatDepart; }

    public Integer getKilometrageRetour() { return kilometrageRetour; }
    public void setKilometrageRetour(Integer kilometrageRetour) { this.kilometrageRetour = kilometrageRetour; }

    public String getEtatRetour() { return etatRetour; }
    public void setEtatRetour(String etatRetour) { this.etatRetour = etatRetour; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
