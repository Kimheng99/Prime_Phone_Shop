package com.phoneshop.backend;

import com.phoneshop.backend.entity.*;
import com.phoneshop.backend.repository.BrandRepository;
import com.phoneshop.backend.repository.CategoryRepository;
import com.phoneshop.backend.repository.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DevSeeder implements CommandLineRunner {

    private final BrandRepository brandRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (productRepository.count() > 0) return;

        Brand apple = brandRepository.save(
                new Brand("Apple", "apple")
        );

        Category phones = categoryRepository.save(
                new Category("Smartphones", "smartphones")
        );

        Product p = new Product();
        p.setBrand(apple);
        p.setCategory(phones);
        p.setName("iPhone 15");
        p.setSlug("iphone-15");
        p.setDescription("Apple flagship");

        ProductVariant v = new ProductVariant();
        v.setSku("IP15-128-BLK");
        v.setColor("Black");
        v.setStorageGb(128);
        v.setRamGb(6);
        v.setPrice(new BigDecimal("799.00"));
        v.setStockQuantity(10);

        p.addVariant(v);

        ProductImage img = new ProductImage();
        img.setUrl("https://example.com/iphone15.jpg");
        img.setPrimary(true);

        p.addImage(img);

        productRepository.save(p);
    }
}
