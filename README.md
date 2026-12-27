# ms-claudia-cakes

Microservicio en **Java 17 + Spring Boot 3** para **Claudia Cakes**, desarrollado bajo los enfoques **API First** (OpenAPI 3) y **Database First** (PostgreSQL 16).

## Endpoints públicos disponibles

- `GET /api/v1/categories`: lista todas las categorías ordenadas alfabéticamente.
- `GET /api/v1/cakes`: lista tortas paginadas (`page`, `size`), filtrables por `categoryIds` y ordenadas por `display_order ASC NULLS LAST`.
- `POST /api/v1/notifications/whatsapp-clicks`: registra un clic en WhatsApp, dispara correo asíncrono vía Resend (`202 Accepted`) y aplica *rate limiting* por IP (`429 Too Many Requests`).
- Perfiles de configuración: `application.yml` (estricto / *fail-fast*), `application-local.yml` (desarrollo local con `.env` y Swagger UI) y `application-prod.yml` (producción endurecida sin Swagger UI).

## Levantar en local

### 1. Crear archivo `.env` local

```bash
cp .env.example .env
```

### 2. Base de datos PostgreSQL (Database First)

Con Docker Desktop encendido:

```bash
docker compose up -d
```

Al crearse el contenedor por primera vez (`compose.yml`), PostgreSQL ejecuta automáticamente `db/01_schema.sql` y `db/02_seed_dev.sql`. Spring Boot está configurado con `ddl-auto: validate` (no ejecuta DDL).

### 3. Ejecutar el microservicio con Java 17 y perfil `local`

```bash
export JAVA_HOME=/Users/dalvarezmore/Library/Java/JavaVirtualMachines/ms-17.0.20.1/Contents/Home
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

### 4. Probar

- Swagger UI: http://localhost:8080/swagger-ui.html
- Categorías: `curl http://localhost:8080/api/v1/categories`
- Tortas: `curl "http://localhost:8080/api/v1/cakes?page=0&size=9"`

### 5. Formatear código y verificar (antes de hacer commit / PR)

```bash
./mvnw spotless:apply verify
```

Para solo validar tests y formato (como en CI):

```bash
./mvnw verify
```

## CI/CD y despliegue (GitHub Actions + Docker)

- **CI (`.github/workflows/ci.yml`):** se ejecuta en cada Pull Request hacia `main` corriendo `./mvnw verify` (generación OpenAPI, compilación, tests y `spotless:check`).
- **CD (`.github/workflows/cd.yml`):** al hacer merge a `main`:
  1. Ejecuta `./mvnw verify`.
  2. Construye la imagen Docker multi-stage (`Dockerfile`) y la publica en **GitHub Container Registry (`ghcr.io`)**.
  3. Despliega por SSH en el servidor de producción usando `compose.prod.yml` en `/opt/ms-claudia-cakes` (límite `512 MB` para el microservicio, conectado a la red externa `claudia-cakes-net` donde vive PostgreSQL de forma independiente).

### Secrets requeridos en GitHub (Environment: `production`)

| Secret | Descripción |
| :--- | :--- |
| `SSH_HOST` | IP o hostname del servidor de producción |
| `SSH_USER` | Usuario SSH con permisos para ejecutar Docker |
| `SSH_PRIVATE_KEY` | Llave privada SSH en formato PEM para conectarse al servidor |
| `DB_HOST` | Hostname del contenedor o servidor PostgreSQL (ej. `claudia-cakes-postgres`) |
| `DB_NAME` | Nombre de la base de datos PostgreSQL en producción |
| `DB_USERNAME` | Usuario de aplicación PostgreSQL (permisos DML) |
| `DB_PASSWORD` | Contraseña del usuario PostgreSQL |
| `MEDIA_PUBLIC_BASE_URL` | URL pública base de Cloudflare R2 (ej. `https://media.claudiacakes.site`) |
| `CORS_ALLOWED_ORIGINS` | Orígenes permitidos separados por coma (ej. `https://www.claudiacakes.site`) |
| `RESEND_API_KEY` | API key de Resend para envío de correos |
| `EMAIL_FROM` | Remitente verificado en Resend (ej. `Claudia Cakes <notificaciones@claudiacakes.site>`) |
| `EMAIL_RECIPIENTS` | Correos destinatarios separados por coma |

> **Database First en producción:** PostgreSQL se aprovisiona de forma independiente en la red `claudia-cakes-net` con `db/01_schema.sql` aplicado antes del primer despliegue del microservicio (nunca ejecutar `db/02_seed_dev.sql` en producción).
