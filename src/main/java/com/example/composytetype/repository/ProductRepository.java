package com.example.composytetype.repository;

import com.example.composytetype.entity.ProductEntity;
import com.example.composytetype.projection.ProductNativeProjection;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<ProductEntity, Long> {

    @Query(value = """
            SELECT p.id,
                   CASE
                       WHEN :language = 'PT' THEN COALESCE((p.name_translations).pt, p.default_name)
                       WHEN :language = 'EN' THEN COALESCE((p.name_translations).en, p.default_name)
                       WHEN :language = 'ES' THEN COALESCE((p.name_translations).es, p.default_name)
                       ELSE p.default_name
                   END AS name,
                   CAST(p.name_translations AS TEXT) AS name_translations,
                   p.row_created_at
            FROM product p
            """, nativeQuery = true)
    Slice<ProductNativeProjection> findAllNative(@Param("language") String language, Pageable pageable);
}
