# API Operaciones — Gestión de Envíos

API REST para gestionar clientes, empleados, envíos, paquetes, manifiestos de despacho, reparto, entregas y tracking. Incluye notificación por correo con Mailtrap.

Construida con **Spring Boot 4.2**, **Java 25** y **PostgreSQL**, con arquitectura hexagonal por módulos.

## Estructura

```text
PROYECTO_FINAL/
├── 01_database/                 # Scripts SQL y diagramas
│   ├── 01-script-db-tablas.sql  # Tablas e índices
│   ├── 02-script-seed.sql       # Datos de prueba
│   └── db_gestion_envios.png    # Modelo de datos
├── 02_backend/
│   └── api-operaciones/         # Proyecto Spring Boot
│       ├── src/main/java/...    # Código de la API
│       └── Dockerfile
├── 03_colecciones/              # Colección Postman
├── 04_front/                    # Front Node + HTML + Bootstrap (operador / repartidor)
│   └── Dockerfile
├── docker-compose.yml           # Levanta PostgreSQL, API y front
├── arquitectura-api-operaciones.html
└── proceso-negocio-envios.html
```

## Arquitectura

El backend usa **arquitectura hexagonal** y organiza cada módulo en tres capas:

- `domain`: modelos, estados y excepciones del negocio.
- `application`: puertos de entrada/salida y servicios con los casos de uso.
- `infrastructure`: controladores REST, DTOs, persistencia JPA y adaptadores.

```text
com.gestionenvios.operaciones/
├── clientes/        # Clientes
├── empleados/       # Empleados y repartidores
├── envios/          # Envíos, paquetes y tracking
├── despacho/        # Manifiestos, reparto y entregas
└── shared/          # Errores, paginación, utilidades y correo
```

Los módulos de negocio siguen la misma estructura interna: `domain`, `application` e `infrastructure`.

## Estructura de la API

Todas las rutas usan el prefijo `/api` (por defecto en `http://localhost:8081/api`).

| Módulo | Ruta base | Responsabilidad |
|---|---|---|
| Clientes | `/clientes` | Registro, consulta y actualización |
| Empleados | `/empleados` | Operadores y repartidores |
| Envíos | `/envios` | Envíos, paquetes y tracking |
| Despachos | `/despachos/manifiestos` | Creación y gestión de manifiestos |
| Reparto | `/reparto/manifiestos` | Salida, entregas y cierre |

## Dependencias

| Dependencia | Versión | Uso |
|---|---|---|
| Java (JDK) | 25 | Runtime y compilación |
| Spring Boot | 4.2.0 | Framework base |
| Spring Web MVC | 4.2.0 | API REST |
| Spring Data JPA | 4.2.0 | Persistencia |
| Spring Validation | 4.2.0 | Validación de datos |
| Spring Actuator | 4.2.0 | Health checks |
| PostgreSQL Driver | Según Spring Boot | Conexión a PostgreSQL |
| Lombok | Según Spring Boot | Menos código repetitivo |
| MapStruct | 1.6.3 | Mapeo entidad ↔ DTO |
| Springdoc OpenAPI | 3.2.1 | Swagger UI |
| Maven Wrapper | 3.10.1 | Maven incluido en el proyecto |
| PostgreSQL | 18 | Base de datos |
| Docker Desktop | Opcional | Ejecución con contenedores |

## Requisitos

- JDK 25 instalado.
- PostgreSQL (local o con Docker).
- IntelliJ IDEA o VS Code.
- Docker Desktop, solo si usarás Docker.

## Perfiles

| Perfil | Archivo | Correo de entrega |
|---|---|---|
| `dev` | `application-dev.yaml` | Se muestra en consola |
| `prod` | `application-prod.yaml` | Se envía por Mailtrap |

El perfil se elige con la variable `SPRING_PROFILES_ACTIVE`.

## 1. Preparar la base de datos

La API valida el esquema al arrancar, así que **las tablas deben existir antes de ejecutarla**.

1. Abre **pgAdmin** o **DBeaver** y conéctate a tu servidor PostgreSQL.
2. Crea una base de datos llamada **`db_gestion_envios`**.
3. Abre el archivo `01_database/01-script-db-tablas.sql` y ejecútalo sobre esa base.
4. Abre `01_database/02-script-seed.sql` y ejecútalo para cargar datos de prueba (opcional).

## 2. Ejecutar el proyecto en el IDE

1. Abre la carpeta `02_backend/api-operaciones` en IntelliJ IDEA o VS Code.
2. Verifica que el IDE use **JDK 25**.
3. Configura las variables de entorno en la configuración de ejecución:

| Variable | Valor |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `dev` |
| `DB_URL` | `jdbc:postgresql://localhost:5432/db_gestion_envios` |
| `DB_USERNAME` | `postgres` |
| `DB_PASSWORD` | tu contraseña |
| `MAILTRAP_TOKEN` | tu token de Mailtrap |
| `MAILTRAP_SANDBOX_ID` | tu sandbox de Mailtrap |

4. Ejecuta la clase `ApiOperacionesApplication`.

En VS Code también puedes usar la configuración incluida en `.vscode/launch.json`, ajustando las credenciales.

## 3. Ejecutar con Docker

El `docker-compose.yml` de la raíz levanta un PostgreSQL 18 propio, la API y el front. La base `db_gestion_envios` se crea y los scripts de `01_database` se ejecutan automáticamente la primera vez.

1. Asegúrate de que Docker Desktop esté en ejecución.
2. Abre una terminal en la raíz del proyecto (`PROYECTO_FINAL`).
3. Ejecuta:

```bash
docker compose up --build -d
```

4. Para detenerlo:

```bash
docker compose down
```

Para borrar también la base y volver a cargar los scripts, usa `docker compose down -v`.

La API queda en el puerto **8081** y el front en **http://localhost:3000**. El PostgreSQL de Docker se expone en **5433** (para no chocar con uno local en 5432); conéctate desde pgAdmin o DBeaver a `localhost:5433`.

Si cambias el nombre de la base o las credenciales, actualiza `docker-compose.yml`.

## Postman

Importa la colección de `03_colecciones` y asigna a la variable `url_operaciones` el valor `http://localhost:8081/api`.

## URLs útiles

| Recurso | URL |
|---|---|
| API | http://localhost:8081/api |
| Swagger UI | http://localhost:8081/api/swagger-ui/index.html |
| OpenAPI | http://localhost:8081/api/v3/api-docs |
| Health | http://localhost:8081/api/actuator/health |
