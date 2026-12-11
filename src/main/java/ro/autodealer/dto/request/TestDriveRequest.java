package ro.autodealer.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record TestDriveRequest(
        @Schema(description = "Customer ID", example = "1")
        @NotNull(message = "Customer ID is required")
        Long customerId,

        @Schema(description = "Car listing ID", example = "1")
        @NotNull(message = "Car listing ID is required")
        Long carListingId,

        @Schema(description = "Sales advisor ID", example = "1")
        @NotNull(message = "Sales advisor ID is required")
        Long salesAdvisorId,

        @Schema(description = "Future date and time of the test drive", example = "2027-03-15T14:00:00")
        @NotNull(message = "Scheduled date/time is required")
        @Future(message = "Test drive must be scheduled in the future")
        LocalDateTime scheduledAt,

        @Schema(description = "Duration in minutes (15-120)", example = "45")
        @NotNull(message = "Duration is required")
        @Min(value = 15, message = "Minimum test drive duration is 15 minutes")
        @Max(value = 120, message = "Maximum test drive duration is 120 minutes")
        Integer durationMinutes
) {
}
