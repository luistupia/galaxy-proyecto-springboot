package com.gestionenvios.operaciones.despacho.domain.exception;

import java.util.UUID;

public class ManifiestoNoEncontradoException extends RuntimeException {

    private ManifiestoNoEncontradoException(String mensaje) {
        super(mensaje);
    }

    public static ManifiestoNoEncontradoException porId(UUID manifiestoId) {
        return new ManifiestoNoEncontradoException(
                "No se encontró un manifiesto con el ID: " + manifiestoId);
    }
}