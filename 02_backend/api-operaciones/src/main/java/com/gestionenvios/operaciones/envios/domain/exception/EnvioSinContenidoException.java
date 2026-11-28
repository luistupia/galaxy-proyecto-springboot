package com.gestionenvios.operaciones.envios.domain.exception;

public class EnvioSinContenidoException extends RuntimeException {

    public EnvioSinContenidoException() {
        super("El envío debe tener contenido descrito o al menos un paquete");
    }
}