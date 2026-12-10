CREATE DATABASE IF NOT EXISTS linda_sonrisa CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE linda_sonrisa;

CREATE TABLE roles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(30) NOT NULL UNIQUE  -- ADMIN, RECEPCION, ODONTOLOGO, PACIENTE, PROVEEDOT
);


CREATE TABLE usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(12) NOT NULL UNIQUE,
    nombre_completo VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE ,
    password_hash VARCHAR(255) NOT NULL,
    telefono VARCHAR(20),
    rol_id INT NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_usuario_rol FOREIGN KEY (rol_id) REFERENCES roles(id)
 );

CREATE TABLE pacientes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL UNIQUE ,
    fecha_nacimiento DATE NOT NULL,
    direccion VARCHAR(200) NOT NULL,
    prevision_salud ENUM ('FONASA', 'ISAPRE', 'PARTICULAR') NOT NULL,
    ingreso_per_capita DECIMAL(10, 2) DEFAULT 0.00,
    porcentaje_descuento INT NOT NULL DEFAULT 0.00,
    estado_beneficio ENUM('SIN_EVALUAR', 'BENEFICIARIO_ACTIVO', 'NO_APLICA') DEFAULT 'SIN_EVALUAR',
    descuento_respaldo_url VARCHAR(255),
    CONSTRAINT fk_paciente_usuario FOREIGN KEY (usuario_id) REFERENCES  usuarios(id)
);

CREATE TABLE odontologos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL UNIQUE ,
    especialidad VARCHAR(80) NOT NULL,
    registro_superintendencia VARCHAR(50) NOT NULL UNIQUE,
    CONSTRAINT fk_odontologo_usuario FOREIGN KEY (usuario_id) REFERENCES  usuarios(id)
);

CREATE TABLE boxes_dentales (
    id INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(15) NOT NULL UNIQUE,
    piso INT NOT NULL,
    estado ENUM('DISPONIBLE', 'MANTENCION') DEFAULT 'DISPONIBLE'
);

CREATE TABLE servicios_dentales (
    id INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(120) NOT NULL,
    descripcion TEXT,
    arancel_base DECIMAl(10, 2) NOT NULL,
    duracion_minutos INT NOT NULL DEFAULT 30,
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE citas_medicas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    paciente_id BIGINT NOT NULL,
    odontologo_id BIGINT NOT NULL,
    box_id INT NOT NULL,
    servicio_id INT NOT NULL,
    fecha_hora_inicio DATETIME NOT NULL,
    fecha_hora_fin DATETIME NOT NULL,
    estado ENUM ('RESERVADA', 'CONFIRMADA', 'EN_ATENCION', 'FINALIZADA', 'CANCELADA', 'NO_ASISTE') NOT NULL DEFAULT 'RESERVADA',
    obervaciones varchar(255),
    creada_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cita_paciente FOREIGN KEY (paciente_id) REFERENCES pacientes(id),
    CONSTRAINT fk_cita_odontologo FOREIGN KEY (odontologo_id) REFERENCES odontologos(id),
    CONSTRAINT fk_cita_box FOREIGN KEY (box_id) REFERENCES boxes_dentales(id),
    CONSTRAINT fk_cita_servicio FOREIGN KEY (servicio_id) REFERENCES servicios_dentales(id),
    UNIQUE KEY uq_odontologo_bloque (odontologo_id, fecha_hora_inicio),
    UNIQUE KEY uq_box_bloque (box_id, fecha_hora_inicio)
);

CREATE TABLE atenciones_clinicas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cita_id BIGINT NOT NULL UNIQUE,
    diagnostico TEXT NOT NULL,
    piezas_dentales VARCHAR(100),
    procedimeinto_realizadp TEXT NOT NULL,
    fecha_atencion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_atencion_cita FOREIGN KEY (cita_id) REFERENCES citas_medicas(id)
);

CREATE TABLE boletas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero_boleta VARCHAR(30) nOT NULL UNIQUE,
    atencion_id BIGINT NOT NULL UNIQUE,
    monto_bruto DECIMAL(10, 2) NOT NULL,
    descuento_aplicado DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    monto_total DECIMAL(10, 2) NOT NULL,
    metodo_pago ENUM('EFECTIVO', 'DEBITO', 'CREDITO', 'CONVENIO_GRATUITO') NOT NULL,
    emitada_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_boleta_atencion FOREIGN KEY (atencion_id) REFERENCES atenciones_clinicas(id)
);

CREATE TABLE proveedores (
    id INT AUTO_INCREMENT PRIMARY KEY,
    rut_empresa VARCHAR(12) NOT NULL UNIQUE,
    razon_social VARCHAR(150) NOT NULL,
    contacto_nombre VARCHAR(100),
    email_pedidos VARCHAR(120) NOT NULL,
    telefono VARCHAR(20)
);

CREATE TABLE insumos_bodega (
    id INT AUTO_INCREMENT PRIMARY KEY,
    codigo_barras VARCHAR(50) NOT NULL UNIQUE,
    nombre VARCHAR(120) NOT NULL,
    categoria VARCHAR(60) NOT NULL,
    unidad_medida VARCHAR(20) NOT NULL,
   stock_actual INT NOT NULL DEFAULT 0,
    stock_critico INT NOT NULL DEFAULT 10,
    proveedor_preferido_id INT NOT NULL,
    CONSTRAINT fk_insumo_proveedor FOREIGN KEY (proveedor_preferido_id) REFERENCES proveedores(id)
);

CREATE TABLE ordenes_pedido (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    proveedor_id INT NOT NULL,
    insumo_id INT NOT NULL,
    cantidad_solicitada INT NOT NULL,
    estado ENUM('BORRADOR_ALERTA', 'ENVIADA', 'RECEPCIONADA', 'CANCELADA') NOT NULL DEFAULT 'BORRADOR_ALERTA',
    creada_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    recepcionada_en TIMESTAMP NULL,
    CONSTRAINT fk_orden_proveedor FOREIGN KEY (proveedor_id) REFERENCES proveedores(id),
    CONSTRAINT fk_orden_insumo FOREIGN KEY (insumo_id) REFERENCES insumos_bodega(id)
) ENGINE=InnoDB;

CREATE TABLE atencion_insumos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    atencion_id BIGINT NOT NULL,
    insumo_id INT NOT NULL,
    cantidad_usada INT NOT NULL,
    CONSTRAINT fk_ai_atencion FOREIGN KEY (atencion_id) REFERENCES atenciones_clinicas(id),
    CONSTRAINT fk_ai_insumo FOREIGN KEY (insumo_id) REFERENCES insumos_bodega(id)
) ENGINE=InnoDB;

Alter Table boletas
Add COLUMN emitida_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;

Alter Table citas_medicas
ADD COLUMN observaciones VARCHAR(255) NULL;