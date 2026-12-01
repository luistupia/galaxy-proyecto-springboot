package com.gestionenvios.operaciones.shared.mail;

public interface CorreoPort {

    void notificarEntregaEnvio(
            String codigoSeguimiento,
            String destinatario
    );
}