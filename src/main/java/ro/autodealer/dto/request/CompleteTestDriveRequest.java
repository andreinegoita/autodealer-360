package ro.autodealer.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CompleteTestDriveRequest(
        @Schema(description = "Customer impressions and test drive notes", example = "Smooth hybrid powertrain, customer interested in leasing offer.")
        @NotBlank(message = "Feedback notes are required when completing a test drive")
        @Size(min = 5, max = 500, message = "Feedback notes must be between 5 and 500 characters")
        String feedbackNotes
) {
}
