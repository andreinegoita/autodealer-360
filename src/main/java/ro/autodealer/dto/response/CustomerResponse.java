package ro.autodealer.dto.response;

import java.time.LocalDateTime;

public record CustomerResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        String driverLicenseNumber,
        LocalDateTime createdAt
) {
}
