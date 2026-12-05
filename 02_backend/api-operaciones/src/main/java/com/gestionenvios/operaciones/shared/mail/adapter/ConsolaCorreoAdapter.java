package com.gestionenvios.operaciones.shared.mail.adapter;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.gestionenvios.operaciones.shared.mail.CorreoPort;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@Profile("dev")
public class ConsolaCorreoAdapter implements CorreoPort {

    @Override
    public void notificarEntregaEnvio(String codigoSeguimiento, String destinatario) {
        log.info("Correo de entrega del envío {} a {}", codigoSeguimiento, destinatario);
    }
}
