package com.example.composytetype;

import com.example.composytetype.dto.ProductRequest;
import com.example.composytetype.dto.ProductResponse;
import com.example.composytetype.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestClient;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class ProductIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("app.datasource.url", postgres::getJdbcUrl);
        registry.add("app.datasource.username", postgres::getUsername);
        registry.add("app.datasource.password", postgres::getPassword);
    }

    @LocalServerPort
    int port;

    @Autowired
    ProductRepository repository;

    RestClient restClient;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        restClient = RestClient.create("http://localhost:" + port);
    }

    @Test
    void shouldResolvePortugueseNameWhenLanguageIsPT() {
        createProduct();

        List<ProductResponse> products = findAll("PT");

        assertThat(products).hasSize(1);
        assertThat(products.get(0).name()).isEqualTo("Produto em Português");
        assertThat(products.get(0).translatedName().pt()).isEqualTo("Produto em Português");
        assertThat(products.get(0).translatedName().en()).isEqualTo("Product in English");
        assertThat(products.get(0).translatedName().es()).isEqualTo("Producto en Español");
    }

    @Test
    void shouldResolveEnglishNameWhenLanguageIsEN() {
        createProduct();

        List<ProductResponse> products = findAll("EN");

        assertThat(products).hasSize(1);
        assertThat(products.get(0).name()).isEqualTo("Product in English");
    }

    @Test
    void shouldResolveSpanishNameWhenLanguageIsES() {
        createProduct();

        List<ProductResponse> products = findAll("ES");

        assertThat(products).hasSize(1);
        assertThat(products.get(0).name()).isEqualTo("Producto en Español");
    }

    private void createProduct() {
        restClient.post()
            .uri("/products")
            .contentType(MediaType.APPLICATION_JSON)
            .body(new ProductRequest(
                "Fallback Name",
                "Produto em Português",
                "Product in English",
                "Producto en Español"
            ))
            .retrieve()
            .body(ProductResponse.class);
    }

    private List<ProductResponse> findAll(String language) {
        return restClient.get()
            .uri("/products?language={lang}", language)
            .retrieve()
            .body(new ParameterizedTypeReference<>() {});
    }
}
