package ro.autodealer.pricing;

import java.math.BigDecimal;

public interface PricingStrategy {

    BigDecimal calculateFinalPrice(BigDecimal basePrice, BigDecimal featuresPrice, BigDecimal discountAmount);

    BigDecimal calculateAdvisorCommission(BigDecimal finalPrice, BigDecimal commissionRatePercent);
}
