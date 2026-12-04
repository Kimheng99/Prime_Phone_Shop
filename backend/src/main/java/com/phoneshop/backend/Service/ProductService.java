package com.phoneshop.backend.Service;

import com.phoneshop.backend.dto.PageResponse;
import com.phoneshop.backend.dto.ProductDetailDto;
import com.phoneshop.backend.dto.ProductSummaryDto;
import com.phoneshop.backend.entity.Product;
import com.phoneshop.backend.mapper.ProductMapper;
import com.phoneshop.backend.repository.ProductRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly=true)
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public PageResponse<ProductSummaryDto> getProducts(String q, Pageable pageable) {
        Page<Product> products = (q == null || q.isBlank())
                ? productRepository.findByActiveTrue(pageable)
                : productRepository.findByActiveTrueAndNameContainingIgnoreCase(q.trim(), pageable);
        return PageResponse.from(products.map(productMapper::toSummary));
    }

    public ProductDetailDto getProduct(Long id) {
        Product p = productRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found: " + id));
        return productMapper.toDetail(p);
    }
}
