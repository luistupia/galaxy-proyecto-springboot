package com.gestionenvios.operaciones.envios.infrastructure.rest.dto;

import com.gestionenvios.operaciones.envios.domain.model.EstadoEnvio;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record EnvioTrackingResponse(
        String codigoSeguimiento,
        String nombreRemitente,
        String contenido,
        String nombreDestinatario,
        String telefonoDestinatario,
        String direccionEntrega,
        String ciudadEntrega,
        String referenciaEntrega,
        EstadoEnvio estado,
        UUID registradoPor,
        OffsetDateTime fechaRegistro,
        List<PaqueteResponse> paquetes,
        List<MovimientoEnvioResponse> movimientos) {
}