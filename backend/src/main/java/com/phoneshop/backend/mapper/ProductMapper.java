package com.phoneshop.backend.mapper;


import com.phoneshop.backend.dto.*;
import com.phoneshop.backend.entity.*;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Comparator;

@Component
public class ProductMapper {

    public ProductSummaryDto toSummary(Product p) {
        BigDecimal minPrice = p.getVariants().stream()
                .map(ProductVariant::getPrice)
                .min(Comparator.naturalOrder())
                .orElse(null);

        String imageUrl = p.getImages().stream()
                .filter(ProductImage::isPrimary)
                .findFirst()
                .or(() -> p.getImages().stream()
                        .min(Comparator.comparing(ProductImage::getSortOrder)))
                .map(ProductImage::getUrl)
                .orElse(null);

        return new ProductSummaryDto(p.getId(), p.getName(), p.getSlug(),
                p.getBrand().getName(), p.getCategory().getName(), minPrice, imageUrl);
    }

    public ProductDetailDto toDetail(Product p) {
        Brand b = p.getBrand();
        Category c = p.getCategory();
        return new ProductDetailDto(
                p.getId(), p.getName(), p.getSlug(), p.getDescription(),
                new BrandDto(b.getId(), b.getName(), b.getSlug(), b.getLogoUrl()),
                new CategoryDto(c.getId(), c.getName(), c.getSlug()),
                p.getVariants().stream().map(this::toVariant).toList(),
                p.getImages().stream()
                        .sorted(Comparator.comparing(ProductImage::getSortOrder))
                        .map(this::toImage).toList());
    }

    private ProductVariantDto toVariant(ProductVariant v) {
        return new ProductVariantDto(v.getId(), v.getSku(), v.getColor(), v.getStorageGb(),
                v.getRamGb(), v.getPrice(), v.getStockQuantity());
    }

    private ProductImageDto toImage(ProductImage i) {
        return new ProductImageDto(i.getId(), i.getUrl(), i.getSortOrder(), i.isPrimary(),
                i.getVariant() == null ? null : i.getVariant().getId());
    }
}
