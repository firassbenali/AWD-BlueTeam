package tn.esprit.userservice.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "clients")
@PrimaryKeyJoinColumn(name = "user_id")
public class Client extends User {

    @Column(name = "numero_permis", nullable = false, unique = true)
    private String numeroPermis;

    @Column(name = "date_expiration_permis", nullable = false)
    private LocalDate dateExpirationPermis;

    @Column(name = "numero_cin", nullable = false, unique = true, length = 8)
    private String numeroCIN;

    /** Le permis est valide à une date donnée (utilisé par Reservation Service). */
    public boolean isPermisValide(LocalDate date) {
        return dateExpirationPermis != null && !dateExpirationPermis.isBefore(date);
    }

    public String getNumeroPermis() { return numeroPermis; }
    public void setNumeroPermis(String numeroPermis) { this.numeroPermis = numeroPermis; }

    public LocalDate getDateExpirationPermis() { return dateExpirationPermis; }
    public void setDateExpirationPermis(LocalDate dateExpirationPermis) { this.dateExpirationPermis = dateExpirationPermis; }

    public String getNumeroCIN() { return numeroCIN; }
    public void setNumeroCIN(String numeroCIN) { this.numeroCIN = numeroCIN; }
}
