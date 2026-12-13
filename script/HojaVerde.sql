DROP DATABASE IF EXISTS hojaverde;
CREATE DATABASE hojaverde CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hojaverde;

CREATE TABLE comuna (
    id_comuna INT AUTO_INCREMENT PRIMARY KEY,
    codigo    VARCHAR(20)  NOT NULL UNIQUE,
    nombre    VARCHAR(50)  NOT NULL
);

CREATE TABLE estado_pedido (
    id_estado INT AUTO_INCREMENT PRIMARY KEY,
    codigo    VARCHAR(20)  NOT NULL UNIQUE,
    orden     INT          NOT NULL UNIQUE
);

CREATE TABLE cliente (
    rut             VARCHAR(12)  PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    direccion       VARCHAR(150) NOT NULL,
    CONSTRAINT ck_cliente_rut     CHECK (TRIM(rut) <> ''),
    CONSTRAINT ck_cliente_nombre  CHECK (TRIM(nombre_completo) <> ''),
    CONSTRAINT ck_cliente_dir     CHECK (TRIM(direccion) <> '')
);

CREATE TABLE pedido (
    identificador      VARCHAR(20)  PRIMARY KEY,
    rut_cliente        VARCHAR(12)  NOT NULL,
    tipo               ENUM('PASTO','ARBOL','PLANTA_INTERIOR') NOT NULL,
    id_comuna          INT          NOT NULL,
    direccion_entrega  VARCHAR(150) NOT NULL,
    fecha_comprometida DATE         NOT NULL,
    id_estado          INT          NOT NULL DEFAULT 1,
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente(rut)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_pedido_comuna  FOREIGN KEY (id_comuna)   REFERENCES comuna(id_comuna),
    CONSTRAINT fk_pedido_estado  FOREIGN KEY (id_estado)   REFERENCES estado_pedido(id_estado),
    CONSTRAINT ck_pedido_dir     CHECK (TRIM(direccion_entrega) <> '')
);

CREATE TABLE pedido_pasto (
    identificador       VARCHAR(20) PRIMARY KEY,
    metros_cuadrados    DECIMAL(6,2) NOT NULL,
    preparacion_terreno BOOLEAN      NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_pasto_pedido FOREIGN KEY (identificador) REFERENCES pedido(identificador)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_pasto_m2 CHECK (metros_cuadrados BETWEEN 1 AND 500)
);

CREATE TABLE pedido_arbol (
    identificador       VARCHAR(20) PRIMARY KEY,
    altura              DECIMAL(4,2) NOT NULL,
    plantacion_incluida BOOLEAN      NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_arbol_pedido FOREIGN KEY (identificador) REFERENCES pedido(identificador)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_arbol_altura CHECK (altura BETWEEN 0.5 AND 6)
);

CREATE TABLE pedido_planta_interior (
    identificador     VARCHAR(20) PRIMARY KEY,
    diametro_maceta   DECIMAL(5,2) NOT NULL,
    maceta_decorativa BOOLEAN      NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_planta_pedido FOREIGN KEY (identificador) REFERENCES pedido(identificador)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_planta_diametro CHECK (diametro_maceta BETWEEN 10 AND 60)
);

INSERT INTO comuna (codigo, nombre) VALUES
    ('PENALOLEN', 'Peñalolén'),
    ('LA_REINA',  'La Reina'),
    ('NUNOA',     'Ñuñoa'),
    ('MACUL',     'Macul');

INSERT INTO estado_pedido (codigo, orden) VALUES
    ('SOLICITADO', 1),
    ('PREPARADO',  2),
    ('DESPACHADO', 3),
    ('INSTALADO',  4);

CREATE VIEW v_pedido_detalle AS
SELECT p.identificador,
       p.rut_cliente,
       p.tipo,
       c.nombre            AS comuna,
       p.direccion_entrega,
       p.fecha_comprometida,
       e.codigo            AS estado,
       CASE p.tipo
           WHEN 'PASTO' THEN 4200 * pa.metros_cuadrados
                             + IF(pa.preparacion_terreno, 1800 * pa.metros_cuadrados, 0)
           WHEN 'ARBOL' THEN 15000 + 8000 * ar.altura
                             + IF(ar.plantacion_incluida, 12000, 0)
           WHEN 'PLANTA_INTERIOR' THEN 250 * pl.diametro_maceta
                             + IF(pl.maceta_decorativa, 9000, 0)
       END AS precio,
       CASE p.tipo
           WHEN 'PASTO' THEN pa.metros_cuadrados * 2
           WHEN 'ARBOL' THEN ar.altura * 2
           ELSE NULL
       END AS horas_instalacion
FROM pedido p
JOIN comuna c         ON c.id_comuna = p.id_comuna
JOIN estado_pedido e  ON e.id_estado = p.id_estado
LEFT JOIN pedido_pasto pa            ON pa.identificador = p.identificador
LEFT JOIN pedido_arbol ar            ON ar.identificador = p.identificador
LEFT JOIN pedido_planta_interior pl  ON pl.identificador = p.identificador;

CREATE VIEW v_total_cliente AS
SELECT cl.rut,
       cl.nombre_completo,
       COUNT(d.identificador) AS cantidad_pedidos,
       COALESCE(SUM(d.precio), 0)
         * IF(COUNT(d.identificador) >= 3, 0.90, 1) AS total_a_pagar
FROM cliente cl
LEFT JOIN v_pedido_detalle d ON d.rut_cliente = cl.rut
GROUP BY cl.rut, cl.nombre_completo;

INSERT INTO cliente (rut, nombre_completo, direccion) VALUES
    ('12.345.678-5', 'María González Soto',  'Av. Grecia 1234, Ñuñoa'),
    ('9.876.543-2',  'Pedro Rojas Díaz',     'Los Presidentes 5678, Peñalolén'),
    ('15.111.222-3', 'Carla Muñoz Vera',     'Príncipe de Gales 890, La Reina');

INSERT INTO pedido (identificador, rut_cliente, tipo, id_comuna, direccion_entrega, fecha_comprometida, id_estado) VALUES
    ('HV3-00001', '12.345.678-5', 'PASTO',           3, 'Av. Grecia 1234, Ñuñoa',            '2026-12-20', 2),
    ('HV1-00002', '12.345.678-5', 'ARBOL',           3, 'Av. Grecia 1234, Ñuñoa',            '2026-12-22', 1),
    ('HV2-00003', '12.345.678-5', 'PLANTA_INTERIOR', 3, 'Av. Grecia 1234, Ñuñoa',            '2026-12-23', 1),
    ('HV3-00004', '9.876.543-2',  'PASTO',           1, 'Los Presidentes 5678, Peñalolén',   '2026-12-28', 3),
    ('HV1-00005', '15.111.222-3', 'ARBOL',           2, 'Príncipe de Gales 890, La Reina',   '2027-01-05', 4);

INSERT INTO pedido_pasto (identificador, metros_cuadrados, preparacion_terreno) VALUES
    ('HV3-00001', 40, TRUE),
    ('HV3-00004', 120, FALSE);

INSERT INTO pedido_arbol (identificador, altura, plantacion_incluida) VALUES
    ('HV1-00002', 2.5, TRUE),
    ('HV1-00005', 4.0, FALSE);

INSERT INTO pedido_planta_interior (identificador, diametro_maceta, maceta_decorativa) VALUES
    ('HV2-00003', 30, TRUE);