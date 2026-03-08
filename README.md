# poc-multi-tenant

This project uses Quarkus, the Supersonic Subatomic Java Framework.

If you want to learn more about Quarkus, please visit its website: <https://quarkus.io/>.

## Running the application in dev mode

You can run your application in dev mode that enables live coding using:

```shell script
./mvnw quarkus:dev
```

> **_NOTE:_**  Quarkus now ships with a Dev UI, which is available in dev mode only at <http://localhost:8080/q/dev/>.

## Packaging and running the application

The application can be packaged using:

```shell script
./mvnw package
```

It produces the `quarkus-run.jar` file in the `target/quarkus-app/` directory.
Be aware that it’s not an _über-jar_ as the dependencies are copied into the `target/quarkus-app/lib/` directory.

The application is now runnable using `java -jar target/quarkus-app/quarkus-run.jar`.

If you want to build an _über-jar_, execute the following command:

```shell script
./mvnw package -Dquarkus.package.jar.type=uber-jar
```

The application, packaged as an _über-jar_, is now runnable using `java -jar target/*-runner.jar`.

## Creating a native executable

You can create a native executable using:

```shell script
./mvnw package -Dnative
```

Or, if you don't have GraalVM installed, you can run the native executable build in a container using:

```shell script
./mvnw package -Dnative -Dquarkus.native.container-build=true
```

You can then execute your native executable with: `./target/poc-multi-tenant-1.0.0-SNAPSHOT-runner`

If you want to learn more about building native executables, please consult <https://quarkus.io/guides/maven-tooling>.

## Related Guides

- REST ([guide](https://quarkus.io/guides/rest)): A Jakarta REST implementation utilizing build time processing and Vert.x. This extension is not compatible with the quarkus-resteasy extension, or any of the extensions that depend on it.
- Flyway ([guide](https://quarkus.io/guides/flyway)): Handle your database schema migrations
- JDBC Driver - PostgreSQL ([guide](https://quarkus.io/guides/datasource)): Connect to the PostgreSQL database via JDBC

## Provided Code

### REST

Easily start your REST Web Services

[Related guide section...](https://quarkus.io/guides/getting-started-reactive#reactive-jax-rs-resources)

---

## Documentación: PoC Multi-Tenant (Schema Isolation)

Esta Prueba de Concepto (PoC) implementa una arquitectura Multi-Tenant donde **cada cliente u organización (tenant) posee su propio esquema aislado** dentro de la misma base de datos de PostgreSQL.

### Características Principales

1. **Hibernate ORM con Panache**: Se utiliza el patrón Active Record de Panache (`Employee extends PanacheEntityBase`). El ORM enruta de forma transparente las operaciones CRUD hacia el esquema correspondiente al tenant activo.
2. **Resolución de Tenants (Resolver)**: Un componente personalizado intercepte todas las peticiones HTTP (`CustomTenantResolver`), lee el header `x-tenant` y configura automáticamente el esquema predeterminado en la sesión actual de Hibernate.
3. **Creación Dinámica de Tenants**: Un endpoint específico permite dar de alta nuevos tenants en tiempo real. Esto dispara programáticamente la creación del schema en Postgres y ejecuta Flyway.
4. **Migraciones Automáticas en el Arranque**: Gracias a un listener conectado al `StartupEvent` de Quarkus, la aplicación inspecciona localmente cuántos esquemas `tenant_*` existen, y ejecuta Flyway sobre todos ellos. Esto garantiza que nuevas migraciones (v.g. agregar nuevas columnas a tablas existentes) se propaguen a todos los clientes al reiniciar.

### Endpoints Disponibles

**Creación de un nuevo Tenant:**
```bash
curl -X POST http://localhost:8080/tenants \
  -H "Content-Type: application/json" \
  -d '{"tenantName": "tenant_alpha"}'
```
> *Esto auto-creará un esquema `tenant_alpha` en PostgreSQL y correrá las migraciones Flyway (tablas: employee, etc).*

**Creación de Empleados dentro de un Tenant:**
```bash
curl -X POST http://localhost:8080/employees \
  -H "Content-Type: application/json" \
  -H "x-tenant: tenant_alpha" \
  -d '{"nombre": "Bruce", "apellido": "Wayne", "edad": 35}'
```

**Consultar Empleados de un Tenant específico:**
```bash
curl -X GET http://localhost:8080/employees \
  -H "x-tenant: tenant_alpha"
```
> *Si cambias el valor del header `x-tenant` (ejemplo: `x-tenant: tenant_omega`), verás resultados completamente distintos y aislados.*
