package tn.esprit.userservice.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.userservice.dto.AdresseDto;
import tn.esprit.userservice.dto.UserResponse;
import tn.esprit.userservice.entity.Adresse;
import tn.esprit.userservice.entity.Agent;
import tn.esprit.userservice.entity.Client;
import tn.esprit.userservice.entity.User;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        String numeroPermis = null;
        java.time.LocalDate dateExpirationPermis = null;
        String numeroCIN = null;
        Long agenceId = null;
        String matricule = null;

        if (user instanceof Client client) {
            numeroPermis = client.getNumeroPermis();
            dateExpirationPermis = client.getDateExpirationPermis();
            numeroCIN = client.getNumeroCIN();
        } else if (user instanceof Agent agent) {
            agenceId = agent.getAgenceId();
            matricule = agent.getMatricule();
        }

        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getNom(),
                user.getPrenom(),
                user.getTelephone(),
                user.getRole(),
                user.getCreatedAt(),
                toDto(user.getAdresse()),
                numeroPermis,
                dateExpirationPermis,
                numeroCIN,
                agenceId,
                matricule
        );
    }

    public AdresseDto toDto(Adresse adresse) {
        if (adresse == null) {
            return null;
        }
        return new AdresseDto(adresse.getRue(), adresse.getVille(), adresse.getCodePostal(), adresse.getPays());
    }

    public Adresse toEntity(AdresseDto dto) {
        if (dto == null) {
            return null;
        }
        return new Adresse(dto.rue(), dto.ville(), dto.codePostal(), dto.pays());
    }

    /** Met à jour l'adresse existante (garde le même id) ou en crée une nouvelle. */
    public void updateAdresse(User user, AdresseDto dto) {
        if (dto == null) {
            user.setAdresse(null); // orphanRemoval supprime l'ancienne ligne
            return;
        }
        Adresse adresse = user.getAdresse();
        if (adresse == null) {
            user.setAdresse(toEntity(dto));
        } else {
            adresse.setRue(dto.rue());
            adresse.setVille(dto.ville());
            adresse.setCodePostal(dto.codePostal());
            adresse.setPays(dto.pays());
        }
    }
}
