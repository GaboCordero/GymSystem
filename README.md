# GymSystem

**Proyecto académico — Universidad Fidélitas · Desarrollo de Aplicaciones Web y Patrones | Grupo 7**

GymSystem es una aplicación web para administrar gimnasios desde una sola plataforma. Varios gimnasios comparten la misma instalación, pero cada uno ve solo su información: clientes, membresías, pagos, asistencia, entrenamiento, clases grupales, nutrición e inventario. Lo que cada persona puede hacer depende de su rol.

| Entregable | Dónde está |
|---|---|
| Repositorio | https://github.com/GaboCordero/GymSystem (rama `main`) |
| Aplicación desplegada | https://gymsystem-6ic7.onrender.com |
| Script de base de datos | [`database/gymsystem.sql`](database/gymsystem.sql) |
| Credenciales por rol | [Usuarios de prueba](#usuarios-de-prueba) |
| Evidencia de colaboración | Documento entregado aparte (Word) |

---

## Contenido

1. [Tecnologías](#tecnologías)
2. [Arquitectura](#arquitectura)
3. [Roles del sistema](#roles-del-sistema)
4. [Módulos](#módulos)
5. [Requisitos](#requisitos)
6. [Instalación y configuración](#instalación-y-configuración)
7. [Ejecución](#ejecución)
8. [Usuarios de prueba](#usuarios-de-prueba)
9. [Guion de demostración](#guion-de-demostración)
10. [Despliegue en la nube](#despliegue-en-la-nube)
11. [Historias de usuario](#historias-de-usuario)
12. [Equipo y metodología](#equipo-y-metodología)
13. [Problemas frecuentes](#problemas-frecuentes)

---

## Tecnologías

| Área | Tecnologías |
|---|---|
| Backend | Java 21, Spring Boot 4.1.2, Spring MVC, Spring Security, Spring Data JPA, Bean Validation, Lombok |
| Frontend | Thymeleaf (con `thymeleaf-extras-springsecurity6`), HTML, CSS, JavaScript, Bootstrap |
| Base de datos | MySQL 8 (local con MySQL Workbench, en la nube con Aiven) |
| Imágenes | Firebase / Google Cloud Storage (`firebase-admin` 9.5.0) |
| Compilación | Maven (incluye Maven Wrapper `mvnw`) |
| Diseño y colaboración | Figma, Git, GitHub (ramas por funcionalidad y Pull Requests) |
| Despliegue | Docker y Render |

## Arquitectura

La aplicación sigue el patrón **MVC** en capas:

```
src/main/java/com/gymsystem/gymsystem/
├── config/       Seguridad, contraseñas (BCrypt), idioma, menú por rol, Firebase, SUPERADMIN inicial
├── domain/       25 entidades JPA (Empresa, Usuario, Cliente, Membresia, Rutina, ClaseGrupal, ...)
├── repository/   Interfaces Spring Data JPA
├── service/      Reglas de negocio y validaciones
└── controller/   Controladores MVC que devuelven vistas Thymeleaf

src/main/resources/
├── templates/    Vistas Thymeleaf, una carpeta por módulo, y fragmentos/menu.html
├── static/js/    Scripts del cliente (rutinas.js)
├── messages_es.properties / messages_en.properties   Textos de la interfaz (586 claves cada uno)
└── application.properties / application-local.properties
```

```mermaid
flowchart TD
    U[Usuarios] --> R[Render · Docker]
    G[GitHub · main] -->|Despliegue| R
    R --> A[GymSystem · Spring Boot]
    A <-->|Datos| D[(Aiven · MySQL)]
    A <-->|Imágenes| F[Firebase Storage]
```

**Seguridad y separación entre gimnasios**

- La autenticación usa Spring Security con formulario propio (`/login`). Las contraseñas se guardan con BCrypt.
- `SecurityConfig` define qué rutas puede abrir cada rol.
- Cada usuario (salvo el SUPERADMIN) pertenece a un gimnasio. Los servicios comprueban con `SesionService` que el usuario esté activo, que su gimnasio esté activo y que el registro consultado sea de su mismo gimnasio. Así un administrador no puede ver ni modificar datos de otro gimnasio aunque cambie el id en la URL.
- Si un gimnasio se desactiva, sus usuarios ya no pueden iniciar sesión.

## Roles del sistema

| Rol | Responsabilidad |
|---|---|
| SUPERADMIN | Administración global: crea y activa/desactiva gimnasios y gestiona usuarios. También puede gestionar productos y ventas. |
| ADMIN | Gestión administrativa y comercial de su gimnasio: usuarios, clientes, planes, membresías, pagos, asistencia, clases, nutrición (cobro), inventario, proveedores, compras, ventas, alertas y dashboard. |
| ENTRENADOR | Ejercicios, rutinas y su asignación, clientes asignados, sus clases y participantes, y planes nutricionales. |
| CLIENTE | Consulta su rutina, su plan nutricional, su historial de pagos y asistencias, reserva clases y lee sus notificaciones. |

## Módulos

| Módulo | Rol | Ruta | Qué permite | HU |
|---|---|---|---|---|
| Gimnasios | SUPERADMIN | `/empresa/listado` | Registrar, editar y activar/desactivar gimnasios | 01 |
| Usuarios | SUPERADMIN, ADMIN | `/usuario/listado` | Crear usuarios, asignar roles, editar y activar/desactivar | 03 |
| Clientes | ADMIN | `/cliente/listado` | Registrar como cliente a un usuario con rol CLIENTE | 05 |
| Planes de membresía | ADMIN | `/plan/listado` | Crear planes con duración y precio | 04 |
| Membresías | ADMIN | `/membresia/listado` | Asignar planes a clientes; estados PENDIENTE, ACTIVA y VENCIDA | 05 |
| Pagos | ADMIN | `/pago/listado` | Registrar pagos (efectivo, tarjeta, SINPE, transferencia) | 06 |
| Asistencia | ADMIN | `/asistencia/listado` | Registrar la entrada de clientes | 07 |
| Dashboard | ADMIN | `/dashboard` | Indicadores y gráficos de ingresos, clientes y asistencia | 08 |
| Clases grupales | ADMIN | `/clase/listado` | Crear clases con horario, entrenador y cupo; suspenderlas | 09 |
| Mis clases | ENTRENADOR | `/mis-clases` | Ver sus clases y los participantes inscritos | 10 |
| Reservas | CLIENTE | `/clases-disponibles`, `/mis-reservas` | Reservar y cancelar cupos | 11 |
| Ejercicios | ENTRENADOR | `/ejercicio/listado` | Catálogo de ejercicios por grupo muscular | 12 |
| Rutinas | ENTRENADOR | `/rutina/listado` | Crear rutinas con ejercicios, series, repeticiones y descansos | 12 |
| Asignación de rutinas | ENTRENADOR | `/asignacion/listado`, `/asignacion/clientes` | Asignar rutinas a clientes y consultar los clientes asignados | 13, 14 |
| Mi rutina | CLIENTE | `/mi-rutina` | Ver la rutina asignada | 15 |
| Planes nutricionales | ENTRENADOR | `/nutricion/listado` | Crear planes y asignarlos a clientes | 16 |
| Mi plan nutricional | CLIENTE | `/mi-plan-nutricional` | Ver el plan nutricional asignado | 16 |
| Contratación nutricional | ADMIN | `/contratacion-nutricional/listado`, `/pago-nutricional/listado` | Registrar contratación y cobro de planes nutricionales | 17 |
| Productos e inventario | SUPERADMIN, ADMIN | `/producto/listado` | Productos con imagen en Firebase, precio y existencias | 18 |
| Proveedores y compras | ADMIN | `/proveedor/listado`, `/compra/listado` | Registrar proveedores y compras que aumentan existencias | 19 |
| Ventas | SUPERADMIN, ADMIN | `/venta/listado` | Registrar ventas que descuentan existencias | 20 |
| Alertas administrativas | ADMIN | `/alertas-admin` | Pagos pendientes y membresías por vencer | 21 |
| Notificaciones | CLIENTE | `/notificaciones` | Avisos de pagos, vencimientos, rutinas, planes y clases suspendidas | 22, 23 |
| Historial | CLIENTE | `/mi-historial` | Historial personal de pagos y asistencias | 24 |
| Idioma | Todos | cualquier página con `?lang=es` o `?lang=en` | Cambiar la interfaz entre español e inglés | 25 |

## Requisitos

- **Java 21** (JDK)
- **MySQL 8** (o MariaDB 10.6+) y, opcionalmente, MySQL Workbench
- **Maven 3.9+**, o el wrapper incluido (`mvnw` / `mvnw.cmd`)
- NetBeans, IntelliJ o cualquier IDE compatible con Maven (opcional)
- Conexión a internet la primera vez, para descargar las dependencias

## Instalación y configuración

### 1. Clonar el repositorio

```bash
git clone https://github.com/GaboCordero/GymSystem.git
cd GymSystem
```

### 2. Crear la base de datos

Ejecutar `database/gymsystem.sql` desde MySQL Workbench (File → Run SQL Script) o desde la terminal. Crea la base `gymsystem_final`, sus 26 tablas y los 4 roles.

```bash
mysql -u root -p < database/gymsystem.sql
```

### 3. Configurar la conexión

Crear o editar `src/main/resources/application-local.properties` con los datos de la base local:

```properties
# Configuración de MySQL
spring.datasource.url=jdbc:mysql://localhost:3306/gymsystem_final
spring.datasource.username=root
spring.datasource.password=TU_CONTRASENA

# Inicialización del SUPERADMIN (ver paso 4)
gymsystem.admin.inicializar=true
```

### 4. Crear el SUPERADMIN

1. Crear las variables de entorno del SUPERADMIN. En Windows: menú Inicio → *Editar las variables de entorno del sistema* → *Variables de entorno…* → en *Variables de usuario*, *Nueva…*:

   | Variable | Valor |
   |---|---|
   | `GYMSYSTEM_ADMIN_USERNAME` | `superadmin` |
   | `GYMSYSTEM_ADMIN_PASSWORD` | la contraseña elegida |

2. Cerrar NetBeans por completo y volver a abrirlo, para que Java reconozca las variables nuevas.
3. Confirmar que `application-local.properties` tiene `gymsystem.admin.inicializar=true`.
4. Ejecutar la aplicación. Al arrancar, `AdminInicialConfig` crea el SUPERADMIN con la contraseña cifrada.
5. Volver a poner `gymsystem.admin.inicializar=false`.
6. Iniciar sesión como `superadmin` y crear desde la interfaz los gimnasios, usuarios y demás datos.

> **Importante:** si `gymsystem.admin.inicializar=true` y no están definidas `GYMSYSTEM_ADMIN_USERNAME` y `GYMSYSTEM_ADMIN_PASSWORD`, la aplicación se detiene al arrancar con el error *"Faltan las credenciales del superadministrador inicial"*.

En `application.properties` ya están configurados el perfil `local`, `ddl-auto=update`, la codificación UTF-8 y el límite de 5 MB por imagen.

### 5. (Opcional) Imágenes de productos con Firebase

La carga de imágenes usa Firebase Storage. Sin credenciales, la aplicación funciona igual, pero no se pueden subir imágenes de productos.

1. Pedir al equipo el archivo de cuenta de servicio `firebase-credentials.json`. **No se publica en el repositorio.**
2. Guardarlo en `src/main/resources/firebase/firebase-credentials.json` (en NetBeans: *Other Sources → src/main/resources → firebase*).
3. El bucket y la carpeta se configuran en `application.properties` (`firebase.bucket.name`, `firebase.storage.path`).

## Ejecución

**Con Maven Wrapper**

```bash
./mvnw spring-boot:run          # Linux / macOS
mvnw.cmd spring-boot:run        # Windows
```

**Generando el JAR**

```bash
./mvnw clean package -DskipTests
java -jar target/gymsystem-1.jar
```

**Con NetBeans:** abrir el proyecto, ejecutar *Clean and Build* y luego *Run Project*.

Al arrancar, abrir **http://localhost:8080/login**.

## Usuarios de prueba

Estos usuarios ya están creados en la versión desplegada: https://gymsystem-6ic7.onrender.com

| Gimnasio | Rol | Usuario | Contraseña |
|---|---|---|---|
| Todos | SUPERADMIN | `superadmin` | `admin123` |
| Iron Fitness | ADMIN | `daniel.vargas` | `admin123` |
| Iron Fitness | ENTRENADOR | `maria.jimenez` | `trainer123` |
| Iron Fitness | CLIENTE | `valeria.mora` | `cliente123` |
| Power Gym | ADMIN | `gabriel.alvarado` | `admin123` |
| Power Gym | ENTRENADOR | `alejandro.castillo` | `trainer123` |
| Power Gym | CLIENTE | `sebastian.aguilar` | `Cliente123` |

Los dos gimnasios permiten comprobar la separación de datos: los usuarios de Power Gym no ven nada de Iron Fitness, y al revés.

**Qué probar con cada rol**

| Rol | Pantallas principales |
|---|---|
| SUPERADMIN | Gimnasios, usuarios de todos los gimnasios, productos y ventas |
| ADMIN | Dashboard, clientes, planes, membresías, pagos, asistencia, clases, contratación nutricional, inventario, proveedores, compras, ventas y alertas |
| ENTRENADOR | Ejercicios, rutinas, asignación de rutinas, clientes asignados, mis clases y planes nutricionales |
| CLIENTE | Mi rutina, mi plan nutricional, clases disponibles, mis reservas, historial y notificaciones |

> Estas credenciales son solo para pruebas académicas.

## Guion de demostración

Recorrido sugerido de unos 10 minutos que cubre todos los roles:

1. **superadmin**: ver los dos gimnasios y los usuarios de cada uno.
2. **daniel.vargas**: abrir el dashboard → registrar una asistencia → registrar un pago → revisar las alertas administrativas → crear una clase → registrar una venta y comprobar que bajan las existencias → registrar una compra y comprobar que suben.
3. **maria.jimenez**: crear un ejercicio → agregarlo a una rutina → asignar la rutina a Valeria → revisar "Mis clases" y los participantes.
4. **valeria.mora**: ver la notificación de la rutina → abrir "Mi rutina" → reservar una clase y cancelarla → revisar el historial y el plan nutricional.
5. **gabriel.alvarado**: comprobar que no aparece ningún cliente, producto ni clase de Iron Fitness.
6. Cambiar el idioma con `?lang=en` y volver con `?lang=es`.

## Despliegue en la nube

La versión en línea corre en **Render** con Docker. La base de datos es MySQL en **Aiven** y las imágenes se guardan en **Firebase Storage**.

Dockerfile de dos etapas (compilación con Maven y ejecución con Java 21):

```dockerfile
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests -B

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

En Render, las credenciales de la base y de Firebase se definen como variables de entorno o *secret files*, no en el código:

| Variable | Ejemplo |
|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://<host-aiven>:<puerto>/gymsystem_final?sslMode=REQUIRED` |
| `SPRING_DATASOURCE_USERNAME` | usuario de Aiven |
| `SPRING_DATASOURCE_PASSWORD` | contraseña de Aiven |
| `GYMSYSTEM_ADMIN_INICIALIZAR` | `false` |
| Secret file | `firebase-credentials.json` |

URL de la aplicación: **https://gymsystem-6ic7.onrender.com**

> En el plan gratuito de Render el servicio se suspende si no recibe visitas. El primer acceso puede tardar alrededor de un minuto en cargar.

## Historias de usuario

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

El primer avance (diseño) definió las 25 historias, los roles, los criterios de aceptación, la navegación y el prototipo navegable en Figma.

## Equipo y metodología

| Integrante | GitHub | Historias de usuario principales |
|---|---|---|
| Gabriel Cordero Quesada | [@GaboCordero](https://github.com/GaboCordero) | HU-16, HU-17, HU-18, HU-19, HU-20, HU-21, HU-22, HU-23 |
| Carlos Brenes Vargas | [@CarlosBrenes27](https://github.com/CarlosBrenes27) | HU-04, HU-06, HU-09, HU-10, HU-11, HU-12, HU-13, HU-15 |
| Eddie Chaves Rodríguez | Eddie (`eddie.chavescr`) | HU-01, HU-02, HU-03, HU-05, HU-07, HU-08, HU-14, HU-24, HU-25, integración final y despliegue |

**Forma de trabajo**

- Una rama `feature/*` por grupo de historias de usuario.
- Integración a `main` mediante Pull Requests (#1 a #7).
- Mensajes de commit con el identificador de la historia (por ejemplo, `HU-07: ...`).

El detalle de ramas, commits, Pull Requests y aportes de cada integrante se entrega en el documento de evidencia de colaboración.

## Problemas frecuentes

| Síntoma | Causa y solución |
|---|---|
| Al arrancar: *"Faltan las credenciales del superadministrador inicial"* | `gymsystem.admin.inicializar=true` sin variables de entorno; o NetBeans no se reinició después de crearlas. Crear las variables (paso 4) y reiniciar NetBeans, o ponerlo en `false` si el SUPERADMIN ya existe. |
| `Access denied for user` | Usuario o contraseña de MySQL incorrectos en `application-local.properties`. |
| `Unknown database 'gymsystem_final'` | No se ejecutó `database/gymsystem.sql`. |
| El login rechaza un usuario correcto | El usuario o su gimnasio están desactivados. |
| Error al subir la imagen de un producto | Falta `firebase-credentials.json` (ver paso 5). |
| Textos con caracteres raros (Ã©) | La base no está en `utf8mb4`. Recrearla con el script, que ya define el juego de caracteres. |
