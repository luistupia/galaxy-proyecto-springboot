-- ============================================================
--  02 - DATOS DE PRUEBA (SEED)
--  Proyecto: Gestión de Envíos
--  Motor: PostgreSQL
--
--  CÓMO EJECUTARLO:
--   1. Haber ejecutado antes 01-script-db-tablas.sql.
--   2. Abrir pgAdmin (o DBeaver) conectado a db_gestion_envios.
--   3. Abrir este archivo y ejecutarlo (F5).
--
--  El script se puede ejecutar varias veces: al inicio vacía las
--  tablas y vuelve a insertar los mismos datos.
-- ============================================================

BEGIN;

-- ------------------------------------------------------------
-- 0) Limpieza de datos previos
-- ------------------------------------------------------------
TRUNCATE TABLE
    public.paquetes,
    public.movimientos_envio,
    public.manifiestos_salida,
    public.envios,
    public.empleados,
    public.clientes;

-- ------------------------------------------------------------
-- 1) Clientes
-- ------------------------------------------------------------
INSERT INTO public.clientes (id, nombre_completo, numero_documento, telefono, correo, activo) VALUES
('9a17c6e8-9b61-4103-8f5f-a6d72b44ad72', 'Empresa ABC SAC', '12345678910', '999888777', 'ana.perez@example.com', true);

-- ------------------------------------------------------------
-- 2) Empleados
-- ------------------------------------------------------------
INSERT INTO public.empleados (id, nombre_completo, rol, activo) VALUES
('ca4ec885-5174-4284-9471-950c4b65a7a3', 'Juan Pérez', 'REPARTIDOR', true),
('f26b5008-938b-47ef-bfa9-4105c41aed5c', 'María López', 'OPERADOR', true);

-- ------------------------------------------------------------
-- 3) Envíos
-- ------------------------------------------------------------
INSERT INTO public.envios (id, codigo_seguimiento, cliente_id, nombre_remitente, contenido, nombre_destinatario, telefono_destinatario, direccion_entrega, referencia_entrega, estado, registrado_por, fecha_registro, ciudad_entrega) VALUES
('44429d0f-4e07-4868-88fc-b1f2c0397f41', '1000000001', '9a17c6e8-9b61-4103-8f5f-a6d72b44ad72', 'Ana Pérez', 'Documentos', 'Luis Gómez', '987654321', 'Av. Perú 456', 'Lima', 'INGRESADO', 'f26b5008-938b-47ef-bfa9-4105c41aed5c', '2026-11-28 14:02:22.393453-05', 'Frente al parque'),
('6d277fb2-49d7-4040-8469-afd39ddbb017', '1000000002', '9a17c6e8-9b61-4103-8f5f-a6d72b44ad72', 'Ana Pérez', 'Documentos', 'Luis Gómez', '987654321', 'Av. Perú 123, Los Olivos', 'Frente al parque', 'ENTREGADO', 'f26b5008-938b-47ef-bfa9-4105c41aed5c', '2026-11-29 09:43:36.252264-05', 'Los Olivos'),
('6c73e2a7-8ca4-44b1-ae05-e4340e50b997', '1000000003', '9a17c6e8-9b61-4103-8f5f-a6d72b44ad72', 'Juan Perez', 'Zapatillas', 'Maria Rojas', '987654321', 'Av. Arequipa 123', 'Frente al parque', 'NO_ENTREGADO', 'f26b5008-938b-47ef-bfa9-4105c41aed5c', '2026-12-01 11:09:37.664971-05', 'Jesus Maria'),
('b62a15b3-5998-4001-b6dc-616d19aa5a4d', '1000000004', '9a17c6e8-9b61-4103-8f5f-a6d72b44ad72', 'Juan Perez', 'Zapatillas', 'Pedro Suarez', '987654321', 'Av. Arequipa 123', 'Frente al parque', 'ENTREGADO', 'f26b5008-938b-47ef-bfa9-4105c41aed5c', '2026-12-01 14:17:34.564407-05', 'Jesus Maria');

-- ------------------------------------------------------------
-- 4) Manifiestos de salida
-- ------------------------------------------------------------
INSERT INTO public.manifiestos_salida (id, repartidor_id, zona, estado, fecha_creacion, fecha_salida, total_envios) VALUES
('bbeb0beb-5444-4d0b-bad0-41e0e25c5a7d', 'ca4ec885-5174-4284-9471-950c4b65a7a3', 'Lima Norte', 'CERRADO', '2026-12-01 11:10:18.473734-05', '2026-12-01 11:12:09.177503-05', 1),
('786949e4-f068-4b37-b50a-2c1ffaf72a5e', 'ca4ec885-5174-4284-9471-950c4b65a7a3', 'Lima Norte', 'CERRADO', '2026-11-30 13:51:05.314964-05', '2026-11-30 21:58:49.191291-05', 1),
('17caef23-df14-41f2-89e5-a2216c10672a', 'ca4ec885-5174-4284-9471-950c4b65a7a3', 'Lima Norte', 'EN_RUTA', '2026-12-01 14:17:50.333013-05', '2026-12-01 14:18:07.204976-05', 1);

