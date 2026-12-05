package com.gestionenvios.operaciones.despacho.infrastructure.listener;

import com.gestionenvios.operaciones.despacho.application.event.EnvioEntregado;
import com.gestionenvios.operaciones.shared.mail.CorreoPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class EnvioEntregadoListener {

    private final CorreoPort correoPort;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void notificarEntrega(EnvioEntregado evento) {
        try {
            correoPort.notificarEntregaEnvio(
                    evento.codigoSeguimiento(),
                    evento.correoDestinatario()
            );
        } catch (RuntimeException exception) {
            log.error(
                    "No se pudo notificar el envío {}",
                    evento.codigoSeguimiento(),
                    exception
            );
        }
    }
}