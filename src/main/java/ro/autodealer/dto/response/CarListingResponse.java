package ro.autodealer.dto.response;

import ro.autodealer.model.enums.CarStatus;
import ro.autodealer.model.enums.FuelType;
import ro.autodealer.model.enums.TransmissionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CarListingResponse(
        Long id,
        String vin,
        String brand,
        String model,
        Integer manufactureYear,
        Integer mileageKm,
        FuelType fuelType,
        TransmissionType transmission,
        Integer horsePower,
        BigDecimal basePrice,
        BigDecimal featuresTotalPrice,
        BigDecimal totalConfiguredPrice,
        CarStatus status,
        LocalDateTime createdAt,
        List<CarFeatureResponse> features
) {
}
