# Sistema Institucional — Arquitectura por Capas (Cliente Web + Spring Boot + MySQL)

Aplicación web desarrollada bajo una arquitectura por capas independientes que gestiona **Programas de Formación** y **Aprendices**, conectando un cliente web en HTML, CSS y JavaScript puro con una API REST en Java / Spring Boot y persistencia en **MySQL 8.0** ejecutado en Docker.

## Arquitectura por Capas

```text
├── front-end/                         # Capa de Presentación (HTML, CSS, JS con fetch)
│   ├── index.html
│   ├── styles.css
│   └── app.js
├── src/
│   ├── main/
│   │   ├── java/com/sena/InstitutionSystem/
│   │   │   ├── config/                # Configuración de CORS y carga inicial de datos
│   │   │   ├── controller/            # Capa de API REST y manejo global de errores
│   │   │   ├── model/                 # Entidades JPA (aprendices, programas)
│   │   │   ├── repository/            # Capa de Acceso a Datos (Spring Data JPA + @Query)
│   │   │   ├── service/               # Capa de Lógica de Negocio
│   │   │   └── InstitutionSystemApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/sena/InstitutionSystem/
│           └── InstitutionSystemApplicationTests.java
├── evidencias/                        # Capturas de funcionamiento
├── docker-compose.yml                 # Capa de Datos (MySQL 8.0 en Docker con volumen)
├── .env.example                       # Plantilla de variables de entorno
├── .gitignore                         # Exclusiones de Git (.env, target/, node_modules/, etc.)
├── pom.xml                            # Dependencias Maven (Spring Boot + MySQL)
└── mvnw / mvnw.cmd                    # Maven Wrapper (Linux/macOS y Windows)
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
DB_PORT=3315
DB_NAME=api_institution_db
DB_USER=api_user
DB_PASSWORD=cambia_esta_clave
MYSQL_ROOT_PASSWORD=root
```

> El archivo `.env` está excluido en `.gitignore` por seguridad y es leído automáticamente tanto por `docker-compose.yml` como por Spring Boot (`spring.config.import=optional:file:.env[.properties]`).

### 3. Levantar MySQL con Docker

```bash
docker compose up -d
```

Verifica que el contenedor esté corriendo y saludable:

```bash
docker ps
```

*(Para detener el contenedor sin perder los datos: `docker compose down`. Los datos persisten en el volumen `mysql_institution_api_data`.)*

### 4. Ejecutar el Backend (Spring Boot)

**Windows (PowerShell / CMD):**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux / macOS:**

```bash
./mvnw spring-boot:run
```

El servidor quedará disponible en `http://localhost:8080`. Al iniciar por primera vez:
- Hibernate creará automáticamente las tablas `programas` y `aprendices` en MySQL.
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

### 1. Contenedor de MySQL 8.0 corriendo y persistencia en base de datos
![Verificación en CMD de MySQL y Docker](evidencias/1_mysql_docker_y_bd_cmd.jpeg)

![Contenedor MySQL y registros](evidencias/1.1_mysql_docker_y_bd.png)

### 2. Respuesta del endpoint `/health`
![Respuesta de /health](evidencias/2_health_endpoint.png)

### 3. Creación de aprendiz desde el cliente web
![Creación de aprendiz](evidencias/3_crear_aprendiz.png)

![Detalle creación de aprendiz Laura](evidencias/3.1_crear_aprendiz_Laura.png)

### 4. Edición de aprendiz desde el cliente web
![Edición de aprendiz](evidencias/4_editar_aprendiz.png)

![Detalle edición de aprendiz Laura](evidencias/4.1_editar_aprendiz_Laura.png)

### 5. Búsqueda personalizada (`@Query`) desde el cliente web
![Búsqueda de aprendiz](evidencias/5_buscar_aprendiz.png)
