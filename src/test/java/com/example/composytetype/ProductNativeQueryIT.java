package com.example.composytetype;

import com.example.composytetype.dto.ProductRequest;
import com.example.composytetype.repository.ProductRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class ProductNativeQueryIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("app.datasource.url", postgres::getJdbcUrl);
        registry.add("app.datasource.username", postgres::getUsername);
        registry.add("app.datasource.password", postgres::getPassword);
    }

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ProductRepository repository;

    @Autowired
    ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    void shouldCreateProductWithNamesInMultipleLanguages() throws Exception {
        var request = new ProductRequest(
            "Default Name",
            "Produto em Português",
            "Product in English",
            "Producto en Español"
        );

        mockMvc.perform(post("/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpectAll(
                status().isCreated(),
                jsonPath("$.id", notNullValue()),
                jsonPath("$.translatedName.pt", is("Produto em Português")),
                jsonPath("$.translatedName.en", is("Product in English")),
                jsonPath("$.translatedName.es", is("Producto en Español"))
            );
    }

    @Test
    void shouldListProductsWithNameResolvedByLanguage() throws Exception {
        createProduct("Default Name", "Produto em Português", "Product in English", "Producto en Español");

        mockMvc.perform(get("/products").queryParam("language", "PT"))
            .andExpectAll(
                status().isOk(),
                jsonPath("$", hasSize(1)),
                jsonPath("$[0].name", is("Produto em Português"))
            );

        mockMvc.perform(get("/products").queryParam("language", "EN"))
            .andExpectAll(
                status().isOk(),
                jsonPath("$", hasSize(1)),
                jsonPath("$[0].name", is("Product in English"))
            );
    }

    @Test
    void shouldListProductsNativeQuery() throws Exception {
        createProduct("Default Name", "Produto em Português", "Product in English", "Producto en Español");

        mockMvc.perform(get("/products/get-all-native-query").queryParam("language", "PT"))
            .andExpectAll(
                status().isOk(),
                jsonPath("$.content[0].name", is("Produto em Português")),
                jsonPath("$.content[0].translatedName.pt", is("Produto em Português")),
                jsonPath("$.content[0].translatedName.en", is("Product in English")),
                jsonPath("$.content[0].translatedName.es", is("Producto en Español"))
            );
    }

    private void createProduct(String defaultName, String pt, String en, String es) throws Exception {
        mockMvc.perform(post("/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new ProductRequest(defaultName, pt, en, es))))
            .andExpect(status().isCreated());
    }
}
