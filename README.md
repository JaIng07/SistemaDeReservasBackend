<div align="center">

<br/>

```
 ██████╗ ███████╗███████╗███████╗██████╗ ██╗   ██╗ █████╗ ███████╗
 ██╔══██╗██╔════╝██╔════╝██╔════╝██╔══██╗██║   ██║██╔══██╗██╔════╝
 ██████╔╝█████╗  ███████╗█████╗  ██████╔╝██║   ██║███████║███████╗
 ██╔══██╗██╔══╝  ╚════██║██╔══╝  ██╔══██╗╚██╗ ██╔╝██╔══██║╚════██║
 ██║  ██║███████╗███████║███████╗██║  ██║ ╚████╔╝ ██║  ██║███████║
 ╚═╝  ╚═╝╚══════╝╚══════╝╚══════╝╚═╝  ╚═╝  ╚═══╝  ╚═╝  ╚═╝╚══════╝
          A C A D É M I C A S  —  A P I
```

### Sistema de Gestión de Reservas de Espacios Académicos
**Universidad del Magdalena · CIDS · Práctica Profesional 2026**

---

[![Java](https://img.shields.io/badge/Java_17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/17/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot_3-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=for-the-badge&logo=spring-security&logoColor=white)](https://spring.io/projects/spring-security)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-316192?style=for-the-badge&logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![React](https://img.shields.io/badge/React-20232A?style=for-the-badge&logo=react&logoColor=61DAFB)](https://react.dev/)
[![Azure](https://img.shields.io/badge/Microsoft_Azure-0078D4?style=for-the-badge&logo=microsoft-azure&logoColor=white)](https://azure.microsoft.com/)

[![Estado](https://img.shields.io/badge/Estado-En%20Desarrollo-F59E0B?style=for-the-badge)](https://github.com/JaIng07/SistemaDeReservasBackend)
[![Sprints](https://img.shields.io/badge/Sprint%200%20de%208-iniciando-6B7280?style=for-the-badge)](https://github.com/JaIng07/SistemaDeReservasBackend)
[![Licencia](https://img.shields.io/badge/Licencia-MIT-10B981?style=for-the-badge)](LICENSE)

</div>

---

## 📖 Descripción

API REST para la gestión y reserva de espacios académicos (salones, laboratorios, auditorios, salas de reuniones) en la **Universidad del Magdalena**. Permite a docentes y solicitantes consultar disponibilidad y registrar solicitudes de reserva, mientras que los administradores gestionan el catálogo de espacios y el ciclo de vida de las solicitudes.

> Proyecto desarrollado como **Práctica Profesional** en el Centro de Investigación y Desarrollo de Software (CIDS) — Unimagdalena, 2026.

---

## ✨ Funcionalidades

| Historia | Funcionalidad | Rol | Estado |
|---|---|---|---|
| HU-001 | Autenticación JWT con control de acceso por rol | Todos | 🔄 Por hacer |
| HU-001 | Consulta de disponibilidad con filtros combinados | Solicitante | 🔄 Por hacer |
| HU-002 | Solicitud de reserva con control de concurrencia | Solicitante | 🔄 Por hacer |
| HU-002 | Notificaciones por correo al registrar solicitud | Solicitante | 🔄 Por hacer |
| HU-003 | Aprobación / rechazo de solicitudes pendientes | Administrador | 🔄 Por hacer |
| HU-004 | CRUD completo de espacios académicos | Administrador | 🔄 Por hacer |
| HU-005 | Historial personal de reservas con cancelación | Solicitante | 🔄 Por hacer |

---

## 🏗️ Arquitectura

Se adoptó una **arquitectura monolítica en 4 capas** con separación estricta de responsabilidades. La comunicación siempre fluye hacia abajo: el controlador nunca toca el repositorio directamente, y el dominio no conoce nada de HTTP ni de base de datos.

```
┌─────────────────────────────────────────────────────┐
│                    FRONTEND (React)                 │
│              React Router · Axios · JWT             │
└───────────────────────┬─────────────────────────────┘
                        │ HTTPS / REST
┌───────────────────────▼─────────────────────────────┐
│              BACKEND (Spring Boot)                  │
│  ┌──────────────┐  ┌──────────────┐  ┌───────────┐  │
│  │ API Layer    │  │ Service Layer│  │  Security │  │
│  │ Controllers  │→ │ Lógica de    │  │  JWT Auth │  │
│  │ DTOs/Mappers │  │ negocio      │  │  Roles    │  │
│  └──────────────┘  └──────┬───────┘  └───────────┘  │
│                           │                         │
│  ┌────────────────────────▼────────────────────────┐ │
│  │         Repository Layer (Spring Data JPA)      │ │
│  └────────────────────────┬────────────────────────┘ │
└───────────────────────────┼─────────────────────────┘
                            │
┌───────────────────────────▼─────────────────────────┐
│         PostgreSQL · Azure Database Flexible Server  │
└─────────────────────────────────────────────────────┘
```

---

## 🗄️ Modelo de Datos

El esquema está en **FNBC** (Forma Normal de Boyce-Codd) y consta de 4 tablas:

```sql
-- Roles: ADMINISTRADOR | SOLICITANTE
-- Estados de reserva: PENDIENTE | APROBADA | RECHAZADA | CANCELADA
-- Tipos de espacio: SALON | LABORATORIO | AUDITORIO | SALA_REUNIONES

Usuario          Espacio              Reserva                 Equipamiento
───────────      ────────────         ─────────────────────   ─────────────
id (PK)          id (PK)              id (PK)                 id (PK)
nombre           nombre               solicitante_id (FK)     espacio_id (FK)
apellido         tipo (ENUM)          espacio_id (FK)         nombre
email (UNIQUE)   ubicacion            fecha                   cantidad
password         capacidad            hora_inicio
rol (ENUM)       estaActivo (BOOL)    hora_fin
                                      motivo_solicitud
                                      estado (ENUM)
                                      motivo_rechazo (NULL)
```

> **Decisiones de diseño clave:**
> - `EQUIPAMIENTO` es tabla independiente → evita violar 1FN y permite filtrar por equipamiento
> - `estaActivo` en lugar de DELETE → preserva integridad referencial con el historial
> - `motivo_rechazo` es nullable → refleja exactamente la realidad del negocio
> - Estados controlados con `ENUM` → validación a nivel de base de datos

---

## 🛠️ Stack Tecnológico

| Capa | Tecnología | Justificación |
|---|---|---|
| Backend | Java 17 + Spring Boot 3 | Ecosistema Spring (Security, Data JPA, Validation) aplicable directo al dominio |
| Seguridad | Spring Security + JWT | Access token (15 min) + Refresh token (7 días) |
| Frontend | React + React Router | Componentes y estado por rol (Solicitante / Admin) |
| Base de datos | PostgreSQL | Open source; Azure Database Flexible Server administrado |
| Nube | Microsoft Azure | App Service (backend) + Static Web Apps (frontend) + Azure DevOps CI/CD |
| Testing | JUnit 5 + Mockito + Testcontainers | Unitarios (≥80% en capa Service) + integración con BD real |
| Build | Gradle | |
| Documentación API | OpenAPI / Swagger | Endpoint documentado al cerrar cada sprint |

---

## 📡 Endpoints de la API

<details>
<summary><b>🔐 Autenticación</b></summary>

| Método | Endpoint | Auth | Descripción |
|--------|----------|------|-------------|
| `POST` | `/api/auth/registro` | No | Registrar nuevo usuario (rol SOLICITANTE) |
| `POST` | `/api/auth/login` | No | Login → emite JWT access + refresh token |

</details>

<details>
<summary><b>🏫 Espacios Académicos</b></summary>

| Método | Endpoint | Auth | Descripción |
|--------|----------|------|-------------|
| `GET` | `/api/espacios/disponibles` | Sí | Buscar disponibilidad (filtros: tipo, fecha, hora, capacidad) |
| `GET` | `/api/espacios` | ADMIN | Listar todos los espacios (activos e inactivos) |
| `POST` | `/api/espacios` | ADMIN | Registrar nuevo espacio con equipamiento |
| `PUT` | `/api/espacios/{id}` | ADMIN | Modificar información del espacio |
| `PATCH` | `/api/espacios/{id}/estado` | ADMIN | Activar o desactivar espacio |

</details>

<details>
<summary><b>📋 Reservas</b></summary>

| Método | Endpoint | Auth | Descripción |
|--------|----------|------|-------------|
| `POST` | `/api/reservas` | SOLICITANTE | Solicitar reserva (estado inicial: PENDIENTE) |
| `GET` | `/api/reservas/mias` | SOLICITANTE | Historial personal (filtrable por estado) |
| `PATCH` | `/api/reservas/{id}/cancelar` | SOLICITANTE | Cancelar reserva (mín. 24h de anticipación) |
| `GET` | `/api/reservas/pendientes` | ADMIN | Listar solicitudes pendientes |
| `PATCH` | `/api/reservas/{id}/aprobar` | ADMIN | Aprobar solicitud → bloquea espacio |
| `PATCH` | `/api/reservas/{id}/rechazar` | ADMIN | Rechazar solicitud (motivo obligatorio) |

</details>

---

## 🚀 Cómo ejecutar el proyecto

### Prerrequisitos

- Java 17+
- Gradle
- PostgreSQL 15+ (local o instancia en Azure)
- (Opcional) Docker para levantar PostgreSQL sin instalación local

### 1. Clonar el repositorio

```bash
git clone https://github.com/JaIng07/SistemaDeReservasBackend.git
cd SistemaDeReservasBackend
```

### 2. Configurar base de datos

Crea una base de datos en PostgreSQL:

```sql
CREATE DATABASE reservas_db;
```

### 3. Configurar variables de entorno

Crea un archivo `src/main/resources/application.properties` (o usa variables de entorno):

```properties
# Base de datos
spring.datasource.url=jdbc:postgresql://localhost:5432/reservas_db
spring.datasource.username=tu_usuario
spring.datasource.password=tu_contraseña
spring.jpa.hibernate.ddl-auto=update

# JWT
jwt.secret=tu_clave_secreta_minimo_256_bits
jwt.expiration.access=900000
jwt.expiration.refresh=604800000

# Correo (notificaciones)
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=tu_correo@gmail.com
spring.mail.password=tu_app_password
```

### 4. Ejecutar

```bash
./gradlew bootRun
```

La API estará disponible en `http://localhost:8080`
La documentación Swagger en `http://localhost:8080/swagger-ui.html`

---

## 🧪 Tests

```bash
# Ejecutar todos los tests
./gradlew test

# Con reporte de cobertura
./gradlew test jacocoTestReport
```

> **Cobertura objetivo:** ≥ 80% en la capa `Service`. Tests de integración con Testcontainers (PostgreSQL real en contenedor).

---

## 📅 Cronograma — Sprints

| # | Sprint | Período | Story Points | Estado |
|---|--------|---------|-------------|--------|
| S0 | Infraestructura, Arquitectura y DoD | 6 abr — 17 abr 2026 | 16 SP | 🔄 En curso |
| S1 | Autenticación y Control de Acceso (HU-001) | 20 abr — 1 may 2026 | 16 SP | ⏳ Por hacer |
| S2 | Frontend Auth + Gestión de Espacios (HU-004) | 4 may — 15 may 2026 | 16 SP | ⏳ Por hacer |
| S3 | Panel Admin + Consulta de Disponibilidad | 18 may — 29 may 2026 | 16 SP | ⏳ Por hacer |
| S4 | Reglas de Negocio + Solicitud de Reservas (HU-002) | 1 jun — 12 jun 2026 | 18 SP | ⏳ Por hacer |
| S5 | Notificaciones + Gestión Admin (HU-003) | 15 jun — 26 jun 2026 | 16 SP | ⏳ Por hacer |
| S6 | Panel Admin Frontend + Historial (HU-005) | 29 jun — 10 jul 2026 | 16 SP | ⏳ Por hacer |
| S7 | Historial UI + QA E2E + Despliegue en Producción | 13 jul — 24 jul 2026 | 16 SP | ⏳ Por hacer |

**Total: 36 PBIs · 130 Story Points · 512–576 horas efectivas**

---

## 📁 Estructura del proyecto

```
src/
├── main/
│   ├── java/com/unimagdalena/reservas/
│   │   ├── config/           # Configuración Spring Security, CORS, etc.
│   │   ├── controller/       # Controladores REST
│   │   ├── dto/              # Request/Response DTOs
│   │   ├── exception/        # GlobalExceptionHandler y excepciones personalizadas
│   │   ├── mapper/           # Mappers entidad ↔ DTO
│   │   ├── model/            # Entidades JPA (Usuario, Espacio, Equipamiento, Reserva)
│   │   ├── repository/       # Repositorios Spring Data JPA
│   │   └── service/          # Lógica de negocio
│   └── resources/
│       └── application.properties
└── test/
    ├── java/com/unimagdalena/reservas/
    │   ├── service/          # Tests unitarios (JUnit 5 + Mockito)
    │   └── integration/      # Tests de integración (Testcontainers)
    └── resources/
```

---

## ⚠️ Riesgos principales

| ID | Riesgo | Nivel | Mitigación |
|---|---|---|---|
| R01 | Curva de aprendizaje Spring Security + JWT | 🔴 Alto | Buffer del 20% en Sprint 1 |
| R02 | Race conditions en reservas simultáneas | 🔴 Alto | `SELECT FOR UPDATE` en Sprint 4 |
| R07 | Sobrecarga individual (desarrollo en solitario) | 🔴 Alto | Scope control activo por sprint |
| R03 | Retrasos en configuración Azure | 🟡 Medio | Aprovisionamiento desde Sprint 0 |
| R04 | Subestimación endpoint disponibilidad | 🟡 Medio | PBI-018 con 8 SP, validar con EXPLAIN ANALYZE |

---

## 👤 Autor

<div align="center">

**Javier Eduardo Figueroa Torrijo**
Estudiante de Ingeniería de Sistemas — Universidad del Magdalena

[![GitHub](https://img.shields.io/badge/GitHub-JaIng07-181717?style=flat-square&logo=github)](https://github.com/JaIng07)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-jftorrijo07-0A66C2?style=flat-square&logo=linkedin)](https://www.linkedin.com/in/jftorrijo07/)

</div>

---

<div align="center">

**Universidad del Magdalena · Centro de Investigación y Desarrollo de Software (CIDS)**
*Práctica Profesional — Ingeniería de Software / Desarrollo Web Full Stack · 2026*

</div>
