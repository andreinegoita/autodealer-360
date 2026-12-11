package ro.autodealer.dto.response;

import ro.autodealer.model.enums.ContractStatus;
import ro.autodealer.model.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SaleContractResponse(
        Long id,
        String contractNumber,
        Long carListingId,
        String carLabel,
        String carVin,
        Long customerId,
        String customerName,
        Long salesAdvisorId,
        String salesAdvisorName,
        BigDecimal basePrice,
        BigDecimal featuresPrice,
        BigDecimal discountAmount,
        BigDecimal finalPrice,
        BigDecimal advisorCommission,
        PaymentMethod paymentMethod,
        ContractStatus status,
        LocalDateTime signedAt
) {
}
