package com.quarkus.multitenancy.seed;

import com.quarkus.multitenancy.dto.NewProduct;
import com.quarkus.multitenancy.entity.Product;
import io.quarkiverse.multitenancy.core.runtime.context.TenantContext;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.control.ActivateRequestContext;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import java.util.List;

/**
 * Seeds one tenant's database.
 *
 * <p>Each call activates a request context, pins the {@link TenantContext} to
 * the target tenant, and runs inside a transaction — so the ORM bridge routes
 * the connection to that tenant's datasource. The table is created on demand
 * (schema management is off; each tenant DB is provisioned here) and the rows
 * are inserted in a single batch.
 */
@ApplicationScoped
public class TenantSeeder {

  private static final String DDL =
      "create table if not exists products "
          + "(id bigint auto_increment primary key, name varchar(255), price double)";

  @Inject TenantContext tenantContext;

  @Inject EntityManager em;

  @ActivateRequestContext
  @Transactional
  public void seed(final String tenant, final List<NewProduct> products) {
    tenantContext.setTenantId(tenant);
    em.createNativeQuery(DDL).executeUpdate();
    if (Product.count() > 0) {
      return; // already seeded (e.g. Postgres variant seeded via init scripts)
    }
    final List<Product> entities = products.stream().map(TenantSeeder::toEntity).toList();
    Product.persist(entities);
  }

  private static Product toEntity(final NewProduct source) {
    final Product product = new Product();
    product.name = source.name();
    product.price = source.price();
    return product;
  }
}
