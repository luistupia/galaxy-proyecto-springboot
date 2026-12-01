package com.gestionenvios.operaciones.despacho.domain.exception;

public class RegistroEntregaInvalidoException extends RuntimeException {

    public RegistroEntregaInvalidoException(String mensaje) {
        super(mensaje);
    }
}