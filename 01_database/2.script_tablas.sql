BEGIN;

DROP TABLE IF EXISTS movimientos_envio;
DROP TABLE IF EXISTS detalles_manifiesto;
DROP TABLE IF EXISTS manifiestos_salida;
DROP TABLE IF EXISTS paquetes;
DROP TABLE IF EXISTS envios;
DROP TABLE IF EXISTS clientes;
DROP TABLE IF EXISTS empleados;

DROP SEQUENCE IF EXISTS sec_codigo_seguimiento;

CREATE SEQUENCE sec_codigo_seguimiento
    AS BIGINT
    START WITH 1000000001
    INCREMENT BY 1
    NO CYCLE;

CREATE TABLE empleados (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nombre_completo VARCHAR(150) NOT NULL,
    rol VARCHAR(20) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT chk_empleados_rol
        CHECK (rol IN ('OPERADOR', 'REPARTIDOR'))
);

CREATE TABLE clientes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nombre_completo VARCHAR(150) NOT NULL,
    numero_documento VARCHAR(20) NOT NULL UNIQUE,
    telefono VARCHAR(20) NOT NULL,
    correo VARCHAR(150),
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE envios (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    codigo_seguimiento VARCHAR(30) NOT NULL UNIQUE
        DEFAULT nextval('sec_codigo_seguimiento')::text,
    cliente_id UUID NOT NULL,
    nombre_remitente VARCHAR(150) NOT NULL,
    contenido VARCHAR(500),
    nombre_destinatario VARCHAR(150) NOT NULL,
    telefono_destinatario VARCHAR(20) NOT NULL,
    direccion_entrega VARCHAR(250) NOT NULL,
    referencia_entrega VARCHAR(250),
    estado VARCHAR(20) NOT NULL DEFAULT 'INGRESADO',
    registrado_por UUID NOT NULL,
    fecha_registro TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    FOREIGN KEY (cliente_id) REFERENCES clientes(id),
    FOREIGN KEY (registrado_por) REFERENCES empleados(id),

    CONSTRAINT chk_envios_estado
        CHECK (
            estado IN (
                'INGRESADO',
                'EN_RUTA',
                'ENTREGADO',
                'NO_ENTREGADO'
            )
        )
);

ALTER SEQUENCE sec_codigo_seguimiento
    OWNED BY envios.codigo_seguimiento;

CREATE TABLE paquetes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    envio_id UUID NOT NULL,
    descripcion VARCHAR(250) NOT NULL,
    peso_kg NUMERIC(10,2) NOT NULL,

    FOREIGN KEY (envio_id) REFERENCES envios(id)
);

CREATE TABLE manifiestos_salida (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    repartidor_id UUID NOT NULL,
    zona VARCHAR(150) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PREPARADO',
    fecha_creacion TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    fecha_salida TIMESTAMPTZ,

    FOREIGN KEY (repartidor_id) REFERENCES empleados(id),

    CONSTRAINT chk_manifiestos_estado
        CHECK (
            estado IN (
                'PREPARADO',
                'EN_RUTA',
                'CERRADO'
            )
        )
);

CREATE TABLE movimientos_envio (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    envio_id UUID NOT NULL,
    manifiesto_id UUID,
    estado VARCHAR(20) NOT NULL,
    registrado_por UUID NOT NULL,
    recibido_por VARCHAR(150),
    observacion VARCHAR(250),
    fecha_movimiento TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    FOREIGN KEY (envio_id) REFERENCES envios(id),
    FOREIGN KEY (manifiesto_id) REFERENCES manifiestos_salida(id),
    FOREIGN KEY (registrado_por) REFERENCES empleados(id),

    CONSTRAINT chk_movimientos_estado
        CHECK (
            estado IN (
                'INGRESADO',
                'EN_RUTA',
                'ENTREGADO',
                'NO_ENTREGADO'
            )
        )
);

CREATE INDEX idx_envios_cliente
    ON envios (cliente_id);

CREATE INDEX idx_envios_estado_fecha
    ON envios (estado, fecha_registro);

CREATE INDEX idx_paquetes_envio
    ON paquetes (envio_id);

CREATE INDEX idx_manifiestos_repartidor_estado
    ON manifiestos_salida (repartidor_id, estado);

CREATE INDEX idx_movimientos_envio_fecha
    ON movimientos_envio (envio_id, fecha_movimiento);

CREATE INDEX idx_movimientos_manifiesto_envio
    ON movimientos_envio (manifiesto_id, envio_id);

COMMIT;