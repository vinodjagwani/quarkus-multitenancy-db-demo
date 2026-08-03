package com.quarkus.multitenancy.seed;

import com.quarkus.multitenancy.dto.NewProduct;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import java.util.List;

/**
 * Populates each tenant's database at boot. Delegates to {@link TenantSeeder}
 * (a separate bean, so the {@code @ActivateRequestContext}/{@code @Transactional}
 * interceptors actually fire — self-invocation would bypass them).
 */
@ApplicationScoped
public class StartupSeeder {

  @Inject TenantSeeder seeder;

  void onStart(@Observes final StartupEvent event) {
    seeder.seed(
        "acme", List.of(new NewProduct("Anvil", 49.99), new NewProduct("Sugar", 129.00)));
    seeder.seed(
        "globex",
        List.of(
            new NewProduct("Product 1", 999999.00),
            new NewProduct("Product 2", 42.00)));
    seeder.seed("public", List.of(new NewProduct("Free Sample", 0.00)));
  }
}
