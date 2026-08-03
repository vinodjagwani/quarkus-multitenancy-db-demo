-- pg-5433 hosts the __bootstrap (postgres) and tenant1 databases.
CREATE DATABASE tenant1 OWNER user1;

\connect tenant1
CREATE TABLE products (id BIGSERIAL PRIMARY KEY, name VARCHAR(255), price DOUBLE PRECISION);
INSERT INTO products (name, price) VALUES ('Anvil', 49.99), ('Sugar', 129.00);

\connect postgres
CREATE TABLE IF NOT EXISTS products (id BIGSERIAL PRIMARY KEY, name VARCHAR(255), price DOUBLE PRECISION);
