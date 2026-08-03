# Quarkus Multitenancy Demo — DATABASE mode (datasource-per-tenant)

Sibling of the DISCRIMINATOR/`@TenantId` demo. Same HTTP tenant resolution, but
here **each tenant gets its own physical database**. Isolation is enforced by
routing the JDBC connection to the tenant's datasource — the resolved tenant id
*is* the datasource name. No `@TenantId`, no `WHERE tenant_id`, no shared table.

## Stack

| | |
|---|---|
| Language | **Java 25** |
| Framework | **Quarkus 3.38.0** |
| Extensions | `quarkus-multitenancy-http` **0.1.0**, `quarkus-multitenancy-orm` **0.1.0** |
| Persistence | Hibernate ORM + Panache, **DATABASE** multitenancy |
| Runnable DB | one **H2** in-memory database per tenant (no Docker) |
| Production DB | one **PostgreSQL** per tenant (`docker-compose.yml`) |
| Package | `com.quarkus.multitenancy` |

## How it routes

```
[HTTP Request]
     ↓  custom → path → header → cookie → default
[TenantContext]  = "acme"
     ↓
[OrmTenantResolverAdapter]  (quarkus-multitenancy-orm)
     ↓  resolveTenantId() -> "acme"
[Hibernate ORM, multitenant=DATABASE]
     ↓  picks the datasource NAMED "acme"
[jdbc:.../acme]   ← physically separate DB; globex's rows are not even reachable
```

## Run it (H2 per tenant, nothing to install)

```bash
cd quarkus-multitenancy-db-demo
gradle quarkusDev
```

`TenantSeeder` provisions and seeds one in-memory H2 DB per tenant at startup
(`acme`, `globex`, `public`). Requires **JDK 25** + **Gradle 9.1.0**.

```bash
curl -s -H 'X-Tenant: acme'   localhost:8080/products   # Anvil, Sugar      (acme DB)
curl -s -H 'X-Tenant: globex' localhost:8080/products   # Product 1, Product 2   (globex DB)
curl -s localhost:8080/whoami                            # public (default) datasource

# create in acme's DB; globex's DB never sees it
curl -s -H 'X-Tenant: acme' -H 'Content-Type: application/json' \
     -d '{"name":"Giant Rubber Band","price":9.99}' localhost:8080/products
curl -s -H 'X-Tenant: globex' localhost:8080/products
```

Header / path (`/t/acme/products`) / cookie / `X-Tenant-Override` all resolve
exactly as in the DISCRIMINATOR demo.

## Run it (PostgreSQL per tenant — the docs config)

```bash
docker compose up -d
gradle quarkusDev -Dquarkus.profile=postgres
```

Databases, schema, and seed rows come from `init-scripts/`. Config lives in
[`application-postgres.properties`](src/main/resources/application-postgres.properties).

### The ORM configuration from the docs

> The ORM module integrates the resolved tenant with Quarkus Hibernate ORM
> multitenancy. For database-based multitenancy, enable Hibernate ORM
> multitenancy and define one datasource per tenant:

```properties
quarkus.hibernate-orm.multitenant=DATABASE

quarkus.datasource.__bootstrap.db-kind=postgresql
quarkus.datasource.__bootstrap.jdbc.url=jdbc:postgresql://localhost:5433/postgres
quarkus.datasource.__bootstrap.username=user1
quarkus.datasource.__bootstrap.password=pass1

quarkus.datasource.tenant1.db-kind=postgresql
quarkus.datasource.tenant1.jdbc.url=jdbc:postgresql://localhost:5433/tenant1
quarkus.datasource.tenant1.username=user1
quarkus.datasource.tenant1.password=pass1

quarkus.datasource.tenant2.db-kind=postgresql
quarkus.datasource.tenant2.jdbc.url=jdbc:postgresql://localhost:5434/tenant2
quarkus.datasource.tenant2.username=user2
quarkus.datasource.tenant2.password=pass2
```

— <https://docs.quarkiverse.io/quarkus-multitenancy/dev/#_orm_configuration>

> **Note on datasource names.** The docs name the datasources `tenant1` /
> `tenant2`. A datasource name must equal the **resolved tenant id**, so this
> demo names them `acme` / `globex` (what the HTTP layer resolves) while the
> JDBC URLs still point at the physical `tenant1` / `tenant2` databases.

## DISCRIMINATOR vs DATABASE — when to use which

| | DISCRIMINATOR (sibling demo) | DATABASE (this demo) |
|---|---|---|
| Physical layout | 1 DB, 1 table, `tenant_id` column | 1 DB **per tenant** |
| Isolation | Hibernate adds `WHERE tenant_id=?` | separate connection/datasource |
| Entity | `@TenantId` column | no tenant column |
| Cost / ops | cheapest, one schema to migrate | strongest isolation, N schemas |
| Best for | many small tenants | few tenants needing hard isolation / separate backups |

The **resolution layer is identical** across both — only the ORM strategy and
datasource wiring differ.

## Files worth reading

| File | What it shows |
|------|---------------|
| `application.properties` | DATABASE mode + one H2 datasource per tenant |
| `application-postgres.properties` | the Postgres production variant (docs config) |
| `entity/Product.java` | plain entity — **no** `@TenantId` |
| `resource/ProductResource.java` | tenant-unaware Panache CRUD |
| `seed/TenantSeeder.java` | seeds each tenant DB under an activated request context |
| `docker-compose.yml` + `init-scripts/` | Postgres-per-tenant production setup |

## Test

```bash
gradle test
```

`MultitenancyDbTest` (H2) verifies resolution strategies, the custom override,
and that each tenant reads/writes only its own database.

## Compatibility note

`quarkus-multitenancy-*` 0.1.0 is a **preview** release, pinned in
`gradle/libs.versions.toml` with `quarkus = "3.38.0"`. Schema management is off
(`schema-management.strategy=none`) because Hibernate does not reliably generate
schema across every tenant datasource in DATABASE mode — provisioning is done by
`TenantSeeder` (H2) or `init-scripts/` (Postgres), mirroring the extension's own
reference demo.
