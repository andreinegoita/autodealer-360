package ro.autodealer.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import ro.autodealer.model.enums.FeatureCategory;

import java.math.BigDecimal;

public record CarFeatureRequest(
        @Schema(description = "Unique feature code", example = "PANORAMIC_ROOF")
        @NotBlank(message = "Feature code is required")
        @Pattern(regexp = "^[A-Z0-9_]{3,40}$", message = "Code must be 3-40 uppercase letters, digits, or underscores")
        String code,

        @Schema(description = "Feature display name", example = "Panoramic Glass Sunroof")
        @NotBlank(message = "Feature name is required")
        @Size(min = 3, max = 100, message = "Feature name must be between 3 and 100 characters")
        String name,

        @Schema(description = "Feature category", example = "COMFORT")
        @NotNull(message = "Feature category is required")
        FeatureCategory category,

        @Schema(description = "Additional price in EUR", example = "1850.00")
        @NotNull(message = "Extra price is required")
        @DecimalMin(value = "0.00", message = "Extra price cannot be negative")
        BigDecimal extraPrice
) {
}
