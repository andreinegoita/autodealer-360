package ro.autodealer.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.autodealer.dto.request.CarFeatureRequest;
import ro.autodealer.dto.request.CarListingRequest;
import ro.autodealer.dto.response.CarFeatureResponse;
import ro.autodealer.dto.response.CarListingResponse;
import ro.autodealer.exception.BusinessRuleException;
import ro.autodealer.exception.ResourceNotFoundException;
import ro.autodealer.mapper.DtoMapper;
import ro.autodealer.model.CarFeature;
import ro.autodealer.model.CarListing;
import ro.autodealer.model.enums.CarStatus;
import ro.autodealer.model.enums.FeatureCategory;
import ro.autodealer.model.enums.FuelType;
import ro.autodealer.repository.CarFeatureRepository;
import ro.autodealer.repository.CarListingRepository;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class CarInventoryService {

    private final CarListingRepository carListingRepository;
    private final CarFeatureRepository carFeatureRepository;

    public CarInventoryService(CarListingRepository carListingRepository,
                               CarFeatureRepository carFeatureRepository) {
        this.carListingRepository = carListingRepository;
        this.carFeatureRepository = carFeatureRepository;
    }

    @Transactional
    public CarListingResponse createCar(CarListingRequest request) {
        String normalizedVin = request.vin().trim().toUpperCase();
        if (carListingRepository.existsByVinIgnoreCase(normalizedVin)) {
            throw new BusinessRuleException("A vehicle with VIN '" + normalizedVin + "' already exists in inventory");
        }

        CarListing car = new CarListing(
                normalizedVin,
                request.brand().trim(),
                request.model().trim(),
                request.manufactureYear(),
                request.mileageKm(),
                request.fuelType(),
                request.transmission(),
                request.horsePower(),
                request.price()
        );
        return DtoMapper.toCarResponse(carListingRepository.save(car));
    }

    @Transactional(readOnly = true)
    public List<CarListingResponse> searchCars(String brand,
                                               FuelType fuelType,
                                               CarStatus status,
                                               BigDecimal minPrice,
                                               BigDecimal maxPrice,
                                               String keyword) {
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new BusinessRuleException("Minimum price cannot be greater than maximum price");
        }

        String normalizedBrand = (brand == null || brand.isBlank()) ? null : brand.trim().toLowerCase();
        String keywordPattern = (keyword == null || keyword.isBlank())
                ? null
                : "%" + keyword.trim().toLowerCase() + "%";

        return carListingRepository.searchInventory(
                        normalizedBrand, fuelType, status, minPrice, maxPrice, keywordPattern)
                .stream()
                .map(DtoMapper::toCarResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CarListingResponse getCarById(Long id) {
        CarListing car = findCarOrThrow(id);
        return DtoMapper.toCarResponse(car);
    }

    @Transactional
    public CarListingResponse updateCar(Long id, CarListingRequest request) {
        CarListing car = findCarOrThrow(id);
        if (car.getStatus() == CarStatus.SOLD) {
            throw new BusinessRuleException("Cannot modify a vehicle that has already been sold");
        }

        String normalizedVin = request.vin().trim().toUpperCase();
        if (!car.getVin().equalsIgnoreCase(normalizedVin)
                && carListingRepository.existsByVinIgnoreCase(normalizedVin)) {
            throw new BusinessRuleException("Another vehicle with VIN '" + normalizedVin + "' already exists");
        }

        car.setVin(normalizedVin);
        car.setBrand(request.brand().trim());
        car.setModel(request.model().trim());
        car.setManufactureYear(request.manufactureYear());
        car.setMileageKm(request.mileageKm());
        car.setFuelType(request.fuelType());
        car.setTransmission(request.transmission());
        car.setHorsePower(request.horsePower());
        car.setPrice(request.price());

        return DtoMapper.toCarResponse(carListingRepository.save(car));
    }

    @Transactional
    public void deleteCar(Long id) {
        CarListing car = findCarOrThrow(id);
        if (car.getStatus() == CarStatus.SOLD) {
            throw new BusinessRuleException("Cannot delete a sold vehicle because it is linked to a sale contract");
        }
        carListingRepository.delete(car);
    }

    @Transactional
    public CarFeatureResponse createFeature(CarFeatureRequest request) {
        String normalizedCode = request.code().trim().toUpperCase();
        if (carFeatureRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new BusinessRuleException("Car feature with code '" + normalizedCode + "' already exists");
        }

        CarFeature feature = new CarFeature(
                normalizedCode,
                request.name().trim(),
                request.category(),
                request.extraPrice()
        );
        return DtoMapper.toFeatureResponse(carFeatureRepository.save(feature));
    }

    @Transactional(readOnly = true)
    public List<CarFeatureResponse> getFeatures(FeatureCategory category) {
        List<CarFeature> features = (category == null)
                ? carFeatureRepository.findAll()
                : carFeatureRepository.findByCategory(category);
        return features.stream()
                .map(DtoMapper::toFeatureResponse)
                .toList();
    }

    @Transactional
    public CarListingResponse assignFeatureToCar(Long carId, Long featureId) {
        CarListing car = findCarOrThrow(carId);
        if (car.getStatus() == CarStatus.SOLD) {
            throw new BusinessRuleException("Cannot add optional features to an already sold vehicle");
        }

        CarFeature feature = carFeatureRepository.findById(featureId)
                .orElseThrow(() -> new ResourceNotFoundException("CarFeature", featureId));

        car.addFeature(feature);
        return DtoMapper.toCarResponse(carListingRepository.save(car));
    }

    @Transactional(readOnly = true)
    public Map<String, Long> getInventoryCountByStatus() {
        Map<String, Long> stats = new LinkedHashMap<>();
        for (CarStatus status : CarStatus.values()) {
            stats.put(status.name(), 0L);
        }
        for (Object[] row : carListingRepository.countCarsByStatusNative()) {
            String statusName = String.valueOf(row[0]);
            long count = ((Number) row[1]).longValue();
            stats.put(statusName, count);
        }
        return stats;
    }

    private CarListing findCarOrThrow(Long id) {
        return carListingRepository.findByIdWithFeatures(id)
                .orElseThrow(() -> new ResourceNotFoundException("CarListing", id));
    }
}
