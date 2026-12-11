package ro.autodealer.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ro.autodealer.model.enums.FuelType;
import ro.autodealer.model.enums.TransmissionType;
import ro.autodealer.validation.ValidVin;

import java.math.BigDecimal;

public record CarListingRequest(
        @Schema(description = "17-character ISO 3779 Vehicle Identification Number", example = "WBA3A5C55DF358219")
        @NotBlank(message = "VIN is required")
        @ValidVin
        String vin,

        @Schema(description = "Car manufacturer", example = "BMW")
        @NotBlank(message = "Brand is required")
        @Size(min = 2, max = 50, message = "Brand must be between 2 and 50 characters")
        String brand,

        @Schema(description = "Car model name", example = "330e xDrive")
        @NotBlank(message = "Model is required")
        @Size(min = 1, max = 60, message = "Model must be between 1 and 60 characters")
        String model,

        @Schema(description = "Manufacture year", example = "2024")
        @NotNull(message = "Manufacture year is required")
        @Min(value = 1990, message = "Manufacture year must be at least 1990")
        @Max(value = 2027, message = "Manufacture year cannot exceed 2027")
        Integer manufactureYear,

        @Schema(description = "Odometer reading in kilometers", example = "12500")
        @NotNull(message = "Mileage is required")
        @Min(value = 0, message = "Mileage cannot be negative")
        Integer mileageKm,

        @Schema(description = "Fuel type", example = "PLUG_IN_HYBRID")
        @NotNull(message = "Fuel type is required")
        FuelType fuelType,

        @Schema(description = "Transmission type", example = "AUTOMATIC")
        @NotNull(message = "Transmission type is required")
        TransmissionType transmission,

        @Schema(description = "Engine power in HP", example = "292")
        @NotNull(message = "Horse power is required")
        @Min(value = 40, message = "Horse power must be at least 40")
        @Max(value = 2000, message = "Horse power cannot exceed 2000")
        Integer horsePower,

        @Schema(description = "Base listing price in EUR", example = "48500.00")
        @NotNull(message = "Price is required")
        @DecimalMin(value = "1000.00", message = "Price must be at least 1000.00 EUR")
        BigDecimal price
) {
}
