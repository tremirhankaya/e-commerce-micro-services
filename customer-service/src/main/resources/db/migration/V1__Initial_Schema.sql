

CREATE TABLE customers (
                           id BIGSERIAL PRIMARY KEY,
                           first_name VARCHAR(100) NOT NULL,
                           last_name VARCHAR(100) NOT NULL,
                           email VARCHAR(150) NOT NULL,
                           phone VARCHAR(30),
                           street VARCHAR(255),
                           city VARCHAR(100),
                           state VARCHAR(100),
                           postal_code VARCHAR(20),
                           country VARCHAR(100)
);

CREATE UNIQUE INDEX uk_customers_email ON customers (email);