package ro.autodealer.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class VinValidator implements ConstraintValidator<ValidVin, String> {

    // ISO 3779 standard VIN: 17 uppercase alphanumeric characters excluding I, O, Q
    private static final Pattern VIN_PATTERN = Pattern.compile("^[A-HJ-NPR-Z0-9]{17}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true;
        }
        return VIN_PATTERN.matcher(value.trim().toUpperCase()).matches();
    }
}
