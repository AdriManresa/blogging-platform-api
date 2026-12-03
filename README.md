# Blogging Platform API — Literary Portfolio Backend

API REST desarrollada con **Java** y **Spring Boot** orientada a la gestión de una plataforma personal y portfolio de escritos literarios, relatos y borradores de trabajo, con autenticación mediante **JWT**, control de roles, búsqueda por título, paginación y manejo global de excepciones.

## Funcionalidades principales

- **Autenticación y autorización con JWT:** Registro e inicio de sesión de usuarios, con protección de rutas administrativas (`ROLE_ADMIN`).
- **Gestión de publicaciones y borradores (`isPublished`):**
  - Endpoints públicos paginados para consultar escritos publicados (`isPublished = true`).
  - Endpoints protegidos para gestionar borradores y anotaciones en proceso (`isPublished = false`).
- **Búsqueda por título:** Consulta de escritos filtrando por coincidencia parcial en el título sin distinguir mayúsculas ni minúsculas.
- **Gestión de categorías:** Asociación de relatos y borradores a categorías temáticas.
- **Paginación:** Soporte nativo de `Pageable` (`page`, `size`, `sort`) en los listados.
- **Manejo global de excepciones:** Respuestas de error consistentes en formato JSON mediante `@RestControllerAdvice` y DTO `ErrorResponse` (incluyendo errores de validación, recursos no encontrados y violaciones de restricciones/reglas).

## Stack tecnológico

- **Lenguaje:** Java
- **Framework:** Spring Boot (Spring Web, Spring Data JPA, Spring Security)
- **Seguridad:** JSON Web Tokens (JWT)
- **Base de datos:** PostgreSQL
- **Build & dependencias:** Maven
- **Pruebas de API:** Postman

## Estructura general del proyecto

```text
src/main/java/com/manresa/blogging_platform_api/
├── config/          # Configuración de seguridad, filtros JWT y beans
├── controller/      # Controladores REST (Auth, Category, Comment, Post)
├── dto/             # Objetos de transferencia (Request, Response, ErrorResponse)
├── entity/          # Entidades JPA y enums de dominio (Role, etc.)
├── exception/       # Excepciones personalizadas y GlobalExceptionHandler
├── repository/      # Interfaces JpaRepository y consultas derivadas
└── service/         # Lógica de negocio y mapeo a DTOs
```
Configuración y ejecución local
1. Base de datos PostgreSQL

Creá la base de datos en PostgreSQL (por ejemplo blogging_db):
SQL

`CREATE DATABASE blogging_db;`

2. Variables de entorno

Configurá las variables necesarias antes de arrancar la aplicación (o definilas en tu entorno/IDE):

    DB_URL — Ej.: jdbc:postgresql://localhost:5432/blogging_db

    DB_USERNAME — Usuario de PostgreSQL

    DB_PASSWORD — Contraseña de PostgreSQL

    JWT_SECRET — Clave secreta para firmar los tokens JWT

3. Levantar el proyecto

Desde la raíz del repositorio con Maven:
Bash

./mvnw spring-boot:run

(O ejecutando BloggingPlatformApiApplication directamente desde IntelliJ IDEA).
Endpoints principales

    Ajustá los prefijos si tu controlador usa otra ruta base.

    POST /api/auth/register — Registro de usuario

    POST /api/auth/login — Autenticación y obtención de token JWT

    GET /api/posts — Listado paginado de escritos publicados

    GET /api/posts/{id} — Detalle de un escrito por ID

    GET /api/posts/search?title=... — Búsqueda de escritos por título

    GET /api/posts/drafts — Listado paginado de borradores (requiere token con ROLE_ADMIN)

    POST /api/posts — Creación de un escrito o borrador (requiere ROLE_ADMIN)

    POST /api/categories — Creación de categoría (requiere ROLE_ADMIN)

    ## Ejemplos de uso

### Crear un escrito o borrador (`POST /api/posts`)

**Request:**
```json
{
    "title": "Anotaciones: Sombras bajo la ciudad de neón",
    "content": "Idea principal: El protagonista encuentra un artefacto antiguo...",
    "categoryId": 1,
    "isPublished": false
}
```

**Response (`201 Created`):**
```json
{
    "id": 1,
    "title": "Anotaciones: Sombras bajo la ciudad de neón",
    "content": "Idea principal: El protagonista encuentra un artefacto antiguo...",
    "categoryName": "Terror Cósmico",
    "authorUsername": "adri",
    "published": false,
    "createdAt": "2026-11-13T17:48:40.70287",
    "updatedAt": "2026-11-13T17:48:40.702899"
]
```
## Pruebas de la API

El proyecto incluye soporte para pruebas desde **Postman**. Podés importar las peticiones configurando la variable de entorno `{{token}}` con el Bearer Token obtenido en `/api/auth/login`.


## Modelo de datos

```mermaid
erDiagram
    USER ||--o{ POST : writes
    CATEGORY ||--o{ POST : contains
    POST ||--o{ COMMENT : has
    USER ||--o{ COMMENT : posts

    USER {
        Long id
        String username
        String email
        Role role
    }

    POST {
        Long id
        String title
        String content
        Boolean isPublished
    }
```
