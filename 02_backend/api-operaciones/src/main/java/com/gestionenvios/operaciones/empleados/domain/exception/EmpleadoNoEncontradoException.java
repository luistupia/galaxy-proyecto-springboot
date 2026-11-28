package com.gestionenvios.operaciones.empleados.domain.exception;

import java.util.UUID;

public class EmpleadoNoEncontradoException extends RuntimeException {

    private EmpleadoNoEncontradoException(String mensaje) {
        super(mensaje);
    }

    public static EmpleadoNoEncontradoException porId(UUID empleadoId) {
        return new EmpleadoNoEncontradoException(
                "No se encontró un empleado con el ID: " + empleadoId
        );
    }
}