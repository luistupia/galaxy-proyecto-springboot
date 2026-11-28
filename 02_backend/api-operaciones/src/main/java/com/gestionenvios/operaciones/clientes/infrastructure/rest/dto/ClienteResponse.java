package com.gestionenvios.operaciones.clientes.infrastructure.rest.dto;

import java.util.UUID;

public record ClienteResponse(
        UUID id,
        String nombreCompleto,
        String numeroDocumento,
        String telefono,
        String correo,
        boolean activo
) {}