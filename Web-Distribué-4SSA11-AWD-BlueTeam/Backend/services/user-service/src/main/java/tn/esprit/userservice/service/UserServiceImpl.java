package tn.esprit.userservice.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.userservice.dto.PermisValiditeResponse;
import tn.esprit.userservice.dto.RegisterRequest;
import tn.esprit.userservice.dto.UpdateUserRequest;
import tn.esprit.userservice.dto.UserResponse;
import tn.esprit.userservice.entity.Agent;
import tn.esprit.userservice.entity.Client;
import tn.esprit.userservice.entity.Role;
import tn.esprit.userservice.entity.User;
import tn.esprit.userservice.event.UtilisateurInscritEvent;
import tn.esprit.userservice.exception.DuplicateResourceException;
import tn.esprit.userservice.exception.InvalidRequestException;
import tn.esprit.userservice.exception.ResourceNotFoundException;
import tn.esprit.userservice.mapper.UserMapper;
import tn.esprit.userservice.repository.AgentRepository;
import tn.esprit.userservice.repository.ClientRepository;
import tn.esprit.userservice.repository.UserRepository;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class UserServiceImpl implements IUserService {

    private final UserRepository userRepository;
    private final ClientRepository clientRepository;
    private final AgentRepository agentRepository;
    private final UserMapper mapper;
    private final ApplicationEventPublisher eventPublisher;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository,
                           ClientRepository clientRepository,
                           AgentRepository agentRepository,
                           UserMapper mapper,
                           ApplicationEventPublisher eventPublisher,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.clientRepository = clientRepository;
        this.agentRepository = agentRepository;
        this.mapper = mapper;
        this.eventPublisher = eventPublisher;
        this.passwordEncoder = passwordEncoder;
    }

    // ------------------------------------------------------------------ inscription

    @Override
    public UserResponse register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("L'email " + email + " est déjà utilisé.");
        }

        Role role = req.role() != null ? req.role() : Role.CLIENT;

        User user = switch (role) {
            case CLIENT -> buildClient(req);
            case AGENT -> buildAgent(req);
            case ADMIN -> new User();
        };

        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(req.password()));   // BCrypt, jamais en clair
        user.setNom(req.nom().trim());
        user.setPrenom(req.prenom().trim());
        user.setTelephone(req.telephone());
        user.setRole(role);
        user.setAdresse(mapper.toEntity(req.adresse()));

        User saved = userRepository.save(user);

        // Publié vers RabbitMQ seulement après le commit (voir UserEventPublisher)
        eventPublisher.publishEvent(UtilisateurInscritEvent.of(
                saved.getId(), saved.getEmail(), saved.getNom(), saved.getPrenom(), role.name()));

        return mapper.toResponse(saved);
    }

    private Client buildClient(RegisterRequest req) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (isBlank(req.numeroPermis())) errors.put("numeroPermis", "Obligatoire pour un client");
        if (req.dateExpirationPermis() == null) errors.put("dateExpirationPermis", "Obligatoire pour un client");
        else if (req.dateExpirationPermis().isBefore(LocalDate.now()))
            errors.put("dateExpirationPermis", "Le permis est déjà expiré");
        if (isBlank(req.numeroCIN())) errors.put("numeroCIN", "Obligatoire pour un client");
        if (!errors.isEmpty()) {
            throw new InvalidRequestException("Informations client incomplètes ou invalides.", errors);
        }

        if (clientRepository.existsByNumeroCIN(req.numeroCIN())) {
            throw new DuplicateResourceException("Le numéro CIN " + req.numeroCIN() + " est déjà utilisé.");
        }
        if (clientRepository.existsByNumeroPermis(req.numeroPermis().trim())) {
            throw new DuplicateResourceException("Le numéro de permis " + req.numeroPermis() + " est déjà utilisé.");
        }

        Client client = new Client();
        client.setNumeroPermis(req.numeroPermis().trim());
        client.setDateExpirationPermis(req.dateExpirationPermis());
        client.setNumeroCIN(req.numeroCIN());
        return client;
    }

    private Agent buildAgent(RegisterRequest req) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (req.agenceId() == null) errors.put("agenceId", "Obligatoire pour un agent");
        if (isBlank(req.matricule())) errors.put("matricule", "Obligatoire pour un agent");
        if (!errors.isEmpty()) {
            throw new InvalidRequestException("Informations agent incomplètes.", errors);
        }

        if (agentRepository.existsByMatricule(req.matricule().trim())) {
            throw new DuplicateResourceException("Le matricule " + req.matricule() + " est déjà utilisé.");
        }

        Agent agent = new Agent();
        agent.setAgenceId(req.agenceId());
        agent.setMatricule(req.matricule().trim());
        return agent;
    }

    // ------------------------------------------------------------------ consultation

    @Override
    @Transactional(readOnly = true)
    public UserResponse getById(Long id) {
        return mapper.toResponse(findUser(id));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getByEmail(String email) {
        return userRepository.findByEmail(email.trim().toLowerCase())
                .map(mapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Aucun profil pour " + email));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAll(Role role) {
        List<User> users = (role == null) ? userRepository.findAll() : userRepository.findByRole(role);
        return users.stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PermisValiditeResponse verifierPermis(Long clientId, LocalDate date) {
        User user = findUser(clientId);
        if (!(user instanceof Client client)) {
            throw new InvalidRequestException("L'utilisateur " + clientId + " n'est pas un client.");
        }
        LocalDate dateVerifiee = (date != null) ? date : LocalDate.now();
        return new PermisValiditeResponse(
                client.getId(),
                client.getNumeroPermis(),
                client.getDateExpirationPermis(),
                dateVerifiee,
                client.isPermisValide(dateVerifiee));
    }

    // ------------------------------------------------------------------ modification

    @Override
    public UserResponse update(Long id, UpdateUserRequest req) {
        User user = findUser(id);

        user.setNom(req.nom().trim());
        user.setPrenom(req.prenom().trim());
        user.setTelephone(req.telephone());
        mapper.updateAdresse(user, req.adresse());

        if (user instanceof Client client) {
            updateClientFields(client, req);
        } else if (user instanceof Agent agent) {
            updateAgentFields(agent, req);
        }

        return mapper.toResponse(userRepository.save(user));
    }

    private void updateClientFields(Client client, UpdateUserRequest req) {
        if (!isBlank(req.numeroCIN()) && !req.numeroCIN().equals(client.getNumeroCIN())) {
            if (clientRepository.existsByNumeroCINAndIdNot(req.numeroCIN(), client.getId())) {
                throw new DuplicateResourceException("Le numéro CIN " + req.numeroCIN() + " est déjà utilisé.");
            }
            client.setNumeroCIN(req.numeroCIN());
        }
        if (!isBlank(req.numeroPermis()) && !req.numeroPermis().trim().equals(client.getNumeroPermis())) {
            if (clientRepository.existsByNumeroPermisAndIdNot(req.numeroPermis().trim(), client.getId())) {
                throw new DuplicateResourceException("Le numéro de permis " + req.numeroPermis() + " est déjà utilisé.");
            }
            client.setNumeroPermis(req.numeroPermis().trim());
        }
        if (req.dateExpirationPermis() != null) {
            client.setDateExpirationPermis(req.dateExpirationPermis());
        }
    }

    private void updateAgentFields(Agent agent, UpdateUserRequest req) {
        if (!isBlank(req.matricule()) && !req.matricule().trim().equals(agent.getMatricule())) {
            if (agentRepository.existsByMatriculeAndIdNot(req.matricule().trim(), agent.getId())) {
                throw new DuplicateResourceException("Le matricule " + req.matricule() + " est déjà utilisé.");
            }
            agent.setMatricule(req.matricule().trim());
        }
        if (req.agenceId() != null) {
            agent.setAgenceId(req.agenceId());
        }
    }

    // ------------------------------------------------------------------ utilitaires

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur " + id + " introuvable."));
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
