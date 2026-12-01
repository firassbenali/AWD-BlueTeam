package tn.esprit.reservationservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import tn.esprit.reservationservice.dto.AvailabilityResponse;
import tn.esprit.reservationservice.dto.VehicleResponse;

@FeignClient(name = "vehicle-service")
public interface VehicleClient {

    @GetMapping("/api/vehicles/{id}")
    VehicleResponse getVehicleById(@PathVariable("id") Long id);

    @GetMapping("/api/vehicles/{id}/availability")
    AvailabilityResponse getAvailability(@PathVariable("id") Long id);
}
