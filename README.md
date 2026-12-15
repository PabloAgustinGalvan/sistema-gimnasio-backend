# Sistema de Gestión de Gimnasio — API REST

[![CI - Maven Build & Tests](https://github.com/PabloAgustinGalvan/sistema-gimnasio-backend/actions/workflows/ci.yml/badge.svg)](https://github.com/PabloAgustinGalvan/sistema-gimnasio-backend/actions/workflows/ci.yml)
![Java 17](https://img.shields.io/badge/Java-17-0284C7?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot 3.2.5](https://img.shields.io/badge/Spring_Boot-3.2.5-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?style=flat-square&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Ready-2496ED?style=flat-square&logo=docker&logoColor=white)
![Swagger / OpenAPI](https://img.shields.io/badge/OpenAPI-Swagger_UI-85EA2D?style=flat-square&logo=swagger&logoColor=111827)

API RESTful modular desarrollada en **Java 17** y **Spring Boot 3** para la administración integral de **socios**, **rutinas personalizadas** y **catálogo de ejercicios** sobre **PostgreSQL**, siguiendo una arquitectura en capas limpia, pruebas unitarias con **JUnit 5 + Mockito**, documentación interactiva con **Swagger/OpenAPI** y despliegue containerizado con **Docker Compose**.

---

## Arquitectura

```text
Cliente (Postman / Swagger / Frontend)
        │
        ▼
  Controllers (REST / HTTP + @Valid)     -> SocioController, RutinaController, EjercicioController
        │
        ▼
    Services (Lógica de negocio / DTOs)  -> SocioService, RutinaService, EjercicioService
        │
        ▼
  Repositories (Spring Data JPA)         -> SocioRepository, RutinaRepository, EjercicioRepository
        │
        ▼
    PostgreSQL (Persistencia relacional) -> socio, rutina, ejercicio, rutina_ejercicio
```

---

## Modelo de Dominio

- **`Socio`**: `dni` (único), `nombre`, `apellido`, `telefono`, `fechaInscripcion`, `activo` *(control de cuota al día — al pasar de inactivo a activo actualiza automáticamente la fecha de pago)* y relación `1:N` con `Rutina`.
- **`Rutina`**: `nombre`, asociada a un `Socio` (`N:1`) y compuesta por múltiples `RutinaEjercicio` (`1:N` con `orphanRemoval = true`).
- **`Ejercicio`**: catálogo reutilizable con `nombre` único y validado (`@NotBlank`).
- **`RutinaEjercicio`**: entidad intermedia que personaliza `series`, `repeticiones` y `descripcion` de cada ejercicio dentro de una rutina.
- **DTOs**: `SocioUpdateDTO`, `RutinaUpdateDTO` y `RutinaEjercicioDTO` para actualizaciones parciales seguras sin exponer directamente las entidades.

---

## Endpoints de la API

### Socios (`/socios`)

| Método | Ruta | Descripción |
| :--- | :--- | :--- |
| `GET` | `/socios` | Lista todos los socios |
| `GET` | `/socios/{id}` | Obtiene un socio por ID |
| `POST` | `/socios` | Crea un nuevo socio (`@Valid`) |
| `PUT` | `/socios/{id}` | Actualiza datos y/o estado `activo` (`SocioUpdateDTO`) |
| `DELETE` | `/socios/{id}` | Elimina un socio por ID |

### Rutinas (`/rutinas`)

| Método | Ruta | Descripción |
| :--- | :--- | :--- |
| `GET` | `/rutinas` | Lista todas las rutinas |
| `GET` | `/rutinas/{id}/rutinas` | Lista las rutinas asociadas a un socio |
| `POST` | `/rutinas/socio/{socioId}` | Crea una rutina vinculada a un socio y ejercicios existentes |
| `PUT` | `/rutinas/{id}` | Actualiza nombre y lista de ejercicios (`RutinaUpdateDTO`) |
| `DELETE` | `/rutinas/{id}` | Elimina una rutina por ID |

### Ejercicios (`/ejercicios`)

| Método | Ruta | Descripción |
| :--- | :--- | :--- |
| `GET` | `/ejercicios` | Lista el catálogo de ejercicios |
| `POST` | `/ejercicios` | Crea un nuevo ejercicio (`@Valid`) |

### Ejemplos rápidos (`curl`)

```bash
# Crear un socio
curl -X POST http://localhost:8080/socios \
  -H "Content-Type: application/json" \
  -d '{"dni": 40123456, "nombre": "Juan", "apellido": "Pérez", "telefono": "1155551234", "activo": true}'

# Crear un ejercicio en el catálogo
curl -X POST http://localhost:8080/ejercicios \
  -H "Content-Type: application/json" \
  -d '{"nombre": "Press Banca"}'

# Listar socios
curl http://localhost:8080/socios
```

---

## Cómo ejecutar el proyecto

### Opción 1 — Con Docker Compose *(recomendada, levanta PostgreSQL + API en un comando)*

```bash
git clone https://github.com/PabloAgustinGalvan/sistema-gimnasio-backend.git
cd sistema-gimnasio-backend
docker compose up --build
```

### Opción 2 — Local con Java 17 + Maven + PostgreSQL

1. Creá una base de datos `gym_db` en PostgreSQL (o configurá las variables de entorno `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` y `SPRING_DATASOURCE_PASSWORD`).
2. Ejecutá la aplicación:

```bash
mvn spring-boot:run
```

### Documentación interactiva (Swagger UI)

Con la aplicación corriendo en `http://localhost:8080`, abrí:

```text
http://localhost:8080/swagger-ui.html
```

---

## Tests Automatizados e Integración Continua

Los servicios principales cuentan con pruebas unitarias usando **JUnit 5** y **Mockito** (`SocioServiceTest`, `RutinaServiceTest`, `EjercicioServiceTest`), ejecutadas automáticamente en cada `push` y `pull request` mediante **GitHub Actions** (`.github/workflows/ci.yml`).

```bash
mvn test
```

---

## Autor

**Pablo Agustín Galván** — Desarrollador Backend Java · UNGS  
[Portfolio Web](https://pablo-galvan.netlify.app/) · [LinkedIn](https://www.linkedin.com/in/pablo-galvan-b6275826a/) · [GitHub](https://github.com/PabloAgustinGalvan)
