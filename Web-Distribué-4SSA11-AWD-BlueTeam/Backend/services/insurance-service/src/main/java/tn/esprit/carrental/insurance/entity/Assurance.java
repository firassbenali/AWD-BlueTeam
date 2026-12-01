package tn.esprit.carrental.insurance.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Formule d'assurance choisie par le client lors de la réservation.
 */
@Entity
@Table(name = "assurance")
public class Assurance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nom;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeCouverture type;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prixParJour;

    /** Montant maximum restant à la charge du client en cas de sinistre. */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal franchise;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal plafondCouverture;

    /** Une formule n'est jamais supprimée physiquement : on la désactive. */
    @Column(nullable = false)
    private boolean active = true;

    @OneToMany(mappedBy = "assurance")
    private List<Sinistre> sinistres = new ArrayList<>();

    public Assurance() {
    }

    /** Prix de l'assurance pour une location de nbJours jours. */
    public BigDecimal calculerPrix(int nbJours) {
        return prixParJour.multiply(BigDecimal.valueOf(nbJours));
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public TypeCouverture getType() { return type; }
    public void setType(TypeCouverture type) { this.type = type; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrixParJour() { return prixParJour; }
    public void setPrixParJour(BigDecimal prixParJour) { this.prixParJour = prixParJour; }

    public BigDecimal getFranchise() { return franchise; }
    public void setFranchise(BigDecimal franchise) { this.franchise = franchise; }

    public BigDecimal getPlafondCouverture() { return plafondCouverture; }
    public void setPlafondCouverture(BigDecimal plafondCouverture) { this.plafondCouverture = plafondCouverture; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public List<Sinistre> getSinistres() { return sinistres; }
    public void setSinistres(List<Sinistre> sinistres) { this.sinistres = sinistres; }
}
