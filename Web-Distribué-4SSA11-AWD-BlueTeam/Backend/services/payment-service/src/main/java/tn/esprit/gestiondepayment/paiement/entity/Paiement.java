package tn.esprit.gestiondepayment.paiement.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * reservationId is a plain Long: the reservation lives in another service/database,
 * so there is no foreign key.
 */
@Document(collection = "paiements")
public class Paiement {

    @Id
    private String id;

    @Indexed(unique = true)
    private String reference;

    @Indexed
    private Long reservationId;

    /** Stored as Decimal128 so no precision is lost. */
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal montant;

    private ModePaiement mode;

    private StatutPaiement statut;

    private LocalDateTime datePaiement;

    public Paiement() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    public Long getReservationId() { return reservationId; }
    public void setReservationId(Long reservationId) { this.reservationId = reservationId; }

    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }

    public ModePaiement getMode() { return mode; }
    public void setMode(ModePaiement mode) { this.mode = mode; }

    public StatutPaiement getStatut() { return statut; }
    public void setStatut(StatutPaiement statut) { this.statut = statut; }

    public LocalDateTime getDatePaiement() { return datePaiement; }
    public void setDatePaiement(LocalDateTime datePaiement) { this.datePaiement = datePaiement; }
}
