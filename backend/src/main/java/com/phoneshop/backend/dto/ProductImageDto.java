package com.phoneshop.backend.dto;

public record ProductImageDto(
        Long id,
        String url,
        Integer sortOrder,
        boolean primary,
        Long variantId
) {
}
