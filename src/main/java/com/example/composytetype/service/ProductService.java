package com.example.composytetype.service;

import com.example.composytetype.domain.Language;
import com.example.composytetype.domain.Translation;
import com.example.composytetype.dto.ProductRequest;
import com.example.composytetype.dto.ProductResponse;
import com.example.composytetype.entity.ProductEntity;
import com.example.composytetype.projection.ProductNativeProjection;
import com.example.composytetype.repository.ProductRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public List<ProductResponse> findAll(Language language) {
        return repository.findAll().stream()
            .map(entity -> ProductResponse.from(entity, language))
            .toList();
    }

    public ProductResponse findById(Long id, Language language) {
        return repository.findById(id)
            .map(entity -> ProductResponse.from(entity, language))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + id));
    }

    public Slice<ProductNativeProjection> findAllNative(Language language, Pageable pageable) {
        return repository.findAllNative(language.name(), pageable);
    }

    public ProductResponse create(ProductRequest request) {
        Translation translation = new Translation(
            request.namePt(),
            request.nameEn(),
            request.nameEs(),
            request.defaultName()
        );
        ProductEntity entity = new ProductEntity();
        entity.setName(translation);
        return ProductResponse.from(repository.save(entity), Language.PT);
    }
}
