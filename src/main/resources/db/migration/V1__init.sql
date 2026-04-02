CREATE TYPE translation_type AS (
    pt TEXT,
    en TEXT,
    es TEXT
);

CREATE TABLE product (
    id               BIGSERIAL         PRIMARY KEY,
    default_name     VARCHAR           NOT NULL,
    name_translations translation_type  NOT NULL,
    row_created_at   TIMESTAMPTZ       NOT NULL DEFAULT now()
);
