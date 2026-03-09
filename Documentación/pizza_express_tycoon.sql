-- ============================================================
-- CREACION DE BASE DE DATOS PARA SISTEMA PIZZA EXPRESS TYCOON
-- IPC2 - Practica 1
-- ============================================================

CREATE DATABASE IF NOT EXISTS pizza_express_tycoon;
USE pizza_express_tycoon;

-- ============================================================
-- CREACION DE TABLAS
-- ============================================================

-- CREACION DE TABLA ROLES
CREATE TABLE roles (
    id_rol      INT          PRIMARY KEY AUTO_INCREMENT,
    nombre_rol  VARCHAR(50)  NOT NULL,
    UNIQUE KEY uq_nombre_rol (nombre_rol)
);

-- CREACION DE TABLA SUCURSALES
CREATE TABLE sucursales (
    id_sucursal      INT          PRIMARY KEY AUTO_INCREMENT,
    nombre_sucursal  VARCHAR(100) NOT NULL,
    direccion        VARCHAR(255)
);

-- CREACION DE TABLA NIVELES
CREATE TABLE niveles (
    id_nivel     INT          PRIMARY KEY AUTO_INCREMENT,
    descripcion  VARCHAR(100),
    tiempo_base  INT          NOT NULL
);

-- CREACION DE TABLA USUARIOS
CREATE TABLE usuarios (
    id_usuario     INT          PRIMARY KEY AUTO_INCREMENT,
    nombre         VARCHAR(150) NOT NULL,
    username       VARCHAR(80)  NOT NULL,
    password       VARCHAR(255) NOT NULL,
    id_rol         INT          NOT NULL,
    id_sucursal    INT,
    fecha_creacion DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_username (username)
);

-- CREACION DE TABLA PRODUCTOS
CREATE TABLE productos (
    id_producto      INT            PRIMARY KEY AUTO_INCREMENT,
    nombre_producto  VARCHAR(150)   NOT NULL,
    precio           DECIMAL(10,2)  NOT NULL DEFAULT 0.00,
    activo           TINYINT(1)     NOT NULL DEFAULT 1,
    id_sucursal      INT            NOT NULL
);

-- CREACION DE TABLA PARTIDAS
CREATE TABLE partidas (
    id_partida          INT      PRIMARY KEY AUTO_INCREMENT,
    id_usuario          INT      NOT NULL,
    id_sucursal         INT      NOT NULL,
    fecha_inicio        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_fin           DATETIME,
    nivel_alcanzado     INT      DEFAULT 1,
    pedidos_completados INT      NOT NULL DEFAULT 0,
    puntaje_acumulado   INT      NOT NULL DEFAULT 0
);

-- CREACION DE TABLA PEDIDOS
CREATE TABLE pedidos (
    id_pedido      INT      PRIMARY KEY AUTO_INCREMENT,
    id_partida     INT      NOT NULL,
    id_usuario     INT      NOT NULL,
    estado         ENUM('RECIBIDA','PREPARANDO','EN_HORNO','ENTREGADA','CANCELADA','NO_ENTREGADO') NOT NULL DEFAULT 'RECIBIDA',
    tiempo_limite  INT      NOT NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_entrega  DATETIME
);

-- CREACION DE TABLA DETALLE_PEDIDOS
CREATE TABLE detalle_pedidos (
    id_detalle      INT           PRIMARY KEY AUTO_INCREMENT,
    id_pedido       INT           NOT NULL,
    id_producto     INT           NOT NULL,
    cantidad        INT           NOT NULL DEFAULT 1,
    precio_unitario DECIMAL(10,2) NOT NULL DEFAULT 0.00
);

-- CREACION DE TABLA HISTORIAL_ESTADOS
CREATE TABLE historial_estados (
    id_historial  INT      PRIMARY KEY AUTO_INCREMENT,
    id_pedido     INT      NOT NULL,
    estado        ENUM('RECIBIDA','PREPARANDO','EN_HORNO','ENTREGADA','CANCELADA','NO_ENTREGADO') NOT NULL,
    fecha_hora    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- CREACION DE TABLA PUNTAJES
CREATE TABLE puntajes (
    id_puntaje    INT PRIMARY KEY AUTO_INCREMENT,
    id_partida    INT NOT NULL,
    puntaje_total INT NOT NULL DEFAULT 0
);

-- ============================================================
-- AGREGANDO LLAVES FORANEAS
-- ============================================================

-- Usuarios pertenece a un Rol
ALTER TABLE usuarios
ADD CONSTRAINT FK_USUARIOS_ROL
FOREIGN KEY (id_rol) REFERENCES roles(id_rol);

-- Usuarios puede estar asignado a una Sucursal
ALTER TABLE usuarios
ADD CONSTRAINT FK_USUARIOS_SUCURSAL
FOREIGN KEY (id_sucursal) REFERENCES sucursales(id_sucursal);

-- Productos pertenece a una Sucursal
ALTER TABLE productos
ADD CONSTRAINT FK_PRODUCTOS_SUCURSAL
FOREIGN KEY (id_sucursal) REFERENCES sucursales(id_sucursal);

-- Partidas pertenece a un Usuario
ALTER TABLE partidas
ADD CONSTRAINT FK_PARTIDAS_USUARIO
FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario);

-- Partidas pertenece a una Sucursal
ALTER TABLE partidas
ADD CONSTRAINT FK_PARTIDAS_SUCURSAL
FOREIGN KEY (id_sucursal) REFERENCES sucursales(id_sucursal);

