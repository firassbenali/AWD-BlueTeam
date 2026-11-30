package tn.esprit.reservationservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.reservationservice.entity.Reservation;
import tn.esprit.reservationservice.entity.ReservationStatus;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByClientId(Long clientId);

    List<Reservation> findByVehicleId(Long vehicleId);

    List<Reservation> findByStatut(ReservationStatus statut);

    @Query("""
            SELECT COUNT(r) > 0 FROM Reservation r
            WHERE r.vehicleId = :vehicleId
              AND r.statut IN :activeStatuses
              AND r.dateDebut <= :dateFin
              AND r.dateFin >= :dateDebut
            """)
    boolean existsOverlappingReservation(
            @Param("vehicleId") Long vehicleId,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin,
            @Param("activeStatuses") Collection<ReservationStatus> activeStatuses
    );
}
