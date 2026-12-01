package com.gestionenvios.operaciones.despacho.domain.exception;

public class CierreManifiestoInvalidoException extends RuntimeException {

    public CierreManifiestoInvalidoException(String mensaje) {
        super(mensaje);
    }
}