-- Partidas referencia el nivel alcanzado
ALTER TABLE partidas
ADD CONSTRAINT FK_PARTIDAS_NIVEL
FOREIGN KEY (nivel_alcanzado) REFERENCES niveles(id_nivel);

-- Pedidos pertenece a una Partida
ALTER TABLE pedidos
ADD CONSTRAINT FK_PEDIDOS_PARTIDA
FOREIGN KEY (id_partida) REFERENCES partidas(id_partida);

-- Pedidos pertenece a un Usuario
ALTER TABLE pedidos
ADD CONSTRAINT FK_PEDIDOS_USUARIO
FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario);

-- Detalle_Pedidos conecta Pedidos con Productos
ALTER TABLE detalle_pedidos
ADD CONSTRAINT FK_DETALLE_PEDIDO
FOREIGN KEY (id_pedido) REFERENCES pedidos(id_pedido) ON DELETE CASCADE;

ALTER TABLE detalle_pedidos
ADD CONSTRAINT FK_DETALLE_PRODUCTO
FOREIGN KEY (id_producto) REFERENCES productos(id_producto);

-- Historial_Estados pertenece a un Pedido
ALTER TABLE historial_estados
ADD CONSTRAINT FK_HISTORIAL_PEDIDO
FOREIGN KEY (id_pedido) REFERENCES pedidos(id_pedido) ON DELETE CASCADE;

-- Puntajes pertenece a una Partida
ALTER TABLE puntajes
ADD CONSTRAINT FK_PUNTAJES_PARTIDA
FOREIGN KEY (id_partida) REFERENCES partidas(id_partida);

-- ============================================================
-- CREACION DE VISTAS
-- ============================================================

-- Vista de ventas agrupadas por sucursal
CREATE VIEW vw_ventas_por_sucursal AS
SELECT
    s.id_sucursal,
    s.nombre_sucursal,
    COUNT(p.id_pedido)                              AS total_pedidos,
    COALESCE(SUM(dp.cantidad * dp.precio_unitario), 0) AS total_ventas
FROM sucursales s
LEFT JOIN partidas  pa ON pa.id_sucursal = s.id_sucursal
LEFT JOIN pedidos   p  ON p.id_partida   = pa.id_partida
LEFT JOIN detalle_pedidos dp ON dp.id_pedido = p.id_pedido
GROUP BY s.id_sucursal, s.nombre_sucursal;

-- Vista de pedidos activos pendientes de atencion
CREATE VIEW vw_pedidos_pendientes AS
SELECT
    p.id_pedido,
    p.id_partida,
    p.id_usuario,
    p.estado,
    p.tiempo_limite,
    p.fecha_creacion,
    pa.id_sucursal
FROM pedidos p
JOIN partidas pa ON pa.id_partida = p.id_partida
WHERE p.estado IN ('RECIBIDA', 'PREPARANDO', 'EN_HORNO');

-- Vista del ranking de jugadores ordenado por puntaje total
CREATE VIEW vw_ranking_jugadores AS
SELECT
    u.id_usuario,
    u.username,
    COUNT(pt.id_puntaje)    AS partidas_jugadas,
    AVG(pt.puntaje_total)   AS puntaje_promedio,
    SUM(pt.puntaje_total)   AS puntaje_total
FROM usuarios u
LEFT JOIN partidas pa ON pa.id_usuario  = u.id_usuario
LEFT JOIN puntajes pt ON pt.id_partida  = pa.id_partida
GROUP BY u.id_usuario, u.username
ORDER BY puntaje_total DESC;

-- ============================================================
-- INSERTANDO DATOS INICIALES
-- ============================================================

-- Roles del sistema
INSERT INTO roles (nombre_rol) VALUES
('jugador'),
('admin_tienda'),
('superadmin');

-- Niveles de dificultad
INSERT INTO niveles (descripcion, tiempo_base) VALUES
('Nivel 1', 60),
('Nivel 2', 50),
('Nivel 3', 40);

-- Sucursales
INSERT INTO sucursales (nombre_sucursal, direccion) VALUES
('Sucursal Central', 'Av. Principal 123'),
('Dominos',          'Xela zona 14');

-- Usuarios del sistema (jugador, admins y superadmin)
INSERT INTO usuarios (nombre, username, password, id_rol, id_sucursal) VALUES
('Admin Local',    'admin',      'admin123',    2, 1),
('Jugador Uno',    'jugador1',   'jugador123',  1, 1),
('Super Admin',    'superadmin', 'super123',    3, 1),
('Admin Dominos',  'admin2',     'admin1234',   2, 2);

-- Productos por sucursal
INSERT INTO productos (nombre_producto, precio, activo, id_sucursal) VALUES
('Pizza',            40.00, 1, 1),
('Pizza de Peperoni', 40.00, 1, 1),
('Pizza de Queso',   44.00, 1, 2);

-- ============================================================
-- CONSULTAS DE PRUEBA
-- ============================================================

-- Ver todos los productos con su sucursal
SELECT p.nombre_producto, p.precio, s.nombre_sucursal
FROM productos p
INNER JOIN sucursales s ON p.id_sucursal = s.id_sucursal;

-- Ver usuarios con su rol y sucursal asignada
SELECT u.nombre, u.username, r.nombre_rol, s.nombre_sucursal
FROM usuarios u
INNER JOIN roles r ON u.id_rol = r.id_rol
LEFT JOIN sucursales s ON u.id_sucursal = s.id_sucursal;

-- Ver ranking actual de jugadores
SELECT * FROM vw_ranking_jugadores;
