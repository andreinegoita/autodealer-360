package ro.autodealer.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = DriverLicenseValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidDriverLicense {

    String message() default "Invalid driver license format (expected e.g. RO-1234567 or B12345678)";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
