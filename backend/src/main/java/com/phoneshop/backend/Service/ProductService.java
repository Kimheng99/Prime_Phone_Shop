package com.phoneshop.backend.Service;

import com.phoneshop.backend.dto.ProductDetailDto;
import com.phoneshop.backend.dto.ProductSummaryDto;
import com.phoneshop.backend.entity.Product;
import com.phoneshop.backend.mapper.ProductMapper;
import com.phoneshop.backend.repository.ProductRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly=true)
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public List<ProductSummaryDto> getProducts() {
        return productRepository.findByActiveTrue().stream()
                .map(productMapper::toSummary)
                .toList();
    }

    public ProductDetailDto getProduct(Long id) {
        Product p = productRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found: " + id));
        return productMapper.toDetail(p);
    }
}
