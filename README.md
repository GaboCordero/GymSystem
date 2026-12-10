**Proyecto del curso Desarrollo de Aplicaciones Web y Patrones — Grupo 7**

## Descripción

GymSystem es una aplicación web multiempresa orientada a la administración de gimnasios. Su objetivo es centralizar la gestión de empresas, usuarios y clientes, junto con procesos de membresías, entrenamiento, clases grupales, nutrición, inventario, compras y alertas administrativas. El sistema contempla distintos roles de acceso para mantener separada la información de cada gimnasio.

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

## Ajustes finales de integración

- El inventario y las ventas se limitan al gimnasio del ADMIN; el SUPERADMIN conserva el acceso global. La venta registra automáticamente el usuario en sesión y verifica que el cliente y los productos pertenezcan a la empresa seleccionada.
- Los importes de productos, ventas y compras se manejan con decimales en colones. Se validan existencias, cantidades, precios y pagos.
- Las notificaciones se consultan por el usuario autenticado; las alertas incluyen saldos pendientes de membresías y nutrición. Las contrataciones nutricionales se actualizan al vencer.
- Se ampliaron los mensajes español/inglés de los módulos nuevos.

Para una instalación nueva basta con `database/gymsystem.sql`. Si ya existen las 26 tablas de la versión integrada anterior, realizar un respaldo y revisar `database/migraciones/01_verificar_integracion.sql` antes de ejecutar una sola vez `02_actualizar_integracion.sql`. Si hay registros inconsistentes o restricciones ya creadas, detenerse y revisar antes de aplicar los ALTER TABLE. No ejecutar la migración sobre una instalación nueva. Los avisos antiguos de membresía pueden requerir revisión manual de su destinatario.

## Historias de usuario y estado del proyecto

El proyecto contempla 25 historias de usuario. En el segundo avance se implementaron 13 y en el tercer avance las 12 restantes, por lo que el sistema cubre las 25. El trabajo se distribuyó entre los tres integrantes del equipo, utilizando ramas individuales y Pull Requests para integrar los cambios en `main`.

### Tercer avance

#### Integrante 1 — Administración y seguimiento

Continuación de empresas, usuarios y clientes.

| Historia | Funcionalidad |
|---|---|
| HU-07 | Registrar asistencia de clientes. |
| HU-08 | Dashboard de ingresos, clientes y asistencia. |
| HU-14 | Consultar clientes asignados a entrenadores. |
| HU-24 | Historial de pagos y asistencias. |
| HU-25 | Internacionalización español/inglés. |

**Responsabilidades técnicas:** Registro de asistencias, consultas de información administrativa, estadísticas, historial de clientes y archivos de idioma para la interfaz.

#### Integrante 2 — Clases grupales y reservas

Continuación de entrenamiento y rutinas.

| Historia | Funcionalidad |
|---|---|
| HU-09 | Gestión de clases, horarios y capacidad. |
| HU-10 | Consulta de clases y participantes del entrenador. |
| HU-11 | Reserva y cancelación de cupos. |

**Responsabilidades técnicas:** Creación de entidades y relaciones para clases y reservas, validación de cupos, asignación de entrenadores y consulta de participantes.

#### Integrante 3 — Nutrición, compras y alertas

Ampliación de servicios comerciales y notificaciones.

| Historia | Funcionalidad |
|---|---|
| HU-16 | Crear y asignar planes nutricionales. |
| HU-17 | Registrar contratación y cobro de planes nutricionales. |
| HU-19 | Gestión de proveedores y compras. |
| HU-21 | Alertas administrativas de pagos y vencimientos. |

**Responsabilidades técnicas:** Planes nutricionales y su asignación a clientes, contratación y pagos de planes nutricionales, proveedores y compras con actualización de existencias, y alertas al administrador sobre pagos pendientes y vencimientos.

#### Pantallas por rol

