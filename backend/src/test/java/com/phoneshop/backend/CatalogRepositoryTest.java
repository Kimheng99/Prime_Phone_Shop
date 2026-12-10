package com.phoneshop.backend;

import com.phoneshop.backend.entity.*;
import com.phoneshop.backend.repository.BrandRepository;
import com.phoneshop.backend.repository.CategoryRepository;
import com.phoneshop.backend.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class CatalogRepositoryTest {

    @Autowired
    BrandRepository brandRepo;
    @Autowired
    CategoryRepository categoryRepo;
    @Autowired
    ProductRepository productRepo;

    @Test
    void savesAndLoadsProductWithVariants() {
        Brand apple = brandRepo.save(new Brand("Test Brand", "test-brand"));
        apple.setLogoUrl("https://example.com/test-brand.png");
        Category phones = categoryRepo.save(new Category("Test Category", "test-category"));

        Product p = new Product();
        p.setBrand(apple);
        p.setCategory(phones);
        p.setName("Test Phone");
        p.setSlug("test-phone");

        ProductVariant v1 = new ProductVariant();
        v1.setSku("TEST-128-BLK");
        v1.setColor("Black");
        v1.setStorageGb(128);
        v1.setRamGb(6);
        v1.setPrice(new BigDecimal("19990000"));
        v1.setStockQuantity(10);
        p.addVariant(v1);

        ProductVariant v2 = new ProductVariant();
        v2.setSku("TEST-256-BLK");
        v2.setColor("Black");
        v2.setStorageGb(256);
        v2.setRamGb(6);
        v2.setPrice(new BigDecimal("22990000"));
        p.addVariant(v2);

        ProductImage img = new ProductImage();
        img.setUrl("https://example.com/test-phone.jpg");
        img.setPrimary(true);
        p.addImage(img);

        productRepo.saveAndFlush(p);

        Product found = productRepo.findWithVariantsBySlug("test-phone").orElseThrow();
        assertEquals(2, found.getVariants().size());
        assertTrue(found.isActive());
        assertNotNull(found.getCreatedAt());
        assertEquals(1, productRepo.findByBrandSlug("test-brand").size());
    }
}
