package com.phoneshop.backend.controller;

import com.phoneshop.backend.Service.ProductService;
import com.phoneshop.backend.dto.ProductDetailDto;
import com.phoneshop.backend.dto.ProductSummaryDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public List<ProductSummaryDto> list() {
        return productService.getProducts();
    }

    @GetMapping("/{id}")
    public ProductDetailDto detail(@PathVariable Long id) {
        return productService.getProduct(id);
    }
}
