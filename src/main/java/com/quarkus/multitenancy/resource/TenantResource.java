package com.quarkus.multitenancy.resource;

import io.quarkiverse.multitenancy.core.runtime.context.TenantContext;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/** Reports the tenant resolved for the current request (touches no database). */
@Path("/")
public class TenantResource {

  @Inject TenantContext tenantContext;

  @GET
  @Path("/whoami")
  @Produces(MediaType.APPLICATION_JSON)
  public WhoAmI whoami() {
    return resolved();
  }

  @GET
  @Path("/t/{tenant}/whoami")
  @Produces(MediaType.APPLICATION_JSON)
  public WhoAmI whoamiByPath(@PathParam("tenant") final String resolvedByExtension) {
    return resolved();
  }

  private WhoAmI resolved() {
    final String tenant = tenantContext.getTenantId().orElse("public");
    return new WhoAmI(tenant, "Routed to the '" + tenant + "' datasource (DATABASE multitenancy)");
  }

  public record WhoAmI(String tenant, String note) {}
}
