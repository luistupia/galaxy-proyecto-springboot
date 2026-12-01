package com.gestionenvios.operaciones.envios.domain.exception;

public class EstadoEnvioInvalidoException extends RuntimeException {

    public EstadoEnvioInvalidoException(String mensaje) {
        super(mensaje);
    }
}