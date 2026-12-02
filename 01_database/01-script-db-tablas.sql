-- ============================================================
--  01 - BASE DE DATOS: TABLAS, SECUENCIA, ÍNDICES Y RELACIONES
--  Proyecto: Gestión de Envíos
--  Motor: PostgreSQL
--
--  CÓMO EJECUTARLO:
--   1. Abrir pgAdmin (o DBeaver).
--   2. Si la base de datos "db_gestion_envios" no existe, crearla:
--      clic derecho en Databases > Create > Database...
--      Nombre: db_gestion_envios
--   3. Seleccionar la base de datos db_gestion_envios.
--   4. Abrir este archivo y ejecutarlo (F5).
--
--  El script se puede ejecutar varias veces: al inicio elimina
--  las tablas si ya existen y las vuelve a crear.
-- ============================================================

-- ------------------------------------------------------------
-- 0) Limpieza (permite re-ejecutar el script sin errores)
-- ------------------------------------------------------------
DROP TABLE IF EXISTS public.paquetes CASCADE;
DROP TABLE IF EXISTS public.movimientos_envio CASCADE;
DROP TABLE IF EXISTS public.manifiestos_salida CASCADE;
DROP TABLE IF EXISTS public.envios CASCADE;
DROP TABLE IF EXISTS public.empleados CASCADE;
DROP TABLE IF EXISTS public.clientes CASCADE;
DROP SEQUENCE IF EXISTS public.sec_codigo_seguimiento CASCADE;

-- ------------------------------------------------------------
-- 1) Tablas
-- ------------------------------------------------------------

-- Clientes
CREATE TABLE public.clientes (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    nombre_completo character varying(150) NOT NULL,
    numero_documento character varying(20) NOT NULL,
    telefono character varying(20) NOT NULL,
    correo character varying(150),
    activo boolean DEFAULT true NOT NULL
);

-- Empleados (operadores y repartidores)
CREATE TABLE public.empleados (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    nombre_completo character varying(150) NOT NULL,
    rol character varying(20) NOT NULL,
    activo boolean DEFAULT true NOT NULL,
    CONSTRAINT chk_empleados_rol CHECK (((rol)::text = ANY ((ARRAY['OPERADOR'::character varying, 'REPARTIDOR'::character varying])::text[])))
);

-- Envíos
CREATE TABLE public.envios (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    codigo_seguimiento character varying(30) NOT NULL,
    cliente_id uuid NOT NULL,
    nombre_remitente character varying(150) NOT NULL,
    contenido character varying(500),
    nombre_destinatario character varying(150) NOT NULL,
    telefono_destinatario character varying(20) NOT NULL,
    direccion_entrega character varying(250) NOT NULL,
    referencia_entrega character varying(250),
    estado character varying(30) DEFAULT 'INGRESADO'::character varying NOT NULL,
    registrado_por uuid NOT NULL,
    fecha_registro timestamp with time zone DEFAULT now() NOT NULL,
    ciudad_entrega character varying(100),
    CONSTRAINT chk_envios_estado CHECK (((estado)::text = ANY ((ARRAY['INGRESADO'::character varying, 'ASIGNADO_A_REPARTIDOR'::character varying, 'EN_RUTA'::character varying, 'ENTREGADO'::character varying, 'NO_ENTREGADO'::character varying])::text[])))
);

-- Manifiestos de salida
CREATE TABLE public.manifiestos_salida (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    repartidor_id uuid NOT NULL,
    zona character varying(150) NOT NULL,
    estado character varying(20) DEFAULT 'PREPARADO'::character varying NOT NULL,
    fecha_creacion timestamp with time zone DEFAULT now() NOT NULL,
    fecha_salida timestamp with time zone,
    total_envios integer DEFAULT 0 NOT NULL,
    CONSTRAINT chk_manifiestos_estado CHECK (((estado)::text = ANY ((ARRAY['PREPARADO'::character varying, 'EN_RUTA'::character varying, 'CERRADO'::character varying])::text[])))
);

-- Movimientos / historial de los envíos
CREATE TABLE public.movimientos_envio (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    envio_id uuid NOT NULL,
    manifiesto_id uuid,
    estado character varying(30) NOT NULL,
    registrado_por uuid NOT NULL,
    recibido_por character varying(150),
    observacion character varying(250),
    fecha_movimiento timestamp with time zone DEFAULT now() NOT NULL,
    CONSTRAINT chk_movimientos_estado CHECK (((estado)::text = ANY ((ARRAY['INGRESADO'::character varying, 'ASIGNADO_A_REPARTIDOR'::character varying, 'EN_RUTA'::character varying, 'ENTREGADO'::character varying, 'NO_ENTREGADO'::character varying])::text[])))
);

