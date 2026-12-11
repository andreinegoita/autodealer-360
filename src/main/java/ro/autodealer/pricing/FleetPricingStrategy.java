package ro.autodealer.pricing;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component("fleetPricingStrategy")
public class FleetPricingStrategy implements PricingStrategy {

    private static final BigDecimal FLEET_BONUS_DISCOUNT = new BigDecimal("0.05");
    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    @Override
    public BigDecimal calculateFinalPrice(BigDecimal basePrice, BigDecimal featuresPrice, BigDecimal discountAmount) {
        BigDecimal grossPrice = basePrice.add(featuresPrice);
        BigDecimal fleetBonus = grossPrice.multiply(FLEET_BONUS_DISCOUNT);
        BigDecimal totalDiscount = (discountAmount == null ? BigDecimal.ZERO : discountAmount).add(fleetBonus);
        BigDecimal result = grossPrice.subtract(totalDiscount);
        return result.compareTo(BigDecimal.ZERO) < 0
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : result.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateAdvisorCommission(BigDecimal finalPrice, BigDecimal commissionRatePercent) {
        return finalPrice.multiply(commissionRatePercent)
                .divide(ONE_HUNDRED, 2, RoundingMode.HALF_UP);
    }
}
