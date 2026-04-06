package com.example.composytetype.projection;

import com.example.composytetype.dto.TranslatedNameNative;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public interface ProductNativeProjection {

    Long getId();

    String getName();

    @JsonProperty("translatedName")
    TranslatedNameNative getNameTranslations();

    LocalDateTime getRowCreatedAt();
}
