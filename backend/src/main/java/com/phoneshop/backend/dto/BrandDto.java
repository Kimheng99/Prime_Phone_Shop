package com.phoneshop.backend.dto;

public record BrandDto(
        Long id,
        String name,
        String slug,
        String logoUrl
) {}
