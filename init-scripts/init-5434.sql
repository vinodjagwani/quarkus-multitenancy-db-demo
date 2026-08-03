-- pg-5434 hosts the tenant2 database.
\connect tenant2
CREATE TABLE products (id BIGSERIAL PRIMARY KEY, name VARCHAR(255), price DOUBLE PRECISION);
INSERT INTO products (name, price) VALUES ('Product 1', 999999.00), ('Product 2', 42.00);
