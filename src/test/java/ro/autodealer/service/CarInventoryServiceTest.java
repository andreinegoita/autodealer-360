package ro.autodealer.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ro.autodealer.dto.request.CarFeatureRequest;
import ro.autodealer.dto.request.CarListingRequest;
import ro.autodealer.dto.response.CarFeatureResponse;
import ro.autodealer.dto.response.CarListingResponse;
import ro.autodealer.exception.BusinessRuleException;
import ro.autodealer.exception.ResourceNotFoundException;
import ro.autodealer.model.CarFeature;
import ro.autodealer.model.CarListing;
import ro.autodealer.model.enums.CarStatus;
import ro.autodealer.model.enums.FeatureCategory;
import ro.autodealer.model.enums.FuelType;
import ro.autodealer.model.enums.TransmissionType;
import ro.autodealer.repository.CarFeatureRepository;
import ro.autodealer.repository.CarListingRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CarInventoryServiceTest {

    @Mock
    private CarListingRepository carListingRepository;

    @Mock
    private CarFeatureRepository carFeatureRepository;

    @InjectMocks
    private CarInventoryService carInventoryService;

    @Test
    void createCar_shouldPersistAndReturnResponse() {
        CarListingRequest request = sampleCarRequest("wba3a5c55df358219");
        when(carListingRepository.existsByVinIgnoreCase("WBA3A5C55DF358219")).thenReturn(false);
        when(carListingRepository.save(any(CarListing.class))).thenAnswer(invocation -> {
            CarListing saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        CarListingResponse response = carInventoryService.createCar(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.vin()).isEqualTo("WBA3A5C55DF358219");
        assertThat(response.brand()).isEqualTo("BMW");
        assertThat(response.status()).isEqualTo(CarStatus.AVAILABLE);
        assertThat(response.totalConfiguredPrice()).isEqualByComparingTo("48500.00");
    }

    @Test
    void createCar_shouldThrowConflictWhenVinAlreadyExists() {
        CarListingRequest request = sampleCarRequest("WBA3A5C55DF358219");
        when(carListingRepository.existsByVinIgnoreCase("WBA3A5C55DF358219")).thenReturn(true);

        assertThatThrownBy(() -> carInventoryService.createCar(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("already exists");

        verify(carListingRepository, never()).save(any());
    }

    @Test
    void searchCars_shouldRejectInvalidPriceRange() {
        assertThatThrownBy(() -> carInventoryService.searchCars(
                null, null, null, new BigDecimal("50000"), new BigDecimal("20000"), null))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Minimum price");
    }

    @Test
    void searchCars_shouldNormalizeParametersAndReturnMatches() {
        CarListing car = sampleCarEntity(1L, CarStatus.AVAILABLE);
        when(carListingRepository.searchInventory("bmw", FuelType.PLUG_IN_HYBRID, CarStatus.AVAILABLE,
                new BigDecimal("30000"), new BigDecimal("60000"), "%330e%"))
                .thenReturn(List.of(car));

        List<CarListingResponse> results = carInventoryService.searchCars(
                " BMW ", FuelType.PLUG_IN_HYBRID, CarStatus.AVAILABLE,
                new BigDecimal("30000"), new BigDecimal("60000"), "330e");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).model()).isEqualTo("330e xDrive");
    }

    @Test
    void getCarById_shouldThrowNotFoundWhenMissing() {
        when(carListingRepository.findByIdWithFeatures(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> carInventoryService.getCarById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateCar_shouldRejectWhenSold() {
        CarListing soldCar = sampleCarEntity(1L, CarStatus.SOLD);
        when(carListingRepository.findByIdWithFeatures(1L)).thenReturn(Optional.of(soldCar));

        assertThatThrownBy(() -> carInventoryService.updateCar(1L, sampleCarRequest("WBA3A5C55DF358219")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("already been sold");
    }

    @Test
    void deleteCar_shouldRejectWhenSold() {
        CarListing soldCar = sampleCarEntity(1L, CarStatus.SOLD);
        when(carListingRepository.findByIdWithFeatures(1L)).thenReturn(Optional.of(soldCar));

        assertThatThrownBy(() -> carInventoryService.deleteCar(1L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("sold vehicle");
    }

    @Test
    void deleteCar_shouldDeleteAvailableCar() {
        CarListing car = sampleCarEntity(1L, CarStatus.AVAILABLE);
        when(carListingRepository.findByIdWithFeatures(1L)).thenReturn(Optional.of(car));

        carInventoryService.deleteCar(1L);

        verify(carListingRepository).delete(car);
    }

    @Test
    void createFeature_shouldPersistFeature() {
        CarFeatureRequest req = new CarFeatureRequest("PANORAMIC_ROOF", "Panoramic Roof",
                FeatureCategory.COMFORT, new BigDecimal("1850.00"));
        when(carFeatureRepository.existsByCodeIgnoreCase("PANORAMIC_ROOF")).thenReturn(false);
        when(carFeatureRepository.save(any(CarFeature.class))).thenAnswer(inv -> {
            CarFeature f = inv.getArgument(0);
            f.setId(5L);
            return f;
        });

        CarFeatureResponse response = carInventoryService.createFeature(req);

        assertThat(response.id()).isEqualTo(5L);
        assertThat(response.code()).isEqualTo("PANORAMIC_ROOF");
    }

    @Test
    void getFeatures_shouldFilterByCategoryWhenProvided() {
        CarFeature feature = new CarFeature("PANORAMIC_ROOF", "Panoramic Roof",
                FeatureCategory.COMFORT, new BigDecimal("1850.00"));
        feature.setId(5L);
        when(carFeatureRepository.findByCategory(FeatureCategory.COMFORT)).thenReturn(List.of(feature));

        List<CarFeatureResponse> results = carInventoryService.getFeatures(FeatureCategory.COMFORT);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).category()).isEqualTo(FeatureCategory.COMFORT);
    }

    @Test
    void assignFeatureToCar_shouldAttachFeatureAndUpdateConfiguredPrice() {
        CarListing car = sampleCarEntity(1L, CarStatus.AVAILABLE);
        CarFeature feature = new CarFeature("PANORAMIC_ROOF", "Panoramic Roof",
                FeatureCategory.COMFORT, new BigDecimal("1500.00"));
        feature.setId(2L);

        when(carListingRepository.findByIdWithFeatures(1L)).thenReturn(Optional.of(car));
        when(carFeatureRepository.findById(2L)).thenReturn(Optional.of(feature));
        when(carListingRepository.save(car)).thenReturn(car);

        CarListingResponse response = carInventoryService.assignFeatureToCar(1L, 2L);

        assertThat(response.features()).hasSize(1);
        assertThat(response.featuresTotalPrice()).isEqualByComparingTo("1500.00");
        assertThat(response.totalConfiguredPrice()).isEqualByComparingTo("50000.00");
    }

    @Test
    void getInventoryCountByStatus_shouldReturnAllStatuses() {
        when(carListingRepository.countCarsByStatusNative()).thenReturn(List.of(
                new Object[]{"AVAILABLE", 4L},
                new Object[]{"SOLD", 2L}
        ));

        Map<String, Long> stats = carInventoryService.getInventoryCountByStatus();

        assertThat(stats)
                .containsEntry("AVAILABLE", 4L)
                .containsEntry("RESERVED", 0L)
                .containsEntry("SOLD", 2L);
    }

    private CarListingRequest sampleCarRequest(String vin) {
        return new CarListingRequest(vin, "BMW", "330e xDrive", 2024, 12500,
                FuelType.PLUG_IN_HYBRID, TransmissionType.AUTOMATIC, 292, new BigDecimal("48500.00"));
    }

    private CarListing sampleCarEntity(Long id, CarStatus status) {
        CarListing car = new CarListing("WBA3A5C55DF358219", "BMW", "330e xDrive", 2024, 12500,
                FuelType.PLUG_IN_HYBRID, TransmissionType.AUTOMATIC, 292, new BigDecimal("48500.00"));
        car.setId(id);
        car.setStatus(status);
        return car;
    }
}
