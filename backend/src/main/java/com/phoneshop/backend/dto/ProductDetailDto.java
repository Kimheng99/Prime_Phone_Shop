package com.phoneshop.backend.dto;

import java.util.List;

public record ProductDetailDto(
        Long id,
        String name,
        String slug,
        String description,
        BrandDto brand,
        CategoryDto category,
        List<ProductVariantDto> variants,
        List<ProductImageDto> images
) {
}
