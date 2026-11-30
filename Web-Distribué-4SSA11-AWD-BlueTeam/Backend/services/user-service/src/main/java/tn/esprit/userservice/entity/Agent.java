package tn.esprit.userservice.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "agents")
@PrimaryKeyJoinColumn(name = "user_id")
public class Agent extends User {

    /** Simple identifiant de l'agence (pas de clé étrangère : database per service). */
    @Column(name = "agence_id", nullable = false)
    private Long agenceId;

    @Column(nullable = false, unique = true)
    private String matricule;

    public Long getAgenceId() { return agenceId; }
    public void setAgenceId(Long agenceId) { this.agenceId = agenceId; }

    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
}
