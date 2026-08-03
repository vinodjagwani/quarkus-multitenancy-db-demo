package com.quarkus.multitenancy.resource;

import com.quarkus.multitenancy.dto.NewProduct;
import com.quarkus.multitenancy.entity.Product;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

/**
 * Per-tenant product catalog, backed by a per-tenant database.
 *
 * <p>No tenant handling here: the ORM bridge routes every query and insert to
 * the datasource named after the resolved tenant, so {@code Product.listAll()}
 * only ever sees the current tenant's own database.
 */
@Path("/")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductResource {

  @GET
  @Path("/products")
  public List<Product> list() {
    return Product.listAll();
  }

  @POST
  @Path("/products")
  @Transactional
  public Product add(final NewProduct body) {
    return create(body);
  }

  @GET
  @Path("/t/{tenant}/products")
  public List<Product> listByPath(@PathParam("tenant") final String resolvedByExtension) {
    return Product.listAll();
  }

  @POST
  @Path("/t/{tenant}/products")
  @Transactional
  public Product addByPath(
      @PathParam("tenant") final String resolvedByExtension, final NewProduct body) {
    return create(body);
  }

  private Product create(final NewProduct body) {
    final Product product = new Product();
    product.name = body.name();
    product.price = body.price();
    product.persist();
    return product;
  }
}
