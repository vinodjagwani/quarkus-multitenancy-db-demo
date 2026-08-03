package com.quarkus.multitenancy.dto;

/** Request body for creating a product. */
public record NewProduct(String name, double price) {}
