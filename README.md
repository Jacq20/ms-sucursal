# ms-sucursales

**Perfulandia SPA — Microservicio de Gestión de Sucursales**
DSY1103 Desarrollo FullStack 1 · Evaluación Final Transversal · 2026

---

## Descripción del dominio

Perfulandia SPA opera sucursales físicas en Santiago (Barrio Meiggs), Concepción y Viña del Mar. Este microservicio gestiona el ciclo de vida completo de cada sucursal: registro, actualización de datos, configuración de horarios de atención por día de la semana y asignación de personal. Es el punto central de información de la red de tiendas de la empresa.

---

## Tecnologías

- Java 25 · Spring Boot 4.0.7 · Maven · Packaging WAR
- Spring Data JPA + Hibernate (persistencia real con MySQL)
- Bean Validation JSR 380 (validaciones de entrada)
- SLF4J (logs estructurados)
- springdoc-openapi 2.8.9 (Swagger)
- JUnit 5 + Mockito (pruebas unitarias)
- H2 en memoria (base de datos para tests)

---

## Puerto y base de datos

| Propiedad | Valor |
|---|---|
| Puerto | `8086` |
| Base de datos (MySQL) | `sucursales_db` |
| Swagger UI | `http://localhost:8086/doc/swagger-ui.html` |

---

## Diagrama de entidades

```
┌─────────────────────────────┐       ┌──────────────────────────────────┐
│           Sucursal           │  1    │             Horario              │
├─────────────────────────────┤──────>├──────────────────────────────────┤
│ id: Long (PK)               │       │ id: Long (PK)                    │
│ nombre: String @NotBlank    │       │ idSucursal: Long (FK → Sucursal) │
│ direccion: String @NotBlank │       │ diaSemana: DiaSemana (enum)      │
│ politicasLocales: String    │       │ horaApertura: Time               │
└─────────────────────────────┘       │ horaCierre: Time                 │
                                      └──────────────────────────────────┘

DiaSemana: LUNES | MARTES | MIERCOLES | JUEVES | VIERNES | SABADO | DOMINGO
```

Relación: Una `Sucursal` tiene muchos `Horario` (OneToMany). El cascade ALL asegura que al eliminar una sucursal se eliminen sus horarios asociados.

---

## Estructura del proyecto (patrón CSR)

```
ms-sucursales/
└── src/
    ├── main/
    │   ├── java/com/perfulandia/ms_sucursales/
    │   │   ├── controller/    ← Orquesta peticiones HTTP, delega al Service
    │   │   │   ├── SucursalController.java
    │   │   │   └── HorarioController.java
    │   │   ├── service/       ← Lógica de negocio y validaciones
    │   │   │   ├── SucursalService.java
    │   │   │   └── HorarioService.java
    │   │   ├── repository/    ← Acceso a datos via JpaRepository
    │   │   │   ├── SucursalRepository.java
    │   │   │   └── HorarioRepository.java
    │   │   ├── model/         ← Entidades JPA y enums
    │   │   │   ├── Sucursal.java
    │   │   │   ├── Horario.java
    │   │   │   └── DiaSemana.java
    │   │   ├── exception/
    │   │   │   └── GlobalExceptionHandler.java
    │   │   ├── dto/
    │   │   │   └── UsuarioDTO.java
    │   │   ├── config/
    │   │   │   └── RestTemplateConfig.java
    │   │   ├── MsSucursalesApplication.java
    │   │   └── ServletInitializer.java
    │   └── resources/
    │       └── application.properties
    └── test/
        ├── java/com/perfulandia/ms_sucursales/
        │   ├── service/
        │   │   ├── SucursalServiceTest.java
        │   │   └── HorarioServiceTest.java
        │   └── controller/
        │       ├── SucursalControllerTest.java
        │       └── HorarioControllerTest.java
        └── resources/
            └── application-test.properties
```

---

## Endpoints REST

| Método | Ruta | Descripción | Código OK |
|--------|------|-------------|-----------|
| `POST` | `/api/v1/sucursales` | Dar de alta una sucursal | 200 |
| `GET` | `/api/v1/sucursales` | Listar todas las sucursales | 200 |
| `PUT` | `/api/v1/sucursales/{id}` | Actualizar datos de una sucursal | 200 |
| `PUT` | `/api/v1/sucursales/{id}/personal/{idUsuario}` | Asignar personal a sucursal | 204 |
| `PUT` | `/api/v1/sucursales/{idSucursal}/horarios` | Actualizar horarios | 204 |
| `GET` | `/api/v1/sucursales/{idSucursal}/horarios` | Obtener horarios de sucursal | 200 |

### Ejemplo POST `/api/v1/sucursales`

Request:
```json
{
  "nombre": "Sucursal Meiggs",
  "direccion": "Barrio Meiggs, Santiago",
  "politicasLocales": "No se aceptan cambios sin boleta"
}
```

