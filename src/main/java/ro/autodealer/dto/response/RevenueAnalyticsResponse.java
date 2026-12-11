package ro.autodealer.dto.response;

import java.math.BigDecimal;

public record RevenueAnalyticsResponse(
        long paidContractsCount,
        BigDecimal totalPaidRevenue,
        BigDecimal totalPaidCommissions
) {
}