-- Paquetes de cada envío
CREATE TABLE public.paquetes (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    envio_id uuid NOT NULL,
    descripcion character varying(250) NOT NULL,
    peso_kg numeric(10,2) NOT NULL
);

-- ------------------------------------------------------------
-- 2) Secuencia para el código de seguimiento
-- ------------------------------------------------------------
CREATE SEQUENCE public.sec_codigo_seguimiento
    START WITH 1000000001
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.sec_codigo_seguimiento OWNED BY public.envios.codigo_seguimiento;

ALTER TABLE ONLY public.envios
    ALTER COLUMN codigo_seguimiento SET DEFAULT (nextval('public.sec_codigo_seguimiento'::regclass))::text;

-- ------------------------------------------------------------
-- 3) Llaves primarias y restricciones UNIQUE
-- ------------------------------------------------------------
ALTER TABLE ONLY public.clientes
    ADD CONSTRAINT clientes_numero_documento_key UNIQUE (numero_documento);

ALTER TABLE ONLY public.clientes
    ADD CONSTRAINT clientes_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.empleados
    ADD CONSTRAINT empleados_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.envios
    ADD CONSTRAINT envios_codigo_seguimiento_key UNIQUE (codigo_seguimiento);

ALTER TABLE ONLY public.envios
    ADD CONSTRAINT envios_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.manifiestos_salida
    ADD CONSTRAINT manifiestos_salida_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.movimientos_envio
    ADD CONSTRAINT movimientos_envio_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.paquetes
    ADD CONSTRAINT paquetes_pkey PRIMARY KEY (id);

-- ------------------------------------------------------------
-- 4) Índices
-- ------------------------------------------------------------
CREATE INDEX idx_envios_cliente ON public.envios USING btree (cliente_id);

CREATE INDEX idx_envios_estado_fecha ON public.envios USING btree (estado, fecha_registro);

CREATE INDEX idx_manifiestos_repartidor_estado ON public.manifiestos_salida USING btree (repartidor_id, estado);

CREATE INDEX idx_movimientos_envio_fecha ON public.movimientos_envio USING btree (envio_id, fecha_movimiento);

CREATE INDEX idx_movimientos_manifiesto_envio ON public.movimientos_envio USING btree (manifiesto_id, envio_id);

CREATE INDEX idx_paquetes_envio ON public.paquetes USING btree (envio_id);

-- ------------------------------------------------------------
-- 5) Llaves foráneas (relaciones entre tablas)
-- ------------------------------------------------------------
ALTER TABLE ONLY public.envios
    ADD CONSTRAINT envios_cliente_id_fkey FOREIGN KEY (cliente_id) REFERENCES public.clientes(id);

ALTER TABLE ONLY public.envios
    ADD CONSTRAINT envios_registrado_por_fkey FOREIGN KEY (registrado_por) REFERENCES public.empleados(id);

ALTER TABLE ONLY public.manifiestos_salida
    ADD CONSTRAINT manifiestos_salida_repartidor_id_fkey FOREIGN KEY (repartidor_id) REFERENCES public.empleados(id);

ALTER TABLE ONLY public.movimientos_envio
    ADD CONSTRAINT movimientos_envio_envio_id_fkey FOREIGN KEY (envio_id) REFERENCES public.envios(id);

ALTER TABLE ONLY public.movimientos_envio
    ADD CONSTRAINT movimientos_envio_manifiesto_id_fkey FOREIGN KEY (manifiesto_id) REFERENCES public.manifiestos_salida(id);

ALTER TABLE ONLY public.movimientos_envio
    ADD CONSTRAINT movimientos_envio_registrado_por_fkey FOREIGN KEY (registrado_por) REFERENCES public.empleados(id);

ALTER TABLE ONLY public.paquetes
    ADD CONSTRAINT paquetes_envio_id_fkey FOREIGN KEY (envio_id) REFERENCES public.envios(id);

-- ------------------------------------------------------------
-- FIN DEL SCRIPT 01
-- Siguiente paso: ejecutar 02-script-seed.sql
-- ------------------------------------------------------------
