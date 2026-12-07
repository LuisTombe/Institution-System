# Sistema Institucional — Arquitectura por Capas (Cliente Web + Spring Boot + PostgreSQL)

Aplicación web desarrollada bajo una arquitectura por capas independientes que gestiona **Programas de Formación** y **Aprendices**, conectando un cliente web en HTML, CSS y JavaScript puro con una API REST en Java / Spring Boot y persistencia en PostgreSQL ejecutado en Docker.

## Arquitectura por Capas

```text
├── front-end/                         # Capa de Presentación (HTML, CSS, JS con fetch)
│   ├── index.html
│   ├── styles.css
│   └── app.js
├── src/main/java/com/sena/InstitutionSystem/
│   ├── controller/                    # Capa de API REST y manejo global de errores
│   ├── service/                       # Capa de Lógica de Negocio
│   ├── repository/                    # Capa de Acceso a Datos (Spring Data JPA + @Query)
│   ├── model/                         # Entidades JPA (aprendices, programas)
│   └── config/                        # Configuración de CORS y carga inicial de datos
├── docker-compose.yml                 # Capa de Datos (PostgreSQL 16 en Docker con volumen)
├── .env.example                       # Plantilla de variables de entorno
└── evidencias/                        # Capturas de funcionamiento
```

## Requisitos Previos

- **Docker** y **Docker Compose**
- **Java JDK 25** (el proyecto incluye Maven Wrapper `mvnw` / `mvnw.cmd`, no requiere instalar Maven globalmente)
- Navegador web moderno

---

## Guía de Ejecución Paso a Paso

### 1. Clonar el repositorio

```bash
git clone https://github.com/LuisTombe/Institution-System.git
cd Institution-System
```

### 2. Configurar las variables de entorno (`.env`)

Crea el archivo `.env` a partir de la plantilla `.env.example`:

**Windows (PowerShell):**

```powershell
Copy-Item .env.example .env
```

**Linux / macOS:**

```bash
cp .env.example .env
```

Asegúrate de que `.env` contenga las variables de conexión (puedes ajustar `DB_PASSWORD` si lo deseas):

```env
DB_HOST=localhost
DB_PORT=5432
DB_NAME=institution_db
DB_USER=institution_user
DB_PASSWORD=cambia_esta_clave
```

> El archivo `.env` está excluido en `.gitignore` por seguridad y es leído automáticamente tanto por `docker-compose.yml` como por Spring Boot (`spring.config.import=optional:file:.env[.properties]`).

### 3. Levantar PostgreSQL con Docker

```bash
docker compose up -d
```

Verifica que el contenedor esté corriendo y saludable:

```bash
docker ps
```

*(Para detener el contenedor sin perder los datos: `docker compose down`. Los datos persisten en el volumen `postgres_institution_data`.)*

### 4. Ejecutar el Backend (Spring Boot)

**Windows (PowerShell / CMD):**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux / macOS:**

```bash
chmod +x mvnw
./mvnw spring-boot:run
```

El servidor quedará disponible en `http://localhost:8080`. Al iniciar por primera vez:
- Hibernate creará automáticamente las tablas `programas` y `aprendices` en PostgreSQL.
- `DataInitializer` insertará registros iniciales si las tablas están vacías.

Para ejecutar las pruebas unitarias:

```powershell
# Windows
.\mvnw.cmd test

# Linux / macOS
./mvnw test
```

### 5. Abrir el Cliente Web (Front-end)

Tienes dos opciones (ambas funcionan sin errores de CORS):

1. Abrir el archivo `front-end/index.html` directamente en el navegador (doble clic).
2. Servirlo localmente con **Live Server** (VS Code) o cualquier servidor estático.

---

## Endpoints de la API REST

| Método | Ruta | Descripción | Código HTTP |
| :--- | :--- | :--- | :--- |
| `GET` | `/health` | Verifica el estado del servidor | `200 OK` |
| `GET` | `/api/aprendices` | Lista todos los aprendices | `200 OK` |
| `GET` | `/api/aprendices/{id}` | Obtiene un aprendiz por ID | `200 OK` / `404 Not Found` |
| `GET` | `/api/aprendices/buscar?texto=...` | Búsqueda personalizada con `@Query` (nombre, apellido o documento) | `200 OK` |
| `POST` | `/api/aprendices` | Crea un nuevo aprendiz | `201 Created` / `400 Bad Request` |
| `PUT` | `/api/aprendices/{id}` | Actualiza un aprendiz existente | `200 OK` / `400` / `404` |
| `DELETE` | `/api/aprendices/{id}` | Elimina un aprendiz | `204 No Content` / `404` |
| `GET` | `/api/programas` | Lista todos los programas | `200 OK` |
| `GET` | `/api/programas/{id}` | Obtiene un programa por ID | `200 OK` / `404 Not Found` |
| `POST` | `/api/programas` | Crea un nuevo programa | `201 Created` / `400 Bad Request` |
| `PUT` | `/api/programas/{id}` | Actualiza un programa existente | `200 OK` / `400` / `404` |
| `DELETE` | `/api/programas/{id}` | Elimina un programa | `204 No Content` / `404` |

---

## Evidencias de Funcionamiento

### 1. Contenedor de PostgreSQL corriendo y persistencia en base de datos
![Contenedor PostgreSQL y registros](evidencias/01_postgres_docker_y_bd.png)

### 2. Respuesta del endpoint `/health`
![Respuesta de /health](evidencias/02_health_endpoint.png)

### 3. Creación de aprendiz desde el cliente web
![Creación de aprendiz](evidencias/03_crear_aprendiz.png)

### 4. Edición de aprendiz desde el cliente web
![Edición de aprendiz](evidencias/04_editar_aprendiz.png)

### 5. Búsqueda personalizada (`@Query`) desde el cliente web
![Búsqueda de aprendiz](evidencias/05_buscar_aprendiz.png)
