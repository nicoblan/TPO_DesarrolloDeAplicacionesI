-- Esquema inicial para SubastasApp

CREATE TABLE usuarios (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    domicilio_legal TEXT,
    pais_origen VARCHAR(50),
    categoria VARCHAR(20) DEFAULT 'COMUN', -- COMUN, ESPECIAL, PLATA, ORO, PLATINO
    verificado BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE medios_pago (
    id SERIAL PRIMARY KEY,
    usuario_id INTEGER REFERENCES usuarios(id),
    tipo VARCHAR(50), -- TARJETA, CUENTA_BANCARIA, CHEQUE
    detalle TEXT,
    verificado BOOLEAN DEFAULT FALSE
);

CREATE TABLE subastas (
    id SERIAL PRIMARY KEY,
    titulo VARCHAR(200) NOT NULL,
    categoria_minima VARCHAR(20) DEFAULT 'COMUN',
    estado VARCHAR(20) DEFAULT 'PROGRAMADA', -- PROGRAMADA, ACTIVA, FINALIZADA
    fecha_inicio TIMESTAMP,
    precio_base_total DECIMAL(12, 2)
);

CREATE TABLE items (
    id SERIAL PRIMARY KEY,
    subasta_id INTEGER REFERENCES subastas(id),
    consignatario_id INTEGER REFERENCES usuarios(id),
    nombre VARCHAR(200) NOT NULL,
    descripcion TEXT,
    precio_base DECIMAL(12, 2) NOT NULL,
    foto_url TEXT,
    estado VARCHAR(20) DEFAULT 'DISPONIBLE' -- DISPONIBLE, EN_SUBASTA, VENDIDO
);

CREATE TABLE pujas (
    id SERIAL PRIMARY KEY,
    subasta_id INTEGER REFERENCES subastas(id),
    item_id INTEGER REFERENCES items(id),
    usuario_id INTEGER REFERENCES usuarios(id),
    monto DECIMAL(12, 2) NOT NULL,
    fecha_hora TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Datos de prueba iniciales
INSERT INTO usuarios (nombre, apellido, email, password, categoria, verificado) 
VALUES ('Admin', 'Subastas', 'admin@subastas.com', '$2a$10$vI8Z.7.p1G6rZ.n1X1X1XO', 'PLATINO', true);

INSERT INTO subastas (titulo, categoria_minima, estado, fecha_inicio, precio_base_total)
VALUES ('Subasta de Arte Moderno', 'COMUN', 'ACTIVA', CURRENT_TIMESTAMP, 50000.00);

INSERT INTO items (subasta_id, nombre, descripcion, precio_base, estado)
VALUES (1, 'Cuadro Abstracto #1', 'Obra de autor local, óleo sobre lienzo.', 15000.00, 'EN_SUBASTA');
