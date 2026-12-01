package tn.esprit.vehicleservice.service;

import tn.esprit.vehicleservice.dto.AvailabilityResponse;
import tn.esprit.vehicleservice.dto.VehicleRequest;
import tn.esprit.vehicleservice.dto.VehicleResponse;
import tn.esprit.vehicleservice.entity.VehicleStatus;

import java.math.BigDecimal;
import java.util.List;

public interface VehicleService {

    List<VehicleResponse> getAll(String plate,
                                 String brand,
                                 String model,
                                 Long categoryId,
                                 VehicleStatus status,
                                 Integer seats,
                                 BigDecimal minDailyRate,
                                 BigDecimal maxDailyRate);

    VehicleResponse getById(Long id);

    VehicleResponse create(VehicleRequest request);

    VehicleResponse update(Long id, VehicleRequest request);

    void delete(Long id);

    VehicleResponse updateStatus(Long id, VehicleStatus status);

    AvailabilityResponse getAvailability(Long id);
}