| Rol | Ruta | Funcionalidad |
|---|---|---|
| ADMIN | `/asistencia/listado` | Registro de asistencias (HU-07). |
| ADMIN | `/dashboard/listado` | Dashboard de ingresos, clientes y asistencia (HU-08). |
| ADMIN | `/clase/listado` | Gestión de clases grupales (HU-09). |
| ADMIN | `/contratacion-nutricional/listado` | Contratación de planes nutricionales (HU-17). |
| ADMIN | `/pago-nutricional/listado` | Pagos de planes nutricionales (HU-17). |
| ADMIN | `/proveedor/listado` | Proveedores (HU-19). |
| ADMIN | `/compra/listado` | Compras a proveedores (HU-19). |
| ADMIN | `/alertas-admin/listado` | Alertas administrativas (HU-21). |
| ENTRENADOR | `/asignacion/clientes` | Clientes asignados (HU-14). |
| ENTRENADOR | `/mis-clases` | Clases y participantes del entrenador (HU-10). |
| ENTRENADOR | `/nutricion/listado` | Planes nutricionales (HU-16). |
| ENTRENADOR | `/nutricion/asignacion/listado` | Asignación de planes nutricionales (HU-16). |
| CLIENTE | `/mi-historial` | Historial de pagos y asistencias (HU-24). |
| CLIENTE | `/clases-disponibles` | Clases disponibles para reservar (HU-11). |
| CLIENTE | `/mis-reservas` | Reservas y cancelaciones (HU-11). |
| CLIENTE | `/mi-plan-nutricional` | Plan nutricional asignado (HU-16). |
| Todos | `?lang=es` / `?lang=en` | Cambio de idioma desde el menú (HU-25). |

#### Tablas agregadas en el tercer avance

`asistencia`, `clase_grupal`, `reserva_clase`, `plan_nutricional`, `plan_nutricional_cliente`, `contratacion_nutricional`, `pago_nutricional`, `proveedor`, `compra` y `detalle_compra`. Todas se crean con el script `database/gymsystem.sql`.

### Segundo avance

#### Integrante 1 — Base del sistema y gestión de usuarios

| Historia | Funcionalidad |
|---|---|
| HU-01 | Registrar y gestionar empresas (gimnasios). |
| HU-02 | Inicio de sesión y acceso según rol y empresa. |
| HU-03 | Gestión de usuarios (entrenadores y clientes). |
| HU-05 | Registro de clientes y asignación de membresías. |

**Responsabilidades técnicas:** Configuración inicial del proyecto Spring Boot, autenticación y control de acceso, gestión de empresas y usuarios, CRUD de clientes y separación de datos por gimnasio.

#### Integrante 2 — Membresías y entrenamiento

| Historia | Funcionalidad |
|---|---|
| HU-04 | Crear y gestionar planes de membresía. |
| HU-06 | Registrar pagos de membresías. |
| HU-12 | Registrar ejercicios y crear rutinas. |
| HU-13 | Asignar rutinas a clientes. |
| HU-15 | Permitir al cliente consultar su rutina. |

**Responsabilidades técnicas:** CRUD de membresías, registro de pagos y actualización de vigencia, gestión de ejercicios y rutinas, asignación a clientes y vista de consulta de rutinas.

#### Integrante 3 — Inventario, ventas y notificaciones

| Historia | Funcionalidad |
|---|---|
| HU-18 | Gestionar productos e inventario. |
| HU-20 | Registrar ventas y descontar existencias. |
| HU-22 | Notificar pagos pendientes y vencimientos. |
| HU-23 | Notificar al cliente cuando se le asigne una rutina. |

**Responsabilidades técnicas:** Gestión de productos e inventario, registro de ventas con actualización de existencias y notificaciones relacionadas con membresías y rutinas.

### Resumen

| Concepto | Segundo avance | Tercer avance | Total |
|---|---|---|---|
| Historias implementadas | 13 | 12 | 25 de 25 |
| Porcentaje acumulado | 52 % | 100 % | 100 % |
