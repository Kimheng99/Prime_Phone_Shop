package com.phoneshop.backend.controller;

import com.phoneshop.backend.Service.ProductService;
import com.phoneshop.backend.dto.PageResponse;
import com.phoneshop.backend.dto.ProductDetailDto;
import com.phoneshop.backend.dto.ProductSummaryDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /** List active products. Optional {@code q} searches by product name (case-insensitive). */
    @GetMapping
    public ResponseEntity<PageResponse<ProductSummaryDto>> list(
            @RequestParam(required = false) String q,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(productService.getProducts(q, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDetailDto> detail(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProduct(id));
    }
}