-- ------------------------------------------------------------
-- 5) Movimientos de los envíos
-- ------------------------------------------------------------
INSERT INTO public.movimientos_envio (id, envio_id, manifiesto_id, estado, registrado_por, recibido_por, observacion, fecha_movimiento) VALUES
('39ea2977-0363-4141-8b9c-ee4d3d1e12a6', '44429d0f-4e07-4868-88fc-b1f2c0397f41', NULL, 'INGRESADO', 'f26b5008-938b-47ef-bfa9-4105c41aed5c', NULL, NULL, '2026-11-28 14:02:22.435074-05'),
('c3b71bba-194e-4dc5-aa46-d8d1bc21de23', '6d277fb2-49d7-4040-8469-afd39ddbb017', NULL, 'INGRESADO', 'f26b5008-938b-47ef-bfa9-4105c41aed5c', NULL, NULL, '2026-11-29 09:43:36.319311-05'),
('65786f31-7d64-4e51-ae56-c2eb91c88aaf', '6d277fb2-49d7-4040-8469-afd39ddbb017', '786949e4-f068-4b37-b50a-2c1ffaf72a5e', 'ASIGNADO_A_REPARTIDOR', 'f26b5008-938b-47ef-bfa9-4105c41aed5c', NULL, 'Asignado a repartidor', '2026-11-30 13:51:05.523247-05'),
('4ae0c504-97e4-478d-92b8-b3faa199314e', '6d277fb2-49d7-4040-8469-afd39ddbb017', '786949e4-f068-4b37-b50a-2c1ffaf72a5e', 'EN_RUTA', 'ca4ec885-5174-4284-9471-950c4b65a7a3', NULL, NULL, '2026-11-30 21:58:49.073211-05'),
('bc69ede2-7a35-42c5-bdf5-5d40a70cf18c', '6d277fb2-49d7-4040-8469-afd39ddbb017', '786949e4-f068-4b37-b50a-2c1ffaf72a5e', 'ENTREGADO', 'ca4ec885-5174-4284-9471-950c4b65a7a3', 'Ana Pérez', NULL, '2026-12-01 11:05:56.004555-05'),
('c1b38806-e9b3-47e8-beee-ff065b124079', '6c73e2a7-8ca4-44b1-ae05-e4340e50b997', NULL, 'INGRESADO', 'f26b5008-938b-47ef-bfa9-4105c41aed5c', NULL, NULL, '2026-12-01 11:09:37.686733-05'),
('ef8fd623-4acc-4c52-b8b3-8a6405a6e9a8', '6c73e2a7-8ca4-44b1-ae05-e4340e50b997', 'bbeb0beb-5444-4d0b-bad0-41e0e25c5a7d', 'ASIGNADO_A_REPARTIDOR', 'f26b5008-938b-47ef-bfa9-4105c41aed5c', NULL, 'Asignado a repartidor', '2026-12-01 11:10:18.493134-05'),
('c2af0076-ad66-42a3-ac39-8e43f96a2ad4', '6c73e2a7-8ca4-44b1-ae05-e4340e50b997', 'bbeb0beb-5444-4d0b-bad0-41e0e25c5a7d', 'EN_RUTA', 'ca4ec885-5174-4284-9471-950c4b65a7a3', NULL, NULL, '2026-12-01 11:12:09.171893-05'),
('a97884f7-e036-4e56-afac-84490fb0fdfd', '6c73e2a7-8ca4-44b1-ae05-e4340e50b997', 'bbeb0beb-5444-4d0b-bad0-41e0e25c5a7d', 'NO_ENTREGADO', 'ca4ec885-5174-4284-9471-950c4b65a7a3', NULL, 'Destinatario Ausente', '2026-12-01 11:12:32.968814-05'),
('6e9c653c-2cbe-40fc-acce-8d4817041985', 'b62a15b3-5998-4001-b6dc-616d19aa5a4d', NULL, 'INGRESADO', 'f26b5008-938b-47ef-bfa9-4105c41aed5c', NULL, NULL, '2026-12-01 14:17:34.577851-05'),
('15a8098c-84b7-4d08-817e-c710a40beb42', 'b62a15b3-5998-4001-b6dc-616d19aa5a4d', '17caef23-df14-41f2-89e5-a2216c10672a', 'ASIGNADO_A_REPARTIDOR', 'f26b5008-938b-47ef-bfa9-4105c41aed5c', NULL, 'Asignado a repartidor', '2026-12-01 14:17:50.341259-05'),
('66df8868-73af-415b-8aba-86eced1207ca', 'b62a15b3-5998-4001-b6dc-616d19aa5a4d', '17caef23-df14-41f2-89e5-a2216c10672a', 'EN_RUTA', 'ca4ec885-5174-4284-9471-950c4b65a7a3', NULL, NULL, '2026-12-01 14:18:07.202529-05'),
('690af9a8-f417-4473-a5f3-87ad9961864b', 'b62a15b3-5998-4001-b6dc-616d19aa5a4d', '17caef23-df14-41f2-89e5-a2216c10672a', 'ENTREGADO', 'ca4ec885-5174-4284-9471-950c4b65a7a3', 'Ana Pérez', NULL, '2026-12-01 14:18:21.686146-05');

-- ------------------------------------------------------------
-- 6) Paquetes
-- ------------------------------------------------------------
INSERT INTO public.paquetes (id, envio_id, descripcion, peso_kg) VALUES
('ed9d0619-260b-42fa-a5d8-efea20e0d5a4', '44429d0f-4e07-4868-88fc-b1f2c0397f41', 'Caja con libros', 2.50),
('adf19713-90e1-4554-b26f-2c7c38343376', '44429d0f-4e07-4868-88fc-b1f2c0397f41', 'Caja con ropa', 1.20);

-- ------------------------------------------------------------
-- 7) Ajuste de la secuencia de códigos de seguimiento
--    (el próximo código será 1000000005)
-- ------------------------------------------------------------
SELECT pg_catalog.setval('public.sec_codigo_seguimiento', 1000000004, true);

COMMIT;

-- ------------------------------------------------------------
-- FIN DEL SCRIPT 02
-- ------------------------------------------------------------
