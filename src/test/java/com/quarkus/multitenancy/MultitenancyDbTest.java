package com.quarkus.multitenancy;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@QuarkusTest
class MultitenancyDbTest {

  @Test
  @DisplayName("Resolves the tenant from the X-Tenant header")
  void testHeaderStrategyResolvesTenant() {
    given()
        .header("X-Tenant", "acme")
        .when()
        .get("/whoami")
        .then()
        .statusCode(200)
        .body("tenant", equalTo("acme"));
  }

  @Test
  @DisplayName("Resolves the tenant from a SaaS-style /t/<tenant> path")
  void testPathStrategyResolvesTenant() {
    given().when().get("/t/globex/whoami").then().statusCode(200).body("tenant", equalTo("globex"));
  }

  @Test
  @DisplayName("Custom override resolver wins over the built-in header chain")
  void testCustomResolverOverridesHeader() {
    given()
        .header("X-Tenant-Override", "globex")
        .header("X-Tenant", "acme")
        .when()
        .get("/whoami")
        .then()
        .statusCode(200)
        .body("tenant", equalTo("globex"));
  }

  @Test
  @DisplayName("Each tenant reads only its own physical database")
  void testTenantsReadOnlyTheirOwnDatabase() {
    given()
        .header("X-Tenant", "acme")
        .when()
        .get("/products")
        .then()
        .statusCode(200)
        .body("name", hasItem("Anvil"))
        .body("name", not(hasItem("Doomsday Timer")));

    given()
        .header("X-Tenant", "globex")
        .when()
        .get("/products")
        .then()
        .statusCode(200)
        .body("name", hasItem("Doomsday Timer"))
        .body("name", not(hasItem("Anvil")));
  }

  @Test
  @DisplayName("A created product is written to, and visible only in, the resolving tenant's database")
  void testCreatedProductIsScopedToTenantDatabase() {
    given()
        .header("X-Tenant", "acme")
        .contentType("application/json")
        .body("{\"name\":\"Giant Rubber Band\",\"price\":9.99}")
        .when()
        .post("/products")
        .then()
        .statusCode(200)
        .body("name", equalTo("Giant Rubber Band"));

    given()
        .header("X-Tenant", "acme")
        .when()
        .get("/products")
        .then()
        .statusCode(200)
        .body("name", hasItem("Giant Rubber Band"));

    given()
        .header("X-Tenant", "globex")
        .when()
        .get("/products")
        .then()
        .statusCode(200)
        .body("name", not(hasItem("Giant Rubber Band")));
  }
}
