package ro.autodealer.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import ro.autodealer.model.enums.AdvisorDepartment;

import java.math.BigDecimal;

public record SalesAdvisorRequest(
        @Schema(description = "Sales advisor full name", example = "Mihai Ionescu")
        @NotBlank(message = "Full name is required")
        @Size(min = 3, max = 100, message = "Full name must be between 3 and 100 characters")
        String fullName,

        @Schema(description = "Unique employee code", example = "ADV-001")
        @NotBlank(message = "Employee code is required")
        @Pattern(regexp = "^[A-Z0-9-]{3,20}$", message = "Employee code must be 3-20 uppercase alphanumeric characters or hyphens")
        String employeeCode,

        @Schema(description = "Advisor corporate email", example = "mihai.ionescu@autodealer360.ro")
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email address")
        String email,

        @Schema(description = "Showroom department", example = "LUXURY")
        @NotNull(message = "Department is required")
        AdvisorDepartment department,

        @Schema(description = "Commission rate percentage (0.5% - 15%)", example = "3.50")
        @NotNull(message = "Commission rate is required")
        @DecimalMin(value = "0.50", message = "Commission rate must be at least 0.50%")
        @DecimalMax(value = "15.00", message = "Commission rate cannot exceed 15.00%")
        BigDecimal commissionRate
) {
}
