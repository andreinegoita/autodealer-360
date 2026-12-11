package ro.autodealer.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class DriverLicenseValidator implements ConstraintValidator<ValidDriverLicense, String> {

    // Matches Romanian/EU formats such as RO-1234567, B00123456, or CJ1234567
    private static final Pattern LICENSE_PATTERN = Pattern.compile("^([A-Z]{2}-\\d{6,9}|[A-Z]{1,2}\\d{7,9})$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true;
        }
        return LICENSE_PATTERN.matcher(value.trim().toUpperCase()).matches();
    }
}
