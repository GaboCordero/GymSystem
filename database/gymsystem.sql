-- Base de datos GymSystem

CREATE DATABASE IF NOT EXISTS gymsystem_final
DEFAULT CHARACTER SET utf8mb4
DEFAULT COLLATE utf8mb4_unicode_ci;

USE gymsystem_final;

-- Tabla de empresas
CREATE TABLE IF NOT EXISTS empresa (
    id_empresa INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(25),
    correo VARCHAR(100),
    direccion VARCHAR(255),
    activo BOOLEAN DEFAULT TRUE,
    PRIMARY KEY (id_empresa),
    UNIQUE (nombre)
) ENGINE = InnoDB;

-- Tabla de roles
CREATE TABLE IF NOT EXISTS rol (
    id_rol INT NOT NULL AUTO_INCREMENT,
    rol VARCHAR(20) NOT NULL,
    PRIMARY KEY (id_rol),
    UNIQUE (rol)
) ENGINE = InnoDB;

-- Tabla de usuarios
CREATE TABLE IF NOT EXISTS usuario (
    id_usuario INT NOT NULL AUTO_INCREMENT,
    id_empresa INT NULL,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL,
    nombre VARCHAR(50) NOT NULL,
    apellidos VARCHAR(75) NOT NULL,
    correo VARCHAR(100) NOT NULL,
    telefono VARCHAR(25),
    activo BOOLEAN DEFAULT TRUE,
    PRIMARY KEY (id_usuario),
    UNIQUE (username),
    UNIQUE (correo),
    FOREIGN KEY (id_empresa) REFERENCES empresa(id_empresa)
) ENGINE = InnoDB;

-- Tabla de relación entre usuarios y roles
CREATE TABLE IF NOT EXISTS usuario_rol (
    id_usuario INT NOT NULL,
    id_rol INT NOT NULL,
    PRIMARY KEY (id_usuario, id_rol),
    FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario),
    FOREIGN KEY (id_rol) REFERENCES rol(id_rol)
) ENGINE = InnoDB;

-- Tabla de clientes
CREATE TABLE IF NOT EXISTS cliente (
    id_cliente INT NOT NULL AUTO_INCREMENT,
    id_usuario INT NOT NULL,
    fecha_registro DATE NOT NULL,
    observaciones VARCHAR(255),
    PRIMARY KEY (id_cliente),
    UNIQUE KEY uk_cliente_usuario (id_usuario),
    CONSTRAINT fk_cliente_usuario
        FOREIGN KEY (id_usuario)
        REFERENCES usuario(id_usuario)
) ENGINE=InnoDB;


-- Inserción de roles
INSERT IGNORE INTO rol (rol) VALUES
('SUPERADMIN'),
('ADMIN'),
('ENTRENADOR'),
('CLIENTE');

