package com.phoneshop.backend.repository;

import com.phoneshop.backend.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findBySlug(String slug);
    List<Product> findByBrandSlug(String brandSlug);
    @Query("""
        select p from Product p
        left join fetch p.variants
        where p.slug = :slug
        """)
    Optional<Product> findWithVariantsBySlug(@Param("slug") String slug);
    @EntityGraph(attributePaths = {"brand", "category"})
    Page<Product> findByActiveTrue(Pageable pageable);

    @EntityGraph(attributePaths = {"brand", "category"})
    Page<Product> findByActiveTrueAndNameContainingIgnoreCase(String name, Pageable pageable);

    @EntityGraph(attributePaths = {"brand", "category", "variants"})
    Optional<Product> findWithDetailsById(Long id);
}
