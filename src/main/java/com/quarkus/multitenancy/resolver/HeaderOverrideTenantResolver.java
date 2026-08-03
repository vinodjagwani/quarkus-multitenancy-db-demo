package com.quarkus.multitenancy.resolver;

import io.quarkiverse.multitenancy.core.runtime.api.TenantResolution;
import io.quarkiverse.multitenancy.core.runtime.api.TenantResolutionContext;
import io.quarkiverse.multitenancy.core.runtime.api.TenantResolver;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.container.ContainerRequestContext;

/**
 * Custom resolver that runs before the built-in path/header/cookie chain and
 * forces a tenant when {@code X-Tenant-Override} is present.
 */
@ApplicationScoped
public class HeaderOverrideTenantResolver implements TenantResolver {

  private static final String OVERRIDE_HEADER = "X-Tenant-Override";

  @Override
  public TenantResolution resolve(final TenantResolutionContext context) {
    return context
        .get(ContainerRequestContext.class)
        .map(request -> request.getHeaderString(OVERRIDE_HEADER))
        .filter(value -> value != null && !value.isBlank())
        .map(TenantResolution::resolved)
        .orElseGet(TenantResolution::notApplicable);
  }
}
