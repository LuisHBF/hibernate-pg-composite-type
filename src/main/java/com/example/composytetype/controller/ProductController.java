package com.example.composytetype.controller;

import com.example.composytetype.domain.Language;
import com.example.composytetype.dto.ProductRequest;
import com.example.composytetype.dto.ProductResponse;
import com.example.composytetype.projection.ProductNativeProjection;
import com.example.composytetype.service.ProductService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProductResponse> findAll(
            @RequestParam(defaultValue = "PT") Language language) {
        return service.findAll(language);
    }

    @GetMapping("/{id}")
    public ProductResponse findById(
            @PathVariable Long id,
            @RequestParam(defaultValue = "PT") Language language) {
        return service.findById(id, language);
    }

    @GetMapping("/get-all-native-query")
    public Slice<ProductNativeProjection> findAllNative(
            @RequestParam(defaultValue = "PT") Language language,
            Pageable pageable) {
        return service.findAllNative(language, pageable);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(@RequestBody ProductRequest request) {
        return service.create(request);
    }
}
