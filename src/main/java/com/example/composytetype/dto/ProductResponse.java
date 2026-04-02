package com.example.composytetype.dto;

import com.example.composytetype.domain.Language;
import com.example.composytetype.entity.ProductEntity;

import java.time.LocalDateTime;

public record ProductResponse(Long id, String name, TranslatedName translatedName, LocalDateTime rowCreatedAt) {

    public static ProductResponse from(ProductEntity entity, Language language) {
        return new ProductResponse(
            entity.getId(),
            entity.getName().get(language),
            new TranslatedName(
                entity.getName().pt(),
                entity.getName().en(),
                entity.getName().es()
            ),
            entity.getRowCreatedAt()
        );
    }
}
