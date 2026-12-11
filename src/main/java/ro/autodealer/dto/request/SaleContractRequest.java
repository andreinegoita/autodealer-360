package ro.autodealer.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import ro.autodealer.model.enums.PaymentMethod;

import java.math.BigDecimal;

public record SaleContractRequest(
        @Schema(description = "Car listing ID to sell", example = "1")
        @NotNull(message = "Car listing ID is required")
        Long carListingId,

        @Schema(description = "Buying customer ID", example = "1")
        @NotNull(message = "Customer ID is required")
        Long customerId,

        @Schema(description = "Closing sales advisor ID", example = "1")
        @NotNull(message = "Sales advisor ID is required")
        Long salesAdvisorId,

        @Schema(description = "Negotiated discount in EUR (max 25% of gross price)", example = "1500.00")
        @DecimalMin(value = "0.00", message = "Discount amount cannot be negative")
        BigDecimal discountAmount,

        @Schema(description = "Payment method", example = "LEASING")
        @NotNull(message = "Payment method is required")
        PaymentMethod paymentMethod
) {
}