Response 200:
```json
{
  "id": 1,
  "nombre": "Sucursal Meiggs",
  "direccion": "Barrio Meiggs, Santiago",
  "politicasLocales": "No se aceptan cambios sin boleta",
  "horarios": []
}
```

Response 400 (campo inválido):
```json
{
  "nombre": "El nombre es obligatorio"
}
```

Response 400 (sucursal no encontrada):
```
No existe la sucursal
```

---

## Reglas de negocio

| Método | Regla |
|--------|-------|
| `darAltaSucursal()` | Registra la nueva sucursal; nombre y dirección son obligatorios (@NotBlank) |
| `gestionarSucursal()` | Lanza RuntimeException si el ID no existe → HTTP 400 |
| `consultarSucursales()` | Retorna todas las sucursales con sus horarios |
| `asignarPersonal()` | Valida que la sucursal exista; la validación del usuario la gestiona ms-usuarios vía RestTemplate |
| `actualizarHorarios()` | Elimina los horarios anteriores y los reemplaza con la nueva lista |
| `obtenerHorarios()` | Valida que la sucursal exista antes de retornar sus horarios |

---

## Validaciones (Bean Validation JSR 380)

| Campo | Anotación | Mensaje |
|-------|-----------|---------|
| `Sucursal.nombre` | `@NotBlank` | "El nombre es obligatorio" |
| `Sucursal.direccion` | `@NotBlank` | "La dirección es obligatoria" |

Los controladores usan `@Valid` en los `@RequestBody`. El `GlobalExceptionHandler` captura `MethodArgumentNotValidException` y retorna un mapa de errores por campo con HTTP 400.

---

## Manejo de errores (GlobalExceptionHandler)

| Excepción | Código HTTP | Respuesta |
|-----------|-------------|-----------|
| `RuntimeException` | 400 | Mensaje de error en texto plano |
| `MethodArgumentNotValidException` | 400 | JSON con campo → mensaje de validación |

---

## Logs SLF4J

Todos los services registran eventos clave:
- `INFO`: creación, actualización, consultas exitosas
- `ERROR`: recurso no encontrado, errores de comunicación con ms-usuarios
- `WARN` (GlobalExceptionHandler): validaciones fallidas con nombre del campo

---

## Comunicación con otros microservicios

`asignarPersonal()` valida vía HTTP que el usuario exista en ms-usuarios antes de registrar la asignación:

```
ms-sucursales → GET http://localhost:8081/api/v1/usuarios/{idUsuario} → ms-usuarios
```

Si ms-usuarios no responde o el usuario no existe, se lanza RuntimeException → HTTP 400.

---

## Pruebas unitarias

Ejecutar:
```bash
./mvnw clean test
```

Resultado esperado: `BUILD SUCCESS · Tests run: X, Failures: 0, Errors: 0`

| Clase | Tipo | Casos cubiertos |
|-------|------|-----------------|
| `SucursalServiceTest` | Mockito | Alta OK, consultar OK, gestionar OK, gestionar no existe, asignar OK, asignar no existe, asignar usuario no existe |
| `HorarioServiceTest` | Mockito | Actualizar OK, actualizar sucursal no existe, obtener OK, obtener sucursal no existe |
| `SucursalControllerTest` | @WebMvcTest | POST 200, GET 200, PUT 200, PUT 400, asignar 204, asignar 400 |
| `HorarioControllerTest` | @WebMvcTest | PUT 204, GET 200 |

### Ejemplo de test (Given-When-Then)

```java
@Test
void testGestionarSucursalNoExistente() {
    // Given
    when(sucursalRepository.findById(99L)).thenReturn(Optional.empty());

    // When
    RuntimeException ex = assertThrows(RuntimeException.class,
        () -> sucursalService.gestionarSucursal(99L, datos));

    // Then
    assertEquals("No existe la sucursal", ex.getMessage());
    verify(sucursalRepository, never()).save(any());
}
```

---

## Configuración

### `src/main/resources/application.properties`
```properties
spring.application.name=ms-sucursales
server.port=8086

spring.datasource.url=jdbc:mysql://localhost:3306/sucursales_db?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect

springdoc.api-docs.enabled=true
springdoc.swagger-ui.enabled=true
springdoc.swagger-ui.path=/doc/swagger-ui.html

ms.usuarios.url=http://localhost:8081
```

### `src/test/resources/application-test.properties`
```properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect
```

---

## Ejecución local

**Prerequisito:** MySQL corriendo con la base de datos creada:
```sql
CREATE DATABASE sucursales_db;
```

```bash
cd ms-sucursales
./mvnw spring-boot:run    # Levantar el servicio
./mvnw clean test          # Ejecutar pruebas
```
