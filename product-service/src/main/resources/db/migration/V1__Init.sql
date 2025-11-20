CREATE TABLE IF NOT EXISTS products (

     id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255),
    price NUMERIC(38, 2),
    stock INTEGER NOT NULL,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6)

    );