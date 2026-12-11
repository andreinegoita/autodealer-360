package ro.autodealer.pricing;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import ro.autodealer.exception.BusinessRuleException;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component("standardPricingStrategy")
@Primary
public class StandardPricingStrategy implements PricingStrategy {

    private static final BigDecimal MAX_DISCOUNT_RATIO = new BigDecimal("0.25");
    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    @Override
    public BigDecimal calculateFinalPrice(BigDecimal basePrice, BigDecimal featuresPrice, BigDecimal discountAmount) {
        BigDecimal grossPrice = basePrice.add(featuresPrice);
        BigDecimal effectiveDiscount = discountAmount == null ? BigDecimal.ZERO : discountAmount;

        if (effectiveDiscount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException("Discount amount cannot be negative");
        }

        BigDecimal maxAllowedDiscount = grossPrice.multiply(MAX_DISCOUNT_RATIO).setScale(2, RoundingMode.HALF_UP);
        if (effectiveDiscount.compareTo(maxAllowedDiscount) > 0) {
            throw new BusinessRuleException("Discount cannot exceed 25% of the gross vehicle price (" + maxAllowedDiscount + ")");
        }

        return grossPrice.subtract(effectiveDiscount).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateAdvisorCommission(BigDecimal finalPrice, BigDecimal commissionRatePercent) {
        return finalPrice.multiply(commissionRatePercent)
                .divide(ONE_HUNDRED, 2, RoundingMode.HALF_UP);
    }
}
