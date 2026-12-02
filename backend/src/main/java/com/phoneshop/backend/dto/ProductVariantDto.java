package com.phoneshop.backend.dto;

import java.math.BigDecimal;

public record ProductVariantDto(
        Long id,
        String sku,
        String color,
        Integer storageGb,
        Integer ramGb,
        BigDecimal price,
        Integer stockQuantity
) {
}
