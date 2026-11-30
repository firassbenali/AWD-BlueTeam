package tn.esprit.gestiondepayment.caution.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** reservationId is a plain Long (the reservation is in another service/database). */
@Document(collection = "cautions")
public class Caution {

    @Id
    private String id;

    @Indexed
    private Long reservationId;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal montant;

    /** Part of the deposit kept after a claim (0 when nothing is kept). */
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal montantRetenu;

    private StatutCaution statut;

    private LocalDateTime dateBlocage;

    private LocalDateTime dateRestitution;

    public Caution() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Long getReservationId() { return reservationId; }
    public void setReservationId(Long reservationId) { this.reservationId = reservationId; }

    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }

    public BigDecimal getMontantRetenu() { return montantRetenu; }
    public void setMontantRetenu(BigDecimal montantRetenu) { this.montantRetenu = montantRetenu; }

    public StatutCaution getStatut() { return statut; }
    public void setStatut(StatutCaution statut) { this.statut = statut; }

    public LocalDateTime getDateBlocage() { return dateBlocage; }
    public void setDateBlocage(LocalDateTime dateBlocage) { this.dateBlocage = dateBlocage; }

    public LocalDateTime getDateRestitution() { return dateRestitution; }
    public void setDateRestitution(LocalDateTime dateRestitution) { this.dateRestitution = dateRestitution; }
}
