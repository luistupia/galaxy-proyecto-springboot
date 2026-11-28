package com.gestionenvios.operaciones.empleados.infrastructure.rest.dto;

import com.gestionenvios.operaciones.empleados.domain.model.RolEmpleado;

import java.util.UUID;

public record EmpleadoResponse(
        UUID id,
        String nombreCompleto,
        RolEmpleado rol,
        boolean activo
) {}