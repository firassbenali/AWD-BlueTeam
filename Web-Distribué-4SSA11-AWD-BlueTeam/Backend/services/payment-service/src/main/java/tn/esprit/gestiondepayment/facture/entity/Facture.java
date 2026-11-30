package tn.esprit.gestiondepayment.facture.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;
import java.time.LocalDate;

/** reservationId is a plain Long (the reservation is in another service/database). */
@Document(collection = "factures")
public class Facture {

    @Id
    private String id;

    @Indexed(unique = true)
    private String numero;

    @Indexed
    private Long reservationId;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal montantHT;

    /** VAT rate in percent, e.g. 19 for 19 %. */
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal tauxTVA;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal montantTVA;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal montantTTC;

    private StatutFacture statut;

    private LocalDate dateEmission;

    public Facture() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public Long getReservationId() { return reservationId; }
    public void setReservationId(Long reservationId) { this.reservationId = reservationId; }

    public BigDecimal getMontantHT() { return montantHT; }
    public void setMontantHT(BigDecimal montantHT) { this.montantHT = montantHT; }

    public BigDecimal getTauxTVA() { return tauxTVA; }
    public void setTauxTVA(BigDecimal tauxTVA) { this.tauxTVA = tauxTVA; }

    public BigDecimal getMontantTVA() { return montantTVA; }
    public void setMontantTVA(BigDecimal montantTVA) { this.montantTVA = montantTVA; }

    public BigDecimal getMontantTTC() { return montantTTC; }
    public void setMontantTTC(BigDecimal montantTTC) { this.montantTTC = montantTTC; }

    public StatutFacture getStatut() { return statut; }
    public void setStatut(StatutFacture statut) { this.statut = statut; }

    public LocalDate getDateEmission() { return dateEmission; }
    public void setDateEmission(LocalDate dateEmission) { this.dateEmission = dateEmission; }
}
