package ro.autodealer.dto.response;

import ro.autodealer.model.enums.TestDriveStatus;

import java.time.LocalDateTime;

public record TestDriveResponse(
        Long id,
        Long customerId,
        String customerName,
        Long carListingId,
        String carLabel,
        Long salesAdvisorId,
        String salesAdvisorName,
        LocalDateTime scheduledAt,
        Integer durationMinutes,
        TestDriveStatus status,
        String feedbackNotes
) {
}
