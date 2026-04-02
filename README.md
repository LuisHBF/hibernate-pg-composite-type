# hibernate-pg-composite-type

A proof of concept demonstrating how to map a PostgreSQL composite type to a Java Value Object using **Hibernate 6 `CompositeUserType`** with **Spring Boot 3**.

## Objective

PostgreSQL supports [composite types](https://www.postgresql.org/docs/current/rowtypes.html) — structured column types composed of multiple fields. Hibernate does not map these out of the box.

This project shows how to bridge that gap by implementing `CompositeUserType<T>` to map **two table columns** (`default_name` + `name_translations`) into a single immutable Value Object (`Translation`) on the entity side, with full read/write support.

## Key concept

```
DB columns                        Java
─────────────────────────────     ──────────────────────────────────
default_name   VARCHAR        ╮
                               ├─► Translation(pt, en, es, defaultName)
name_translations translation_type ╯
```

The `translation_type` is a PostgreSQL composite type with three text fields (`pt`, `en`, `es`). The `Translation` record encapsulates the fallback logic: if a translation for the requested language is null, it falls back to `default_name`.

## Stack

- Java 21
- Spring Boot 3.3
- Spring Data JPA + Hibernate 6
- PostgreSQL 16 (via Docker Compose)
- Flyway
- Testcontainers (integration tests)

## Running locally

**Prerequisites:** Docker, Java 21

```bash
# Start PostgreSQL
docker compose up -d

# Run the application
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080`.

## API

### Create a product

```bash
curl -s -X POST http://localhost:8080/products \
  -H "Content-Type: application/json" \
  -d '{
    "defaultName": "Fallback",
    "namePt": "Produto em Português",
    "nameEn": "Product in English",
    "nameEs": "Producto en Español"
  }' | jq
```

### List products (resolved by language)

```bash
curl -s "http://localhost:8080/products?language=EN" | jq
```

The optional `language` query parameter accepts `PT`, `EN`, or `ES` (default: `PT`). The response includes both the resolved `name` and the full `translatedName` object:

```json
{
  "id": 1,
  "name": "Product in English",
  "translatedName": {
    "pt": "Produto em Português",
    "en": "Product in English",
    "es": "Producto en Español"
  },
  "rowCreatedAt": "2026-04-02T20:00:00"
}
```

### Get by ID

```bash
curl -s "http://localhost:8080/products/1?language=PT" | jq
```

## Running tests

Integration tests use Testcontainers to spin up a real PostgreSQL instance.

```bash
./mvnw test
```

## Project structure

```
src/main/java/.../
  config/
    DataSourceProperties.java   # @ConfigurationProperties for datasource
    DataSourceConfig.java
  domain/
    Language.java               # PT | EN | ES enum
    Translation.java            # Value Object (record)
    TranslationCompositeUserType.java  # Hibernate CompositeUserType implementation
  entity/
    ProductEntity.java
  dto/
    ProductRequest.java
    ProductResponse.java
    TranslatedName.java
  repository/
    ProductRepository.java
  service/
    ProductService.java
  controller/
    ProductController.java
```

## The interesting part

`TranslationCompositeUserType` is where the mapping happens. It implements two core methods:

- **`instantiate`** — reads `default_name` (String) and `name_translations` (PGobject) from JDBC and builds a `Translation` record, parsing the PostgreSQL composite literal `(pt_val,en_val,es_val)`.
- **`getPropertyValue`** — extracts each property back from the `Translation` record for writing, serializing translations back into a `PGobject` with `type="translation_type"`.

One non-obvious detail: Hibernate orders embeddable properties **alphabetically**, so `defaultName` is index `0` and `translations` is index `1`.
