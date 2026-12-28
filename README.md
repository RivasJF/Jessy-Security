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