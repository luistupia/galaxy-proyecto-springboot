package com.gestionenvios.operaciones.envios.domain.exception;

public class EnvioNoEditableException extends RuntimeException {
    public EnvioNoEditableException() {
        super("Solo se puede modificar el destinatario de un envío INGRESADO");
    }
}