CREATE TABLE IF NOT EXISTS plan_membresia (
    id_plan INT NOT NULL AUTO_INCREMENT,
    id_empresa INT NOT NULL,
    nombre VARCHAR(50) NOT NULL,
    descripcion VARCHAR(255),
    duracion_dias INT NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    activo BOOLEAN DEFAULT TRUE,
    PRIMARY KEY (id_plan),
    UNIQUE KEY uk_plan_empresa_nombre (id_empresa, nombre),
    CONSTRAINT fk_plan_empresa
        FOREIGN KEY (id_empresa)
        REFERENCES empresa(id_empresa)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS membresia (
    id_membresia INT NOT NULL AUTO_INCREMENT,
    id_cliente INT NOT NULL,
    id_plan INT NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    fecha_registro DATE NOT NULL,
    PRIMARY KEY (id_membresia),
    CONSTRAINT fk_membresia_cliente
        FOREIGN KEY (id_cliente)
        REFERENCES cliente(id_cliente),
    CONSTRAINT fk_membresia_plan
        FOREIGN KEY (id_plan)
        REFERENCES plan_membresia(id_plan)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pago (
    id_pago INT NOT NULL AUTO_INCREMENT,
    id_membresia INT NOT NULL,
    id_usuario_registro INT NOT NULL,
    fecha_pago DATETIME NOT NULL,
    monto DECIMAL(10,2) NOT NULL,
    metodo_pago VARCHAR(20) NOT NULL,
    referencia VARCHAR(50),
    PRIMARY KEY (id_pago),
    CONSTRAINT fk_pago_membresia
        FOREIGN KEY (id_membresia)
        REFERENCES membresia(id_membresia),
    CONSTRAINT fk_pago_usuario
        FOREIGN KEY (id_usuario_registro)
        REFERENCES usuario(id_usuario)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ejercicio (
    id_ejercicio INT NOT NULL AUTO_INCREMENT,
    id_empresa INT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    grupo_muscular VARCHAR(50) NOT NULL,
    descripcion VARCHAR(255),
    activo BOOLEAN DEFAULT TRUE,
    PRIMARY KEY (id_ejercicio),
    UNIQUE KEY uk_ejercicio_empresa_nombre (id_empresa, nombre),
    CONSTRAINT fk_ejercicio_empresa
        FOREIGN KEY (id_empresa)
        REFERENCES empresa(id_empresa)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS rutina (
    id_rutina INT NOT NULL AUTO_INCREMENT,
    id_empresa INT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    objetivo VARCHAR(100),
    descripcion VARCHAR(255),
    activo BOOLEAN DEFAULT TRUE,
    PRIMARY KEY (id_rutina),
    UNIQUE KEY uk_rutina_empresa_nombre (id_empresa, nombre),
    CONSTRAINT fk_rutina_empresa
        FOREIGN KEY (id_empresa)
        REFERENCES empresa(id_empresa)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS rutina_ejercicio (
    id_rutina_ejercicio INT NOT NULL AUTO_INCREMENT,
    id_rutina INT NOT NULL,
    id_ejercicio INT NOT NULL,
    orden INT NOT NULL,
    series INT NOT NULL,
    repeticiones VARCHAR(20) NOT NULL,
    descanso_segundos INT,
    indicaciones VARCHAR(255),
    PRIMARY KEY (id_rutina_ejercicio),
    UNIQUE KEY uk_rutina_ejercicio (id_rutina, id_ejercicio),
    CONSTRAINT fk_rutina_ejercicio_rutina
        FOREIGN KEY (id_rutina)
        REFERENCES rutina(id_rutina),
    CONSTRAINT fk_rutina_ejercicio_ejercicio
        FOREIGN KEY (id_ejercicio)
        REFERENCES ejercicio(id_ejercicio)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS rutina_cliente (
    id_rutina_cliente INT NOT NULL AUTO_INCREMENT,
    id_rutina INT NOT NULL,
    id_cliente INT NOT NULL,
    id_entrenador INT NOT NULL,
    fecha_asignacion DATE NOT NULL,
    observaciones VARCHAR(255),
    activa BOOLEAN DEFAULT TRUE,
    PRIMARY KEY (id_rutina_cliente),
    CONSTRAINT fk_rutina_cliente_rutina
        FOREIGN KEY (id_rutina)
        REFERENCES rutina(id_rutina),
    CONSTRAINT fk_rutina_cliente_cliente
        FOREIGN KEY (id_cliente)
        REFERENCES cliente(id_cliente),
    CONSTRAINT fk_rutina_cliente_entrenador
        FOREIGN KEY (id_entrenador)
        REFERENCES usuario(id_usuario)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS producto (
    id_producto INT NOT NULL AUTO_INCREMENT,
    id_empresa INT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255),
    ruta_imagen VARCHAR(255),
    precio DECIMAL(10,2) NOT NULL,
    existencias INT NOT NULL DEFAULT 0,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id_producto),

    CONSTRAINT chk_producto_existencias
        CHECK (existencias >= 0),

    CONSTRAINT chk_producto_precio
        CHECK (precio >= 0),

    CONSTRAINT fk_producto_empresa
        FOREIGN KEY (id_empresa)
        REFERENCES empresa(id_empresa)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS venta (
    id_venta INT AUTO_INCREMENT PRIMARY KEY,
    id_empresa INT NOT NULL,
    id_usuario INT NOT NULL,
    id_cliente INT NULL,
    fecha DATETIME NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_venta_empresa FOREIGN KEY (id_empresa) REFERENCES empresa(id_empresa),
    CONSTRAINT fk_venta_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario),
    CONSTRAINT fk_venta_cliente FOREIGN KEY (id_cliente) REFERENCES cliente(id_cliente)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS detalle_venta (
    id_detalle_venta INT AUTO_INCREMENT PRIMARY KEY,
    id_venta INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    CONSTRAINT chk_detalle_venta_cantidad CHECK (cantidad > 0),
    CONSTRAINT fk_detalle_venta FOREIGN KEY (id_venta) REFERENCES venta(id_venta) ON DELETE CASCADE,
    CONSTRAINT fk_detalle_producto FOREIGN KEY (id_producto) REFERENCES producto(id_producto)
);

CREATE TABLE IF NOT EXISTS notificacion (
    id_notificacion INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    tipo VARCHAR(50) NOT NULL,
    mensaje TEXT NOT NULL,
    fecha DATETIME NOT NULL,
    leida BOOLEAN DEFAULT FALSE,
    CONSTRAINT fk_notificacion_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario),
    KEY idx_notificacion_usuario_fecha (id_usuario, fecha)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS asistencia (
    id_asistencia INT NOT NULL AUTO_INCREMENT,
    id_cliente INT NOT NULL,
    id_usuario_registro INT NOT NULL,
    fecha_asistencia DATETIME NOT NULL,
    PRIMARY KEY (id_asistencia),
    CONSTRAINT fk_asistencia_cliente
        FOREIGN KEY (id_cliente)
        REFERENCES cliente(id_cliente),
    CONSTRAINT fk_asistencia_usuario
        FOREIGN KEY (id_usuario_registro)
        REFERENCES usuario(id_usuario)
) ENGINE=InnoDB;

-- Clases grupales (HU-09, HU-10): cada fila es una sesión con fecha, horario y cupo
CREATE TABLE IF NOT EXISTS clase_grupal (
    id_clase INT NOT NULL AUTO_INCREMENT,
    id_empresa INT NOT NULL,
    id_entrenador INT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255),
    fecha_hora_inicio DATETIME NOT NULL,
    fecha_hora_fin DATETIME NOT NULL,
    cupo_maximo INT NOT NULL,
    activa BOOLEAN DEFAULT TRUE,
    PRIMARY KEY (id_clase),
    KEY idx_clase_empresa_inicio (id_empresa, fecha_hora_inicio),
    KEY idx_clase_entrenador_inicio (id_entrenador, fecha_hora_inicio),
    CONSTRAINT fk_clase_empresa
        FOREIGN KEY (id_empresa)
        REFERENCES empresa(id_empresa),
    CONSTRAINT fk_clase_entrenador
        FOREIGN KEY (id_entrenador)
        REFERENCES usuario(id_usuario),
    CONSTRAINT chk_clase_cupo CHECK (cupo_maximo > 0),
    CONSTRAINT chk_clase_horario CHECK (fecha_hora_fin > fecha_hora_inicio)
) ENGINE=InnoDB;

-- Reservas de clases (HU-11): una fila por cliente y clase; al cancelar cambia a CANCELADA
CREATE TABLE IF NOT EXISTS reserva_clase (
    id_reserva INT NOT NULL AUTO_INCREMENT,
    id_clase INT NOT NULL,
    id_cliente INT NOT NULL,
    fecha_reserva DATETIME NOT NULL,
    estado VARCHAR(20) NOT NULL,
    fecha_cancelacion DATETIME NULL,
    PRIMARY KEY (id_reserva),
    UNIQUE KEY uk_reserva_clase_cliente (id_clase, id_cliente),
    KEY idx_reserva_clase_estado (id_clase, estado),
    KEY idx_reserva_cliente_estado (id_cliente, estado),
    CONSTRAINT fk_reserva_clase
        FOREIGN KEY (id_clase)
        REFERENCES clase_grupal(id_clase),
    CONSTRAINT fk_reserva_cliente
        FOREIGN KEY (id_cliente)
        REFERENCES cliente(id_cliente),
    CONSTRAINT chk_reserva_estado CHECK (estado IN ('ACTIVA', 'CANCELADA'))
) ENGINE=InnoDB;

-- Planes nutricionales (HU-16): catálogo de planes de cada gimnasio
CREATE TABLE IF NOT EXISTS plan_nutricional (
    id_plan_nutricional INT NOT NULL AUTO_INCREMENT,
    id_empresa INT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    objetivo VARCHAR(100),
    descripcion VARCHAR(255),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    duracion_dias INT NOT NULL DEFAULT 30,
    precio DECIMAL(10,2) NOT NULL DEFAULT 0,
    PRIMARY KEY (id_plan_nutricional),
    UNIQUE KEY uk_plan_nutricional_empresa_nombre (id_empresa, nombre),
    CONSTRAINT fk_plan_nutricional_empresa
        FOREIGN KEY (id_empresa)
        REFERENCES empresa(id_empresa),
    CONSTRAINT chk_plan_nutricional_duracion CHECK (duracion_dias BETWEEN 1 AND 3650),
    CONSTRAINT chk_plan_nutricional_precio CHECK (precio >= 0)
) ENGINE=InnoDB;

-- Asignación de planes nutricionales a clientes (HU-16)
CREATE TABLE IF NOT EXISTS plan_nutricional_cliente (
    id_plan_nutricional_cliente INT NOT NULL AUTO_INCREMENT,
    id_plan_nutricional INT NOT NULL,
    id_cliente INT NOT NULL,
    id_entrenador INT NOT NULL,
    fecha_asignacion DATE NOT NULL,
    observaciones VARCHAR(255),
    activa BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id_plan_nutricional_cliente),
    CONSTRAINT fk_plan_nutricional_cliente_plan
        FOREIGN KEY (id_plan_nutricional)
        REFERENCES plan_nutricional(id_plan_nutricional),
    CONSTRAINT fk_plan_nutricional_cliente_cliente
        FOREIGN KEY (id_cliente)
        REFERENCES cliente(id_cliente),
    CONSTRAINT fk_plan_nutricional_cliente_entrenador
        FOREIGN KEY (id_entrenador)
        REFERENCES usuario(id_usuario)
) ENGINE=InnoDB;

-- Contratación de planes nutricionales (HU-17)
CREATE TABLE IF NOT EXISTS contratacion_nutricional (
    id_contratacion_nutricional INT NOT NULL AUTO_INCREMENT,
    id_cliente INT NOT NULL,
    id_plan_nutricional INT NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    PRIMARY KEY (id_contratacion_nutricional),
    CONSTRAINT fk_contratacion_nutricional_cliente
        FOREIGN KEY (id_cliente)
        REFERENCES cliente(id_cliente),
    CONSTRAINT fk_contratacion_nutricional_plan
        FOREIGN KEY (id_plan_nutricional)
        REFERENCES plan_nutricional(id_plan_nutricional),
    CONSTRAINT chk_contratacion_nutricional_estado
        CHECK (estado IN ('PENDIENTE', 'ACTIVA', 'VENCIDA'))
) ENGINE=InnoDB;

-- Pagos de planes nutricionales (HU-17)
CREATE TABLE IF NOT EXISTS pago_nutricional (
    id_pago_nutricional INT NOT NULL AUTO_INCREMENT,
    id_contratacion_nutricional INT NOT NULL,
    monto DECIMAL(10,2) NOT NULL,
    fecha_pago DATETIME NOT NULL,
    metodo_pago VARCHAR(30) NOT NULL,
    referencia VARCHAR(50),
    id_usuario_registro INT NOT NULL,
    PRIMARY KEY (id_pago_nutricional),
    CONSTRAINT fk_pago_nutricional_contratacion
        FOREIGN KEY (id_contratacion_nutricional)
        REFERENCES contratacion_nutricional(id_contratacion_nutricional),
    CONSTRAINT fk_pago_nutricional_usuario
        FOREIGN KEY (id_usuario_registro)
        REFERENCES usuario(id_usuario),
    CONSTRAINT chk_pago_nutricional_monto CHECK (monto > 0),
    CONSTRAINT chk_pago_nutricional_metodo
        CHECK (metodo_pago IN ('EFECTIVO', 'TARJETA', 'SINPE', 'TRANSFERENCIA'))
) ENGINE=InnoDB;

-- Proveedores (HU-19)
CREATE TABLE IF NOT EXISTS proveedor (
    id_proveedor INT NOT NULL AUTO_INCREMENT,
    id_empresa INT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    contacto VARCHAR(100),
    telefono VARCHAR(25),
    correo VARCHAR(100),
    direccion VARCHAR(200),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id_proveedor),
    UNIQUE KEY uk_proveedor_empresa_nombre (id_empresa, nombre),
    CONSTRAINT fk_proveedor_empresa
        FOREIGN KEY (id_empresa)
        REFERENCES empresa(id_empresa)
) ENGINE=InnoDB;

-- Compras a proveedores (HU-19): al registrarse aumentan las existencias de los productos
CREATE TABLE IF NOT EXISTS compra (
    id_compra INT NOT NULL AUTO_INCREMENT,
    id_empresa INT NOT NULL,
    id_proveedor INT NOT NULL,
    id_usuario_registro INT NOT NULL,
    fecha_compra DATETIME NOT NULL,
    total DECIMAL(10,2) NOT NULL DEFAULT 0,
    observaciones VARCHAR(255),
    PRIMARY KEY (id_compra),
    CONSTRAINT fk_compra_empresa
        FOREIGN KEY (id_empresa)
        REFERENCES empresa(id_empresa),
    CONSTRAINT fk_compra_proveedor
        FOREIGN KEY (id_proveedor)
        REFERENCES proveedor(id_proveedor),
    CONSTRAINT fk_compra_usuario
        FOREIGN KEY (id_usuario_registro)
        REFERENCES usuario(id_usuario)
) ENGINE=InnoDB;

-- Detalle de cada compra (HU-19)
CREATE TABLE IF NOT EXISTS detalle_compra (
    id_detalle_compra INT NOT NULL AUTO_INCREMENT,
    id_compra INT NOT NULL,
    id_producto INT NOT NULL,
    nombre_producto VARCHAR(100) NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id_detalle_compra),
    CONSTRAINT fk_detalle_compra_compra
        FOREIGN KEY (id_compra)
        REFERENCES compra(id_compra)
        ON DELETE CASCADE,
    CONSTRAINT fk_detalle_compra_producto
        FOREIGN KEY (id_producto)
        REFERENCES producto(id_producto),
    CONSTRAINT chk_detalle_compra_cantidad CHECK (cantidad > 0),
    CONSTRAINT chk_detalle_compra_precio CHECK (precio_unitario > 0)
) ENGINE=InnoDB;
