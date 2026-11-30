package com.gestionenvios.operaciones.despacho.application.model;

import com.gestionenvios.operaciones.envios.domain.model.EstadoEnvio;

import java.util.UUID;

public record EnvioManifiesto(
        UUID envioId,
        String codigoSeguimiento,
        UUID clienteId,
        String nombreCliente,
        String nombreRemitente,
        String nombreDestinatario,
        String telefonoDestinatario,
        String direccionEntrega,
        String ciudadEntrega,
        EstadoEnvio estado
) {}