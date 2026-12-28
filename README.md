# JessySecurity

## Descripción General

**JessySecurity** es una aplicación backend segura de gestión de contraseñas y cuentas, construida con Spring Boot 4.0.6. Funciona como complemento para <b>APIs Zero-Knowledge</b>, permitiendo almacenar y administrar credenciales de múltiples servicios de manera segura.

### Información del Proyecto
- **Nombre:** JessySecurity
- **Versión:** 0.1
- **Java:** 21
- **Spring Boot:** 4.0.6
- **Base de Datos:** PostgreSQL 
- **Lenguajes:** Java + Kotlin

## Características

### 1. **Autenticación y Autorización**
- Sistema de login/registro con JWT
- Tokens de acceso con expiración
- Tokens de refresco en cookies HTTP-only
- Salt público por usuario para hashing de contraseñas en cliente
- Validación de email

### 2. **Gestión de Cuentas**
- CRUD completo de cuentas (Create, Read, Update, Delete)
- Categorización de cuentas en 9 tipos diferentes
- Almacenamiento de información adicional (contraseñas, PINs, códigos, URLs, notas)
- Soporte para múltiples tipos de información por cuenta

### 3. **Seguridad**
- Hashing de contraseñas con salt público
- JWT para autenticación sin estado
- Validación de correos electrónicos
- Protección CSRF
- Cookies HTTP-only para tokens de refresco
- Uso de BouncyCastle para operaciones criptográficas

### 4. **Persistencia de Datos**
- JPA/Hibernate como ORM
- Flyway para versionamiento de base de datos
- Migraciones automáticas

## Requisitos Previos

### Sistema
- **Java:** 21 o superior
- **Spring Boot:** 4.0.6
- **PostgreSQL:** 12 o superior
- **Docker:** opcional, para iniciar PostgreSQL en un contenedor

## Instalación y Configuración

### 1. Clonar el repositorio
```bash
git clone https://github.com/jessysecurity/jessy-security.git
cd jessy-security
```

### 2. Preparar PostgreSQL

Elige una de estas opciones:

**Usar una instalación local de PostgreSQL:** conéctate como administrador y crea un usuario y una base de datos para desarrollo:

```sql
CREATE ROLE jessy_app WITH LOGIN PASSWORD 'cambia_esta_clave';
CREATE DATABASE jessy_security OWNER jessy_app;
```

**O iniciar PostgreSQL con Docker:**

```bash
docker run --name jessysecurity-postgres \
  -e POSTGRES_DB=jessy_security \
  -e POSTGRES_USER=jessy_app \
  -e POSTGRES_PASSWORD=cambia_esta_clave \
  -p 5432:5432 \
  -v jessysecurity-data:/var/lib/postgresql/data \
  -d postgres:15-alpine
```

Este usuario será propietario de la base y se usará tanto para la aplicación como para Flyway, lo que simplifica la configuración local. Para producción, configura usuarios y permisos separados siguiendo el principio de mínimo privilegio.

### 3. Configurar las variables de entorno

En la misma terminal desde la que iniciarás la aplicación, define las credenciales creadas en el paso anterior. Sustituye la contraseña de ejemplo por la tuya:

```bash
export DB_URL='jdbc:postgresql://localhost:5432/jessy_security'
export DB_USERNAME='jessy_app'
export DB_PASSWORD='cambia_esta_clave'
export DB_MIGRATION_USER='jessy_app'
export DB_MIGRATION_PASSWORD='cambia_esta_clave'
```

El archivo `.env.example` sirve como referencia para Docker Compose, pero Spring Boot no carga automáticamente un archivo `.env` al ejecutar `./mvnw spring-boot:run`. No guardes contraseñas reales en archivos versionados.

### 4. Iniciar la aplicación
```bash
./mvnw spring-boot:run
```

En el primer inicio, Flyway aplica las migraciones automáticamente. La API queda disponible en `http://localhost:3000/api`; Swagger está en `http://localhost:3000/api/swagger-ui.html`.

Para compilar el proyecto y ejecutar las pruebas antes de iniciarlo, ejecuta opcionalmente:

```bash
./mvnw clean verify
```

