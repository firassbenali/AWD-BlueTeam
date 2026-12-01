package tn.esprit.reservationservice.mapper;

import tn.esprit.reservationservice.dto.RentalContractRequest;
import tn.esprit.reservationservice.dto.RentalContractResponse;
import tn.esprit.reservationservice.dto.ReservationRequest;
import tn.esprit.reservationservice.dto.ReservationResponse;
import tn.esprit.reservationservice.entity.RentalContract;
import tn.esprit.reservationservice.entity.Reservation;

import java.math.BigDecimal;

public final class ReservationMapper {

    private ReservationMapper() {
    }

    public static Reservation toEntity(ReservationRequest request, BigDecimal computedMontant) {
        Reservation reservation = new Reservation();
        reservation.setClientId(request.clientId());
        reservation.setVehicleId(request.vehicleId());
        reservation.setDateDebut(request.dateDebut());
        reservation.setDateFin(request.dateFin());
        reservation.setAgenceDepartId(request.agenceDepartId());
        reservation.setAgenceRetourId(request.agenceRetourId());
        reservation.setAssuranceId(request.assuranceId());
        reservation.setMontant(computedMontant);
        return reservation;
    }

    public static ReservationResponse toResponse(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getClientId(),
                reservation.getVehicleId(),
                reservation.getDateDebut(),
                reservation.getDateFin(),
                reservation.getAgenceDepartId(),
                reservation.getAgenceRetourId(),
                reservation.getMontant(),
                reservation.getStatut(),
                reservation.getAssuranceId(),
                reservation.isPaye(),
                reservation.getCreatedAt(),
                reservation.getUpdatedAt()
        );
    }

    public static RentalContract toContractEntity(RentalContractRequest request) {
        RentalContract contract = new RentalContract();
        contract.setReservationId(request.reservationId());
        contract.setTerms(request.terms());
        contract.setSignedAt(request.signedAt());
        contract.setKilometrageDepart(request.kilometrageDepart());
        contract.setEtatDepart(request.etatDepart());
        return contract;
    }

    public static RentalContractResponse toContractResponse(RentalContract contract) {
        return new RentalContractResponse(
                contract.getId(),
                contract.getReservationId(),
                contract.getTerms(),
                contract.getSignedAt(),
                contract.getKilometrageDepart(),
                contract.getEtatDepart(),
                contract.getKilometrageRetour(),
                contract.getEtatRetour(),
                contract.getCreatedAt(),
                contract.getUpdatedAt()
        );
    }
}
