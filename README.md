**Proyecto del curso Desarrollo de Aplicaciones Web y Patrones — Grupo 7**

## Descripción

GymSystem es una aplicación web multiempresa orientada a la administración de gimnasios. Su objetivo es centralizar la gestión de empresas, usuarios y clientes, junto con procesos de membresías, entrenamiento e inventario. El sistema contempla distintos roles de acceso para mantener separada la información de cada gimnasio.

## Tecnologías y requisitos

- **Java 21** y **Spring Boot 4.1.2**, con Maven.
- **Spring MVC, Spring Security, Spring Data JPA y Thymeleaf**.
- **Bootstrap** para las interfaces.
- **MySQL Server** y **MySQL Workbench** para la base de datos.
- **NetBeans** (el equipo ha trabajado con NetBeans 31) u otro IDE compatible con Maven.

Las dependencias utilizadas están declaradas en `pom.xml`.

## Configuración y ejecución local

1. Clonar el repositorio desde [GitHub](https://github.com/GaboCordero/GymSystem), utilizando la rama `main`, y abrir la carpeta que contiene `pom.xml` en NetBeans.
2. Iniciar MySQL Server y ejecutar en MySQL Workbench el script SQL del directorio `database/` para crear la base `gymsystem` y sus tablas. Verificar que se use la versión más reciente del script después de integrar los módulos del equipo.
3. Crear el archivo `src/main/resources/application-local.properties` con la configuración propia de cada computadora:

   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/gymsystem
   spring.datasource.username=TU_USUARIO_MYSQL
   spring.datasource.password=TU_CONTRASENA_MYSQL
   ```

4. Comprobar que `application.properties` active el perfil `local`. **No subir `application-local.properties` ni contraseñas a GitHub.**
5. En una base de datos nueva, inicializar la cuenta `SUPERADMIN` con `AdminInicialConfig`: configurar las variables de entorno `GYMSYSTEM_ADMIN_USERNAME` y `GYMSYSTEM_ADMIN_PASSWORD`, y habilitar temporalmente `gymsystem.admin.inicializar=true` en `application-local.properties`. Ejecutar la aplicación y luego cambiar esa propiedad a `false`. Si la cuenta ya existe, el inicializador no reemplaza sus credenciales.
6. Ejecutar **Clean and Build** y luego **Run Project**. Acceder a **http://localhost:8080/login** (puerto predeterminado, salvo configuración distinta).

El script SQL crea la estructura necesaria, pero no necesariamente incluye usuarios de prueba ni los datos locales de otros integrantes. Después de iniciar sesión como `SUPERADMIN` se pueden crear gimnasios y administradores para realizar las pruebas correspondientes.

## Historias de usuario y estado del avance

Durante el segundo avance de GymSystem se implementaron 13 de las 25 historias de usuario definidas inicialmente. El trabajo se distribuyó entre los tres integrantes del equipo, utilizando ramas individuales y Pull Requests para integrar los cambios en `main`.

### Integrante 1 — Base del sistema y gestión de usuarios

| Historia | Funcionalidad |
|---|---|
| HU-01 | Registrar y gestionar empresas (gimnasios). |
| HU-02 | Inicio de sesión y acceso según rol y empresa. |
| HU-03 | Gestión de usuarios (entrenadores y clientes). |
| HU-05 | Registro de clientes y asignación de membresías. |

**Responsabilidades técnicas:** Configuración inicial del proyecto Spring Boot, autenticación y control de acceso, gestión de empresas y usuarios, CRUD de clientes y separación de datos por gimnasio.

### Integrante 2 — Membresías y entrenamiento

| Historia | Funcionalidad |
|---|---|
| HU-04 | Crear y gestionar planes de membresía. |
| HU-06 | Registrar pagos de membresías. |
| HU-12 | Registrar ejercicios y crear rutinas. |
| HU-13 | Asignar rutinas a clientes. |
| HU-15 | Permitir al cliente consultar su rutina. |

**Responsabilidades técnicas:** CRUD de membresías, registro de pagos y actualización de vigencia, gestión de ejercicios y rutinas, asignación a clientes y vista de consulta de rutinas.

### Integrante 3 — Inventario, ventas y notificaciones

| Historia | Funcionalidad |
|---|---|
| HU-18 | Gestionar productos e inventario. |
| HU-20 | Registrar ventas y descontar existencias. |
| HU-22 | Notificar pagos pendientes y vencimientos. |
| HU-23 | Notificar al cliente cuando se le asigne una rutina. |

**Responsabilidades técnicas:** Gestión de productos e inventario, registro de ventas con actualización de existencias y notificaciones relacionadas con membresías y rutinas.

### Resumen del segundo avance

| Concepto | Resultado |
|---|---|
| Total de historias de usuario | 25 |
| Historias implementadas | 13 |
| Historias pendientes | 12 |
| Porcentaje de historias implementadas | 52 % |
| Estado de las funcionalidades del avance | Implementadas y funcionales |
| Integración en GitHub | Completada en la rama `main` |

Las 13 historias de usuario correspondientes al segundo avance fueron implementadas y probadas satisfactoriamente por el equipo. Los módulos se encuentran integrados y funcionales.

Las historias restantes serán abordadas durante las siguientes etapas de desarrollo del proyecto.
