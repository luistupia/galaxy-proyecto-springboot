package com.gestionenvios.operaciones.envios.infrastructure.rest.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record PaqueteResponse(
        UUID id,
        String descripcion,
        BigDecimal pesoKg) {
}