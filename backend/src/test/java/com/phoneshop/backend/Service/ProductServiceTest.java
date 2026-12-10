package com.phoneshop.backend.Service;

import com.phoneshop.backend.dto.BrandDto;
import com.phoneshop.backend.dto.CategoryDto;
import com.phoneshop.backend.dto.PageResponse;
import com.phoneshop.backend.dto.ProductDetailDto;
import com.phoneshop.backend.dto.ProductSummaryDto;
import com.phoneshop.backend.entity.Product;
import com.phoneshop.backend.exception.ResourceNotFoundException;
import com.phoneshop.backend.mapper.ProductMapper;
import com.phoneshop.backend.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    ProductRepository productRepository;

    @Mock
    ProductMapper productMapper;

    @InjectMocks
    ProductService productService;

    private static Product product(long id, String name) {
        Product p = new Product();
        p.setId(id);
        p.setName(name);
        return p;
    }

    private static ProductSummaryDto summary(Product p) {
        return new ProductSummaryDto(p.getId(), p.getName(), "slug-" + p.getId(),
                "Apple", "Smartphones", new BigDecimal("19990000.00"), null);
    }

    // ---------- getProducts ----------

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void getProductsWithoutQueryListsAllActiveProducts(String q) {
        Pageable pageable = PageRequest.of(0, 20);
        Product iphone = product(1L, "iPhone 15");
        when(productRepository.findByActiveTrue(pageable))
                .thenReturn(new PageImpl<>(List.of(iphone), pageable, 1));
        when(productMapper.toSummary(iphone)).thenReturn(summary(iphone));

        PageResponse<ProductSummaryDto> result = productService.getProducts(q, pageable);

        assertEquals(1, result.content().size());
        assertEquals("iPhone 15", result.content().get(0).name());
        verify(productRepository, never())
                .findByActiveTrueAndNameContainingIgnoreCase(anyString(), any(Pageable.class));
    }

    @Test
    void getProductsWithQuerySearchesByTrimmedName() {
        Pageable pageable = PageRequest.of(0, 20);
        Product iphone = product(1L, "iPhone 15");
        when(productRepository.findByActiveTrueAndNameContainingIgnoreCase("iphone", pageable))
                .thenReturn(new PageImpl<>(List.of(iphone), pageable, 1));
        when(productMapper.toSummary(iphone)).thenReturn(summary(iphone));

        PageResponse<ProductSummaryDto> result = productService.getProducts("  iphone  ", pageable);

        assertEquals(List.of(summary(iphone)), result.content());
        verify(productRepository, never()).findByActiveTrue(any(Pageable.class));
    }

    @Test
    void getProductsMapsPageMetadata() {
        Pageable pageable = PageRequest.of(1, 2);
        Product a = product(3L, "Galaxy S24");
        Product b = product(4L, "Pixel 9");
        // 5 elements total, page size 2 -> 3 pages, page 1 is not the last
        Page<Product> page = new PageImpl<>(List.of(a, b), pageable, 5);
        when(productRepository.findByActiveTrue(pageable)).thenReturn(page);
        when(productMapper.toSummary(a)).thenReturn(summary(a));
        when(productMapper.toSummary(b)).thenReturn(summary(b));

        PageResponse<ProductSummaryDto> result = productService.getProducts(null, pageable);

        assertEquals(List.of(summary(a), summary(b)), result.content());
        assertEquals(1, result.page());
        assertEquals(2, result.size());
        assertEquals(5, result.totalElements());
        assertEquals(3, result.totalPages());
        assertEquals(false, result.last());
    }

    @Test
    void getProductsReturnsEmptyPageWhenNothingMatches() {
        Pageable pageable = PageRequest.of(0, 20);
        when(productRepository.findByActiveTrueAndNameContainingIgnoreCase("nokia", pageable))
                .thenReturn(Page.empty(pageable));

        PageResponse<ProductSummaryDto> result = productService.getProducts("nokia", pageable);

        assertTrue(result.content().isEmpty());
        assertEquals(0, result.totalElements());
        assertTrue(result.last());
        verify(productMapper, never()).toSummary(any());
    }

    // ---------- getProduct ----------

    @Test
    void getProductReturnsMappedDetail() {
        Product iphone = product(1L, "iPhone 15");
        ProductDetailDto detail = new ProductDetailDto(1L, "iPhone 15", "iphone-15", "desc",
                new BrandDto(1L, "Apple", "apple", null),
                new CategoryDto(1L, "Smartphones", "smartphones"),
                List.of(), List.of());
        when(productRepository.findWithDetailsById(1L)).thenReturn(Optional.of(iphone));
        when(productMapper.toDetail(iphone)).thenReturn(detail);

        ProductDetailDto result = productService.getProduct(1L);

        assertSame(detail, result);
    }

    @Test
    void getProductThrowsResourceNotFoundWhenMissing() {
        when(productRepository.findWithDetailsById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> productService.getProduct(99L));

        assertEquals("Product with id 99 not found", ex.getMessage());
        verify(productMapper, never()).toDetail(any());
    }
}
