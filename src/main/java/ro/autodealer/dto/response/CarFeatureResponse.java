package ro.autodealer.dto.response;

import ro.autodealer.model.enums.FeatureCategory;

import java.math.BigDecimal;

public record CarFeatureResponse(
        Long id,
        String code,
        String name,
        FeatureCategory category,
        BigDecimal extraPrice
) {
}
