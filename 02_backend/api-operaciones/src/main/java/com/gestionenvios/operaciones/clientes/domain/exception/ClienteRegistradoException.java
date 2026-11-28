package com.gestionenvios.operaciones.clientes.domain.exception;

public class ClienteRegistradoException extends RuntimeException {

    public ClienteRegistradoException(String numeroDocumento) {
        super("Ya existe un cliente con el documento: " + numeroDocumento);
    }
}
