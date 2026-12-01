package tn.esprit.vehicleservice.mapper;

import tn.esprit.vehicleservice.dto.VehicleRequest;
import tn.esprit.vehicleservice.dto.VehicleResponse;
import tn.esprit.vehicleservice.entity.Category;
import tn.esprit.vehicleservice.entity.Vehicle;

public final class VehicleMapper {

    private VehicleMapper() {
    }

    public static VehicleResponse toResponse(Vehicle vehicle) {
        Category category = vehicle.getCategory();
        return new VehicleResponse(
                vehicle.getId(),
                vehicle.getPlate(),
                vehicle.getBrand(),
                vehicle.getModel(),
                vehicle.getDailyRate(),
                vehicle.getStatus(),
                vehicle.getSeats(),
                category == null ? null : category.getId(),
                category == null ? null : category.getLabel(),
                vehicle.getCreatedAt(),
                vehicle.getUpdatedAt()
        );
    }

    public static void updateEntity(Vehicle vehicle, VehicleRequest request, Category category) {
        vehicle.setPlate(request.plate().trim());
        vehicle.setBrand(request.brand().trim());
        vehicle.setModel(request.model().trim());
        vehicle.setDailyRate(request.dailyRate());
        vehicle.setStatus(request.status());
        vehicle.setSeats(request.seats());
        vehicle.setCategory(category);
    }
}
