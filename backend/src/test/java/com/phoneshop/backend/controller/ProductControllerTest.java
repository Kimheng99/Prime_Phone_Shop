package com.phoneshop.backend.controller;

import com.phoneshop.backend.Service.ProductService;
import com.phoneshop.backend.dto.PageResponse;
import com.phoneshop.backend.dto.ProductSummaryDto;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Security filters are disabled here: no SecurityConfig exists yet (Phase 3).
@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProductControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ProductService productService;

    private static final ProductSummaryDto IPHONE = new ProductSummaryDto(
            1L, "iPhone 15", "iphone-15", "Apple", "Smartphones",
            new BigDecimal("19990000.00"), "https://example.com/iphone15.jpg");

    @Test
    void listReturnsPageResponseWithDefaults() throws Exception {
        when(productService.getProducts(isNull(), any(Pageable.class)))
                .thenReturn(new PageResponse<>(List.of(IPHONE), 0, 20, 1, 1, true));

        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("iPhone 15"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.last").value(true));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(productService).getProducts(isNull(), captor.capture());
        assertEquals(0, captor.getValue().getPageNumber());
        assertEquals(20, captor.getValue().getPageSize());
        assertEquals(Sort.Direction.DESC, captor.getValue().getSort().getOrderFor("createdAt").getDirection());
    }

    @Test
    void listPassesSearchQueryAndPaging() throws Exception {
        when(productService.getProducts(eq("iphone"), any(Pageable.class)))
                .thenReturn(new PageResponse<>(List.of(IPHONE), 1, 5, 6, 2, true));

        mockMvc.perform(get("/api/v1/products").param("q", "iphone").param("page", "1").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(5));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(productService).getProducts(eq("iphone"), captor.capture());
        assertEquals(1, captor.getValue().getPageNumber());
        assertEquals(5, captor.getValue().getPageSize());
    }

    @Test
    void listCapsPageSizeAt100() throws Exception {
        when(productService.getProducts(isNull(), any(Pageable.class)))
                .thenReturn(new PageResponse<>(List.of(), 0, 100, 0, 0, true));

        mockMvc.perform(get("/api/v1/products").param("size", "500"))
                .andExpect(status().isOk());

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(productService).getProducts(isNull(), captor.capture());
        assertEquals(100, captor.getValue().getPageSize());
    }

    @Test
    void detailReturns404WhenProductMissing() throws Exception {
        when(productService.getProduct(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: 99"));

        mockMvc.perform(get("/api/v1/products/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void oldPathIsGone() throws Exception {
        mockMvc.perform(get("/products"))
                .andExpect(status().isNotFound());
    }
}
