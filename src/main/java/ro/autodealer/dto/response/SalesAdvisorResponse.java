package ro.autodealer.dto.response;

import ro.autodealer.model.enums.AdvisorDepartment;

import java.math.BigDecimal;

public record SalesAdvisorResponse(
        Long id,
        String fullName,
        String employeeCode,
        String email,
        AdvisorDepartment department,
        BigDecimal commissionRate,
        boolean active
) {
}
