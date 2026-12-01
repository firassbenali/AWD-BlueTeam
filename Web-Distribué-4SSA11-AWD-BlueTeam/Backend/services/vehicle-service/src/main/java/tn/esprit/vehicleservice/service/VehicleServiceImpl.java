package tn.esprit.vehicleservice.service;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.vehicleservice.dto.AvailabilityResponse;
import tn.esprit.vehicleservice.dto.VehicleRequest;
import tn.esprit.vehicleservice.dto.VehicleResponse;
import tn.esprit.vehicleservice.entity.Category;
import tn.esprit.vehicleservice.entity.Vehicle;
import tn.esprit.vehicleservice.entity.VehicleStatus;
import tn.esprit.vehicleservice.exception.ConflictException;
import tn.esprit.vehicleservice.exception.ResourceNotFoundException;
import tn.esprit.vehicleservice.mapper.VehicleMapper;
import tn.esprit.vehicleservice.repository.CategoryRepository;
import tn.esprit.vehicleservice.repository.VehicleRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;
    private final CategoryRepository categoryRepository;

    public VehicleServiceImpl(VehicleRepository vehicleRepository, CategoryRepository categoryRepository) {
        this.vehicleRepository = vehicleRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleResponse> getAll(String plate,
                                        String brand,
                                        String model,
                                        Long categoryId,
                                        VehicleStatus status,
                                        Integer seats,
                                        BigDecimal minDailyRate,
                                        BigDecimal maxDailyRate) {
        Specification<Vehicle> specification = Specification.<Vehicle>where(null);
        specification = specification.and(like("plate", plate));
        specification = specification.and(like("brand", brand));
        specification = specification.and(like("model", model));
        specification = specification.and(equalsCategory(categoryId));
        specification = specification.and(equalsStatus(status));
        specification = specification.and(equalsSeats(seats));
        specification = specification.and(dailyRateBetween(minDailyRate, maxDailyRate));

        return vehicleRepository.findAll(specification, Sort.by(Sort.Direction.DESC, "id")).stream()
                .map(VehicleMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleResponse getById(Long id) {
        return VehicleMapper.toResponse(findVehicle(id));
    }

    @Override
    public VehicleResponse create(VehicleRequest request) {
        String plate = request.plate().trim();
        if (vehicleRepository.existsByPlateIgnoreCase(plate)) {
            throw new ConflictException("Plate already used: " + plate);
        }

        Category category = findCategory(request.categoryId());
        Vehicle vehicle = new Vehicle();
        VehicleMapper.updateEntity(vehicle, request, category);
        return VehicleMapper.toResponse(vehicleRepository.save(vehicle));
    }

    @Override
    public VehicleResponse update(Long id, VehicleRequest request) {
        Vehicle vehicle = findVehicle(id);
        String plate = request.plate().trim();
        if (vehicleRepository.existsByPlateIgnoreCaseAndIdNot(plate, id)) {
            throw new ConflictException("Plate already used: " + plate);
        }

        Category category = findCategory(request.categoryId());
        VehicleMapper.updateEntity(vehicle, request, category);
        return VehicleMapper.toResponse(vehicleRepository.save(vehicle));
    }

    @Override
    public void delete(Long id) {
        vehicleRepository.delete(findVehicle(id));
    }

    @Override
    public VehicleResponse updateStatus(Long id, VehicleStatus status) {
        Vehicle vehicle = findVehicle(id);
        vehicle.setStatus(status);
        return VehicleMapper.toResponse(vehicleRepository.save(vehicle));
    }

    @Override
    @Transactional(readOnly = true)
    public AvailabilityResponse getAvailability(Long id) {
        Vehicle vehicle = findVehicle(id);
        boolean available = vehicle.getStatus() == VehicleStatus.DISPONIBLE;
        return new AvailabilityResponse(vehicle.getId(), vehicle.getStatus(), available);
    }

    private Vehicle findVehicle(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle " + id + " not found"));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category " + id + " not found"));
    }

    private Specification<Vehicle> like(String field, String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String pattern = "%" + value.trim().toLowerCase(Locale.ROOT) + "%";
        return (root, query, builder) ->
                builder.like(builder.lower(root.get(field)), pattern);
    }

    private Specification<Vehicle> equalsCategory(Long categoryId) {
        if (categoryId == null) {
            return null;
        }
        return (root, query, builder) ->
                builder.equal(root.get("category").get("id"), categoryId);
    }

    private Specification<Vehicle> equalsStatus(VehicleStatus status) {
        if (status == null) {
            return null;
        }
        return (root, query, builder) -> builder.equal(root.get("status"), status);
    }

    private Specification<Vehicle> equalsSeats(Integer seats) {
        if (seats == null) {
            return null;
        }
        return (root, query, builder) -> builder.equal(root.get("seats"), seats);
    }

    private Specification<Vehicle> dailyRateBetween(BigDecimal min, BigDecimal max) {
        if (min == null && max == null) {
            return null;
        }
        return (root, query, builder) -> {
            var rate = root.<BigDecimal>get("dailyRate");
            if (min != null && max != null) {
                return builder.between(rate, min, max);
            }
            if (min != null) {
                return builder.greaterThanOrEqualTo(rate, min);
            }
            return builder.lessThanOrEqualTo(rate, max);
        };
    }
}
