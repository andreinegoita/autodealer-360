package ro.autodealer.validation;

import org.junit.jupiter.api.Test;
import ro.autodealer.exception.BusinessRuleException;
import ro.autodealer.pricing.FleetPricingStrategy;
import ro.autodealer.pricing.StandardPricingStrategy;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CustomValidatorsAndPricingTest {

    private final VinValidator vinValidator = new VinValidator();
    private final DriverLicenseValidator licenseValidator = new DriverLicenseValidator();
    private final StandardPricingStrategy standardPricing = new StandardPricingStrategy();
    private final FleetPricingStrategy fleetPricing = new FleetPricingStrategy();

    @Test
    void vinValidator_shouldAcceptValidIsoVinAndRejectInvalid() {
        assertThat(vinValidator.isValid("WBA3A5C55DF358219", null)).isTrue();
        assertThat(vinValidator.isValid("wauzzzf49na012345", null)).isTrue();
        assertThat(vinValidator.isValid("SHORT123", null)).isFalse();
        assertThat(vinValidator.isValid("WBA3A5C55DF35821I", null)).isFalse(); // contains forbidden 'I'
        assertThat(vinValidator.isValid("WBA3A5C55DF35821O", null)).isFalse(); // contains forbidden 'O'
    }

    @Test
    void driverLicenseValidator_shouldValidateFormats() {
        assertThat(licenseValidator.isValid("RO-1234567", null)).isTrue();
        assertThat(licenseValidator.isValid("B00123456", null)).isTrue();
        assertThat(licenseValidator.isValid("CJ1234567", null)).isTrue();
        assertThat(licenseValidator.isValid("12345", null)).isFalse();
        assertThat(licenseValidator.isValid("INVALID-LICENSE", null)).isFalse();
    }

    @Test
    void standardPricingStrategy_shouldEnforceMaxDiscountAndComputeCommission() {
        BigDecimal finalPrice = standardPricing.calculateFinalPrice(
                new BigDecimal("40000.00"), new BigDecimal("2000.00"), new BigDecimal("2000.00"));
        assertThat(finalPrice).isEqualByComparingTo("40000.00");

        BigDecimal commission = standardPricing.calculateAdvisorCommission(finalPrice, new BigDecimal("3.00"));
        assertThat(commission).isEqualByComparingTo("1200.00");

        assertThatThrownBy(() -> standardPricing.calculateFinalPrice(
                new BigDecimal("40000.00"), BigDecimal.ZERO, new BigDecimal("15000.00")))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void fleetPricingStrategy_shouldApplyExtraFivePercentDiscount() {
        BigDecimal finalPrice = fleetPricing.calculateFinalPrice(
                new BigDecimal("50000.00"), BigDecimal.ZERO, new BigDecimal("1000.00"));
        assertThat(finalPrice).isEqualByComparingTo("46500.00");
    }
}
