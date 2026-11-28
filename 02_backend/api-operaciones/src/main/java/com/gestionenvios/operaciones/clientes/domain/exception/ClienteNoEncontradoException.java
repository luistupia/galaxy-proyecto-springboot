package com.gestionenvios.operaciones.clientes.domain.exception;

import java.util.UUID;

public class ClienteNoEncontradoException extends RuntimeException {

    private ClienteNoEncontradoException(String mensaje) {
        super(mensaje);
    }

    public static ClienteNoEncontradoException porId(UUID clienteId) {
        return new ClienteNoEncontradoException(
                "No se encontró un cliente con el ID: " + clienteId);
    }

    public static ClienteNoEncontradoException porNumeroDocumento(String numeroDocumento) {
        return new ClienteNoEncontradoException(
                "No se encontró un cliente con el documento: " + numeroDocumento);
    }
}