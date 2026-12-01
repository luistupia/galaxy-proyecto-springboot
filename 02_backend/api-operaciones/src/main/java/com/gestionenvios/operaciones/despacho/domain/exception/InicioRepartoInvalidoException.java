package com.gestionenvios.operaciones.despacho.domain.exception;

public class InicioRepartoInvalidoException extends RuntimeException {

    public InicioRepartoInvalidoException(String mensaje) {
        super(mensaje);
    }
}