# GymSystem

**Proyecto académico — Desarrollo de Aplicaciones Web y Patrones | Grupo 7**

GymSystem es una aplicación web multiempresa diseñada para administrar gimnasios desde una plataforma centralizada. Permite gestionar clientes, membresías, pagos, asistencia, entrenamiento, clases grupales, servicios nutricionales e inventario, manteniendo la información de cada gimnasio separada y controlando el acceso según el rol del usuario.

El proyecto se desarrolló en tres avances: diseño y prototipado, implementación de funcionalidades principales e integración de los módulos restantes. La versión final incorpora las 25 historias de usuario y se encuentra desplegada en la nube.

## Funcionalidades principales

- Gestión de gimnasios, usuarios y clientes.
- Administración de planes, membresías, pagos y asistencias.
- Dashboard con indicadores y gráficos administrativos.
- Gestión de ejercicios, rutinas y asignaciones de entrenamiento.
- Clases grupales, horarios, capacidad y reservas.
- Planes nutricionales, contrataciones y pagos asociados.
- Inventario, imágenes de productos, ventas, proveedores y compras.
- Notificaciones, alertas administrativas e historial de operaciones.
- Internacionalización de la interfaz en español e inglés.

## Roles del sistema

| Rol | Responsabilidad |
|---|---|
| SUPERADMIN | Administración global de gimnasios y usuarios autorizados. |
| ADMIN | Gestión administrativa y comercial de su gimnasio. |
| ENTRENADOR | Gestión de entrenamiento, clientes asignados, clases y planes nutricionales. |
| CLIENTE | Consulta de rutinas, historial, nutrición, reservas y notificaciones propias. |

La autenticación utiliza Spring Security y el acceso se controla según el rol y la empresa asociada.

## Tecnologías

| Área | Tecnologías |
|---|---|
| Backend | Java 21, Spring Boot, Spring MVC, Spring Security, Spring Data JPA |
| Frontend | Thymeleaf, HTML, CSS, JavaScript y Bootstrap |
| Base de datos | MySQL, MySQL Workbench, Aiven |
| Imágenes | Firebase / Google Cloud Storage |
| Compilación y desarrollo | Maven, NetBeans |
| Diseño y colaboración | Figma, Git, GitHub |
| Despliegue | Docker, Render |

## Arquitectura

La aplicación sigue el patrón MVC, separando los controladores, servicios, repositorios, entidades y vistas. Los datos relacionales se almacenan en MySQL y las imágenes de productos en Firebase Storage; la base de datos conserva sus rutas de referencia.

```mermaid
flowchart TD
    U[Usuarios] --> R[Render · Docker]
    G[GitHub · main] -->|Despliegue| R
    R --> A[GymSystem · Spring Boot]
    A <-->|Datos| D[(Aiven · MySQL)]
    A <-->|Imágenes| F[Firebase Storage]
```

## Historias de usuario

### Primer avance — Diseño y planificación

Se definieron las 25 historias de usuario, los roles, los criterios de aceptación, la navegación y el prototipo interactivo en Figma.

### Segundo y tercer avance — Implementación

| ID | Historia de usuario | Avance | Estado |
|---|---|---|---|
| HU-01 | Registrar y gestionar empresas (gimnasios). | 2 | Completada |
| HU-02 | Inicio de sesión y acceso según rol y empresa. | 2 | Completada |
| HU-03 | Gestión de usuarios (entrenadores y clientes). | 2 | Completada |
| HU-04 | Crear y gestionar planes de membresía. | 2 | Completada |
| HU-05 | Registro de clientes y asignación de membresías. | 2 | Completada |
| HU-06 | Registrar pagos de membresías. | 2 | Completada |
| HU-07 | Registrar asistencia de clientes. | 3 | Completada |
| HU-08 | Dashboard de ingresos, clientes y asistencia. | 3 | Completada |
| HU-09 | Gestión de clases, horarios y capacidad. | 3 | Completada |
| HU-10 | Consulta de clases y participantes del entrenador. | 3 | Completada |
| HU-11 | Reserva y cancelación de cupos. | 3 | Completada |
| HU-12 | Registrar ejercicios y crear rutinas. | 2 | Completada |
| HU-13 | Asignar rutinas a clientes. | 2 | Completada |
| HU-14 | Consultar clientes asignados a entrenadores. | 3 | Completada |
| HU-15 | Permitir al cliente consultar su rutina. | 2 | Completada |
| HU-16 | Crear y asignar planes nutricionales. | 3 | Completada |
| HU-17 | Registrar contratación y cobro de planes nutricionales. | 3 | Completada |
| HU-18 | Gestionar productos e inventario. | 2 | Completada |
| HU-19 | Gestión de proveedores y compras. | 3 | Completada |
| HU-20 | Registrar ventas y descontar existencias. | 2 | Completada |
| HU-21 | Alertas administrativas de pagos y vencimientos. | 3 | Completada |
| HU-22 | Notificar pagos pendientes y vencimientos. | 2 | Completada |
| HU-23 | Notificar al cliente cuando se le asigne una rutina. | 2 | Completada |
| HU-24 | Historial de pagos y asistencias. | 3 | Completada |
| HU-25 | Internacionalización español/inglés. | 3 | Completada |

## Mejoras finales de integración

Además de las historias de usuario, se realizaron ajustes de validación, seguridad multiempresa, navegación mediante menús desplegables, traducción de mensajes, selección de clientes por nombre en ventas y carga de imágenes de productos mediante Firebase.

## Ejecución local

1. Clonar la rama `main` del repositorio y abrir el proyecto en NetBeans o un IDE compatible con Maven.
2. Instalar Java 21 y disponer de MySQL.
3. Crear la base de datos mediante el script SQL final incluido en el repositorio. Usar el nombre de base de datos que corresponda al script.
4. Adaptar la configuración de application-local.properties a la base de datos local:

   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/gymsystem_final
   spring.datasource.username=TU_USUARIO
   spring.datasource.password=TU_CONTRASENA
   ```

   Ajustar el nombre de la base si el script utiliza otro esquema.

5. Para una instalación nueva sin SUPERADMIN, configurar las variables `GYMSYSTEM_ADMIN_USERNAME` y `GYMSYSTEM_ADMIN_PASSWORD`, habilitar temporalmente `gymsystem.admin.inicializar=true` en application.properties y deshabilitar esta propiedad una vez creada la cuenta.
6. Para utilizar las imágenes, consultar con el grupo para obtener el archivo firebase-credentials.json, que va en la carpeta firebase que se debe crear en Other Resources.
7. Ejecutar **Clean and Build** y **Run Project**. Acceder a `http://localhost:8080/login`.

## Despliegue en la nube

La versión final se ejecuta en Render mediante un Dockerfile de compilación y ejecución con Java 21. Aiven proporciona la base de datos MySQL y Firebase Storage almacena las imágenes de productos.

## Equipo y metodología

Proyecto desarrollado de manera colaborativa por tres integrantes del Grupo 7. El equipo distribuyó las historias de usuario por avance, trabajó en ramas individuales de Git y utilizó Pull Requests para integrar los cambios en la rama principal.

## Estado final

Proyecto finalizado con 25 historias de usuario implementadas, pruebas funcionales realizadas por el equipo y despliegue en la nube operativo.