Si iniciaste PostgreSQL con Docker, puedes detenerlo con `docker stop jessysecurity-postgres` y volver a iniciarlo con `docker start jessysecurity-postgres`.

## Despliegue con Docker Compose

El archivo `docker-compose.yml` inicia PostgreSQL y la imagen de la API publicada en Docker Hub. Este flujo despliega la imagen existente; no construye la imagen desde el código local.

### 1. Requisitos

Instala Docker Engine y Docker Compose v2 en el servidor. Clona el repositorio y entra en su directorio:

```bash
git clone https://github.com/jessysecurity/jessy-security.git
cd jessy-security
```

### 2. Configurar el entorno

Crea el archivo `.env` a partir de la plantilla:

```bash
cp .env.example .env
```

Edita `.env` y sustituye las credenciales de ejemplo. Para este Compose, configura los valores coherentemente con este ejemplo (usa contraseñas propias y seguras):

```dotenv
DB_PS_USER=jessy_security
DB_PS_PASSWORD=cambia_esta_clave
IMAGE_TAG=0.1
DB_URL=jdbc:postgresql://database:5432/jessy_security
DB_USERNAME=jessy_security
DB_PASSWORD=cambia_esta_clave
DB_MIGRATION_USER=jessy_security
DB_MIGRATION_PASSWORD=cambia_esta_clave
```

Compose crea inicialmente una base de datos con el mismo nombre que `DB_PS_USER`. En este ejemplo se usa ese usuario para la aplicación y Flyway; así, ambos cuentan con permisos para sus operaciones. El host de la URL JDBC debe ser `database`, el nombre del servicio en Compose, no `localhost`. `IMAGE_TAG` debe coincidir con una etiqueta publicada de `rivasjf/jessy-security`.

No subas `.env` al repositorio. Si el volumen de PostgreSQL ya fue inicializado, cambiar las variables de usuario o contraseña no modifica las credenciales que ya guarda la base de datos.

### 3. Descargar e iniciar los contenedores

Desde la raíz del proyecto:

```bash
docker compose pull
docker compose up -d
```

Flyway ejecuta las migraciones cuando se inicia la API. Para revisar el estado y los registros:

```bash
docker compose ps
docker compose logs -f api
```

La API queda disponible en `http://<servidor>:3000/api`; Swagger está en `http://<servidor>:3000/api/swagger-ui.html`. En producción, restringe el acceso al puerto `5432` de PostgreSQL mediante el firewall y utiliza HTTPS mediante un proxy inverso delante de la API.

### 4. Actualizar o detener los servicios

Para desplegar una nueva versión publicada, cambia `IMAGE_TAG` en `.env` por la etiqueta deseada y ejecuta:

```bash
docker compose pull api
docker compose up -d
```

Para detener los contenedores sin borrar la base de datos:

```bash
docker compose down
```

La base de datos se conserva en el volumen `jessy-security-data`. **No ejecutes `docker compose down -v` a menos que quieras eliminar también los datos.**

### Flujo de Autenticación

```
┌─────────────┐
│   Cliente   │
└──────┬──────┘
       │
       │ 1. POST /register
       │    (username, email, publicKey, publicSalt)
       ▼
┌─────────────────────────────┐
│  Servidor                   │
│  - Valida email             │
│  - Almacena salt público    │
└──────┬──────────────────────┘
       │
       │ 2. GET /salt?email=...
       │ (Cliente obtiene salt)
       ▼
┌─────────────────────────────┐
│  Cliente                    │
│  - Hash(password + salt)    │
└──────┬──────────────────────┘
       │
       │ 3. POST /login
       │    (username, hashedPassword)
       ▼
┌─────────────────────────────┐
│  Servidor                   │
│  - Valida hash              │
│  - Genera JWT               │
│  - Genera refresh token     │
└──────┬──────────────────────┘
       │
       │ 4. Response
       │    access_token (JWT)
       │    refresh_token (cookie HTTP-only)
       ▼
┌─────────────────────────────┐
│  Cliente                    │
│  - Almacena JWT en memoria  │
│  - Usa para requests        │
└─────────────────────────────┘
```