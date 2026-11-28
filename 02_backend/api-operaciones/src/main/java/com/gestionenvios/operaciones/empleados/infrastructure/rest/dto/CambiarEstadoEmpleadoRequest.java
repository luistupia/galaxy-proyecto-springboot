package com.gestionenvios.operaciones.empleados.infrastructure.rest.dto;

import jakarta.validation.constraints.NotNull;

public record CambiarEstadoEmpleadoRequest(

        @NotNull(message = "El estado es obligatorio")
        Boolean activo
) {}