# UserHub

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.5-brightgreen?logo=springboot)
![Spring Security](https://img.shields.io/badge/Spring_Security-6-brightgreen?logo=springsecurity)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Supabase-blue?logo=postgresql)
![License](https://img.shields.io/badge/License-MIT-lightgrey)

Aplicación web de gestión de usuarios con dos roles diferenciados (USER y ADMIN), API REST documentada con Swagger y autenticación por sesión HTTP.

---

## Por qué este proyecto

La mayoría de los tutoriales de Spring Security implementan autenticación con JWT. Este proyecto toma una decisión diferente: **sesiones HTTP sobre server-side rendering con Thymeleaf**, que sigue siendo la elección correcta para aplicaciones donde el frontend y el backend viven en el mismo servidor.

Al mismo tiempo, expone una **API REST paralela** (`/api/**`) con el mismo backend, lo que permite explorar la coexistencia de ambos modelos en un solo proyecto. La API responde JSON con códigos de error apropiados (401/403), mientras que la capa web redirige al login — cada canal con el comportamiento que su consumidor espera.

---

## Funcionalidades

| USER | ADMIN |
|---|---|
| Registro público | Crear usuarios con cualquier rol |
| Login / Logout | Ver lista completa de usuarios |
| Ver su propio perfil | Ver, editar y eliminar cualquier usuario |
| Editar su perfil | Banear / desbanear usuarios |
| Eliminar su cuenta | Ver estadísticas del panel |
| | Gestionar su propio perfil |

---

## Stack

- **Java 21** + **Spring Boot 4.0.5**
- **Spring Security** — autenticación por sesión HTTP, BCrypt
- **Spring Data JPA** + **Hibernate 7** — ORM
- **PostgreSQL** — base de datos (hosteada en Supabase)
- **Thymeleaf** — server-side rendering
- **Lombok** + **Bean Validation**
- **springdoc-openapi 3** — documentación Swagger UI
- **H2** — base de datos en memoria para tests
- **JUnit 5** + **Mockito** — tests unitarios, de integración y de seguridad

---

## Arquitectura

```
src/main/java/com/dev/userhub/
├── config/          # SecurityConfig, SwaggerConfig, CustomAuthenticationSuccessHandler
├── controller/
│   ├── web/         # AuthController, UserController, AdminController (Thymeleaf)
│   └── api/         # UserApiController, AdminApiController (REST JSON)
├── service/         # UserService, UserDetailsServiceImpl
├── repository/      # UserRepository
├── mapper/          # UserMapper
├── dto/             # RegisterRequestDto, UserResponseDto, UserUpdateDto, UserCreateDto, AdminStatsDto, ErrorResponse
├── entity/          # User
├── enums/           # Role
└── exception/       # GlobalExceptionHandler + excepciones personalizadas
```

---

## Correr localmente

**Prerrequisitos:** Java 21, Maven 3.9+, base de datos PostgreSQL (o cuenta en Supabase)

```bash
# 1. Clonar el repositorio
git clone https://github.com/tu-usuario/userhub.git
cd userhub

# 2. Configurar la base de datos
cp src/main/resources/application.properties.example src/main/resources/application.properties
# Completar las credenciales en application.properties

# 3. Levantar la aplicación
mvn spring-boot:run
```

La app queda disponible en `http://localhost:8080`.

---

## Configuración

Copiá `application.properties.example` como `application.properties` y completá los valores:

| Property | Descripción |
|---|---|
| `spring.datasource.url` | URL JDBC de PostgreSQL (con `?sslmode=require` para Supabase) |
| `spring.datasource.username` | Usuario de la base de datos |
| `spring.datasource.password` | Contraseña de la base de datos |
| `server.port` | Puerto del servidor (default: `8080`) |
| `server.servlet.session.timeout` | Duración de la sesión HTTP (default: `30m`) |

> `application.properties` está en `.gitignore`. Nunca subas tus credenciales al repositorio.

---

## Tests

```bash
mvn test
```

Los tests usan H2 en memoria — no requieren conexión a la base de datos real.

Incluye:
- Tests unitarios del `UserService` con Mockito
- Tests de integración de los controladores REST con MockMvc
- Tests de reglas de Spring Security (acceso por rol, redirecciones, respuestas 401/403)

---

## API Docs

Con la app corriendo, la documentación interactiva está disponible en:

```
http://localhost:8080/swagger-ui.html
```

> Para probar endpoints autenticados desde Swagger UI, primero iniciá sesión en `http://localhost:8080/login`. La sesión HTTP es compartida con el browser.

---

## Licencia

MIT
