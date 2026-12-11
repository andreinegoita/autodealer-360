package ro.autodealer.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import ro.autodealer.validation.ValidDriverLicense;

public record CustomerRequest(
        @Schema(description = "Customer first name", example = "Andrei")
        @NotBlank(message = "First name is required")
        @Size(min = 2, max = 60, message = "First name must be between 2 and 60 characters")
        String firstName,

        @Schema(description = "Customer last name", example = "Popescu")
        @NotBlank(message = "Last name is required")
        @Size(min = 2, max = 60, message = "Last name must be between 2 and 60 characters")
        String lastName,

        @Schema(description = "Unique customer email", example = "andrei.popescu@example.ro")
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email address")
        String email,

        @Schema(description = "Phone number", example = "+40722123456")
        @NotBlank(message = "Phone is required")
        @Pattern(regexp = "^\\+?[0-9\\s-]{9,20}$", message = "Invalid phone number format")
        String phone,

        @Schema(description = "Romanian/EU driver license number", example = "RO-1234567")
        @NotBlank(message = "Driver license number is required")
        @ValidDriverLicense
        String driverLicenseNumber
) {
}
