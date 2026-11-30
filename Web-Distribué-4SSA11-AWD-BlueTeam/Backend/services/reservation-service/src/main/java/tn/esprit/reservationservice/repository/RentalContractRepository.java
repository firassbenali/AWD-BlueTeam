package tn.esprit.reservationservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.reservationservice.entity.RentalContract;

import java.util.Optional;

public interface RentalContractRepository extends JpaRepository<RentalContract, Long> {

    Optional<RentalContract> findByReservationId(Long reservationId);

    boolean existsByReservationId(Long reservationId);
}
