package com.gestionenvios.operaciones.despacho.domain.exception;

public class RetiroManifiestoInvalidoException extends RuntimeException {

    public RetiroManifiestoInvalidoException() {
        super("El manifiesto debe estar PREPARADO y tener envíos para retirarlos");
    }
}