package com.phoneshop.backend.dto;

import java.math.BigDecimal;

public record ProductSummaryDto(
        Long id,
        String name,
        String slug,
        String brandName,
        String categoryName,
        BigDecimal minPrice,
        String primaryImageUrl

) {
}
