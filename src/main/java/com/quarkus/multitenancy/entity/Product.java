package com.quarkus.multitenancy.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * A catalog item.
 *
 * <p>Unlike the DISCRIMINATOR demo, there is no {@code @TenantId} column here.
 * With Hibernate DATABASE multitenancy each tenant lives in its own physical
 * database, so isolation comes from routing the connection to the tenant's
 * datasource — the resolved tenant id <em>is</em> the datasource name.
 */
@Entity
@Table(name = "products")
public class Product extends PanacheEntityBase {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  public Long id;

  public String name;

  public double price;
}
