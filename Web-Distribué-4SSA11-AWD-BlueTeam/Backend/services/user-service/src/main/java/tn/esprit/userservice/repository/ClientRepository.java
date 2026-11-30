package tn.esprit.userservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.userservice.entity.Client;

public interface ClientRepository extends JpaRepository<Client, Long> {

    boolean existsByNumeroCIN(String numeroCIN);

    boolean existsByNumeroPermis(String numeroPermis);

    boolean existsByNumeroCINAndIdNot(String numeroCIN, Long id);

    boolean existsByNumeroPermisAndIdNot(String numeroPermis, Long id);
}
