package tn.esprit.reservationservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import tn.esprit.reservationservice.dto.PermisValiditeResponse;

import java.time.LocalDate;

@FeignClient(name = "user-service", configuration = TokenRelayConfig.class)
public interface UserClient {

    @GetMapping("/api/users/{id}/permis-validite")
    PermisValiditeResponse verifierPermis(
            @PathVariable("id") Long id,
            @RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    );
}
