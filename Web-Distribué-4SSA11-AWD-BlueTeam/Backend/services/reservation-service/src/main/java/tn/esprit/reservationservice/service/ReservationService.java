package tn.esprit.reservationservice.service;

import feign.FeignException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.reservationservice.client.UserClient;
import tn.esprit.reservationservice.client.VehicleClient;
import tn.esprit.reservationservice.common.exception.BadRequestException;
import tn.esprit.reservationservice.common.exception.ConflictException;
import tn.esprit.reservationservice.common.exception.ResourceNotFoundException;
import tn.esprit.reservationservice.dto.*;
import tn.esprit.reservationservice.entity.RentalContract;
import tn.esprit.reservationservice.entity.Reservation;
import tn.esprit.reservationservice.entity.ReservationStatus;
import tn.esprit.reservationservice.event.ReservationEventPublisher;
import tn.esprit.reservationservice.mapper.ReservationMapper;
import tn.esprit.reservationservice.repository.RentalContractRepository;
import tn.esprit.reservationservice.repository.ReservationRepository;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class ReservationService {

    private static final Set<ReservationStatus> ACTIVE_STATUSES = Set.of(
            ReservationStatus.EN_ATTENTE,
            ReservationStatus.CONFIRMEE,
            ReservationStatus.EN_COURS
    );

    private final ReservationRepository reservationRepository;
    private final RentalContractRepository contractRepository;
    private final UserClient userClient;
    private final VehicleClient vehicleClient;
    private final ReservationEventPublisher eventPublisher;
    private final boolean verifyExternal;

    public ReservationService(
            ReservationRepository reservationRepository,
            RentalContractRepository contractRepository,
            UserClient userClient,
            VehicleClient vehicleClient,
            ReservationEventPublisher eventPublisher,
            @Value("${app.feign.verify-external:true}") boolean verifyExternal) {
        this.reservationRepository = reservationRepository;
        this.contractRepository = contractRepository;
        this.userClient = userClient;
        this.vehicleClient = vehicleClient;
        this.eventPublisher = eventPublisher;
        this.verifyExternal = verifyExternal;
    }

    public ReservationResponse create(ReservationRequest request) {
        if (request.dateFin().isBefore(request.dateDebut())) {
            throw new BadRequestException("dateFin doit être postérieure ou égale à dateDebut");
        }

        boolean overlap = reservationRepository.existsOverlappingReservation(
                request.vehicleId(), request.dateDebut(), request.dateFin(), ACTIVE_STATUSES);
        if (overlap) {
            throw new ConflictException("Le véhicule " + request.vehicleId() + " est déjà réservé sur cette période");
        }

        BigDecimal montant = request.montant();
        if (verifyExternal) {
            verifyClientLicense(request);
            montant = verifyVehicleAndComputeAmount(request, montant);
        }

        if (montant == null) {
            throw new BadRequestException("montant est obligatoire lorsque le calcul automatique via Vehicle Service est désactivé");
        }

        Reservation saved = reservationRepository.save(ReservationMapper.toEntity(request, montant));
        eventPublisher.publishCreated(saved);
        return ReservationMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ReservationResponse getById(Long id) {
        return ReservationMapper.toResponse(findReservation(id));
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getAll(Long clientId, Long vehicleId, ReservationStatus statut) {
        List<Reservation> results;
        if (clientId != null) {
            results = reservationRepository.findByClientId(clientId);
        } else if (vehicleId != null) {
            results = reservationRepository.findByVehicleId(vehicleId);
        } else if (statut != null) {
            results = reservationRepository.findByStatut(statut);
        } else {
            results = reservationRepository.findAll();
        }
        return results.stream().map(ReservationMapper::toResponse).toList();
    }

    public ReservationResponse confirm(Long id) {
        Reservation reservation = findReservation(id);
        if (reservation.getStatut() != ReservationStatus.EN_ATTENTE) {
            throw new ConflictException("Seule une réservation EN_ATTENTE peut être confirmée (statut actuel : " + reservation.getStatut() + ")");
        }
        reservation.setStatut(ReservationStatus.CONFIRMEE);
        Reservation saved = reservationRepository.save(reservation);
        eventPublisher.publishConfirmed(saved);
        return ReservationMapper.toResponse(saved);
    }

    public ReservationResponse cancel(Long id) {
        Reservation reservation = findReservation(id);
        if (reservation.getStatut() == ReservationStatus.TERMINEE || reservation.getStatut() == ReservationStatus.ANNULEE) {
            throw new ConflictException("Impossible d'annuler une réservation au statut " + reservation.getStatut());
        }
        reservation.setStatut(ReservationStatus.ANNULEE);
        Reservation saved = reservationRepository.save(reservation);
        eventPublisher.publishCancelled(saved);
        return ReservationMapper.toResponse(saved);
    }

    public ReservationResponse complete(Long id) {
        Reservation reservation = findReservation(id);
        if (reservation.getStatut() != ReservationStatus.EN_COURS && reservation.getStatut() != ReservationStatus.CONFIRMEE) {
            throw new ConflictException("Impossible de terminer une réservation au statut " + reservation.getStatut());
        }
        reservation.setStatut(ReservationStatus.TERMINEE);
        Reservation saved = reservationRepository.save(reservation);
        eventPublisher.publishCompleted(saved);
        return ReservationMapper.toResponse(saved);
    }

    public ReservationResponse markAsPaid(Long id) {
        Reservation reservation = findReservation(id);
        reservation.setPaye(true);
        if (reservation.getStatut() == ReservationStatus.EN_ATTENTE) {
            reservation.setStatut(ReservationStatus.CONFIRMEE);
        }
        Reservation saved = reservationRepository.save(reservation);
        eventPublisher.publishConfirmed(saved);
        return ReservationMapper.toResponse(saved);
    }

    public RentalContractResponse createContract(RentalContractRequest request) {
        Reservation reservation = findReservation(request.reservationId());
        if (reservation.getStatut() != ReservationStatus.CONFIRMEE && reservation.getStatut() != ReservationStatus.EN_ATTENTE) {
            throw new ConflictException("Un contrat ne peut être créé que pour une réservation EN_ATTENTE ou CONFIRMEE");
        }
        if (contractRepository.existsByReservationId(request.reservationId())) {
            throw new ConflictException("Un contrat existe déjà pour la réservation " + request.reservationId());
        }

        RentalContract contract = ReservationMapper.toContractEntity(request);
        RentalContract savedContract = contractRepository.save(contract);

        reservation.setStatut(ReservationStatus.EN_COURS);
        reservationRepository.save(reservation);

        return ReservationMapper.toContractResponse(savedContract);
    }

    @Transactional(readOnly = true)
    public RentalContractResponse getContractById(Long id) {
        RentalContract contract = contractRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat introuvable : " + id));
        return ReservationMapper.toContractResponse(contract);
    }

    @Transactional(readOnly = true)
    public RentalContractResponse getContractByReservationId(Long reservationId) {
        RentalContract contract = contractRepository.findByReservationId(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Aucun contrat trouvé pour la réservation : " + reservationId));
        return ReservationMapper.toContractResponse(contract);
    }

    public RentalContractResponse recordReturn(Long contractId, RentalContractReturnRequest request) {
        RentalContract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat introuvable : " + contractId));

        if (request.kilometrageRetour() < contract.getKilometrageDepart()) {
            throw new BadRequestException("kilometrageRetour ne peut pas être inférieur à kilometrageDepart (" + contract.getKilometrageDepart() + ")");
        }

        contract.setKilometrageRetour(request.kilometrageRetour());
        contract.setEtatRetour(request.etatRetour());
        RentalContract savedContract = contractRepository.save(contract);

        Reservation reservation = findReservation(contract.getReservationId());
        reservation.setStatut(ReservationStatus.TERMINEE);
        Reservation savedReservation = reservationRepository.save(reservation);
        eventPublisher.publishCompleted(savedReservation);

        return ReservationMapper.toContractResponse(savedContract);
    }

    private Reservation findReservation(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable : " + id));
    }

    private void verifyClientLicense(ReservationRequest request) {
        try {
            PermisValiditeResponse permis = userClient.verifierPermis(request.clientId(), request.dateFin());
            if (permis == null || !permis.valide()) {
                throw new BadRequestException("Le permis de conduire du client " + request.clientId() + " est invalide ou expiré à la date de fin");
            }
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Client introuvable dans User Service : " + request.clientId());
        } catch (FeignException.BadRequest e) {
            throw new BadRequestException("L'utilisateur " + request.clientId() + " n'est pas un client valide");
        }
    }

    private BigDecimal verifyVehicleAndComputeAmount(ReservationRequest request, BigDecimal providedMontant) {
        try {
            AvailabilityResponse availability = vehicleClient.getAvailability(request.vehicleId());
            if (availability == null || !availability.available()) {
                throw new ConflictException("Le véhicule " + request.vehicleId() + " n'est pas disponible");
            }
            if (providedMontant != null) {
                return providedMontant;
            }
            VehicleResponse vehicle = vehicleClient.getVehicleById(request.vehicleId());
            long days = Math.max(1, ChronoUnit.DAYS.between(request.dateDebut(), request.dateFin()) + 1);
            return vehicle.dailyRate().multiply(BigDecimal.valueOf(days));
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Véhicule introuvable dans Vehicle Service : " + request.vehicleId());
        }
    }
}
