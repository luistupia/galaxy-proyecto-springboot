package com.gestionenvios.operaciones.despacho.domain.exception;

public class RetiroManifiestoInvalidoException extends RuntimeException {

    public RetiroManifiestoInvalidoException() {
        super("El manifiesto debe tener el estado PREPARADO y/o tener envíos para retirarlos");
    }
}