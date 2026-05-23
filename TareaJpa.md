# Tarea: integrar JPA con PostgreSQL y CRUD completo

Este documento resume la implementacion realizada para el incremento JPA del proyecto.

## Objetivo

Agregar Spring Data JPA, conectar PostgreSQL mediante propiedades, definir dos entidades relacionadas y exponer APIs REST con CRUD completo usando buenas practicas.

## Dependencias

El `pom.xml` incluye:

- `spring-boot-starter-data-jpa`
- `postgresql`
- `h2` para pruebas automatizadas y demo local

No se eliminaron las dependencias previas de `web`, `validation`, `springdoc` y tests.

## Configuracion de base de datos

El proyecto usa `server.port=8081`.

Para facilitar pruebas locales, `application.properties` usa H2 en memoria con modo PostgreSQL:

```properties
spring.datasource.url=jdbc:h2:mem:springboot_api_demo;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

Para PostgreSQL se incluye `application-postgres.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/workshop_jpa
spring.datasource.username=${DB_USER:postgres}
spring.datasource.password=${DB_PASSWORD:postgres}
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.hibernate.ddl-auto=update
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

`ddl-auto=update` se usa porque es practico en desarrollo: Hibernate sincroniza las tablas con las entidades al arrancar. En produccion real seria mejor usar `validate` junto con migraciones externas como Flyway o Liquibase.

Ejecutar con PostgreSQL:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

## Entidades JPA

Se implementaron dos entidades con relacion clara:

| Entidad principal | Entidad relacionada | Relacion |
| --- | --- | --- |
| `Categoria` | `Producto` | Una categoria tiene muchos productos |

Paquetes usados:

- `com.ejemplo.demo.domain.model`
- `com.ejemplo.demo.domain.repository`
- `com.ejemplo.demo.domain.service`
- `com.ejemplo.demo.api.controller`
- `com.ejemplo.demo.api.dto`

Las entidades usan `@Table`, campos obligatorios, restricciones de longitud y auditoria basica con `creadoEn` / `actualizadoEn`.

## Endpoints de categorias

```bash
curl -s -X POST http://localhost:8081/api/v1/categorias \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Bebidas","descripcion":"Gaseosas y jugos"}'
```

```bash
curl -s http://localhost:8081/api/v1/categorias
```

```bash
curl -s http://localhost:8081/api/v1/categorias/1
```

```bash
curl -s -X PUT http://localhost:8081/api/v1/categorias/1 \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Bebidas frias","descripcion":"Actualizado"}'
```

```bash
curl -s -o /dev/null -w "%{http_code}\n" -X DELETE http://localhost:8081/api/v1/categorias/1
```

## Endpoints de productos

```bash
curl -s -X POST http://localhost:8081/api/v1/productos \
  -H "Content-Type: application/json" \
  -d '{"sku":"BEB-001","nombre":"Jugo de naranja","precio":12.50,"existencias":25,"categoriaId":1}'
```

```bash
curl -s http://localhost:8081/api/v1/productos
```

```bash
curl -s http://localhost:8081/api/v1/productos/1
```

```bash
curl -s -X PUT http://localhost:8081/api/v1/productos/1 \
  -H "Content-Type: application/json" \
  -d '{"sku":"BEB-002","nombre":"Jugo de manzana","precio":15.00,"existencias":10,"categoriaId":1}'
```

```bash
curl -s -o /dev/null -w "%{http_code}\n" -X DELETE http://localhost:8081/api/v1/productos/1
```

## Verificacion

```bash
mvn test
```

Las pruebas validan:

- creacion valida con `201` y header `Location`;
- validacion fallida con `400`;
- recurso inexistente con `404`;
- CRUD completo de categorias;
- CRUD completo de productos relacionados con categorias.
